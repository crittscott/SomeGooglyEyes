package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.config.EyeConfigLimits;
import com.github.crittscott.somegoogly.config.EyeConfigModel.HeadConfig;
import com.github.crittscott.somegoogly.config.EyeConfigModel.RuntimeConfig;
import com.github.crittscott.somegoogly.config.EyeConfigModel.Variant;
import com.github.crittscott.somegoogly.eye.EyeAppearance;
import com.github.crittscott.somegoogly.eye.EyeDefinition;
import com.github.crittscott.somegoogly.eye.EyePlacement;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Objects;

/**
 * Semantic-bound coverage for {@link EyeConfigLimits#validateRuntimeConfig(RuntimeConfig)} — the
 * object-graph validator that guards datapack reload, picker export, and (through {@code
 * validateSync}) network decode, which {@link SerializationGameTestsLogic} and {@link
 * PickerExportGameTestsLogic} exercise end to end. Pure and world-less: only {@link GameTestHelper}
 * assertions touch the framework.
 */
public final class EyeConfigLimitsGameTestsLogic {

    private EyeConfigLimitsGameTestsLogic() {}

    private static EyeDefinition validEye() {
        return new EyeDefinition(EyePlacement.DEFAULT, EyeAppearance.DEFAULT);
    }

    private static HeadConfig head(EyeDefinition... eyes) {
        HeadConfig head = new HeadConfig("head");
        head.eyes = List.of(eyes);
        return head;
    }

    private static HeadConfig head(int eyeCount) {
        EyeDefinition[] eyes = new EyeDefinition[eyeCount];
        for (int i = 0; i < eyeCount; i++) {
            eyes[i] = validEye();
        }
        return head(eyes);
    }

    private static Variant variant(HeadConfig... heads) {
        Variant variant = new Variant();
        variant.heads = List.of(heads);
        return variant;
    }

    private static Variant variant(int headCount, int eyesPerHead) {
        HeadConfig[] heads = new HeadConfig[headCount];
        for (int i = 0; i < headCount; i++) {
            heads[i] = head(eyesPerHead);
        }
        return variant(heads);
    }

    private static RuntimeConfig config(Variant... variants) {
        RuntimeConfig config = new RuntimeConfig();
        config.variants = List.of(variants);
        return config;
    }

    private static RuntimeConfig configWithEye(EyeDefinition eye) {
        return config(variant(head(eye)));
    }

    private static void assertRejected(GameTestHelper helper, RuntimeConfig config, String reason) {
        EyeConfigLimits.Issue error = EyeConfigLimits.validateRuntimeConfig(config);
        Objects.requireNonNull(error, "expected rejection for " + reason);
        while (!error.arguments().isEmpty()
                && error.arguments().get(error.arguments().size() - 1)
                        instanceof EyeConfigLimits.Issue nested) {
            error = nested;
        }
        helper.assertTrue(
                error.key().equals("somegoogly.validation." + reason),
                "expected rejection for " + reason + ", got " + error.key());
    }

    /**
     * A variant weight must be finite and nonnegative. In-game, a datapack eye definition with
     * {@code "weight": -5} is ignored on {@code /reload}, with an "invalid weight" error in the
     * log.
     *
     * @param helper the GameTest helper for the test structure
     */
    public static void variantWeightMustBeNonnegative(GameTestHelper helper) {
        Variant negative = variant(1, 1);
        negative.weight = -5.0;
        assertRejected(helper, config(negative), "invalid_weight");
        helper.succeed();
    }

