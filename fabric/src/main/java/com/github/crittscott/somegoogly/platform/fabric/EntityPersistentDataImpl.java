package com.github.crittscott.somegoogly.platform.fabric;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;

/**
 * Fabric implementation of the shared entity-persistence boundary: a persistent data attachment
 * holding the same compound NeoForge and Forge keep in their entity persistent data.
 */
public final class EntityPersistentDataImpl {

    // Fabric API for 1.21.8 deprecates this builder, but it still registers the persistent
    // attachment whose identifier existing saves already use in this fixed version.
    /** The persistent attachment holding the mod's compound on each entity. */
    @SuppressWarnings("deprecation")
    public static final AttachmentType<CompoundTag> TYPE =
            AttachmentRegistry.<CompoundTag>builder()
                    .persistent(CompoundTag.CODEC)
                    .initializer(CompoundTag::new)
                    .buildAndRegister(SomeGooglyCommon.id("persistent_data"));

    private EntityPersistentDataImpl() {}

    /**
     * The attached compound, if any; reading must not add a persistent attachment.
     *
     * @param entity the entity whose compound to find
     * @return the entity's persistent compound, or {@code null} if it has none
     */
    @Nullable
    public static CompoundTag find(Entity entity) {
        return entity.getAttached(TYPE);
    }

    /** Registers {@link #TYPE}; must run during mod initialization, before any entity loads. */
    public static void register() {}

    /**
     * The entity's attached compound, created and attached if absent.
     *
     * @param entity the entity whose compound to get
     * @return the entity's persistent compound
     */
    public static CompoundTag get(Entity entity) {
        return entity.getAttachedOrCreate(TYPE);
    }
}
