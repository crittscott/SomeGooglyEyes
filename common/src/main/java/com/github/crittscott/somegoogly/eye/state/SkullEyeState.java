package com.github.crittscott.somegoogly.eye.state;

import com.github.crittscott.somegoogly.config.EyeConfigModel;
import com.github.crittscott.somegoogly.config.EyeConfigModel.HeadConfig;
import com.github.crittscott.somegoogly.config.EyeConfigModel.RuntimeConfig;
import com.github.crittscott.somegoogly.config.EyeConfigModel.Variant;
import com.github.crittscott.somegoogly.eye.HeadInfo;
import com.github.crittscott.somegoogly.eye.state.EyeState.Snapshot;
import com.github.crittscott.somegoogly.registry.ModContent;
import com.google.common.base.Suppliers;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import javax.annotation.Nullable;

/**
 * Eye state of a placed mob head and of a head item. A head carries the same {@link Snapshot} a mob
 * does, in a compound a Mixin adds to the head block entity ({@link Holder}), saved under {@value
 * #DATA_KEY} in its data and replaced on every load, so the server's save and the clients' update
 * packets carry it. A head item carries it as the {@link ModContent#HEAD_EYES} component, which the
 * block entity takes and gives as an implicit component, as vanilla's head does its profile:
 * placing the item hands it to the new block entity, and the head's loot copies it back onto the
 * dropped item.
 *
 * <p>A head type borrows its mob's adult eye definition and shows only the eyes attached to its
 * model's head part ({@link #headParts}). A head with no mob here (the dragon, other mods' heads)
 * never has eyes.
 *
 * <p>Server mutations end in a block update, which resends the block entity's data to every client
 * in range; clients only read the compound.
 */
public final class SkullEyeState {

    /** The key of the eye-state compound in a head block entity's saved data. */
    public static final String DATA_KEY = "somegoogly:data";

    /**
     * The loot function that copies a placed head's eye state onto a dropped item, as the {@link
     * ModContent#HEAD_EYES} component the block entity reports; built on first use, because the
     * component is not registered at class load.
     */
    private static final Supplier<LootItemFunction> HEAD_LOOT_COPY =
            Suppliers.memoize(() -> headLootCopy().build());

    private static final Map<SkullBlock.Type, EntityType<?>> MOBS =
            Map.of(
                    SkullBlock.Types.CREEPER, EntityType.CREEPER,
                    SkullBlock.Types.PIGLIN, EntityType.PIGLIN,
                    SkullBlock.Types.PLAYER, EntityType.PLAYER,
                    SkullBlock.Types.SKELETON, EntityType.SKELETON,
                    SkullBlock.Types.WITHER_SKELETON, EntityType.WITHER_SKELETON,
                    SkullBlock.Types.ZOMBIE, EntityType.ZOMBIE);

    private SkullEyeState() {}

    /** The head block entity's side of the eye-state compound, added by a Mixin. */
    public interface Holder {

        /**
         * The compound, or {@code null} if the head has none; read it, don't write it.
         *
         * @return the compound, or {@code null}
         */
        @Nullable
        CompoundTag somegoogly$find();

        /**
         * The live compound, created when absent; written in place.
         *
         * @return the compound
         */
        CompoundTag somegoogly$get();

        /**
         * Save the compound into {@code tag} while the head has eyes; a head without them saves
         * nothing.
         *
         * @param tag the block entity's save tag
         */
        default void somegoogly$saveEyes(CompoundTag tag) {
            CompoundTag data = somegoogly$find();
            if (data != null && data.getBoolean(EyeState.HAS_EYES)) {
                tag.put(DATA_KEY, data.copy());
            }
        }

        /**
         * Put the compound into the update tag {@code tag} whenever the head has one, eyes or not.
         * The client skips an empty update tag, so a plain head that just lost its eyes would
         * otherwise send nothing and keep them.
         *
         * @param tag the block entity's update tag
         */
        default void somegoogly$syncEyes(CompoundTag tag) {
            CompoundTag data = somegoogly$find();
            if (data != null) {
                tag.put(DATA_KEY, data.copy());
            }
        }
    }

