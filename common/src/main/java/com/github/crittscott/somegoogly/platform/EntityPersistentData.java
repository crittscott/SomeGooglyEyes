package com.github.crittscott.somegoogly.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

import org.jspecify.annotations.Nullable;

/**
 * Returns the mod-owned persistent compound attached to an entity. NeoForge and Forge expose their
 * patched {@code Entity#getPersistentData()} store; Fabric supplies an equivalent persistent
 * attachment.
 */
public final class EntityPersistentData {

    private EntityPersistentData() {}

    /**
     * The entity's compound for reading, or {@code null} if it has none. NeoForge and Forge have no
     * read that doesn't create it, so only Fabric returns {@code null}.
     *
     * @param entity the entity whose compound to find
     * @return the entity's persistent compound, or {@code null} if it has none
     */
    // Architectury replaces this stub body with the loader implementation.
    @SuppressWarnings("DoNotCallSuggester")
    @ExpectPlatform
    @Nullable
    public static CompoundTag find(Entity entity) {
        throw new AssertionError();
    }

    /**
     * The entity's live, mutable persistent compound; never null, and written in place.
     *
     * @param entity the entity whose compound to get
     * @return the entity's persistent compound, created if absent
     */
    // Architectury replaces this stub body with the loader implementation.
    @SuppressWarnings("DoNotCallSuggester")
    @ExpectPlatform
    public static CompoundTag get(Entity entity) {
        throw new AssertionError();
    }
}
