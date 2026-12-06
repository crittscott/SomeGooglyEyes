package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.client.ClientEyeRuntime;
import com.github.crittscott.somegoogly.client.GooglyTracker;
import com.github.crittscott.somegoogly.config.ClientEyeConfigs;
import com.github.crittscott.somegoogly.config.ServerConfig;
import com.github.crittscott.somegoogly.config.ServerEyeConfigs;
import com.github.crittscott.somegoogly.eye.HeadInfo;
import com.github.crittscott.somegoogly.eye.behavior.BehaviorInstance;
import com.github.crittscott.somegoogly.eye.behavior.BehaviorSettings;
import com.github.crittscott.somegoogly.eye.behavior.EyeBehavior;
import com.github.crittscott.somegoogly.eye.behavior.OngoingBehavior;
import com.github.crittscott.somegoogly.eye.behavior.ServerBehaviorScheduler;
import com.github.crittscott.somegoogly.eye.state.EyeState;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;
import java.util.Objects;

/**
 * Server-side coverage for {@link ServerBehaviorScheduler} — the authority for which behavior a mob
 * is playing and when. {@link BehaviorDeterminismGameTestsLogic} covers the client's animation
 * derivation; this lets the server clock run (waiting real ticks where time matters) and probes the
 * schedule through {@code trigger()}'s return (a dropped trigger means the mob is busy or asleep).
 * Every test forces the scheduler to a clean slate with {@code clear()} and force-and-restores the
 * behavior config it touches; ambient play is disabled so only the events under test can move the
 * schedule, except where ambient rolls are what's under test. The sleeping villager's lids, which
 * the client derives from vanilla's synced sleep state, is covered here too, since sleep is the one
 * state that blocks the schedule, and so is the swelling creeper's rattle, derived the same way
 * from vanilla's synced swell, the ramming goat's squint, the aiming archer's and player's one-eyed
 * squint, the angry red pupils, and the creepy enderman's pulse, each also with its server switch
 * off. The mid-effect start-tracking catch-up packet and the anger packet need a connected client
 * and stay source-verified.
 */
public final class BehaviorSchedulerGameTestsLogic {

    // Every ongoing behavior switched on, as by default.
    private static final BehaviorSettings ON = TestBehaviorSettings.DEFAULTS;

    // Float slack for comparing eased squash and lid values, which accumulate a 1/ticks easing
    // step.
    private static final float SQUASH_TOLERANCE = 1e-4F;

    // Creeper rattle: separate settling and measurement windows; swell ramp and measurement total
    // 20 ticks, short of the 30-tick fuse. Pupil steps are unit-disk distance per tick.
    private static final int CALM_SETTLE_TICKS = 200;
    private static final int CALM_WINDOW_TICKS = 200;
    private static final long CREEPER_RATTLE_SEED = 1L;
    private static final int SWELL_RAMP_TICKS = 10;
    private static final int SWELL_WINDOW_TICKS = 10;
    private static final float CALM_PUPIL_STEP = 0.01F;
    private static final float AGITATED_PUPIL_STEP = 0.05F;

    // Goat ram: ticks for the lowered head to come back up after the ram ends (it rises two steps a
    // tick).
    private static final int RAM_HEAD_RISE_TICKS = 10;

    // Float slack for comparing eased tints and pulsed pupil sizes.
    private static final float TINT_TOLERANCE = 1e-4F;
    // Creepy pulse: ticks covering two cycles of the slowest pulse, and a behavior lasting half of
    // one.
    private static final int PULSE_SAMPLE_TICKS = (int) (2 * 20 / GooglyTracker.CREEPY_MIN_HZ);
    private static final int PULSE_BEHAVIOR_TICKS = (int) (20 / GooglyTracker.CREEPY_MIN_HZ / 2);

    private BehaviorSchedulerGameTestsLogic() {}

    /**
     * Run {@code step} {@code ticks} real server ticks from now; a failure there runs {@code
     * restore} before it is reported, since the test method has already returned.
     */
    private static void after(GameTestHelper helper, int ticks, Runnable restore, Runnable step) {
        helper.runAfterDelay(
                ticks,
                () -> {
                    try {
                        step.run();
                    } catch (RuntimeException | Error failure) {
                        restore.run();
                        throw failure;
                    }
                });
    }

    /**
     * The vanilla affection events play love, through the server's entity-event broadcast, and only
     * while {@code loveOnAffection} is on; other entity events play nothing. In game: feed wheat to
     * an eyed cow, watch an eyed iron golem offer a villager a flower, breed eyed villagers, or
     * tame an eyed ocelot with raw fish, and the mob's pupils swell to fill its eyes and shrink
     * back. With {@code loveOnAffection = false} none of them change the eyes.
     * @param helper the GameTest helper for the test structure
     * @param player the loader's fake player that performs the test's actions
     */
    public static void affectionEventsPlayLove(GameTestHelper helper, ServerPlayer player) {
        boolean ambient = ServerConfig.AMBIENT_BEHAVIORS.get();
        boolean onAffection = ServerConfig.LOVE_ON_AFFECTION.get();
        Runnable restore =
                () -> {
                    ServerBehaviorScheduler.clear();
                    ServerConfig.AMBIENT_BEHAVIORS.set(ambient);
                    ServerConfig.LOVE_ON_AFFECTION.set(onAffection);
                };
        ServerBehaviorScheduler.clear();
        try {
            ServerConfig.AMBIENT_BEHAVIORS.set(false);
            Cow cow = eyedTrackedMob(helper, player, EntityTypes.COW, new BlockPos(1, 2, 1));
            IronGolem golem =
                    eyedTrackedMob(helper, player, EntityTypes.IRON_GOLEM, new BlockPos(3, 2, 1));
            Villager villager =
                    eyedTrackedMob(helper, player, EntityTypes.VILLAGER, new BlockPos(1, 2, 3));
            Ocelot ocelot =
                    eyedTrackedMob(helper, player, EntityTypes.OCELOT, new BlockPos(3, 2, 3));

            ServerConfig.LOVE_ON_AFFECTION.set(false);
            cow.setInLove(player);
            helper.assertTrue(
                    ServerBehaviorScheduler.trigger(cow, EyeBehavior.BLINK, 1L),
                    Component.literal("loveOnAffection=false suppresses love"));
            after(
                    helper,
                    EyeBehavior.BLINK.defaultDuration(),
                    restore,
                    () -> {
                        ServerConfig.LOVE_ON_AFFECTION.set(true);
                        cow.setInLove(player);
                        helper.assertTrue(
                                !ServerBehaviorScheduler.trigger(cow, EyeBehavior.BLINK, 2L),
                                Component.literal("an animal entering love mode plays love"));
                        golem.offerFlower(true);
                        helper.assertTrue(
                                !ServerBehaviorScheduler.trigger(golem, EyeBehavior.BLINK, 3L),
                                Component.literal("an iron golem offering a flower plays love"));
                        helper.getLevel().broadcastEntityEvent(villager, EntityEvent.LOVE_HEARTS);
                        helper.assertTrue(
                                !ServerBehaviorScheduler.trigger(villager, EyeBehavior.BLINK, 4L),
                                Component.literal("villager love hearts play love"));
                        helper.getLevel()
                                .broadcastEntityEvent(ocelot, EntityEvent.TRUSTING_SUCCEEDED);
                        helper.assertTrue(
                                !ServerBehaviorScheduler.trigger(ocelot, EyeBehavior.BLINK, 5L),
                                Component.literal("an ocelot gaining trust plays love"));
                        after(
                                helper,
                                EyeBehavior.LOVE.defaultDuration(),
                                restore,
                                () -> {
                                    helper.getLevel()
                                            .broadcastEntityEvent(cow, EntityEvent.TAMING_FAILED);
                                    helper.assertTrue(
                                            ServerBehaviorScheduler.trigger(
                                                    cow, EyeBehavior.BLINK, 6L),
                                            Component.literal(
                                                    "an entity event that is not affection plays nothing"));
                                    restore.run();
                                    helper.succeed();
                                });
                    });
        } catch (RuntimeException | Error failure) {
            restore.run();
            throw failure;
        }
    }

    /**
     * A skeleton drawing its bow squints the eye on its off-hand side and keeps the other open,
     * still plays behaviors while it does, and opens the eye again once it lets go; a left-handed
     * skeleton squints the other eye. Other archers don't: a pillager charging its crossbow keeps
     * both eyes open. Drives the client-side {@link GooglyTracker} directly against server mobs
     * whose item use is set by hand, since the squint is derived from the item use vanilla syncs
     * rather than sent. In game: in survival, approach an eyed skeleton; one eye narrows each time
     * it draws its bow and opens when it fires.
     * @param helper the GameTest helper for the test structure
     */
    public static void aimingArcherWinks(GameTestHelper helper) {
        Skeleton skeleton =
                armed(
                        helper,
                        EntityTypes.SKELETON,
                        new ItemStack(Items.BOW),
                        false,
                        new BlockPos(1, 2, 1));
        GooglyTracker tracker = new GooglyTracker(skeleton, headInfo(skeleton), false, ON);
        helper.assertTrue(
                allSquash(tracker, 1F), Component.literal("an idle skeleton's eyes are open"));

        skeleton.startUsingItem(InteractionHand.MAIN_HAND);
        stepTracker(tracker, 1);
        helper.assertTrue(
                !allSquash(tracker, 1F) && !winking(tracker, true),
                Component.literal("drawing the bow eases into the squint rather than snapping"));
        stepTracker(tracker, GooglyTracker.AIM_EASE_TICKS);
        helper.assertTrue(
                winking(tracker, true),
                Component.literal("a right-handed skeleton drawing its bow squints its left eye"));
        play(tracker, EyeBehavior.GROW, 5);

        skeleton.stopUsingItem();
        stepTracker(tracker, 5 + GooglyTracker.AIM_EASE_TICKS + 1);
        helper.assertTrue(
                allSquash(tracker, 1F),
                Component.literal("letting go of the bow opens the eye again"));

        Skeleton lefty =
                armed(
                        helper,
                        EntityTypes.SKELETON,
                        new ItemStack(Items.BOW),
                        true,
                        new BlockPos(3, 2, 1));
        GooglyTracker leftyTracker = new GooglyTracker(lefty, headInfo(lefty), false, ON);
        lefty.startUsingItem(InteractionHand.MAIN_HAND);
        stepTracker(leftyTracker, GooglyTracker.AIM_EASE_TICKS);
        helper.assertTrue(
                winking(leftyTracker, false),
                Component.literal("a left-handed skeleton squints its right eye"));

        Pillager pillager =
                armed(
                        helper,
                        EntityTypes.PILLAGER,
                        new ItemStack(Items.CROSSBOW),
                        false,
                        new BlockPos(1, 2, 3));
        GooglyTracker pillagerTracker = new GooglyTracker(pillager, headInfo(pillager), false, ON);
        pillager.startUsingItem(InteractionHand.MAIN_HAND);
        stepTracker(pillagerTracker, GooglyTracker.AIM_EASE_TICKS);
        helper.assertTrue(
                allSquash(pillagerTracker, 1F),
                Component.literal(
                        "only skeletons squint to aim: a pillager charging its crossbow keeps both eyes open"));
        helper.succeed();
    }