    /**
     * {@code crossTarget} must name a different eye in the same head, or be {@link
     * EyePlacement#NO_CROSS_TARGET}. In game, a datapack eye definition whose only eye has {@code
     * "crossTarget": 0} is ignored on {@code /reload}, with a "cross-eye target" error in the log;
     * with a second eye in that head, it loads.
     *
     * @param helper the GameTest helper for the test structure
     */
    public static void crossTargetMustReferenceAnotherEyeInTheSameHead(GameTestHelper helper) {
        EyePlacement selfTarget =
                new EyePlacement(
                        Vec3.ZERO,
                        1F,
                        1F,
                        1F,
                        EyePlacement.DEFAULT_INCLINATION,
                        EyePlacement.DEFAULT_AZIMUTH,
                        0);
        assertRejected(
                helper,
                configWithEye(new EyeDefinition(selfTarget, EyeAppearance.DEFAULT)),
                "cross_target");

        EyePlacement outOfRange =
                new EyePlacement(
                        Vec3.ZERO,
                        1F,
                        1F,
                        1F,
                        EyePlacement.DEFAULT_INCLINATION,
                        EyePlacement.DEFAULT_AZIMUTH,
                        1);
        assertRejected(
                helper,
                configWithEye(new EyeDefinition(outOfRange, EyeAppearance.DEFAULT)),
                "cross_target");

        EyePlacement partnered =
                new EyePlacement(
                        Vec3.ZERO,
                        1F,
                        1F,
                        1F,
                        EyePlacement.DEFAULT_INCLINATION,
                        EyePlacement.DEFAULT_AZIMUTH,
                        1);
        RuntimeConfig ok =
                config(
                        variant(
                                head(
                                        new EyeDefinition(partnered, EyeAppearance.DEFAULT),
                                        validEye())));
        helper.assertTrue(
                EyeConfigLimits.validateRuntimeConfig(ok) == null,
                "an eye may cross toward another eye in the same head");
        helper.succeed();
    }

    /**
     * Position, scale/depth, and angle each have a finite hard range. In game, a datapack eye
     * definition with {@code "position": [100.0, 0.0, 0.0]}, {@code "eyeScale": 64.0}, or {@code
     * "azimuth": 9000.0} is ignored on {@code /reload}, with an error naming the out-of-range field
     * in the log.
     *
     * @param helper the GameTest helper for the test structure
     */
    public static void numericPlacementBoundsAreEnforced(GameTestHelper helper) {
        assertRejected(
                helper,
                configWithEye(
                        new EyeDefinition(
                                new EyePlacement(
                                        new Vec3(100.0, 0.0, 0.0),
                                        1F,
                                        1F,
                                        1F,
                                        EyePlacement.DEFAULT_INCLINATION,
                                        EyePlacement.DEFAULT_AZIMUTH,
                                        -1),
                                EyeAppearance.DEFAULT)),
                "position");
        assertRejected(
                helper,
                configWithEye(
                        new EyeDefinition(
                                new EyePlacement(
                                        Vec3.ZERO,
                                        64F,
                                        1F,
                                        1F,
                                        EyePlacement.DEFAULT_INCLINATION,
                                        EyePlacement.DEFAULT_AZIMUTH,
                                        -1),
                                EyeAppearance.DEFAULT)),
                "scale_depth");
        assertRejected(
                helper,
                configWithEye(
                        new EyeDefinition(
                                new EyePlacement(
                                        Vec3.ZERO,
                                        1F,
                                        1F,
                                        1F,
                                        EyePlacement.DEFAULT_INCLINATION,
                                        9_000F,
                                        -1),
                                EyeAppearance.DEFAULT)),
                "angle");
        helper.succeed();
    }

    /**
     * The per-container count caps reject before the object graph is walked. In game, a datapack
     * eye definition with more than {@link EyeConfigLimits#MAX_EYES_PER_HEAD} eyes in one head (or
     * too many variants, heads, or eyes per variant) is ignored on {@code /reload}, with a count
     * error in the log. A variant with the full {@link EyeConfigLimits#MAX_HEADS_PER_VARIANT} heads
     * of two eyes each loads.
     *
     * @param helper the GameTest helper for the test structure
     */
    public static void containerCountCapsAreEnforced(GameTestHelper helper) {
        Variant[] tooManyVariants = new Variant[EyeConfigLimits.MAX_VARIANTS_PER_CONFIG + 1];
        for (int i = 0; i < tooManyVariants.length; i++) {
            tooManyVariants[i] = variant(1, 1);
        }
        assertRejected(helper, config(tooManyVariants), "variant_count");

        helper.assertTrue(
                EyeConfigLimits.validateRuntimeConfig(
                                config(variant(EyeConfigLimits.MAX_HEADS_PER_VARIANT, 2)))
                        == null,
                "a variant with the most heads, two eyes each, is accepted");
        assertRejected(
                helper,
                config(variant(EyeConfigLimits.MAX_HEADS_PER_VARIANT + 1, 1)),
                "head_count");
        assertRejected(
                helper,
                config(variant(1, EyeConfigLimits.MAX_EYES_PER_HEAD + 1)),
                "head_eye_count");
        assertRejected(helper, config(variant(9, 15)), "variant_eye_count");
        helper.succeed();
    }
}
