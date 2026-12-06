package com.github.crittscott.somegoogly.eye.state;

import com.github.crittscott.somegoogly.eye.EyeAppearance;
import com.github.crittscott.somegoogly.eye.behavior.EyeBehavior;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * A <b>sparse</b> override of an eye's {@link EyeAppearance}: each field is optional and, when
 * absent, falls back to the underlying value (a mob's datapack appearance, via {@link
 * EyeAppearance#overlay}).
 *
 * <p>This is the one portable appearance payload. Persistent forms use {@link #CODEC}; the bounded
 * network packet ({@code EyeStatePacket}) uses {@link #STREAM_CODEC}. It serves three uses:
 *
 * <ul>
 *   <li>an eye <b>item</b>'s data component (what survives crafting / harvest),
 *   <li>a mob's per-entity override (see {@link EyeState}),
 *   <li>the network sync payload ({@code EyeStatePacket}).
 * </ul>
 *
 * <p><b>Appearance only.</b> Placement — position, scale, angles, attach part — is never here; it
 * always comes from the mob's datapack config ({@link
 * com.github.crittscott.somegoogly.eye.EyePlacement}). An eye item carries "what the eye looks
 * like", and attaching it reuses that mob's configured placement.
 *
 * <p>Behaviors (stare, blink, swirl, …) are transient triggered effects, not appearance; they have
 * no presence here (see {@link EyeBehavior}).
 *
 * @param cornea the cornea
 * @param iris the iris
 * @param glow the glow
 */
public record AppearanceOverride(
        Optional<EyeColor> cornea, Optional<EyeColor> iris, Optional<Boolean> glow) {

    public static final Codec<AppearanceOverride> CODEC =
            RecordCodecBuilder.create(inst ->
                    inst.group(
                                    EyeColor.CODEC
                                            .optionalFieldOf("corneaColor")
                                            .forGetter(AppearanceOverride::cornea),
                                    EyeColor.CODEC
                                            .optionalFieldOf("irisColor")
                                            .forGetter(AppearanceOverride::iris),
                                    Codec.BOOL
                                            .optionalFieldOf("glow")
                                            .forGetter(AppearanceOverride::glow))
                            .apply(inst, AppearanceOverride::new));

    /**
     * Each field is prefixed with a presence boolean; colors ride {@link EyeColor#STREAM_CODEC}.
     */
    public static final StreamCodec<ByteBuf, AppearanceOverride> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.optional(EyeColor.STREAM_CODEC),
                    AppearanceOverride::cornea,
                    ByteBufCodecs.optional(EyeColor.STREAM_CODEC),
                    AppearanceOverride::iris,
                    ByteBufCodecs.optional(ByteBufCodecs.BOOL),
                    AppearanceOverride::glow,
                    AppearanceOverride::new);

    public static final AppearanceOverride EMPTY =
            new AppearanceOverride(Optional.empty(), Optional.empty(), Optional.empty());

    /**
     * Decode an override, returning {@link #EMPTY} when {@code tag} is {@code null} or cannot be
     * decoded by {@link #CODEC}.
     *
     * @param tag the stored tag, or {@code null}
     * @return the decoded override
     */
    public static AppearanceOverride fromNbt(@Nullable Tag tag) {
        return tag == null ? EMPTY : CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(EMPTY);
    }

    /**
     * Whether no field is set, so this override contributes nothing on {@link
     * EyeAppearance#overlay}.
     *
     * @return whether every field is unset
     */
    public boolean isEmpty() {
        return cornea.isEmpty() && iris.isEmpty() && glow.isEmpty();
    }

    /**
     * Encode this override as a compound.
     *
     * @return a compound holding the set fields
     */
    public CompoundTag toNbt() {
        return (CompoundTag) CODEC.encodeStart(NbtOps.INSTANCE, this).getOrThrow();
    }

    /**
     * {@code null} clears the field.
     *
     * @param color the new cornea color, or {@code null}
     * @return the updated override
     */
    public AppearanceOverride withCorneaColor(@Nullable EyeColor color) {
        return new AppearanceOverride(Optional.ofNullable(color), iris, glow);
    }

    /**
     * {@code null} clears the field.
     *
     * @param value the new glow flag, or {@code null}
     * @return the updated override
     */
    public AppearanceOverride withGlow(@Nullable Boolean value) {
        return new AppearanceOverride(cornea, iris, Optional.ofNullable(value));
    }

    /**
     * {@code null} clears the field.
     *
     * @param color the new iris color, or {@code null}
     * @return the updated override
     */
    public AppearanceOverride withIrisColor(@Nullable EyeColor color) {
        return new AppearanceOverride(cornea, Optional.ofNullable(color), glow);
    }
}
