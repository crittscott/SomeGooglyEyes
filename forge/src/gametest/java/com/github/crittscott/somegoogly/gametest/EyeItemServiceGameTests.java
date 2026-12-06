package com.github.crittscott.somegoogly.gametest;

import com.github.crittscott.somegoogly.SomeGooglyCommon;
import com.github.crittscott.somegoogly.eye.state.EyeState;
import com.github.crittscott.somegoogly.item.EyeItemService;
import com.github.crittscott.somegoogly.registry.ModContent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.gametest.GameTestHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Forge GameTest entry points for {@link EyeItemServiceGameTestsLogic}; see that class for the
 * actual assertions.
 */
@GameTestHolder(SomeGooglyCommon.MOD_ID)
public final class EyeItemServiceGameTests {

    private static final String TEMPLATE = "somegoogly:empty";

    private EyeItemServiceGameTests() {}

    /**
     * Right-click an eyed, configured mob with Optometrist shears: one eye drops, eyes clear, one
     * durability.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void optometristInteractHarvestsEyesForOneDurability(GameTestHelper helper) {
        EyeItemServiceGameTestsLogic.optometristInteractHarvestsEyesForOneDurability(
                helper, SomeGooglyGameTests.survivalPlayer(helper));
    }

    /**
     * Every non-qualifying right-click passes to the vanilla interaction and spends nothing.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void optometristInteractPassesWhenNotApplicable(GameTestHelper helper) {
        EyeItemServiceGameTestsLogic.optometristInteractPassesWhenNotApplicable(
                helper, SomeGooglyGameTests.survivalPlayer(helper));
    }

    /**
     * Loot that rolls enchantments by level with treasure allowed, as fishing treasure and End City
     * chests do, can put Optometrist on shears or a book but on nothing else.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void optometristRollsOnlyOntoShearsAndBooks(GameTestHelper helper) {
        EyeItemServiceGameTestsLogic.optometristRollsOnlyOntoShearsAndBooks(helper);
    }

    /**
     * Sneak + shears on air removes your own eyes for one durability, whether or not the shears
     * carry Optometrist; a non-sneaking use, or a sneaking one aimed at a mob or a block (which a
     * click on that target that passed also brings here), is left to the vanilla item.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void selfRemoveWithShearsDropsAnEyeAndCostsDurability(GameTestHelper helper) {
        EyeItemServiceGameTestsLogic.selfRemoveWithShearsDropsAnEyeAndCostsDurability(
                helper, SomeGooglyGameTests.survivalPlayer(helper));
    }

    /**
     * Eyes go on or come off another player only where you could hurt them.
     *
     * @param helper the game-test helper
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void anotherPlayersEyesFollowThePvpRules(GameTestHelper helper) {
        EyeItemServiceGameTestsLogic.anotherPlayersEyesFollowThePvpRules(helper);
    }

    /**
     * Shears that break on a harvest are reported as destroyed. In game: with a mod that refills a
     * broken tool from your inventory, harvest an eyed cow with Optometrist shears on their last
     * durability; the mod refills your hand as it would after vanilla shearing.
     *
     * @param helper the GameTest helper for the test structure
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void harvestBreakingShearsReportsThem(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        // Creative skips durability.
        player.setGameMode(GameType.SURVIVAL);
        Cow cow = helper.spawnWithNoFreeWill(EntityType.COW, new BlockPos(2, 2, 2));
        EyeState.setHasEyes(cow, true);
        ItemStack shears = optometristShears(helper);
        shears.setDamageValue(shears.getMaxDamage() - 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, shears);

        List<PlayerDestroyItemEvent> reports = new ArrayList<>();
        Consumer<PlayerDestroyItemEvent> listener = reports::add;
        MinecraftForge.EVENT_BUS.addListener(
                EventPriority.NORMAL, false, PlayerDestroyItemEvent.class, listener);
        try {
            EyeItemService.interact(player, helper.getLevel(), InteractionHand.MAIN_HAND, cow);
        } finally {
            MinecraftForge.EVENT_BUS.unregister(listener);
        }

        helper.assertTrue(shears.isEmpty(), "the last durability breaks the shears");
        helper.assertTrue(
                reports.size() == 1, "the broken shears are reported once, got " + reports.size());
        helper.succeed();
    }

    /**
     * Optometrist shears act on an armor stand's eyes before the stand can take them into its hand.
     * In game: give an armor stand with arms eyes using a Slimy Eye, and right-click it with
     * Optometrist shears; its eyes come off and the shears stay in your hand.
     *
     * @param helper the GameTest helper for the test structure
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void optometristActsOnArmorStandBeforeItTakesTheShears(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        ArmorStand stand = helper.spawn(EntityType.ARMOR_STAND, new BlockPos(2, 2, 2));
        player.setItemInHand(InteractionHand.MAIN_HAND, optometristShears(helper));
        EyeState.setHasEyes(stand, true);

        PlayerInteractEvent.EntityInteractSpecific event =
                new PlayerInteractEvent.EntityInteractSpecific(
                        player, InteractionHand.MAIN_HAND, stand, Vec3.ZERO);
        MinecraftForge.EVENT_BUS.post(event);

        helper.assertTrue(
                event.isCanceled(),
                "the harvest should end the click before the stand's own interaction");
        helper.assertTrue(!EyeState.hasEyes(stand), "the stand's eyes should come off");
        helper.succeed();
    }

    /**
     * Using up the last Slimy Eye posts one native destruction event, as a hotbar-refill mod
     * expects. In game, with a mod that refills an emptied hotbar slot, apply your last Slimy Eye
     * to a cow in survival. The slot is refilled.
     *
     * @param helper the GameTest helper for the test structure
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    // Forge 1.21.4 has no FakePlayer; GameTestHelper's mock is the server player these tests can
    // create, so this helper, though marked for removal, is retained for this fixed version.
    @SuppressWarnings("removal")
    public static void usingTheLastSlimyEyeReportsIt(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        // Creative skips consumption.
        player.setGameMode(GameType.SURVIVAL);
        Cow cow = helper.spawnWithNoFreeWill(EntityType.COW, new BlockPos(2, 2, 2));
        EyeState.setHasEyes(cow, false);
        helper.assertTrue(
                EyeItemService.verdictFor(cow) == EyeItemService.Verdict.CAN_HAVE,
                "the bundled cow definition lets a cow take eyes");
        ItemStack eye = new ItemStack(ModContent.SLIMY_EYE.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, eye);

        List<PlayerDestroyItemEvent> reports = new ArrayList<>();
        Consumer<PlayerDestroyItemEvent> listener =
                event -> {
                    if (event.getEntity() == player) {
                        reports.add(event);
                    }
                };
        MinecraftForge.EVENT_BUS.addListener(
                EventPriority.NORMAL, false, PlayerDestroyItemEvent.class, listener);
        try {
            EyeItemService.interact(player, helper.getLevel(), InteractionHand.MAIN_HAND, cow);
        } finally {
            MinecraftForge.EVENT_BUS.unregister(listener);
        }

        helper.assertTrue(
                EyeState.hasEyes(cow) && eye.isEmpty(),
                "the last Slimy Eye is applied and used up");
        helper.assertTrue(
                reports.size() == 1,
                "the used-up Slimy Eye is reported once, got " + reports.size());
        helper.succeed();
    }

    private static ItemStack optometristShears(GameTestHelper helper) {
        ItemStack shears = new ItemStack(Items.SHEARS);
        shears.enchant(
                helper.getLevel()
                        .registryAccess()
                        .lookupOrThrow(Registries.ENCHANTMENT)
                        .getOrThrow(ModContent.OPTOMETRIST),
                1);
        return shears;
    }
}
