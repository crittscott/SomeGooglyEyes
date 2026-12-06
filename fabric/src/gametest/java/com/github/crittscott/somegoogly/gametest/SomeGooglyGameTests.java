package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.eye.state.EyeState;
import com.github.crittscott.somegoogly.migration.fabric.FabricMigration;
import com.github.crittscott.somegoogly.network.fabric.FabricNetworkTransport;
import com.github.crittscott.somegoogly.platform.EntityPersistentData;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.EntityHitResult;

import java.util.Objects;

/**
 * Fabric GameTest entry points for the shared core and picker-spawn assertions. Listed under the
 * {@code somegoogly_gametest} dev-mod's {@code fabric-gametest} entrypoint since Fabric, unlike
 * Forge's {@code @GameTestHolder} scan, requires explicit enumeration.
 */
public final class SomeGooglyGameTests implements FabricGameTest {

    /** Creates a SomeGooglyGameTests. */
    public SomeGooglyGameTests() {}

    private static final String TEMPLATE = "somegoogly:empty";
    private static final String RELEASED_PERSISTENT_DATA_KEY = "somegoogly:persistentData";

    /**
     * Checks that a command spawn finalizes before applying picker state.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void commandSpawnFinalizesBeforeApplyingPickerState(GameTestHelper helper) {
        PickerSpawnServiceGameTestsLogic.commandSpawnFinalizesBeforeApplyingPickerState(helper);
    }

    /**
     * Checks that spawn commands refuse the dragon, players, and excluded types.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void spawnCommandsRefuseDragonPlayersAndExcludedTypes(GameTestHelper helper) {
        PickerSpawnServiceGameTestsLogic.spawnCommandsRefuseDragonPlayersAndExcludedTypes(helper);
    }

    /**
     * Exercises Fabric's persistent-data attachment save/load rather than only the shared in-memory
     * boundary. In game: see {@link SomeGooglyGameTestsLogic#entityPersistentDataSurvivesSaveLoad}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void fabricEntityPersistentDataSurvivesSaveLoad(GameTestHelper helper) {
        SomeGooglyGameTestsLogic.entityPersistentDataSurvivesSaveLoad(helper, "Fabric");
    }

    /**
     * Entity eye data saved by the previous released Fabric build loads into the current attachment
     * and is not written back under the released key. In game: open a world saved by the previous
     * release that has an eyed mob; the mob still shows its eyes, and after saving, its entity data
     * (seen with {@code /data get entity}) no longer has a {@code somegoogly:persistentData} entry.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void fabricReleasedEntityDataMigratesOnLoad(GameTestHelper helper) {
        // Never added to the level, so it carries no attachment and the tag holds only the released
        // format.
        Cow source = Objects.requireNonNull(EntityType.COW.create(helper.getLevel()));
        CompoundTag saved = source.saveWithoutId(new CompoundTag());
        CompoundTag released = new CompoundTag();
        released.putBoolean(EyeState.HAS_EYES, true);
        released.putFloat(EyeState.VARIANT_ROLL, 0.625F);
        saved.put(RELEASED_PERSISTENT_DATA_KEY, released);

        Cow restored = Objects.requireNonNull(EntityType.COW.create(helper.getLevel()));
        restored.load(saved);

        helper.assertTrue(EyeState.hasEyes(restored), "Released has-eyes flag should migrate");
        helper.assertTrue(
                EyeState.getVariantRoll(restored) == 0.625F,
                "Released placement-variant roll should migrate");
        helper.assertTrue(
                !restored.saveWithoutId(new CompoundTag()).contains(RELEASED_PERSISTENT_DATA_KEY),
                "Migrated data should not be written under the released key");
        helper.succeed();
    }

    /**
     * Released-key data that is not a compound is kept, not discarded, and the server log names the
     * entity. In game: give a mob a non-compound {@code somegoogly:persistentData} value in a world
     * saved by the previous release and open it; the log warns about setting the data aside, and
     * {@code /data get entity} on the saved mob shows it under {@code
     * somegoogly:unrecognizedReleasedData} in the mod's attachment.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void fabricUnrecognizedReleasedEntityDataIsSetAside(GameTestHelper helper) {
        Cow source = Objects.requireNonNull(EntityType.COW.create(helper.getLevel()));
        CompoundTag saved = source.saveWithoutId(new CompoundTag());
        saved.putString(RELEASED_PERSISTENT_DATA_KEY, "not a compound");

        Cow restored = Objects.requireNonNull(EntityType.COW.create(helper.getLevel()));
        restored.load(saved);

        helper.assertTrue(
                !EyeState.hasEyes(restored), "Unrecognized released data must not grant eyes");
        helper.assertTrue(
                "not a compound"
                        .equals(
                                EntityPersistentData.get(restored)
                                        .getString(FabricMigration.SET_ASIDE_KEY)),
                "Unrecognized released data should be set aside in the attachment");
        helper.assertTrue(
                !restored.saveWithoutId(new CompoundTag()).contains(RELEASED_PERSISTENT_DATA_KEY),
                "Set-aside data should not be written under the released key");
        helper.succeed();
    }

    /**
     * Checks that conversion keeps eye state.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void conversionKeepsEyeState(GameTestHelper helper) {
        SomeGooglyGameTestsLogic.conversionKeepsEyeState(helper);
    }

    /**
     * Checks that the Googly Eye item stores appearance override.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void googlyEyeItemStoresAppearanceOverride(GameTestHelper helper) {
        SomeGooglyGameTestsLogic.googlyEyeItemStoresAppearanceOverride(helper);
    }

    /**
     * Checks that Optometrist accepts only shears.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void optometristAcceptsOnlyShears(GameTestHelper helper) {
        SomeGooglyGameTestsLogic.optometristAcceptsOnlyShears(helper);
    }

    /**
     * Checks that death harvesting rejects nonqualifying kills.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void deathHarvestRejectsNonqualifyingKills(GameTestHelper helper) {
        SomeGooglyGameTestsLogic.deathHarvestRejectsNonqualifyingKills(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * Checks that lightning conversion keeps eye state.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void lightningConversionKeepsEyeState(GameTestHelper helper) {
        SomeGooglyGameTestsLogic.lightningConversionKeepsEyeState(helper);
    }

    /**
     * Checks that kills with real shears harvest an eye.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void realShearsKillsHarvestAnEye(GameTestHelper helper) {
        SomeGooglyGameTestsLogic.realShearsKillsHarvestAnEye(
                helper, FakePlayer.get(helper.getLevel()));
    }

    /**
     * A client without the mod reads the refusal in English. In game: join a Fabric server that has
     * this mod from a client that doesn't; the disconnect screen shows a sentence rather than a
     * translation key.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 20)
    public static void requiredClientRefusalCarriesItsText(GameTestHelper helper) {
        TranslatableContents refusal =
                (TranslatableContents) FabricNetworkTransport.requiredClientMessage().getContents();
        helper.assertTrue(
                refusal.getFallback() != null && !refusal.getFallback().equals(refusal.getKey()),
                "the refusal should carry the English text for a client without our language file");
        helper.succeed();
    }

    /**
     * Fabric's copy event; see the shared test for the End-exit and death steps.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void nativePlayerCopiesKeepEyesOnlyWhileAlive(GameTestHelper helper) {
        LoaderInteractionGameTestsLogic.playerCopiesKeepEyesOnlyWhileAlive(
                helper,
                FakePlayer.get(helper.getLevel()),
                (original, replacement, alive) ->
                        ServerPlayerEvents.COPY_FROM
                                .invoker()
                                .copyFromPlayer(original, replacement, alive));
    }

    /**
     * Fabric's registered use callbacks; see the shared test for the in-game steps.
     * Protection-listener ordering is checked by hand, so no refusal is exercised here.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void nativeUseHooksHonorResults(GameTestHelper helper) {
        LoaderInteractionGameTestsLogic.useHooksHonorResults(
                helper,
                FakePlayer.get(helper.getLevel()),
                (player, target, hit, refused) -> {
                    if (hit != null) {
                        return UseBlockCallback.EVENT
                                .invoker()
                                .interact(
                                        player, helper.getLevel(), InteractionHand.MAIN_HAND, hit);
                    }
                    if (target != null) {
                        return UseEntityCallback.EVENT
                                .invoker()
                                .interact(
                                        player,
                                        helper.getLevel(),
                                        InteractionHand.MAIN_HAND,
                                        target,
                                        target instanceof ArmorStand
                                                ? new EntityHitResult(target, target.position())
                                                : null);
                    }
                    return UseItemCallback.EVENT
                            .invoker()
                            .interact(player, helper.getLevel(), InteractionHand.MAIN_HAND)
                            .getResult();
                },
                false);
    }
}