    /**
     * Whether a head can have eyes under its mob's adult {@code config}: it is usable and has a
     * weighted variant with eyes on its head part.
     *
     * @param config the mob's adult config, or {@code null}
     * @return whether such a head can have eyes
     */
    public static boolean canHaveEyes(@Nullable RuntimeConfig config) {
        if (!RuntimeConfig.isUsable(config)) {
            return false;
        }
        for (Variant variant : config.variants) {
            if (variant.weight > 0 && showsOnHead(variant)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Breaking an eyed head copies its eye state onto the head items among {@code drops}, the loot
     * rolled in {@code context}, where placing one restores it. Other drops are left alone. The
     * Forge and NeoForge head-loot modifiers run each finished loot roll through here.
     *
     * @param drops the rolled drops, updated in place
     * @param context the loot context holding the broken head
     */
    public static void copyEyesOntoHeadLoot(List<ItemStack> drops, LootContext context) {
        if (!(context.getOptionalParameter(LootContextParams.BLOCK_ENTITY)
                        instanceof SkullBlockEntity skull)
                || !hasEyes(skull)) {
            return;
        }
        for (int index = 0; index < drops.size(); index++) {
            ItemStack stack = drops.get(index);
            if (entityFor(stack) != null) {
                drops.set(index, HEAD_LOOT_COPY.get().apply(stack, context));
            }
        }
    }

    /**
     * The loot function that copies a placed head's eye state onto a dropped item, as the {@link
     * ModContent#HEAD_EYES} component the block entity reports. {@link #copyEyesOntoHeadLoot}
     * applies it to head items; Fabric's head loot tables apply it to their whole pools.
     *
     * @return the loot function builder
     */
    public static LootItemFunction.Builder headLootCopy() {
        return CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                .include(ModContent.HEAD_EYES.get());
    }

    /**
     * The placed head's eye-state compound, or {@code null} if it has none; read it, don't write
     * it.
     *
     * @param skull the placed head, or {@code null}
     * @return the compound, or {@code null}
     */
    @Nullable
    public static CompoundTag data(SkullBlockEntity skull) {
        return ((Holder) skull).somegoogly$find();
    }

    /**
     * The eye-state compound of a head loading from {@code tag}, or {@code null} if it holds none.
     * Only the state keys are kept: a block entity tag can come from a creative client's item, and
     * whatever is kept here is saved and sent to everyone near the head.
     *
     * @param tag the block entity tag being loaded
     * @return the filtered compound, or {@code null}
     */
    @Nullable
    public static CompoundTag loadedData(CompoundTag tag) {
        if (!tag.contains(DATA_KEY, Tag.TAG_COMPOUND)) {
            return null;
        }
        CompoundTag data = new CompoundTag();
        Snapshot.read(tag.getCompound(DATA_KEY)).write(data);
        return data;
    }

    /**
     * The mob whose eye definition the head {@code block} uses, or {@code null} for any other
     * block.
     *
     * @param block the block to look up
     * @return the mob's id, or {@code null}
     */
    @Nullable
    public static ResourceLocation entityFor(Block block) {
        if (block instanceof AbstractSkullBlock skull) {
            EntityType<?> type = MOBS.get(skull.getType());
            return type == null ? null : EntityType.getKey(type);
        }
        return null;
    }

    /**
     * The mob whose eye definition the head item {@code stack} uses, or {@code null} for any other
     * item.
     *
     * @param stack the item to look up
     * @return the mob's id, or {@code null}
     */
    @Nullable
    public static ResourceLocation entityFor(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item ? entityFor(item.getBlock()) : null;
    }

    /**
     * Whether the placed head has eyes; cheap enough to ask every frame.
     *
     * @param skull the placed head, or {@code null}
     * @return whether it has eyes
     */
    public static boolean hasEyes(SkullBlockEntity skull) {
        CompoundTag data = data(skull);
        return data != null && data.getBoolean(EyeState.HAS_EYES);
    }

    /**
     * The indexes of {@code helper}'s heads that a head shows, in order: those attached to the
     * model's head part (an attachment token whose last segment is {@value
     * EyeConfigModel#PART_HEAD}).
     *
     * @param helper the head's eye helper
     * @return the head parts
     */
    public static int[] headParts(HeadInfo helper) {
        int[] parts = new int[helper.getHeadCount()];
        int count = 0;
        for (int head = 0; head < parts.length; head++) {
            if (isHeadPart(helper.getAttachToken(head))) {
                parts[count++] = head;
            }
        }
        return Arrays.copyOf(parts, count);
    }

    /**
     * Whether eyes attached at {@code token} sit on the model's head part, the part a head shows.
     */
    private static boolean isHeadPart(String token) {
        return EyeConfigModel.lastAttachmentSegment(token).equals(EyeConfigModel.PART_HEAD);
    }

    /**
     * Whether a head item's eye state has eyes; safe on any item.
     *
     * @param stack the item to read
     * @return whether it carries eyes
     */
    public static boolean itemHasEyes(ItemStack stack) {
        Snapshot snapshot = stack.get(ModContent.HEAD_EYES.get());
        return snapshot != null && snapshot.hasEyes();
    }

    /**
     * The eye state a head item carries, or {@code null} when it carries none or no eyes.
     *
     * @param stack the item to read
     * @return the snapshot, or {@code null}
     */
    @Nullable
    public static Snapshot itemSnapshot(ItemStack stack) {
        Snapshot snapshot = stack.get(ModContent.HEAD_EYES.get());
        return snapshot != null && snapshot.hasEyes() ? snapshot : null;
    }

    /**
     * Replace the placed head's eye state and send it to every client in range through a block
     * update; server side only.
     *
     * @param skull the placed head
     * @param snapshot the new eye state
     */
    // Mutation callers supply a loaded head; its level owns the block update.
    @SuppressWarnings("NullAway")
    public static void set(SkullBlockEntity skull, Snapshot snapshot) {
        snapshot.write(((Holder) skull).somegoogly$get());
        skull.setChanged();
        BlockState state = skull.getBlockState();
        skull.getLevel().sendBlockUpdated(skull.getBlockPos(), state, state, Block.UPDATE_CLIENTS);
    }

    /** Whether {@code variant} has eyes on the model's head part, the ones a head shows. */
    private static boolean showsOnHead(Variant variant) {
        for (HeadConfig head : variant.heads) {
            if (isHeadPart(head.attachPoint)) {
                return true;
            }
        }
        return false;
    }

    /**
     * The placed head's eye state; {@link Snapshot#NONE} when it has never had any.
     *
     * @param skull the placed head, or {@code null}
     * @return its snapshot
     */
    public static Snapshot snapshot(SkullBlockEntity skull) {
        CompoundTag data = data(skull);
        return data == null ? Snapshot.NONE : Snapshot.read(data);
    }

    /**
     * Store {@code snapshot} on the head item {@code stack}, where placing it hands it to the block
     * entity.
     *
     * @param stack the head item
     * @param snapshot the eye state to store
     */
    public static void stampItem(ItemStack stack, Snapshot snapshot) {
        stack.set(ModContent.HEAD_EYES.get(), snapshot);
    }

    /**
     * The index of the variant of a mob's adult {@code config} that a head with {@code variantRoll}
     * shows: the roll chooses among the variants with eyes on the head part, so a variant with eyes
     * only elsewhere never leaves a head blank.
     *
     * @param config the mob's adult config, or {@code null}
     * @param variantRoll the head's placement roll
     * @return the chosen variant index
     */
    public static int variantIndex(@Nullable RuntimeConfig config, float variantRoll) {
        return EyeConfigModel.chooseVariantIndex(config, variantRoll, SkullEyeState::showsOnHead);
    }
}
