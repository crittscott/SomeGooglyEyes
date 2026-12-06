package com.github.crittscott.somegoogly.gametest;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.github.crittscott.somegoogly.config.ServerConfig;
import com.github.crittscott.somegoogly.config.fabric.TomlConfig;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;

import java.io.Closeable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Fabric GameTest entry points for {@link ConfigGameTestsLogic}, plus the Fabric-only TOML reader
 * behind Fabric's config files.
 */
public final class ConfigGameTests {

    private static final String TEMPLATE = "somegoogly:empty";

    /** Creates the config game tests. */
    public ConfigGameTests() {}

    /** Disposable config files whose cleanup failures are suppressed behind any test failure. */
    private static final class TomlFixture implements Closeable {
        final Path directory;
        final Path file;

        TomlFixture() throws IOException {
            directory = Files.createTempDirectory("somegoogly-toml-test");
            file = directory.resolve("server.toml");
        }

        @Override
        public void close() throws IOException {
            Files.deleteIfExists(directory.resolve("server.toml.bak"));
            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        }
    }

    /**
     * Checks that {@code percentFor} resolves an exact entry before a wildcard.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void percentForResolvesExactBeforeWildcard(GameTestHelper helper) {
        ConfigGameTestsLogic.percentForResolvesExactBeforeWildcard(helper);
    }

    /**
     * Checks that config sections match released files.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void configSectionsMatchReleasedFiles(GameTestHelper helper) {
        ConfigGameTestsLogic.configSectionsMatchReleasedFiles(helper);
    }

    /**
     * Checks that spawn-all defaults to off.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void spawnAllDefaultsOff(GameTestHelper helper) {
        ConfigGameTestsLogic.spawnAllDefaultsOff(helper);
    }

    /**
     * Checks that every shipped Minecraft definition loads.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void everyShippedMinecraftDefinitionLoads(GameTestHelper helper) {
        ConfigGameTestsLogic.everyShippedMinecraftDefinitionLoads(helper);
    }

    /**
     * Checks that the exact Minecraft generation is selected.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void exactMinecraftGenerationIsSelected(GameTestHelper helper) {
        ConfigGameTestsLogic.exactMinecraftGenerationIsSelected(helper);
    }

    /**
     * Checks that {@code percentFor} resolves wildcards in list order.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void percentForResolvesWildcardsInListOrder(GameTestHelper helper) {
        ConfigGameTestsLogic.percentForResolvesWildcardsInListOrder(helper);
    }

    /**
     * Checks that reload hard-excludes the ender dragon.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void reloadHardExcludesEnderDragon(GameTestHelper helper) {
        ConfigGameTestsLogic.reloadHardExcludesEnderDragon(helper);
    }

    /**
     * Checks that a list setting with no valid entry uses its default.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void listSettingWithNoValidEntryUsesDefault(GameTestHelper helper) {
        ConfigGameTestsLogic.listSettingWithNoValidEntryUsesDefault(helper);
    }

    /**
     * Checks that reload rejects a file with a malformed entry.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void reloadRejectsFileWithMalformedEntry(GameTestHelper helper) {
        ConfigGameTestsLogic.reloadRejectsFileWithMalformedEntry(helper);
    }

    /**
     * Checks that reload tolerates bad files and duplicates.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void reloadToleratesBadFilesAndDuplicates(GameTestHelper helper) {
        ConfigGameTestsLogic.reloadToleratesBadFilesAndDuplicates(helper);
    }

    /**
     * Checks that reload falls back to the nearest generation.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void reloadFallsBackToNearestGeneration(GameTestHelper helper) {
        ConfigGameTestsLogic.reloadFallsBackToNearestGeneration(helper);
    }

    /**
     * Checks that reload replaces configs only on content change.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void reloadReplacesConfigsOnlyOnContentChange(GameTestHelper helper) {
        ConfigGameTestsLogic.reloadReplacesConfigsOnlyOnContentChange(helper);
    }

    /**
     * {@link TomlConfig} writes defaults for an absent file, then re-reads an existing file without
     * overwriting it. In game: open a new world and {@code serverconfig/somegoogly-server.toml}
     * appears with every key at its default; set {@code globalPercent = 17}, run {@code /reload},
     * and the file still says 17.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void serverTomlRoundTrips(GameTestHelper helper) {
        String defaults =
                """
                [server]
                googlyEyesEnabled = false
                globalPercent = 17
                entityOverrides = [
                    "minecraft:zombie,100",
                    "*:*_horse,50"
                ]
                """;
        try (TomlFixture fixture = new TomlFixture()) {
            Path file = fixture.file;
            Map<String, Object> written =
                    TomlConfig.section(TomlConfig.readOrCreate(file, defaults), "server");
            helper.assertTrue(
                    Files.exists(file),
                    Component.literal("readOrCreate writes the defaults when the file is absent"));
            helper.assertTrue(
                    !TomlConfig.bool(written, "googlyEyesEnabled", true),
                    Component.literal("a boolean round-trips"));
            helper.assertTrue(
                    TomlConfig.integer(written, "globalPercent", 5) == 17,
                    Component.literal("an integer round-trips"));
            helper.assertTrue(
                    TomlConfig.strings(written, "entityOverrides", List.of())
                            .equals(List.of("minecraft:zombie,100", "*:*_horse,50")),
                    Component.literal(
                            "a quoted string list round-trips with colons and wildcards intact"));

            Files.writeString(
                    file,
                    """
                    [server]
                    googlyEyesEnabled = true
                    globalPercent = 3
                    entityOverrides = []
                    """);
            Map<String, Object> reread =
                    TomlConfig.section(TomlConfig.readOrCreate(file, defaults), "server");
            helper.assertTrue(
                    TomlConfig.bool(reread, "googlyEyesEnabled", false),
                    Component.literal(
                            "an existing file is re-read, not overwritten by the defaults"));
            helper.assertTrue(
                    TomlConfig.integer(reread, "globalPercent", 5) == 3,
                    Component.literal("the re-read picks up the edited value"));
            helper.assertTrue(
                    TomlConfig.strings(reread, "entityOverrides", List.of("x")).isEmpty(),
                    Component.literal("an empty list parses as empty"));
        } catch (IOException e) {
            throw new RuntimeException("TOML round-trip raised an IOException", e);
        }
        helper.succeed();
    }

    /**
     * {@link TomlConfig} reads single-quoted literal strings, keeps quoted {@code #} and {@code ]},
     * and uses the integer default for a value of the wrong type. In game: on a Fabric server,
     * write {@code spawnExcludedMods = ['minecolonies', 'create']} and {@code globalPercent = 5.0}
     * into {@code serverconfig/somegoogly-server.toml}, run {@code /reload}, and check the log
     * warns about {@code globalPercent} while both mods stay excluded.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void serverTomlReadsLiteralStringsAndRejectsWrongTypes(GameTestHelper helper) {
        String source =
                """
                [picker]
                spawnExcludedMods = ['minecolonies', "create"]
                spawnExcludedEntities = ['mod:a#b', 'mod:c]d'] # trailing comment
                [server]
                globalPercent = 5.0
                """;
        try (TomlFixture fixture = new TomlFixture()) {
            Path file = fixture.file;
            Files.writeString(file, source);
            CommentedConfig document = TomlConfig.readOrCreate(file, "");
            Map<String, Object> values = TomlConfig.section(document, "picker");
            helper.assertTrue(
                    TomlConfig.strings(values, "spawnExcludedMods", List.of())
                            .equals(List.of("minecolonies", "create")),
                    Component.literal("literal and basic strings mix in one array"));
            helper.assertTrue(
                    TomlConfig.strings(values, "spawnExcludedEntities", List.of())
                            .equals(List.of("mod:a#b", "mod:c]d")),
                    Component.literal(
                            "a literal string keeps # and ] and a trailing comment is stripped"));
            helper.assertTrue(
                    TomlConfig.integer(TomlConfig.section(document, "server"), "globalPercent", 7)
                            == 7,
                    Component.literal("a floating-point value uses the integer default"));
        } catch (IOException e) {
            throw new RuntimeException("TOML literal-string read raised an IOException", e);
        }
        helper.succeed();
    }

    /**
     * Valid TOML syntax and table identity survive completion; malformed input is preserved. In
     * game: quote globalPercent's key and set it to 1_0, add a comment and an unknown key, then
     * reload. The value becomes 10 and the authored content remains. A syntax error is logged
     * without rewriting the file.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = TEMPLATE, maxTicks = 60)
    public void tomlCompletionPreservesAuthoredContent(GameTestHelper helper) {
        try (TomlFixture fixture = new TomlFixture()) {
            Path file = fixture.file;
            String source =
                    """
                    ["Server Settings"]
                    # An administrator's spawn policy.
                    "globalPercent" = 1_0
                    unknown = ["keep", "all"]
                    [Behaviors]
                    ambientBehaviorPool = ["somegoogly:unknown", "somegoogly:blink"]
                    [other]
                    globalPercent = 91
                    """;
            Files.writeString(file, source);
            CommentedConfig document = TomlConfig.readOrCreate(file, "");
            helper.assertTrue(
                    TomlConfig.integer(
                                    TomlConfig.section(document, ServerConfig.SECTION_SERVER),
                                    ServerConfig.GLOBAL_PERCENT.key(),
                                    5)
                            == 10,
                    Component.literal(
                            "quoted keys and digit separators are parsed in the declared table"));
            helper.assertTrue(
                    TomlConfig.completeIfMissing(
                            file,
                            document,
                            "[\"Server Settings\"]\nglobalPercent=5\ngooglyEyesEnabled=true\n"),
                    Component.literal("an absent schema key is added"));
            String completed = Files.readString(file);
            CommentedConfig reread = TomlConfig.readOrCreate(file, "");
            helper.assertTrue(
                    completed.contains("An administrator's spawn policy.")
                            && TomlConfig.section(reread, ServerConfig.SECTION_SERVER)
                                    .containsKey("unknown")
                            && TomlConfig.strings(
                                            TomlConfig.section(
                                                    reread, ServerConfig.SECTION_BEHAVIORS),
                                            ServerConfig.AMBIENT_BEHAVIOR_POOL.key(),
                                            List.of())
                                    .contains("somegoogly:unknown"),
                    Component.literal(
                            "completion preserves comments, unknown keys, and unrecognized list entries"));
            helper.assertTrue(
                    Files.readString(file.resolveSibling("server.toml.bak")).equals(source),
                    Component.literal("the original text is retained before reformatting"));
            String invalid = "[\"Server Settings\"]\nglobalPercent = 17%\n";
            Files.writeString(file, invalid);
            boolean rejected = false;
            try {
                TomlConfig.readOrCreate(file, "");
            } catch (IOException expected) {
                rejected = true;
            }
            helper.assertTrue(
                    rejected && Files.readString(file).equals(invalid),
                    Component.literal("syntax failure preserves the administrator's file"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        helper.succeed();
    }
}
