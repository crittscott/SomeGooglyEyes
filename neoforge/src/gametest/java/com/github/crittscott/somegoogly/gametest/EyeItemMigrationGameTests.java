package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.SomeGooglyCommon;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** NeoForge GameTest entry points for {@link EyeItemMigrationGameTestsLogic}. */
@GameTestHolder(SomeGooglyCommon.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EyeItemMigrationGameTests {

    private static final String TEMPLATE = "empty";

    private EyeItemMigrationGameTests() {}

    /**
     * A released 1.20.1 Googly Eye or Slimy Eye with iris, cornea, and glow keeps all three. In
     * game: in a 1.20.1 world with Some Googly Eyes 0.8.2, put a dyed, glowing Googly Eye and Slimy
     * Eye in a chest, then open the world in this build; both tooltips show the same colors and
     * glow.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void fullAppearanceMigratesForBothItems(GameTestHelper helper) {
        EyeItemMigrationGameTestsLogic.fullAppearanceMigratesForBothItems(helper);
    }

    /**
     * A released eye with only some fields set, including glow forced off, keeps exactly those
     * fields. In game: as above, with one eye dyed only and one crafted with redstone; the tooltips
     * show just the dye color and glow off.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void sparseAndGlowStatesMigrate(GameTestHelper helper) {
        EyeItemMigrationGameTestsLogic.sparseAndGlowStatesMigrate(helper);
    }

    /**
     * Converting an eye removes only the released key and keeps the stack's other data. In game: as
     * above, with a renamed eye; it keeps its name, and {@code /data get} on a dropped copy shows
     * no {@code EyeProperties} custom data.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void cleanupPreservesUnrelatedStackData(GameTestHelper helper) {
        EyeItemMigrationGameTestsLogic.cleanupPreservesUnrelatedStackData(helper);
    }

    /**
     * A current appearance component wins over released data, and released data that does not
     * decode stays in custom data and is logged. No in-game form: neither state arises from a
     * normal 1.20.1 save.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void currentDataWinsAndMalformedLegacyDataSurvives(GameTestHelper helper) {
        EyeItemMigrationGameTestsLogic.currentDataWinsAndMalformedLegacyDataSurvives(helper);
    }

    /**
     * A converted eye saves only the current form and converting again changes nothing. In game:
     * load the converted world, save and reload it; the eyes look the same.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void conversionIsIdempotentAndPersists(GameTestHelper helper) {
        EyeItemMigrationGameTestsLogic.conversionIsIdempotentAndPersists(helper);
    }

    /**
     * A converted eye crafts like a new one. In game: after loading the 1.20.1 world, craft a
     * converted eye with dye, then with a slimeball, then with a cobweb; each result shows the
     * expected appearance.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void migratedEyesSurviveCrafting(GameTestHelper helper) {
        EyeItemMigrationGameTestsLogic.migratedEyesSurviveCrafting(helper);
    }

    /**
     * A converted Slimy Eye applies its appearance to a mob. In game: after loading the 1.20.1
     * world, right-click an eyeless cow with a converted dyed Slimy Eye; the cow gets eyes in that
     * color.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void migratedSlimyEyeAppliesToMob(GameTestHelper helper) {
        EyeItemMigrationGameTestsLogic.migratedSlimyEyeAppliesToMob(
                helper, FakePlayerFactory.getMinecraft(helper.getLevel()));
    }

    /**
     * Eyes stored in a chest convert when the chest loads. In game: open a chest from the 1.20.1
     * world holding eyes; their tooltips show their appearance.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void chestContentsMigrateOnLoad(GameTestHelper helper) {
        EyeItemMigrationGameTestsLogic.chestContentsMigrateOnLoad(helper);
    }

    /**
     * Eyes inside a container item, such as a shulker box in a chest, convert when the stack loads.
     * In game: place a shulker box from the 1.20.1 world and open it; the eyes inside show their
     * appearance.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void nestedContainerContentsMigrateOnLoad(GameTestHelper helper) {
        EyeItemMigrationGameTestsLogic.nestedContainerContentsMigrateOnLoad(helper);
    }
}
