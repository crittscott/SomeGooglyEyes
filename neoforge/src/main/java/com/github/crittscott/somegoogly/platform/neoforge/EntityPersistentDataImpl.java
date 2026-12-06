package com.github.crittscott.somegoogly.platform.neoforge;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/** NeoForge implementation of the shared entity-persistence boundary. */
public final class EntityPersistentDataImpl {

    private EntityPersistentDataImpl() {}

    /**
     * The entity's compound for reading, or {@code null} if it has none. NeoForge and Forge have no
     * read that doesn't create it, so only Fabric returns {@code null}.
     *
     * @param entity the entity whose compound to find
     * @return the entity's persistent compound, or {@code null} if it has none
     */
    public static CompoundTag find(Entity entity) {
        return entity.getPersistentData();
    }

    /**
     * The entity's live, mutable persistent compound; never null, and written in place.
     *
     * @param entity the entity whose compound to get
     * @return the entity's persistent compound, created if absent
     */
    public static CompoundTag get(Entity entity) {
        return entity.getPersistentData();
    }
}
