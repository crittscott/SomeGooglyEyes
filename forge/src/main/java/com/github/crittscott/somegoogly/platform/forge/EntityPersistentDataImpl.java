package com.github.crittscott.somegoogly.platform.forge;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/** Forge implementation of the shared entity-persistence boundary. */
public final class EntityPersistentDataImpl {

    private EntityPersistentDataImpl() {}

    /**
     * The entity's Forge persistent data; Forge creates it on read, so this is never {@code null}.
     *
     * @param entity the entity whose compound to find
     * @return the entity's persistent compound
     */
    public static CompoundTag find(Entity entity) {
        return entity.getPersistentData();
    }

    /**
     * The entity's live Forge persistent data, written in place.
     *
     * @param entity the entity whose compound to get
     * @return the entity's persistent compound
     */
    public static CompoundTag get(Entity entity) {
        return entity.getPersistentData();
    }
}
