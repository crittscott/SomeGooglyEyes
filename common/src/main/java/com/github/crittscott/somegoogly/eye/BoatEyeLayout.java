package com.github.crittscott.somegoogly.eye;

import com.github.crittscott.somegoogly.config.EyeConfigModel;
import com.github.crittscott.somegoogly.config.EyeConfigModel.RuntimeConfig;
import com.github.crittscott.somegoogly.config.EyeConfigModel.Variant;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.Nullable;

import java.util.Set;

/** Vanilla boat eligibility and hull/raft attachment selection, shared by both sides. */
public final class BoatEyeLayout {

    /** The attachment token for a wooden boat's hull. */
    public static final String HULL = "hull";
    /** The attachment token for a bamboo raft. */
    public static final String RAFT = "raft";
    /** Every boat and raft entity type that can carry eyes. */
    public static final Set<EntityType<? extends AbstractBoat>> TYPES =
            Set.of(
                    EntityTypes.ACACIA_BOAT,
                    EntityTypes.ACACIA_CHEST_BOAT,
                    EntityTypes.BAMBOO_CHEST_RAFT,
                    EntityTypes.BAMBOO_RAFT,
                    EntityTypes.BIRCH_BOAT,
                    EntityTypes.BIRCH_CHEST_BOAT,
                    EntityTypes.CHERRY_BOAT,
                    EntityTypes.CHERRY_CHEST_BOAT,
                    EntityTypes.DARK_OAK_BOAT,
                    EntityTypes.DARK_OAK_CHEST_BOAT,
                    EntityTypes.JUNGLE_BOAT,
                    EntityTypes.JUNGLE_CHEST_BOAT,
                    EntityTypes.MANGROVE_BOAT,
                    EntityTypes.MANGROVE_CHEST_BOAT,
                    EntityTypes.OAK_BOAT,
                    EntityTypes.OAK_CHEST_BOAT,
                    EntityTypes.PALE_OAK_BOAT,
                    EntityTypes.PALE_OAK_CHEST_BOAT,
                    EntityTypes.SPRUCE_BOAT,
                    EntityTypes.SPRUCE_CHEST_BOAT);

    private BoatEyeLayout() {}

    /**
     * Both tokens use the hull model's composed space, not an animated paddle or cargo part.
     * @param boat the boat
     * @return {@link #RAFT} for a bamboo raft, otherwise {@link #HULL}
     */
    public static String attachment(AbstractBoat boat) {
        return boat.getType() == EntityTypes.BAMBOO_RAFT
                        || boat.getType() == EntityTypes.BAMBOO_CHEST_RAFT
                ? RAFT
                : HULL;
    }

    /**
     * Whether {@code boat} is a supported hull and {@code config} has a usable variant with eyes on
     * its attachment.
     * @param config the boat type's runtime config, or {@code null}
     * @param boat the boat to check
     * @return whether the boat can show eyes
     */
    @Contract("_, null -> false")
    public static boolean isEligible(AbstractBoat boat, @Nullable RuntimeConfig config) {
        return supports(boat)
                && RuntimeConfig.isUsable(config)
                && config.variants.stream().anyMatch(variant -> matches(variant, attachment(boat)));
    }

    private static boolean matches(Variant variant, String token) {
        return variant.weight > 0
                && variant.heads.stream()
                        .anyMatch(head -> token.equals(head.attachPoint) && !head.eyes.isEmpty());
    }

    /**
     * Weighted selection considers only variants containing the matching boat geometry.
     * @param config the boat type's runtime config, or {@code null}
     * @param roll the boat's stable roll in 0..1
     * @param boat the boat being resolved
     * @return a view of the chosen variant showing only the boat's attachment
     */
    public static HeadInfo resolve(AbstractBoat boat, @Nullable RuntimeConfig config, float roll) {
        String token = attachment(boat);
        return new HeadInfo(
                config,
                EyeConfigModel.chooseVariantIndex(config, roll, variant -> matches(variant, token)),
                token);
    }

    /**
     * Registry and wood checks exclude modded entities and loader-added boat variants.
     *
     * @param entity the entity to check, or {@code null}
     * @return whether the entity is a supported vanilla boat
     */
    @Contract("null -> false")
    public static boolean supports(@Nullable Entity entity) {
        return entity instanceof AbstractBoat && TYPES.contains(entity.getType());
    }
}
