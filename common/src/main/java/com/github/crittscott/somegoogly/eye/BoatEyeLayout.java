package com.github.crittscott.somegoogly.eye;

import com.github.crittscott.somegoogly.config.EyeConfigModel;
import com.github.crittscott.somegoogly.config.EyeConfigModel.RuntimeConfig;
import com.github.crittscott.somegoogly.config.EyeConfigModel.Variant;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;

import org.jetbrains.annotations.Contract;

import java.util.Set;

import javax.annotation.Nullable;

/** Vanilla boat eligibility and hull/raft attachment selection, shared by both sides. */
public final class BoatEyeLayout {

    /** The attachment token for a wooden boat's hull. */
    public static final String HULL = "hull";
    /** The attachment token for a bamboo raft. */
    public static final String RAFT = "raft";
    private static final Set<Boat.Type> TYPES =
            Set.of(
                    Boat.Type.ACACIA,
                    Boat.Type.BAMBOO,
                    Boat.Type.BIRCH,
                    Boat.Type.CHERRY,
                    Boat.Type.DARK_OAK,
                    Boat.Type.JUNGLE,
                    Boat.Type.MANGROVE,
                    Boat.Type.OAK,
                    Boat.Type.SPRUCE);

    private BoatEyeLayout() {}

    /**
     * Both tokens use the hull model's composed space, not an animated paddle or cargo part.
     *
     * @param boat the boat
     * @return {@link #RAFT} for a bamboo raft, otherwise {@link #HULL}
     */
    public static String attachment(Boat boat) {
        return boat.getVariant() == Boat.Type.BAMBOO ? RAFT : HULL;
    }

    /**
     * Whether {@code boat} is a supported hull and {@code config} has a usable variant with eyes on
     * its attachment.
     *
     * @param boat the boat to check
     * @param config the boat type's runtime config, or {@code null}
     * @return whether the boat can show eyes
     */
    @Contract("_, null -> false")
    public static boolean isEligible(Boat boat, @Nullable RuntimeConfig config) {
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
     * Weighted selection considers only variants with a usable attachment for this boat's geometry.
     *
     * @param boat the boat being resolved
     * @param config the boat type's runtime config, or {@code null}
     * @param roll the boat's stable roll in 0..1
     * @return a view of the chosen variant showing only the boat's attachment
     */
    public static HeadInfo resolve(Boat boat, @Nullable RuntimeConfig config, float roll) {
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
        return entity instanceof Boat boat
                && (boat.getType() == EntityType.BOAT || boat.getType() == EntityType.CHEST_BOAT)
                && TYPES.contains(boat.getVariant());
    }
}