    /**
     * A player drawing a bow closes the eye opposite the arm holding it for as long as the draw is
     * held, and opens it again on release: the left eye for a bow in a right-handed player's main
     * hand, the right eye for a bow in the off hand or a left-handed player's main hand. Charging a
     * crossbow keeps both eyes open. Drives the client-side {@link GooglyTracker} directly against
     * mock players whose item use is set by hand. In game: apply a Slimy Eye to yourself, switch to
     * third person, and draw and hold a bow; the eye on the side away from the bow narrows until
     * you loose the arrow.
     * @param helper the GameTest helper for the test structure
     */
    public static void aimingPlayerWinks(GameTestHelper helper) {
        Player archer =
                playerHolding(
                        helper,
                        new ItemStack(Items.BOW),
                        InteractionHand.MAIN_HAND,
                        HumanoidArm.RIGHT);
        GooglyTracker tracker = new GooglyTracker(archer, headInfo(archer), false, ON);
        helper.assertTrue(
                allSquash(tracker, 1F), Component.literal("an idle player's eyes are open"));

        archer.startUsingItem(InteractionHand.MAIN_HAND);
        stepTracker(tracker, GooglyTracker.AIM_EASE_TICKS);
        helper.assertTrue(
                winking(tracker, true),
                Component.literal("a right-handed player drawing a bow squints the left eye"));
        stepTracker(tracker, GooglyTracker.AIM_EASE_TICKS);
        helper.assertTrue(
                winking(tracker, true),
                Component.literal("holding the full draw keeps the squint"));

        archer.stopUsingItem();
        stepTracker(tracker, GooglyTracker.AIM_EASE_TICKS + 1);
        helper.assertTrue(
                allSquash(tracker, 1F), Component.literal("loosing the arrow opens the eye again"));

        Player offHand =
                playerHolding(
                        helper,
                        new ItemStack(Items.BOW),
                        InteractionHand.OFF_HAND,
                        HumanoidArm.RIGHT);
        GooglyTracker offHandTracker = new GooglyTracker(offHand, headInfo(offHand), false, ON);
        offHand.startUsingItem(InteractionHand.OFF_HAND);
        stepTracker(offHandTracker, GooglyTracker.AIM_EASE_TICKS);
        helper.assertTrue(
                winking(offHandTracker, false),
                Component.literal("a bow drawn from the off hand squints the right eye"));

        Player lefty =
                playerHolding(
                        helper,
                        new ItemStack(Items.BOW),
                        InteractionHand.MAIN_HAND,
                        HumanoidArm.LEFT);
        GooglyTracker leftyTracker = new GooglyTracker(lefty, headInfo(lefty), false, ON);
        lefty.startUsingItem(InteractionHand.MAIN_HAND);
        stepTracker(leftyTracker, GooglyTracker.AIM_EASE_TICKS);
        helper.assertTrue(
                winking(leftyTracker, false),
                Component.literal("a left-handed player squints the right eye"));

        Player crossbowman =
                playerHolding(
                        helper,
                        new ItemStack(Items.CROSSBOW),
                        InteractionHand.MAIN_HAND,
                        HumanoidArm.RIGHT);
        GooglyTracker crossbowTracker =
                new GooglyTracker(crossbowman, headInfo(crossbowman), false, ON);
        crossbowman.startUsingItem(InteractionHand.MAIN_HAND);
        stepTracker(crossbowTracker, GooglyTracker.AIM_EASE_TICKS);
        helper.assertTrue(
                allSquash(crossbowTracker, 1F),
                Component.literal("a player charging a crossbow keeps both eyes open"));
        helper.succeed();
    }

