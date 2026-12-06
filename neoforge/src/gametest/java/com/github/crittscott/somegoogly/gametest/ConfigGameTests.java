package com.github.crittscott.somegoogly.gametest;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlParser;
import com.github.crittscott.somegoogly.SomeGooglyCommon;
import com.github.crittscott.somegoogly.config.ServerConfig;
import com.github.crittscott.somegoogly.config.neoforge.NeoForgeServerConfig;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * NeoForge GameTest entry points for {@link ConfigGameTestsLogic}; see that class for the actual
 * assertions.
 */
@GameTestHolder(SomeGooglyCommon.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ConfigGameTests {

    private static final String TEMPLATE = "empty";

    private ConfigGameTests() {}

    /**
     * An exact {@code entityOverrides} id wins over a wildcard, and an unmatched id uses {@code
     * globalPercent}.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void percentForResolvesExactBeforeWildcard(GameTestHelper helper) {
        ConfigGameTestsLogic.percentForResolvesExactBeforeWildcard(helper);
    }

    /**
     * Shared schema constants name the sections used by the immediately preceding release.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void configSectionsMatchReleasedFiles(GameTestHelper helper) {
        ConfigGameTestsLogic.configSectionsMatchReleasedFiles(helper);
    }

    /**
     * {@code /sg spawnall} terraforms and mass-spawns with no undo, so its server-config gate must
     * ship opt-in.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void spawnAllDefaultsOff(GameTestHelper helper) {
        ConfigGameTestsLogic.spawnAllDefaultsOff(helper);
    }

    /**
     * Every bundled Minecraft eye definition loads and is usable for each age it declares.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void everyShippedMinecraftDefinitionLoads(GameTestHelper helper) {
        ConfigGameTestsLogic.everyShippedMinecraftDefinitionLoads(helper);
    }

    /**
     * Minecraft-version selection, end to end, including paired adult/baby entries.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void exactMinecraftGenerationIsSelected(GameTestHelper helper) {
        ConfigGameTestsLogic.exactMinecraftGenerationIsSelected(helper);
    }

    /**
     * {@code entityOverrides}: an exact id always wins; among wildcards, the first matching list
     * entry wins.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void percentForResolvesWildcardsInListOrder(GameTestHelper helper) {
        ConfigGameTestsLogic.percentForResolvesWildcardsInListOrder(helper);
    }

    /**
     * No datapack, from any namespace, may install an eye config for the ender dragon.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void reloadHardExcludesEnderDragon(GameTestHelper helper) {
        ConfigGameTestsLogic.reloadHardExcludesEnderDragon(helper);
    }

    /**
     * A list setting drops its invalid entries, and a list with no valid entry means the default,
     * on both loaders.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void listSettingWithNoValidEntryUsesDefault(GameTestHelper helper) {
        ConfigGameTestsLogic.listSettingWithNoValidEntryUsesDefault(helper);
    }

    /**
     * A file with one entry the codec cannot decode is rejected whole, not loaded without that
     * entry.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void reloadRejectsFileWithMalformedEntry(GameTestHelper helper) {
        ConfigGameTestsLogic.reloadRejectsFileWithMalformedEntry(helper);
    }

    /**
     * One malformed file, a duplicate age/version entry, and an invalid age string never abort the
     * reload.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void reloadToleratesBadFilesAndDuplicates(GameTestHelper helper) {
        ConfigGameTestsLogic.reloadToleratesBadFilesAndDuplicates(helper);
    }

    /**
     * An entry with no range covering the loaded version degrades to its nearest generation, not to
     * nothing.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void reloadFallsBackToNearestGeneration(GameTestHelper helper) {
        ConfigGameTestsLogic.reloadFallsBackToNearestGeneration(helper);
    }

    /**
     * A reload installs a new config set only when the resolved content changes; server stop clears
     * the installed set.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void reloadReplacesConfigsOnlyOnContentChange(GameTestHelper helper) {
        ConfigGameTestsLogic.reloadReplacesConfigsOnlyOnContentChange(helper);
    }

    /**
     * Native file correction retains released values and adds absent keys. In game: open a world
     * saved by the 0.8.2 release for Minecraft 1.21.1 with globalPercent set to 17; correction
     * keeps 17 and adds squintOnSleep.
     *
     * @param helper the GameTest helper for the test structure
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void releasedConfigSurvivesNativeCorrection(GameTestHelper helper) {
        CommentedConfig config =
                new TomlParser().parse("[\"Server Settings\"]\nglobalPercent = 17\n");
        NeoForgeServerConfig.SPEC.correct(config);
        helper.assertTrue(
                config.<Number>get(
                                        List.of(
                                                ServerConfig.SECTION_SERVER,
                                                ServerConfig.GLOBAL_PERCENT.key()))
                                .intValue()
                        == 17,
                "native correction retains a released non-default value");
        helper.assertTrue(
                config.<Boolean>get(
                        List.of(
                                ServerConfig.SECTION_BEHAVIORS,
                                ServerConfig.SQUINT_ON_SLEEP.key())),
                "native correction supplies an absent behavior key");
        helper.succeed();
    }
}