    private static boolean allIrisTint(GooglyTracker tracker, float expected) {
        for (GooglyTracker.EyeInfo[] head : tracker.eyes) {
            for (GooglyTracker.EyeInfo info : head) {
                if (Math.abs(info.irisTintAmount - expected) > TINT_TOLERANCE) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean allLid(GooglyTracker tracker, float expected) {
        for (GooglyTracker.EyeInfo[] head : tracker.eyes) {
            for (GooglyTracker.EyeInfo info : head) {
                if (Math.abs(info.lid - expected) > SQUASH_TOLERANCE) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean allPrevIrisTint(GooglyTracker tracker, float expected) {
        for (GooglyTracker.EyeInfo[] head : tracker.eyes) {
            for (GooglyTracker.EyeInfo info : head) {
                if (Math.abs(info.prevIrisTintAmount - expected) > TINT_TOLERANCE) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean allPrevLid(GooglyTracker tracker, float expected) {
        for (GooglyTracker.EyeInfo[] head : tracker.eyes) {
            for (GooglyTracker.EyeInfo info : head) {
                if (Math.abs(info.prevLid - expected) > SQUASH_TOLERANCE) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean allSquash(GooglyTracker tracker, float expected) {
        for (GooglyTracker.EyeInfo[] head : tracker.eyes) {
            for (GooglyTracker.EyeInfo info : head) {
                if (Math.abs(info.squashY - expected) > SQUASH_TOLERANCE) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Server-reported anger survives renderer resets but ends with the entity or client level. In
     * game: provoke an eyed golem, leave tracking distance, let it calm, and return; its pupils are
     * calm. Repeat while another player stays near it, then change dimensions. Resource reload
     * while the angry golem remains loaded must keep its red pupils. This test drives the runtime
     * operations; real packet lookup and loader unload delivery require the connected-client
     * reproduction.
     * @param helper the GameTest helper for the test structure
     */
    public static void angerFollowsEntityLifetime(GameTestHelper helper) {
        Zombie zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        zombie.setAggressive(false);
        HeadInfo info = headInfo(zombie);
        ClientEyeRuntime.onLevelChanged();
        BehaviorSettings originalBehaviors = ClientEyeConfigs.behaviors();
        ClientEyeConfigs.applySettings(ClientEyeConfigs.googlyEyesEnabled(), ON);
        try {
            ClientEyeRuntime.setAngry(zombie, true);
            GooglyTracker initial = ClientEyeRuntime.get(zombie, info);
            helper.assertTrue(
                    initial.angry && allIrisTint(initial, 1F),
                    Component.literal("anger received before first render initializes red pupils"));
            ClientEyeRuntime.setAngry(zombie, false);
            helper.assertTrue(
                    !initial.angry,
                    Component.literal("a false report updates the existing tracker"));
            stepTracker(initial, GooglyTracker.ANGER_EASE_TICKS + 1);
            helper.assertTrue(
                    allIrisTint(initial, 0F),
                    Component.literal("pupils return to calm after a false report"));
            ClientEyeRuntime.setAngry(zombie, true);
            ClientEyeRuntime.clear();
            helper.assertTrue(
                    ClientEyeRuntime.get(zombie, info).angry,
                    Component.literal(
                            "render tracker eviction must retain anger for a loaded entity"));
            ClientEyeRuntime.onEntityRemoved(zombie);
            helper.assertTrue(
                    ClientEyeRuntime.peek(zombie) == null,
                    Component.literal("entity removal deletes its tracker"));
            Zombie replacement =
                    Objects.requireNonNull(
                            EntityTypes.ZOMBIE.create(helper.getLevel(), EntitySpawnReason.COMMAND),
                            "expected fixture value");
            replacement.setId(zombie.getId());
            GooglyTracker calm = ClientEyeRuntime.get(replacement, info);
            helper.assertTrue(
                    !calm.angry && allIrisTint(calm, 0F),
                    Component.literal(
                            "a replacement entity with the same id must not inherit unloaded anger"));
            ClientEyeRuntime.setAngry(replacement, true);
            ClientEyeRuntime.onLevelChanged();
            helper.assertTrue(
                    ClientEyeRuntime.peek(replacement) == null
                            && !ClientEyeRuntime.get(replacement, info).angry,
                    Component.literal("client world replacement drops both trackers and anger"));
        } finally {
            ClientEyeRuntime.onLevelChanged();
            ClientEyeConfigs.applySettings(ClientEyeConfigs.googlyEyesEnabled(), originalBehaviors);
        }
        helper.succeed();
    }

    /**
     * An attacking mob's pupils ease to red, stay red under a behavior, and ease back when it
     * stops; the server's anger report does the same, and a tracker built for a mob already
     * reported angry starts red. Drives the client-side {@link GooglyTracker} directly against a
     * server zombie. In game: let an eyed zombie chase you and its pupils turn red; outrun it until
     * it gives up and they fade back.
     * @param helper the GameTest helper for the test structure
     */
    public static void angryMobsHaveRedPupils(GameTestHelper helper) {
        Zombie zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        HeadInfo headInfo = headInfo(zombie);

        GooglyTracker tracker = new GooglyTracker(zombie, headInfo, false, ON);
        helper.assertTrue(
                allIrisTint(tracker, 0F),
                Component.literal("a calm mob's pupils keep their color"));

        zombie.setAggressive(true);
        tracker.update(ON);
        helper.assertTrue(
                !allIrisTint(tracker, 0F) && !allIrisTint(tracker, 1F),
                Component.literal("turning aggressive eases toward red rather than snapping"));
        stepTracker(tracker, GooglyTracker.ANGER_EASE_TICKS);
        helper.assertTrue(
                allIrisTint(tracker, 1F), Component.literal("an aggressive mob's pupils are red"));
        play(tracker, EyeBehavior.CROSS_EYE, 5);
        tracker.update(ON);
        helper.assertTrue(
                allIrisTint(tracker, 1F),
                Component.literal("the pupils stay red under a behavior"));

        zombie.setAggressive(false);
        stepTracker(tracker, GooglyTracker.ANGER_EASE_TICKS + 1);
        helper.assertTrue(
                allIrisTint(tracker, 0F), Component.literal("calming down eases the red away"));

        tracker.angry = true;
        stepTracker(tracker, GooglyTracker.ANGER_EASE_TICKS + 1);
        helper.assertTrue(
                allIrisTint(tracker, 1F),
                Component.literal("server-reported anger turns the pupils red"));

        GooglyTracker joined = new GooglyTracker(zombie, headInfo, true, ON);
        helper.assertTrue(
                allIrisTint(joined, 1F) && allPrevIrisTint(joined, 1F),
                Component.literal("a tracker built for a mob already reported angry starts red"));
        helper.succeed();
    }

    /** A mob of {@code type} holding {@code weapon} in its main hand, with the given handedness. */
    private static <T extends Mob> T armed(
            GameTestHelper helper,
            EntityType<T> type,
            ItemStack weapon,
            boolean leftHanded,
            BlockPos pos) {
        T mob = helper.spawnWithNoFreeWill(type, pos);
        mob.setLeftHanded(leftHanded);
        mob.setItemSlot(EquipmentSlot.MAINHAND, weapon);
        return mob;
    }

    /**
     * A creepy enderman's pupils swell and shrink around their size, keep pulsing under a behavior,
     * and settle when it calms down. Drives the client-side {@link GooglyTracker} directly against
     * a server enderman made creepy by giving it a target. In game: look an eyed enderman in the
     * face; while it screams its pupils throb, and they settle once it loses interest.
     * @param helper the GameTest helper for the test structure
     */
    public static void creepyEndermanPulses(GameTestHelper helper) {
        Enderman enderman = helper.spawnWithNoFreeWill(EntityTypes.ENDERMAN, new BlockPos(1, 2, 1));
        Cow cow = helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(3, 2, 3));
        GooglyTracker tracker = new GooglyTracker(enderman, headInfo(enderman), false, ON);
        helper.assertTrue(
                irisScaleRange(tracker, PULSE_SAMPLE_TICKS)[1] <= 1F + TINT_TOLERANCE,
                Component.literal("a calm enderman's pupils hold their size"));

        enderman.setTarget(cow);
        helper.assertTrue(
                enderman.isCreepy(), Component.literal("an enderman with a target is creepy"));
        stepTracker(tracker, GooglyTracker.CREEPY_EASE_TICKS);
        float[] range = irisScaleRange(tracker, PULSE_SAMPLE_TICKS);
        float amplitude = GooglyTracker.CREEPY_PULSE_AMPLITUDE;
        helper.assertTrue(
                range[0] < 1F - amplitude / 2 && range[1] > 1F + amplitude / 2,
                Component.literal("a creepy enderman's pupils swell and shrink"));
        helper.assertTrue(
                range[0] >= 1F - amplitude - TINT_TOLERANCE
                        && range[1] <= 1F + amplitude + TINT_TOLERANCE,
                Component.literal("the pulse stays within its amplitude"));

        play(tracker, EyeBehavior.CROSS_EYE, PULSE_BEHAVIOR_TICKS);
        range = irisScaleRange(tracker, PULSE_BEHAVIOR_TICKS - 1);
        helper.assertTrue(
                range[1] - range[0] > amplitude / 2,
                Component.literal("the pulse keeps going under the behavior"));

        enderman.setTarget(null);
        stepTracker(tracker, GooglyTracker.CREEPY_EASE_TICKS + 1);
        range = irisScaleRange(tracker, PULSE_SAMPLE_TICKS);
        helper.assertTrue(
                range[0] >= 1F - TINT_TOLERANCE && range[1] <= 1F + TINT_TOLERANCE,
                Component.literal("once it calms down the pupils settle back to their size"));
        helper.succeed();
    }

    /**
     * Disabling the master switch suspends automatic reactions and ambient work but keeps tracked
     * mobs ready to resume. In game: turn googlyEyesEnabled off near an eyed cow, milk it, and turn
     * the switch back on; no hidden expression is waiting, and later milking starts a new grow
     * normally.
     * @param helper the GameTest helper for the test structure
     * @param player the loader's fake player that performs the test's actions
     */
    public static void disabledEyesSuspendAutomaticBehaviors(
            GameTestHelper helper, ServerPlayer player) {
        boolean enabled = ServerConfig.GOOGLY_EYES_ENABLED.get();
        boolean ambient = ServerConfig.AMBIENT_BEHAVIORS.get();
        int min = ServerConfig.AMBIENT_MIN_TICKS.get();
        int max = ServerConfig.AMBIENT_MAX_TICKS.get();
        boolean milk = ServerConfig.GROW_ON_MILK.get();
        ItemStack held = player.getMainHandItem().copy();
        Runnable restore =
                () -> {
                    player.setItemInHand(InteractionHand.MAIN_HAND, held);
                    ServerBehaviorScheduler.clear();
                    ServerConfig.GOOGLY_EYES_ENABLED.set(enabled);
                    ServerConfig.AMBIENT_BEHAVIORS.set(ambient);
                    ServerConfig.AMBIENT_MIN_TICKS.set(min);
                    ServerConfig.AMBIENT_MAX_TICKS.set(max);
                    ServerConfig.GROW_ON_MILK.set(milk);
                };
        ServerBehaviorScheduler.clear();
        try {
            ServerConfig.GOOGLY_EYES_ENABLED.set(false);
            ServerConfig.GROW_ON_MILK.set(true);
            ServerConfig.AMBIENT_BEHAVIORS.set(true);
            ServerConfig.AMBIENT_MIN_TICKS.set(ServerConfig.TICKS_MIN);
            ServerConfig.AMBIENT_MAX_TICKS.set(ServerConfig.TICKS_MIN);
            Cow cow = eyedTrackedMob(helper, player, EntityTypes.COW, new BlockPos(2, 2, 2));
            milk(player, cow);
            after(
                    helper,
                    ServerConfig.TICKS_MIN + 1,
                    restore,
                    () -> {
                        helper.assertTrue(
                                ServerBehaviorScheduler.trigger(cow, EyeBehavior.BLINK, 1L),
                                Component.literal(
                                        "neither automatic reaction nor ambient work starts while disabled; explicit commands remain usable"));
                        after(
                                helper,
                                EyeBehavior.BLINK.defaultDuration(),
                                restore,
                                () -> {
                                    ServerConfig.AMBIENT_BEHAVIORS.set(false);
                                    ServerConfig.GOOGLY_EYES_ENABLED.set(true);
                                    milk(player, cow);
                                    helper.assertTrue(
                                            !ServerBehaviorScheduler.trigger(
                                                    cow, EyeBehavior.BLINK, 2L),
                                            Component.literal(
                                                    "re-enabling resumes reactions using retained watcher bookkeeping"));
                                    restore.run();
                                    helper.succeed();
                                });
                    });
        } catch (RuntimeException | Error failure) {
            restore.run();
            throw failure;
        }
    }

    private static <T extends Mob> T eyedTrackedMob(
            GameTestHelper helper, ServerPlayer player, EntityType<T> type, BlockPos pos) {
        T mob = helper.spawnWithNoFreeWill(type, pos);
        EyeState.setHasEyes(mob, true);
        ServerBehaviorScheduler.onStartTracking(mob, player);
        return mob;
    }

    /**
     * A tracked mob with no eyes is not an event target: a real heal and a real completed trade
     * start nothing. No in-game form, since an eyeless mob has nothing to show; guards that the
     * heal and trade hooks send nothing for eyeless mobs.
     * @param helper the GameTest helper for the test structure
     * @param player the loader's fake player that performs the test's actions
     */
    public static void eyelessTrackedMobIgnoresGameEvents(
            GameTestHelper helper, ServerPlayer player) {
        boolean ambient = ServerConfig.AMBIENT_BEHAVIORS.get();
        boolean onHeal = ServerConfig.SWIRL_ON_HEAL.get();
        boolean onTrade = ServerConfig.SWIRL_ON_TRADE.get();
        ServerBehaviorScheduler.clear();
        try {
            ServerConfig.AMBIENT_BEHAVIORS.set(false);
            ServerConfig.SWIRL_ON_HEAL.set(true);
            ServerConfig.SWIRL_ON_TRADE.set(true);
            Cow cow = helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(2, 2, 2));
            Villager villager =
                    helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, new BlockPos(3, 2, 2));
            ServerBehaviorScheduler.onStartTracking(cow, player);
            ServerBehaviorScheduler.onStartTracking(villager, player);
            EyeState.setHasEyes(cow, false);
            EyeState.setHasEyes(villager, false);

            cow.setHealth(1F);
            cow.heal(1F);
            trade(player, villager);
            helper.assertTrue(
                    ServerBehaviorScheduler.trigger(villager, EyeBehavior.BLINK, 2L),
                    Component.literal(
                            "an eyeless villager does not react to a real completed trade"));
            helper.assertTrue(
                    ServerBehaviorScheduler.trigger(cow, EyeBehavior.BLINK, 1L),
                    Component.literal(
                            "an eyeless mob's real heal never starts a behavior even while it is tracked"));
        } finally {
            ServerBehaviorScheduler.clear();
            ServerConfig.AMBIENT_BEHAVIORS.set(ambient);
            ServerConfig.SWIRL_ON_HEAL.set(onHeal);
            ServerConfig.SWIRL_ON_TRADE.set(onTrade);
        }
        helper.succeed();
    }

    /**
     * {@code swirlOnHeal}, {@code swirlOnTrade}, and {@code growOnHitPercent} gate their respective
     * triggers. In game: set {@code swirlOnHeal = false}, {@code swirlOnTrade = false}, and {@code
     * growOnHitPercent = 0} in the server config and apply it; healing an eyed cow, trading with an
     * eyed villager, and hitting either never changes their eyes.
     * @param helper the GameTest helper for the test structure
     * @param player the loader's fake player that performs the test's actions
     */
    public static void gameEventTriggersRespectConfig(GameTestHelper helper, ServerPlayer player) {
        boolean ambient = ServerConfig.AMBIENT_BEHAVIORS.get();
        boolean onHeal = ServerConfig.SWIRL_ON_HEAL.get();
        boolean onTrade = ServerConfig.SWIRL_ON_TRADE.get();
        int growPercent = ServerConfig.GROW_ON_HIT_PERCENT.get();
        Runnable restore =
                () -> {
                    ServerBehaviorScheduler.clear();
                    ServerConfig.AMBIENT_BEHAVIORS.set(ambient);
                    ServerConfig.SWIRL_ON_HEAL.set(onHeal);
                    ServerConfig.SWIRL_ON_TRADE.set(onTrade);
                    ServerConfig.GROW_ON_HIT_PERCENT.set(growPercent);
                };
        ServerBehaviorScheduler.clear();
        try {
            ServerConfig.AMBIENT_BEHAVIORS.set(false);
            Cow cow = eyedTrackedMob(helper, player, EntityTypes.COW, new BlockPos(2, 2, 2));
            Villager villager =
                    eyedTrackedMob(helper, player, EntityTypes.VILLAGER, new BlockPos(3, 2, 2));

            ServerConfig.SWIRL_ON_HEAL.set(false);
            cow.setHealth(1F);
            cow.heal(1F);
            helper.assertTrue(
                    ServerBehaviorScheduler.trigger(cow, EyeBehavior.BLINK, 1L),
                    Component.literal("swirlOnHeal=false suppresses the heal swirl"));
            after(
                    helper,
                    EyeBehavior.BLINK.defaultDuration(),
                    restore,
                    () -> {
                        ServerConfig.SWIRL_ON_TRADE.set(false);
                        trade(player, villager);
                        helper.assertTrue(
                                ServerBehaviorScheduler.trigger(villager, EyeBehavior.BLINK, 2L),
                                Component.literal("swirlOnTrade=false suppresses the trade swirl"));
                        after(
                                helper,
                                EyeBehavior.BLINK.defaultDuration(),
                                restore,
                                () -> {
                                    ServerConfig.GROW_ON_HIT_PERCENT.set(0);
                                    cow.hurtServer(
                                            helper.getLevel(),
                                            helper.getLevel().damageSources().playerAttack(player),
                                            1F);
                                    helper.assertTrue(
                                            ServerBehaviorScheduler.trigger(
                                                    cow, EyeBehavior.BLINK, 3L),
                                            Component.literal(
                                                    "growOnHitPercent=0 never rolls the hurt grow"));
                                    restore.run();
                                    helper.succeed();
                                });
                    });
        } catch (RuntimeException | Error failure) {
            restore.run();
            throw failure;
        }
    }

    private static HeadInfo headInfo(LivingEntity mob) {
        Identifier type = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        HeadInfo headInfo =
                ServerEyeConfigs.resolve(type, mob.isBaby(), EyeState.getVariantRoll(mob));
        Objects.requireNonNull(headInfo, type + " has an eye config");
        return headInfo;
    }

    /**
     * A heal swirl is rate-limited per mob: a second heal inside the cooldown is dropped even while
     * the mob is idle. In game: hurt an eyed cow, throw a splash potion of healing at it, and its
     * eyes swirl; hurt and heal it again within {@code swirlHealCooldownTicks} (default 200) after
     * the first heal, and they do not.
     * @param player the loader's fake player that performs the test's actions
     * @param helper the GameTest helper for the test structure
     */
    public static void healSwirlIsRateLimited(GameTestHelper helper, ServerPlayer player) {
        boolean ambient = ServerConfig.AMBIENT_BEHAVIORS.get();
        boolean onHeal = ServerConfig.SWIRL_ON_HEAL.get();
        int cooldown = ServerConfig.SWIRL_HEAL_COOLDOWN_TICKS.get();
        Runnable restore =
                () -> {
                    ServerBehaviorScheduler.clear();
                    ServerConfig.AMBIENT_BEHAVIORS.set(ambient);
                    ServerConfig.SWIRL_ON_HEAL.set(onHeal);
                    ServerConfig.SWIRL_HEAL_COOLDOWN_TICKS.set(cooldown);
                };
        ServerBehaviorScheduler.clear();
        try {
            ServerConfig.AMBIENT_BEHAVIORS.set(false);
            ServerConfig.SWIRL_ON_HEAL.set(true);
            ServerConfig.SWIRL_HEAL_COOLDOWN_TICKS.set(1000);
            Cow cow = helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(2, 2, 2));
            EyeState.setHasEyes(cow, true);
            ServerBehaviorScheduler.onStartTracking(cow, player);

            cow.setHealth(1F);
            cow.heal(1F);
            helper.assertTrue(
                    !ServerBehaviorScheduler.trigger(cow, EyeBehavior.BLINK, 1L),
                    Component.literal("the first heal starts a swirl"));
            after(
                    helper,
                    EyeBehavior.SWIRL.defaultDuration(),
                    restore,
                    () -> {
                        cow.setHealth(1F);
                        cow.heal(1F);
                        helper.assertTrue(
                                ServerBehaviorScheduler.trigger(cow, EyeBehavior.BLINK, 2L),
                                Component.literal(
                                        "a heal inside the cooldown is dropped even though the swirl has elapsed and the mob is idle"));
                        restore.run();
                        helper.succeed();
                    });
        } catch (RuntimeException | Error failure) {
            restore.run();
            throw failure;
        }
    }

    /**
     * Steps the tracker; returns the smallest and largest pupil size multiplier seen on any eye.
     */
    private static float[] irisScaleRange(GooglyTracker tracker, int ticks) {
        return irisScaleRange(tracker, ticks, ON);
    }

    private static float[] irisScaleRange(
            GooglyTracker tracker, int ticks, BehaviorSettings settings) {
        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;
        for (int t = 0; t < ticks; t++) {
            stepOnce(tracker, settings);
            for (GooglyTracker.EyeInfo[] head : tracker.eyes) {
                for (GooglyTracker.EyeInfo info : head) {
                    min = Math.min(min, info.irisScaleMul);
                    max = Math.max(max, info.irisScaleMul);
                }
            }
        }
        return new float[] {min, max};
    }

    /**
     * Ticks {@code creeper} and its tracker together; returns the mean per-eye pupil step per tick.
     */
    private static float meanPupilStep(Creeper creeper, GooglyTracker tracker, int ticks) {
        return meanPupilStep(creeper, tracker, ticks, ON);
    }

    private static float meanPupilStep(
            Creeper creeper, GooglyTracker tracker, int ticks, BehaviorSettings settings) {
        float total = 0F;
        int samples = 0;
        for (int t = 0; t < ticks; t++) {
            creeper.tick();
            stepOnce(tracker, settings);
            for (GooglyTracker.EyeInfo[] head : tracker.eyes) {
                for (GooglyTracker.EyeInfo info : head) {
                    float dx = info.deltaX - info.prevDeltaX;
                    float dy = info.deltaY - info.prevDeltaY;
                    total += (float) Math.sqrt(dx * dx + dy * dy);
                    samples++;
                }
            }
        }
        return total / samples;
    }

    /** Use an empty bucket on {@code mob} the way a player's right-click does. */
    private static void milk(ServerPlayer player, Mob mob) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
        mob.interact(player, InteractionHand.MAIN_HAND, net.minecraft.world.phys.Vec3.ZERO);
    }

    /** Complete a real villager trade, which reaches the loader's trade hook. */
    private static void trade(ServerPlayer player, Villager villager) {
        villager.setTradingPlayer(player);
        villager.notifyTrade(
                new MerchantOffer(
                        new ItemCost(Items.EMERALD), new ItemStack(Items.BREAD), 1, 1, 0.05F));
    }

    /**
     * Milking a cow, mooshroom, or goat with a bucket plays grow, and only while {@code growOnMilk}
     * is on. In game: use an empty bucket on an eyed cow, mooshroom, or goat, and its eyes bulge as
     * the bucket fills. With {@code growOnMilk = false} they do not.
     * @param helper the GameTest helper for the test structure
     * @param player the loader's fake player that performs the test's actions
     */
    public static void milkingPlaysGrow(GameTestHelper helper, ServerPlayer player) {
        boolean ambient = ServerConfig.AMBIENT_BEHAVIORS.get();
        boolean onMilk = ServerConfig.GROW_ON_MILK.get();
        ItemStack held = player.getMainHandItem().copy();
        Runnable restore =
                () -> {
                    ServerBehaviorScheduler.clear();
                    ServerConfig.AMBIENT_BEHAVIORS.set(ambient);
                    ServerConfig.GROW_ON_MILK.set(onMilk);
                    player.setItemInHand(InteractionHand.MAIN_HAND, held);
                };
        ServerBehaviorScheduler.clear();
        try {
            ServerConfig.AMBIENT_BEHAVIORS.set(false);
            Cow cow = eyedTrackedMob(helper, player, EntityTypes.COW, new BlockPos(1, 2, 1));
            MushroomCow mooshroom =
                    eyedTrackedMob(helper, player, EntityTypes.MOOSHROOM, new BlockPos(3, 2, 1));
            Goat goat = eyedTrackedMob(helper, player, EntityTypes.GOAT, new BlockPos(1, 2, 3));

            ServerConfig.GROW_ON_MILK.set(false);
            milk(player, cow);
            helper.assertTrue(
                    ServerBehaviorScheduler.trigger(cow, EyeBehavior.BLINK, 1L),
                    Component.literal("growOnMilk=false suppresses the milking grow"));
            after(
                    helper,
                    EyeBehavior.BLINK.defaultDuration(),
                    restore,
                    () -> {
                        ServerConfig.GROW_ON_MILK.set(true);
                        milk(player, cow);
                        helper.assertTrue(
                                !ServerBehaviorScheduler.trigger(cow, EyeBehavior.BLINK, 2L),
                                Component.literal("milking a cow plays grow"));
                        milk(player, mooshroom);
                        helper.assertTrue(
                                !ServerBehaviorScheduler.trigger(mooshroom, EyeBehavior.BLINK, 3L),
                                Component.literal("milking a mooshroom plays grow"));
                        milk(player, goat);
                        helper.assertTrue(
                                !ServerBehaviorScheduler.trigger(goat, EyeBehavior.BLINK, 4L),
                                Component.literal("milking a goat plays grow"));
                        restore.run();
                        helper.succeed();
                    });
        } catch (RuntimeException | Error failure) {
            restore.run();
            throw failure;
        }
    }

    /**
     * "One at a time, non-interruptable": a trigger is dropped while another behavior plays,
     * allowed once it elapses. In game: as a creative operator, look at an eyed mob and run {@code
     * /sg admin behavior swirl}, then {@code /sg admin behavior blink} while it swirls; the blink
     * does not play. Run it again after the swirl ends and it does.
     * @param helper the GameTest helper for the test structure
     * @param player the loader's fake player that performs the test's actions
     */
    public static void oneBehaviorAtATimeUntilItElapses(
            GameTestHelper helper, ServerPlayer player) {
        boolean ambient = ServerConfig.AMBIENT_BEHAVIORS.get();
        Runnable restore =
                () -> {
                    ServerBehaviorScheduler.clear();
                    ServerConfig.AMBIENT_BEHAVIORS.set(ambient);
                };
        ServerBehaviorScheduler.clear();
        try {
            ServerConfig.AMBIENT_BEHAVIORS.set(false);
            Cow cow = helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(2, 2, 2));
            EyeState.setHasEyes(cow, true);
            ServerBehaviorScheduler.onStartTracking(cow, player);

            helper.assertTrue(
                    ServerBehaviorScheduler.trigger(cow, EyeBehavior.STARE, 1L),
                    Component.literal("the first trigger starts"));
            helper.assertTrue(
                    !ServerBehaviorScheduler.trigger(cow, EyeBehavior.BLINK, 2L),
                    Component.literal("a second trigger is dropped while one is playing"));
            after(
                    helper,
                    EyeBehavior.STARE.defaultDuration() - 1,
                    restore,
                    () -> {
                        helper.assertTrue(
                                !ServerBehaviorScheduler.trigger(cow, EyeBehavior.BLINK, 3L),
                                Component.literal(
                                        "a trigger on the active behavior's last tick is still dropped"));
                        after(
                                helper,
                                1,
                                restore,
                                () -> {
                                    helper.assertTrue(
                                            ServerBehaviorScheduler.trigger(
                                                    cow, EyeBehavior.BLINK, 4L),
                                            Component.literal(
                                                    "once the active behavior elapses a new trigger starts"));
                                    restore.run();
                                    helper.succeed();
                                });
                    });
        } catch (RuntimeException | Error failure) {
            restore.run();
            throw failure;
        }
    }

    /** A fresh mock player with the given handedness, holding {@code weapon} in {@code hand}. */
    private static Player playerHolding(
            GameTestHelper helper, ItemStack weapon, InteractionHand hand, HumanoidArm mainArm) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setMainArm(mainArm);
        player.setItemInHand(hand, weapon);
        return player;
    }

    /**
     * A goat lowering its head to ram squints, still plays behaviors while it does, and opens its
     * eyes again once the ram ends and its head comes back up. Drives the client-side {@link
     * GooglyTracker} directly against a server goat given the ram entity events by hand, since the
     * squint is derived from the head position vanilla sets from them rather than sent. In game:
     * stand in front of an eyed goat until it lowers its head and charges; its eyes narrow for the
     * charge and open again afterwards.
     * @param helper the GameTest helper for the test structure
     */
    public static void rammingGoatSquints(GameTestHelper helper) {
        Goat goat = helper.spawnWithNoFreeWill(EntityTypes.GOAT, new BlockPos(2, 2, 2));
        GooglyTracker tracker = new GooglyTracker(goat, headInfo(goat), false, ON);
        helper.assertTrue(allSquash(tracker, 1F), Component.literal("a calm goat's eyes are open"));

        goat.handleEntityEvent(EntityEvent.START_RAM);
        stepGoat(goat, tracker, 1);
        helper.assertTrue(
                !allSquash(tracker, 1F) && !allSquash(tracker, GooglyTracker.SLEEP_SQUASH_Y),
                Component.literal("lowering the head eases into the squint rather than snapping"));
        stepGoat(goat, tracker, GooglyTracker.SLEEP_EASE_TICKS);
        helper.assertTrue(
                allSquash(tracker, GooglyTracker.SLEEP_SQUASH_Y),
                Component.literal("a ramming goat squints"));
        play(tracker, EyeBehavior.GROW, 5);

        goat.handleEntityEvent(EntityEvent.END_RAM);
        stepGoat(goat, tracker, RAM_HEAD_RISE_TICKS + GooglyTracker.SLEEP_EASE_TICKS + 1);
        helper.assertTrue(
                allSquash(tracker, 1F), Component.literal("once the ram ends the eyes open again"));
        helper.succeed();
    }

    /**
     * A received expression survives first-render delay and render-cache replacement and expires
     * while offscreen. In game: watch an eyed cow with another client, trigger a swirl, and
     * approach it on the second client mid-expression; both see the same progress. Look away and
     * back, and it has not paused.
     * @param helper the GameTest helper for the test structure
     */
    public static void receivedExpressionsOutliveRenderTrackers(GameTestHelper helper) {
        Zombie zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(2, 2, 2));
        HeadInfo info = headInfo(zombie);
        try {
            ClientEyeRuntime.onLevelChanged();
            ClientEyeRuntime.setBehavior(zombie, EyeBehavior.SWIRL, 42L, 3);
            helper.assertTrue(
                    ClientEyeRuntime.peek(zombie) == null,
                    Component.literal("receipt must not create a drawing cache"));
            ClientEyeRuntime.tick(helper.getLevel(), true, null);
            GooglyTracker first = ClientEyeRuntime.get(zombie, info);
            helper.assertTrue(
                    first.active != null && first.active.age == 4,
                    Component.literal("first render catches up a previously received expression"));
            ClientEyeRuntime.clear();
            ClientEyeRuntime.tick(helper.getLevel(), true, null);
            GooglyTracker rebuilt = ClientEyeRuntime.get(zombie, info);
            helper.assertTrue(
                    rebuilt != first && rebuilt.active != null && rebuilt.active.age == 5,
                    Component.literal("replacing a render tracker preserves expression progress"));
            ClientEyeRuntime.tick(helper.getLevel(), false, null);
            helper.assertTrue(
                    Objects.requireNonNull(
                                            ClientEyeRuntime.get(zombie, info).active,
                                            "expected fixture value")
                                    .age
                            == 5,
                    Component.literal("paused client ticks do not advance expression time"));
            ClientEyeRuntime.clear();
            for (int tick = 0; tick < EyeBehavior.SWIRL.defaultDuration() - 5; tick++) {
                ClientEyeRuntime.tick(helper.getLevel(), true, null);
            }
            helper.assertTrue(
                    ClientEyeRuntime.get(zombie, info).active == null,
                    Component.literal("unrendered expressions expire without a tracker"));
            ClientEyeRuntime.setBehavior(zombie, EyeBehavior.BLINK, 7L, 0);
            ClientEyeRuntime.onEntityRemoved(zombie);
            helper.assertTrue(
                    ClientEyeRuntime.get(zombie, info).active == null,
                    Component.literal("entity unloading removes received expression state"));
            ClientEyeRuntime.setBehavior(zombie, EyeBehavior.BLINK, 7L, 0);
            ClientEyeRuntime.onLevelChanged();
            helper.assertTrue(
                    ClientEyeRuntime.get(zombie, info).active == null,
                    Component.literal("world replacement removes received expression state"));
        } finally {
            ClientEyeRuntime.onLevelChanged();
        }
        helper.succeed();
    }

    /**
     * The server counts a provoked neutral mob or a piglin with someone to be angry at as angry,
     * and nothing as angry while {@code angryEyes} is off. In game: hit an eyed iron golem and its
     * pupils turn red even when it is not swinging at you; with {@code angryEyes = false} neither
     * attacking nor server-only anger makes them red.
     * @param helper the GameTest helper for the test structure
     */
    public static void serverOnlyAngerIsShared(GameTestHelper helper) {
        boolean angryEyes = ServerConfig.ANGRY_EYES.get();
        try {
            ServerConfig.ANGRY_EYES.set(true);
            IronGolem golem =
                    helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM, new BlockPos(1, 2, 1));
            Piglin piglin = helper.spawnWithNoFreeWill(EntityTypes.PIGLIN, new BlockPos(3, 2, 1));
            Cow cow = helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(1, 2, 3));

            helper.assertTrue(
                    !OngoingBehavior.ANGER.serverAngry(golem),
                    Component.literal("a calm golem isn't angry"));
            golem.setTimeToRemainAngry(100);
            helper.assertTrue(
                    OngoingBehavior.ANGER.serverAngry(golem),
                    Component.literal("a provoked golem is angry"));
            helper.assertTrue(
                    !OngoingBehavior.ANGER.serverAngry(piglin),
                    Component.literal("a calm piglin isn't angry"));
            piglin.getBrain().setMemory(MemoryModuleType.ANGRY_AT, cow.getUUID());
            helper.assertTrue(
                    OngoingBehavior.ANGER.serverAngry(piglin),
                    Component.literal("a piglin with an anger target is angry"));
            helper.assertTrue(
                    !OngoingBehavior.ANGER.serverAngry(cow),
                    Component.literal("a cow is never angry"));

            ServerConfig.ANGRY_EYES.set(false);
            helper.assertTrue(
                    !OngoingBehavior.ANGER.serverAngry(golem)
                            && !OngoingBehavior.ANGER.serverAngry(piglin),
                    Component.literal("angryEyes=false shares no anger"));
        } finally {
            ServerConfig.ANGRY_EYES.set(angryEyes);
        }
        helper.succeed();
    }

    /**
     * Use shears on {@code mob} the way a player's right-click does. Goes through {@code
     * Player#interactOn} because Forge and NeoForge shear from the shears item rather than the
     * sheep's {@code mobInteract}.
     */
    private static void shear(ServerPlayer player, Mob mob) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHEARS));
        player.interactOn(mob, InteractionHand.MAIN_HAND, net.minecraft.world.phys.Vec3.ZERO);
    }

    /**
     * Shearing a sheep plays grow, and only while {@code growOnShear} is on. In game: use shears on
     * an eyed sheep, and its eyes bulge as the wool drops. With {@code growOnShear = false} they do
     * not.
     * @param player the loader's fake player that performs the test's actions
     * @param helper the GameTest helper for the test structure
     */
    public static void shearingPlaysGrow(GameTestHelper helper, ServerPlayer player) {
        boolean ambient = ServerConfig.AMBIENT_BEHAVIORS.get();
        boolean onShear = ServerConfig.GROW_ON_SHEAR.get();
        ItemStack held = player.getMainHandItem().copy();
        ServerBehaviorScheduler.clear();
        try {
            ServerConfig.AMBIENT_BEHAVIORS.set(false);
            Sheep quiet = eyedTrackedMob(helper, player, EntityTypes.SHEEP, new BlockPos(1, 2, 1));
            Sheep bulging =
                    eyedTrackedMob(helper, player, EntityTypes.SHEEP, new BlockPos(3, 2, 1));

            ServerConfig.GROW_ON_SHEAR.set(false);
            shear(player, quiet);
            helper.assertTrue(
                    quiet.isSheared(), Component.literal("the shears sheared the first sheep"));
            helper.assertTrue(
                    ServerBehaviorScheduler.trigger(quiet, EyeBehavior.BLINK, 1L),
                    Component.literal("growOnShear=false suppresses the shearing grow"));

            ServerConfig.GROW_ON_SHEAR.set(true);
            shear(player, bulging);
            helper.assertTrue(
                    bulging.isSheared(), Component.literal("the shears sheared the second sheep"));
            helper.assertTrue(
                    !ServerBehaviorScheduler.trigger(bulging, EyeBehavior.BLINK, 2L),
                    Component.literal("shearing a sheep plays grow"));
        } finally {
            ServerBehaviorScheduler.clear();
            ServerConfig.AMBIENT_BEHAVIORS.set(ambient);
            ServerConfig.GROW_ON_SHEAR.set(onShear);
            player.setItemInHand(InteractionHand.MAIN_HAND, held);
        }
        helper.succeed();
    }

    /**
     * Puts {@code sleeper} to bed in a red bed whose head is at {@code relativeHead}, with its foot
     * one block south; vanilla sleep requires a bed, and lying down moves the sleeper onto it.
     */
    private static void sleepInBed(
            GameTestHelper helper, LivingEntity sleeper, BlockPos relativeHead) {
        BlockPos head = helper.absolutePos(relativeHead);
        BlockState bed = Blocks.BED.pick(DyeColor.RED).defaultBlockState();
        helper.getLevel()
                .setBlock(
                        head.south(),
                        bed.setValue(BedBlock.FACING, Direction.NORTH)
                                .setValue(BedBlock.PART, BedPart.FOOT),
                        Block.UPDATE_CLIENTS);
        helper.getLevel()
                .setBlock(
                        head,
                        bed.setValue(BedBlock.FACING, Direction.NORTH)
                                .setValue(BedBlock.PART, BedPart.HEAD),
                        Block.UPDATE_CLIENTS);
        helper.assertTrue(
                sleeper.startSleeping(head),
                Component.literal("the sleeper falls asleep in its bed"));
    }

    /**
     * A sleeping mob plays nothing: the admin trigger, heal, trade, affection, and ambient rolls
     * are all dropped until it wakes. In game: as an operator at night, look at a sleeping eyed
     * villager and run {@code /sg admin behavior swirl}; it reports the behavior dropped. Hit the
     * villager to wake it and run the command again, and it plays.
     * @param player the loader's fake player that performs the test's actions
     * @param helper the GameTest helper for the test structure
     */
    public static void sleepingMobPlaysNoBehaviors(GameTestHelper helper, ServerPlayer player) {
        boolean ambient = ServerConfig.AMBIENT_BEHAVIORS.get();
        int ambientMin = ServerConfig.AMBIENT_MIN_TICKS.get();
        int ambientMax = ServerConfig.AMBIENT_MAX_TICKS.get();
        boolean onHeal = ServerConfig.SWIRL_ON_HEAL.get();
        boolean onTrade = ServerConfig.SWIRL_ON_TRADE.get();
        boolean onAffection = ServerConfig.LOVE_ON_AFFECTION.get();
        Runnable restore =
                () -> {
                    ServerBehaviorScheduler.clear();
                    ServerConfig.AMBIENT_BEHAVIORS.set(ambient);
                    ServerConfig.AMBIENT_MIN_TICKS.set(ambientMin);
                    ServerConfig.AMBIENT_MAX_TICKS.set(ambientMax);
                    ServerConfig.SWIRL_ON_HEAL.set(onHeal);
                    ServerConfig.SWIRL_ON_TRADE.set(onTrade);
                    ServerConfig.LOVE_ON_AFFECTION.set(onAffection);
                };
        ServerBehaviorScheduler.clear();
        try {
            // Ambient on with a one-tick cooldown, so every tick in between tries an ambient roll.
            ServerConfig.AMBIENT_BEHAVIORS.set(true);
            ServerConfig.AMBIENT_MIN_TICKS.set(ServerConfig.TICKS_MIN);
            ServerConfig.AMBIENT_MAX_TICKS.set(ServerConfig.TICKS_MIN);
            ServerConfig.SWIRL_ON_HEAL.set(true);
            ServerConfig.SWIRL_ON_TRADE.set(true);
            ServerConfig.LOVE_ON_AFFECTION.set(true);
            Villager villager =
                    eyedTrackedMob(helper, player, EntityTypes.VILLAGER, new BlockPos(2, 2, 2));
            sleepInBed(helper, villager, new BlockPos(2, 2, 2));

            helper.assertTrue(
                    !ServerBehaviorScheduler.trigger(villager, EyeBehavior.STARE, 1L),
                    Component.literal("a trigger on a sleeping mob is dropped"));
            villager.setHealth(1F);
            villager.heal(1F);
            trade(player, villager);
            helper.getLevel().broadcastEntityEvent(villager, EntityEvent.LOVE_HEARTS);
            after(
                    helper,
                    5,
                    restore,
                    () -> {
                        // Ambient off before waking, so the next roll can't occupy the mob before
                        // the probe.
                        ServerConfig.AMBIENT_BEHAVIORS.set(false);
                        villager.stopSleeping();
                        helper.assertTrue(
                                ServerBehaviorScheduler.trigger(villager, EyeBehavior.BLINK, 2L),
                                Component.literal(
                                        "no heal, trade, affection, or ambient behavior started while the mob slept"));
                        restore.run();
                        helper.succeed();
                    });
        } catch (RuntimeException | Error failure) {
            restore.run();
            throw failure;
        }
    }

    /**
     * A sleeping villager's eyelids close to a slit over its full-size eyes, stay closed until it
     * wakes, and open back out of sight; a tracker built for an already-sleeping villager starts
     * with them closed, and no behavior starts on the client while it sleeps. Drives the
     * client-side {@link GooglyTracker} directly against a server villager, since the lids are
     * derived from vanilla's synced sleep state rather than sent. In game: at night, watch an eyed
     * villager go to bed; tan lids slide in over each eye from above and below, leaving a slit
     * across the middle, stay that way until it wakes, then slide back out and vanish.
     * @param helper the GameTest helper for the test structure
     */
    public static void sleepingVillagerClosesLids(GameTestHelper helper) {
        Villager villager = helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, new BlockPos(2, 2, 2));
        Identifier type = BuiltInRegistries.ENTITY_TYPE.getKey(villager.getType());
        HeadInfo headInfo =
                ServerEyeConfigs.resolve(
                        type, villager.isBaby(), EyeState.getVariantRoll(villager));
        Objects.requireNonNull(headInfo, "villagers have an eye config");

        GooglyTracker tracker = new GooglyTracker(villager, headInfo, false, ON);
        helper.assertTrue(allLid(tracker, 0F), Component.literal("an awake villager has no lids"));

        sleepInBed(helper, villager, new BlockPos(2, 2, 2));
        tracker.update(ON);
        helper.assertTrue(
                !allLid(tracker, 0F) && !allLid(tracker, GooglyTracker.SLEEP_LID_COVERAGE),
                Component.literal(
                        "falling asleep slides the lids closed rather than snapping them shut"));
        stepTracker(tracker, GooglyTracker.SLEEP_LID_EASE_TICKS);
        helper.assertTrue(
                allLid(tracker, GooglyTracker.SLEEP_LID_COVERAGE),
                Component.literal("a sleeping villager's lids are closed"));
        helper.assertTrue(
                allSquash(tracker, 1F),
                Component.literal("a sleeping villager's eyes keep their shape under the lids"));
        helper.assertTrue(
                !receivedBehaviorPlays(villager, headInfo),
                Component.literal("no behavior starts on the client while the mob sleeps"));

        GooglyTracker joined = new GooglyTracker(villager, headInfo, false, ON);
        helper.assertTrue(
                allLid(joined, GooglyTracker.SLEEP_LID_COVERAGE)
                        && allPrevLid(joined, GooglyTracker.SLEEP_LID_COVERAGE),
                Component.literal(
                        "a tracker built for an already-sleeping villager starts with its lids closed"));

        villager.stopSleeping();
        stepTracker(tracker, GooglyTracker.SLEEP_LID_EASE_TICKS + 1);
        helper.assertTrue(
                allLid(tracker, 0F),
                Component.literal("waking slides the lids back open out of sight"));
        helper.succeed();
    }

    /** Ticks {@code goat} and its tracker together, so its lowered head moves. */
    private static void stepGoat(Goat goat, GooglyTracker tracker, int ticks) {
        stepGoat(goat, tracker, ticks, ON);
    }

    private static void stepGoat(
            Goat goat, GooglyTracker tracker, int ticks, BehaviorSettings settings) {
        for (int t = 0; t < ticks; t++) {
            goat.tick();
            stepOnce(tracker, settings);
        }
    }

    private static void stepTracker(GooglyTracker tracker, int ticks) {
        stepTracker(tracker, ticks, ON);
    }

    private static void stepTracker(GooglyTracker tracker, int ticks, BehaviorSettings settings) {
        for (int i = 0; i < ticks; i++) {
            stepOnce(tracker, settings);
        }
    }

    /**
     * Install {@code behavior} on a standalone tracker, which {@link #stepOnce} then ages as the
     * runtime would.
     */
    private static void play(GooglyTracker tracker, EyeBehavior behavior, int duration) {
        tracker.active = BehaviorInstance.start(behavior, tracker.helper, duration, 1L);
    }

    /**
     * Whether a behavior the server sent for {@code living} plays on the tracker the client draws
     * it with. Leaves no client state behind.
     */
    private static boolean receivedBehaviorPlays(LivingEntity living, HeadInfo headInfo) {
        try {
            ClientEyeRuntime.setBehavior(living, EyeBehavior.BLINK, 1L, 0);
            return ClientEyeRuntime.get(living, headInfo).active != null;
        } finally {
            ClientEyeRuntime.onEntityRemoved(living);
        }
    }

    /**
     * One client tick of a standalone tracker: age its behavior as the runtime's clock does, then
     * step it.
     */
    private static void stepOnce(GooglyTracker tracker, BehaviorSettings settings) {
        if (tracker.active != null && ++tracker.active.age >= tracker.active.duration) {
            tracker.active = null;
        }
        tracker.update(settings);
    }

    /**
     * A swelling creeper's pupils keep rattling around its eyes, and settle again once it shrinks
     * back; at rest they hang still. Drives the client-side {@link GooglyTracker} directly against
     * a server creeper ticked by hand, since the agitation is derived from vanilla's synced swell
     * rather than sent; the swell is reversed well before the fuse runs out. The fixture floats
     * motionless, uses seeded pupil noise, and discards settling ticks before measuring either calm
     * window. In game: walk up to an eyed creeper until it hisses, then back away; its pupils fly
     * around frantically while it swells and drop back to rest after it shrinks.
     * @param helper the GameTest helper for the test structure
     */
    public static void swellingCreeperRattles(GameTestHelper helper) {
        Creeper creeper = helper.spawnWithNoFreeWill(EntityTypes.CREEPER, new BlockPos(2, 2, 2));
        creeper.setNoGravity(true);
        creeper.setDeltaMovement(Vec3.ZERO);
        Identifier type = BuiltInRegistries.ENTITY_TYPE.getKey(creeper.getType());
        HeadInfo headInfo =
                ServerEyeConfigs.resolve(type, creeper.isBaby(), EyeState.getVariantRoll(creeper));
        helper.assertTrue(
                headInfo != null && headInfo.hasConfig(),
                Component.literal("creepers have usable eye geometry"));

        GooglyTracker tracker = new GooglyTracker(creeper, headInfo, false, ON);
        tracker.rand.setSeed(CREEPER_RATTLE_SEED);
        meanPupilStep(creeper, tracker, CALM_SETTLE_TICKS);
        float calmStep = meanPupilStep(creeper, tracker, CALM_WINDOW_TICKS);
        helper.assertTrue(
                calmStep < CALM_PUPIL_STEP,
                Component.literal(
                        "a calm creeper's mean pupil step must be below "
                                + CALM_PUPIL_STEP
                                + ", got "
                                + calmStep));

        creeper.setSwellDir(1);
        meanPupilStep(creeper, tracker, SWELL_RAMP_TICKS);
        float swellingStep = meanPupilStep(creeper, tracker, SWELL_WINDOW_TICKS);
        helper.assertTrue(
                swellingStep > AGITATED_PUPIL_STEP,
                Component.literal(
                        "a swelling creeper's mean pupil step must exceed "
                                + AGITATED_PUPIL_STEP
                                + ", got "
                                + swellingStep));

        creeper.setSwellDir(-1);
        meanPupilStep(creeper, tracker, CALM_SETTLE_TICKS);
        float settledStep = meanPupilStep(creeper, tracker, CALM_WINDOW_TICKS);
        helper.assertTrue(
                settledStep < CALM_PUPIL_STEP,
                Component.literal(
                        "a settled creeper's mean pupil step must be below "
                                + CALM_PUPIL_STEP
                                + ", got "
                                + settledStep));
        helper.succeed();
    }

    /**
     * Each ongoing behavior stays neutral while its server switch is off, and a sleeping mob still
     * plays no expression with its squint off. Drives the client-side {@link GooglyTracker}
     * directly with settings that switch one behavior off at a time, against the same vanilla
     * states the "on" tests use. In game, with each key set to {@code false} in {@code
     * somegoogly-server.toml}: with {@code squintOnSleep}, a sleeping eyed villager shows no lids
     * and a sleeping player with a Slimy Eye keeps their eyes open; with {@code squintOnRam}, a
     * charging eyed goat keeps its eyes open; with {@code winkOnAim}, an eyed skeleton drawing its
     * bow keeps both eyes open; with {@code rattleOnSwell}, a hissing eyed creeper's pupils hang
     * still; with {@code pulseWhenCreepy}, a screaming eyed enderman's pupils hold their size; with
     * {@code angryEyes}, an eyed zombie chasing you keeps its pupil color.
     * @param helper the GameTest helper for the test structure
     */
    public static void switchedOffOngoingBehaviorsStayNeutral(GameTestHelper helper) {
        Villager villager = helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, new BlockPos(1, 2, 1));
        BehaviorSettings noSleep = without(OngoingBehavior.SLEEP_SQUINT);
        GooglyTracker villagerTracker =
                new GooglyTracker(villager, headInfo(villager), false, noSleep);
        sleepInBed(helper, villager, new BlockPos(1, 2, 1));
        stepTracker(villagerTracker, GooglyTracker.SLEEP_LID_EASE_TICKS + 1, noSleep);
        helper.assertTrue(
                allLid(villagerTracker, 0F) && allSquash(villagerTracker, 1F),
                Component.literal("squintOnSleep=false: a sleeping villager shows no lids"));
        helper.assertTrue(
                !receivedBehaviorPlays(villager, headInfo(villager)),
                Component.literal("squintOnSleep=false: a sleeping mob still starts no behavior"));

        Player sleeper = helper.makeMockPlayer(GameType.SURVIVAL);
        GooglyTracker sleeperTracker = new GooglyTracker(sleeper, headInfo(sleeper), false, ON);
        sleepInBed(helper, sleeper, new BlockPos(3, 2, 1));
        stepTracker(sleeperTracker, GooglyTracker.SLEEP_EASE_TICKS + 1);
        helper.assertTrue(
                allSquash(sleeperTracker, GooglyTracker.SLEEP_SQUASH_Y),
                Component.literal("a sleeping player squints"));
        stepTracker(sleeperTracker, GooglyTracker.SLEEP_EASE_TICKS + 1, noSleep);
        helper.assertTrue(
                allSquash(sleeperTracker, 1F),
                Component.literal("squintOnSleep=false: a sleeping player's eyes open"));

        Goat goat = helper.spawnWithNoFreeWill(EntityTypes.GOAT, new BlockPos(3, 2, 1));
        BehaviorSettings noRam = without(OngoingBehavior.RAM_SQUINT);
        GooglyTracker goatTracker = new GooglyTracker(goat, headInfo(goat), false, noRam);
        goat.handleEntityEvent(EntityEvent.START_RAM);
        stepGoat(goat, goatTracker, GooglyTracker.SLEEP_EASE_TICKS + 1, noRam);
        helper.assertTrue(
                allSquash(goatTracker, 1F),
                Component.literal("squintOnRam=false: a ramming goat's eyes stay open"));

        Skeleton skeleton =
                armed(
                        helper,
                        EntityTypes.SKELETON,
                        new ItemStack(Items.BOW),
                        false,
                        new BlockPos(1, 2, 3));
        BehaviorSettings noAim = without(OngoingBehavior.AIM_WINK);
        GooglyTracker skeletonTracker =
                new GooglyTracker(skeleton, headInfo(skeleton), false, noAim);
        skeleton.startUsingItem(InteractionHand.MAIN_HAND);
        stepTracker(skeletonTracker, GooglyTracker.AIM_EASE_TICKS + 1, noAim);
        helper.assertTrue(
                allSquash(skeletonTracker, 1F),
                Component.literal("winkOnAim=false: an aiming skeleton keeps both eyes open"));

        Creeper creeper = helper.spawnWithNoFreeWill(EntityTypes.CREEPER, new BlockPos(3, 2, 3));
        BehaviorSettings noRattle = without(OngoingBehavior.SWELL_RATTLE);
        GooglyTracker creeperTracker =
                new GooglyTracker(creeper, headInfo(creeper), false, noRattle);
        meanPupilStep(creeper, creeperTracker, CALM_SETTLE_TICKS, noRattle);
        creeper.setSwellDir(1);
        meanPupilStep(creeper, creeperTracker, SWELL_RAMP_TICKS, noRattle);
        helper.assertTrue(
                meanPupilStep(creeper, creeperTracker, SWELL_WINDOW_TICKS, noRattle)
                        < CALM_PUPIL_STEP,
                Component.literal("rattleOnSwell=false: a swelling creeper's pupils hang still"));
        creeper.setSwellDir(-1);

        Enderman enderman = helper.spawnWithNoFreeWill(EntityTypes.ENDERMAN, new BlockPos(2, 2, 2));
        Cow cow = helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(2, 2, 3));
        BehaviorSettings noPulse = without(OngoingBehavior.CREEPY_PULSE);
        GooglyTracker enderTracker =
                new GooglyTracker(enderman, headInfo(enderman), false, noPulse);
        enderman.setTarget(cow);
        float[] range = irisScaleRange(enderTracker, PULSE_SAMPLE_TICKS, noPulse);
        helper.assertTrue(
                range[0] >= 1F - TINT_TOLERANCE && range[1] <= 1F + TINT_TOLERANCE,
                Component.literal(
                        "pulseWhenCreepy=false: a creepy enderman's pupils hold their size"));
        enderman.setTarget(null);

        Zombie zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(2, 2, 1));
        BehaviorSettings noAnger = without(OngoingBehavior.ANGER);
        GooglyTracker zombieTracker = new GooglyTracker(zombie, headInfo(zombie), true, noAnger);
        helper.assertTrue(
                allIrisTint(zombieTracker, 0F),
                Component.literal("angryEyes=false: a mob reported angry starts calm"));
        zombie.setAggressive(true);
        stepTracker(zombieTracker, GooglyTracker.ANGER_EASE_TICKS + 1, noAnger);
        helper.assertTrue(
                allIrisTint(zombieTracker, 0F),
                Component.literal("angryEyes=false: an attacking mob keeps its pupil color"));
        helper.succeed();
    }

    /**
     * Whether head 0 is aim-squinting: the eye farthest to the mob's left ({@code left}) or right
     * is fully squinted for aiming, and every other eye is open. Eye positions are in head model
     * space, where +X is the mob's right.
     */
    private static boolean winking(GooglyTracker tracker, boolean left) {
        GooglyTracker.EyeInfo[] head = tracker.eyes[0];
        int closed = 0;
        for (int i = 1; i < head.length; i++) {
            double x = tracker.helper.placementAt(0, i).position().x;
            double closedX = tracker.helper.placementAt(0, closed).position().x;
            if (left ? x < closedX : x > closedX) {
                closed = i;
            }
        }
        for (int i = 0; i < head.length; i++) {
            float expected = i == closed ? GooglyTracker.AIM_SQUASH_Y : 1F;
            if (Math.abs(head[i].squashY - expected) > SQUASH_TOLERANCE) {
                return false;
            }
        }
        return true;
    }

    /** The default settings with {@code off} switched off. */
    private static BehaviorSettings without(OngoingBehavior off) {
        EnumSet<OngoingBehavior> on = EnumSet.noneOf(OngoingBehavior.class);
        on.addAll(ON.ongoing());
        on.remove(off);
        return new BehaviorSettings(
                ON.ambient(),
                ON.minTicks(),
                ON.maxTicks(),
                ON.pool(),
                ON.growOnHitPercent(),
                ON.swirlOnHeal(),
                ON.swirlHealCooldownTicks(),
                on);
    }

    /**
     * A completed trade swirls the villager's eyes through the loader's trade hook. In game: with
     * {@code swirlOnTrade = true}, trade with an eyed villager; its eyes swirl as you take the
     * item.
     * @param helper the GameTest helper for the test structure
     * @param player the loader's fake player that performs the test's actions
     */
    public static void completedTradeSwirlsEyes(GameTestHelper helper, ServerPlayer player) {
        boolean ambient = ServerConfig.AMBIENT_BEHAVIORS.get();
        boolean onTrade = ServerConfig.SWIRL_ON_TRADE.get();
        ServerBehaviorScheduler.clear();
        try {
            ServerConfig.AMBIENT_BEHAVIORS.set(false);
            ServerConfig.SWIRL_ON_TRADE.set(true);
            Villager villager =
                    helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, new BlockPos(2, 2, 2));
            EyeState.setHasEyes(villager, true);
            ServerBehaviorScheduler.onStartTracking(villager, player);
            trade(player, villager);
            helper.assertTrue(
                    !ServerBehaviorScheduler.trigger(villager, EyeBehavior.BLINK, 1L),
                    Component.literal("the completed trade starts a swirl"));
        } finally {
            ServerBehaviorScheduler.clear();
            ServerConfig.AMBIENT_BEHAVIORS.set(ambient);
            ServerConfig.SWIRL_ON_TRADE.set(onTrade);
        }
        helper.succeed();
    }

    /**
     * A player's real hit bulges the eyes of a mob or of another player. In game: with {@code
     * growOnHitPercent = 100}, hit an eyed cow, then an eyed player on a server with PvP on; both
     * sets of eyes grow.
     * @param attacker the loader's fake player that lands the hit
     * @param helper the GameTest helper for the test structure
     */
    public static void playerHitBulgesEyes(GameTestHelper helper, ServerPlayer attacker) {
        boolean ambient = ServerConfig.AMBIENT_BEHAVIORS.get();
        int growPercent = ServerConfig.GROW_ON_HIT_PERCENT.get();
        ServerBehaviorScheduler.clear();
        try {
            ServerConfig.AMBIENT_BEHAVIORS.set(false);
            ServerConfig.GROW_ON_HIT_PERCENT.set(100);
            Cow cow = helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(2, 2, 2));
            Player victim = helper.makeMockPlayer(GameType.SURVIVAL);
            for (LivingEntity target : List.of(cow, victim)) {
                EyeState.setHasEyes(target, true);
                ServerBehaviorScheduler.onStartTracking(target, attacker);
                helper.assertTrue(
                        target.hurtServer(
                                helper.getLevel(),
                                helper.getLevel().damageSources().playerAttack(attacker),
                                1F),
                        Component.literal("the hit lands"));
                helper.assertTrue(
                        !ServerBehaviorScheduler.trigger(target, EyeBehavior.BLINK, 1L),
                        Component.literal(
                                "the hit starts the grow, so another behavior can't start"));
            }
        } finally {
            ServerBehaviorScheduler.clear();
            ServerConfig.AMBIENT_BEHAVIORS.set(ambient);
            ServerConfig.GROW_ON_HIT_PERCENT.set(growPercent);
        }
        helper.succeed();
    }

    /**
     * A heal that restores nothing plays no swirl and doesn't spend the cooldown. In game: with
     * {@code swirlOnHeal} on, splash an uninjured eyed cow with Instant Health; its eyes don't
     * swirl. Hurt it and splash it again; they do.
     * @param helper the GameTest helper for the test structure
     * @param player the loader's fake player that performs the test's actions
     */
    public static void healAtFullHealthPlaysNoSwirl(GameTestHelper helper, ServerPlayer player) {
        boolean ambient = ServerConfig.AMBIENT_BEHAVIORS.get();
        boolean onHeal = ServerConfig.SWIRL_ON_HEAL.get();
        Runnable restore =
                () -> {
                    ServerBehaviorScheduler.clear();
                    ServerConfig.AMBIENT_BEHAVIORS.set(ambient);
                    ServerConfig.SWIRL_ON_HEAL.set(onHeal);
                };
        ServerBehaviorScheduler.clear();
        try {
            ServerConfig.AMBIENT_BEHAVIORS.set(false);
            ServerConfig.SWIRL_ON_HEAL.set(true);
            Cow cow = helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(2, 2, 2));
            EyeState.setHasEyes(cow, true);
            ServerBehaviorScheduler.onStartTracking(cow, player);

            cow.heal(1F);
            helper.assertTrue(
                    ServerBehaviorScheduler.trigger(cow, EyeBehavior.BLINK, 1L),
                    Component.literal("a heal at full health starts nothing"));
            after(
                    helper,
                    EyeBehavior.BLINK.defaultDuration(),
                    restore,
                    () -> {
                        cow.setHealth(1F);
                        cow.heal(1F);
                        helper.assertTrue(
                                !ServerBehaviorScheduler.trigger(cow, EyeBehavior.BLINK, 2L),
                                Component.literal(
                                        "a heal of a hurt mob swirls, so the one at full health left its cooldown unspent"));
                        restore.run();
                        helper.succeed();
                    });
        } catch (RuntimeException | Error failure) {
            restore.run();
            throw failure;
        }
    }
}
