package dev.quickhands.gametest;

import static dev.quickhands.gametest.TestSupport.container;
import static dev.quickhands.gametest.TestSupport.done;
import static dev.quickhands.gametest.TestSupport.empty;
import static dev.quickhands.gametest.TestSupport.equal;
import static dev.quickhands.gametest.TestSupport.furnace;
import static dev.quickhands.gametest.TestSupport.player;
import static dev.quickhands.gametest.TestSupport.slot;

import dev.quickhands.QuickHands;
import dev.quickhands.gametest.TestMachine.Layout;
import dev.quickhands.item.Action;
import dev.quickhands.network.Payloads;
import dev.quickhands.network.Touch;
import dev.quickhands.server.ServerSweeps;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

/** The buttons beside a block, as the server sees them. */
final class ButtonTests {
    private static final BlockPos STAND = new BlockPos(3, 1, 3);
    private static final BlockPos FIRST = new BlockPos(2, 1, 5);
    private static final BlockPos SECOND = new BlockPos(3, 1, 5);
    private static final int INPUT = 0;
    private static final int FUEL = 1;
    private static final int RESULT = 2;
    /** The first slot of the backpack, and a slot of the hotbar that is not in the hand. */
    private static final int BACKPACK = 9;
    private static final int HOTBAR = 4;

    private static final Identifier LOOTR_CHEST = Identifier.fromNamespaceAndPath("lootr", "chest");

    private ButtonTests() {
    }

    static boolean lootrIsLoaded() {
        return BuiltInRegistries.BLOCK.containsKey(LOOTR_CHEST);
    }

    private static void press(GameTestHelper helper, ServerPlayer player, Action action, boolean hotbarToo, BlockPos... spots) {
        ServerSweeps.act(player, new Payloads.Act(action,
                Arrays.stream(spots).map(spot -> new Touch(helper.absolutePos(spot), Direction.NORTH)).toList(),
                player.getInventory().getSelectedSlot(), hotbarToo));
    }

    private static void press(GameTestHelper helper, ServerPlayer player, Action action, BlockPos... spots) {
        press(helper, player, action, false, spots);
    }

    private static ServerPlayer survivor(GameTestHelper helper) {
        return player(helper, STAND, GameType.SURVIVAL);
    }

    private static void carry(ServerPlayer player, int slot, Item item, int count) {
        player.getInventory().setItem(slot, new ItemStack(item, count));
    }

    private static void carries(GameTestHelper helper, ServerPlayer player, Item item, int count) {
        equal(helper, player.getInventory().countItem(item), count, item + " carried");
    }

    private static void load(Container furnace) {
        furnace.setItem(INPUT, new ItemStack(Items.RAW_IRON, 5));
        furnace.setItem(FUEL, new ItemStack(Items.COAL, 6));
        furnace.setItem(RESULT, new ItemStack(Items.IRON_INGOT, 7));
    }

    static void addTo(Map<String, Consumer<GameTestHelper>> tests) {
        furnaces(tests);
        storage(tests);
        otherMods(tests);
    }

    private static void furnaces(Map<String, Consumer<GameTestHelper>> tests) {
        tests.put("take_all_empties_furnaces", helper -> {
            Container first = furnace(helper, FIRST);
            Container second = furnace(helper, SECOND);
            load(first);
            load(second);
            ServerPlayer player = survivor(helper);
            press(helper, player, Action.TAKE_ALL, FIRST, SECOND);
            carries(helper, player, Items.RAW_IRON, 10);
            carries(helper, player, Items.COAL, 12);
            carries(helper, player, Items.IRON_INGOT, 14);
            helper.assertTrue(first.isEmpty() && second.isEmpty(), "both furnaces should be empty");
            done(helper, player);
        });
        tests.put("take_output_leaves_the_rest", helper -> {
            Container furnace = furnace(helper, FIRST);
            load(furnace);
            ServerPlayer player = survivor(helper);
            press(helper, player, Action.TAKE_OUTPUT, FIRST);
            carries(helper, player, Items.IRON_INGOT, 7);
            slot(helper, furnace, INPUT, Items.RAW_IRON, 5);
            slot(helper, furnace, FUEL, Items.COAL, 6);
            done(helper, player);
        });
        tests.put("take_input_leaves_the_rest", helper -> {
            Container furnace = furnace(helper, FIRST);
            load(furnace);
            ServerPlayer player = survivor(helper);
            press(helper, player, Action.TAKE_INPUT, FIRST);
            carries(helper, player, Items.RAW_IRON, 5);
            empty(helper, furnace, INPUT);
            slot(helper, furnace, FUEL, Items.COAL, 6);
            slot(helper, furnace, RESULT, Items.IRON_INGOT, 7);
            done(helper, player);
        });
        tests.put("put_all_loads_furnaces", helper -> {
            Container first = furnace(helper, FIRST);
            Container second = furnace(helper, SECOND);
            ServerPlayer player = survivor(helper);
            carry(player, BACKPACK, Items.RAW_IRON, 11);
            carry(player, HOTBAR, Items.COAL, 4);
            carry(player, BACKPACK + 1, Items.IRON_PICKAXE, 1);
            carry(player, BACKPACK + 2, Items.OAK_LOG, 9);
            press(helper, player, Action.PUT_ALL, FIRST, SECOND);
            slot(helper, first, INPUT, Items.RAW_IRON, 6);
            slot(helper, second, INPUT, Items.RAW_IRON, 5);
            slot(helper, first, FUEL, Items.COAL, 2);
            slot(helper, second, FUEL, Items.COAL, 2);
            carries(helper, player, Items.IRON_PICKAXE, 1);
            carries(helper, player, Items.OAK_LOG, 9);
            done(helper, player);
        });
        tests.put("put_input_uses_the_hand_first", helper -> {
            Container furnace = furnace(helper, FIRST);
            ServerPlayer player = survivor(helper);
            carry(player, BACKPACK, Items.RAW_IRON, 11);
            carry(player, player.getInventory().getSelectedSlot(), Items.OAK_LOG, 3);
            press(helper, player, Action.PUT_INPUT, FIRST);
            slot(helper, furnace, INPUT, Items.OAK_LOG, 3);
            empty(helper, furnace, FUEL);
            carries(helper, player, Items.RAW_IRON, 11);
            done(helper, player);
        });
        tests.put("put_input_goes_on_with_the_next_ore", helper -> {
            Container first = furnace(helper, FIRST);
            Container second = furnace(helper, SECOND);
            ServerPlayer player = survivor(helper);
            carry(player, BACKPACK, Items.RAW_IRON, 1);
            carry(player, BACKPACK + 1, Items.RAW_GOLD, 8);
            press(helper, player, Action.PUT_INPUT, FIRST, SECOND);
            slot(helper, first, INPUT, Items.RAW_IRON, 1);
            slot(helper, second, INPUT, Items.RAW_GOLD, 8);
            done(helper, player);
        });
        tests.put("put_fuel_spares_wood", helper -> {
            Container furnace = furnace(helper, FIRST);
            ServerPlayer player = survivor(helper);
            carry(player, BACKPACK, Items.OAK_PLANKS, 20);
            carry(player, BACKPACK + 1, Items.WOODEN_PICKAXE, 1);
            carry(player, BACKPACK + 2, Items.RAW_IRON, 5);
            press(helper, player, Action.PUT_FUEL, FIRST);
            helper.assertTrue(furnace.isEmpty(), "wood and ore should stay with the player");
            carry(player, player.getInventory().getSelectedSlot(), Items.OAK_PLANKS, 6);
            press(helper, player, Action.PUT_FUEL, FIRST);
            slot(helper, furnace, FUEL, Items.OAK_PLANKS, 26);
            empty(helper, furnace, INPUT);
            done(helper, player);
        });
        tests.put("buttons_need_reach_and_the_right_slot", helper -> {
            Container furnace = furnace(helper, FIRST);
            load(furnace);
            ServerPlayer player = survivor(helper);
            BlockPos away = helper.absolutePos(FIRST).offset(0, 0, -12);
            player.setPos(away.getX(), away.getY(), away.getZ());
            press(helper, player, Action.TAKE_ALL, FIRST);
            slot(helper, furnace, RESULT, Items.IRON_INGOT, 7);
            TestSupport.moveTo(helper, player, STAND);
            carry(player, HOTBAR, Items.COAL, 4);
            ServerSweeps.act(player, new Payloads.Act(Action.PUT_FUEL,
                    List.of(new Touch(helper.absolutePos(FIRST), Direction.NORTH)), HOTBAR, false));
            slot(helper, furnace, FUEL, Items.COAL, 6);
            done(helper, player);
        });
    }

    private static void storage(Map<String, Consumer<GameTestHelper>> tests) {
        tests.put("take_all_from_a_chest_stops_when_full", helper -> {
            Container chest = container(helper, FIRST, Blocks.CHEST);
            chest.setItem(3, new ItemStack(Items.DIAMOND, 10));
            chest.setItem(20, new ItemStack(Items.EMERALD, 64));
            chest.setItem(26, new ItemStack(Items.EMERALD, 30));
            ServerPlayer player = survivor(helper);
            for (int slot = 0; slot < 36; slot++) {
                carry(player, slot, Items.DIRT, 64);
            }
            carry(player, 0, Items.DIAMOND, 1);
            carry(player, 12, Items.EMERALD, 60);
            press(helper, player, Action.TAKE_ALL, FIRST);
            carries(helper, player, Items.DIAMOND, 11);
            carries(helper, player, Items.EMERALD, 64);
            equal(helper, chest.countItem(Items.EMERALD), 90, "emeralds left in the chest");
            equal(helper, chest.countItem(Items.DIAMOND), 0, "diamonds left in the chest");
            done(helper, player);
        });
        tests.put("put_all_keeps_the_hotbar", helper -> {
            Container chest = container(helper, FIRST, Blocks.BARREL);
            ServerPlayer player = survivor(helper);
            carry(player, player.getInventory().getSelectedSlot(), Items.COBBLESTONE, 12);
            carry(player, HOTBAR, Items.TORCH, 20);
            carry(player, BACKPACK, Items.COBBLESTONE, 64);
            carry(player, BACKPACK + 5, Items.IRON_SWORD, 1);
            press(helper, player, Action.PUT_ALL, FIRST);
            equal(helper, chest.countItem(Items.COBBLESTONE), 76, "cobblestone in the barrel");
            equal(helper, chest.countItem(Items.IRON_SWORD), 1, "sword in the barrel");
            carries(helper, player, Items.TORCH, 20);
            press(helper, player, Action.PUT_ALL, true, FIRST);
            carries(helper, player, Items.TORCH, 0);
            equal(helper, chest.countItem(Items.TORCH), 20, "torches in the barrel");
            done(helper, player);
        });
        tests.put("put_all_keeps_the_tool_in_the_hand", helper -> {
            Container chest = container(helper, FIRST, Blocks.BARREL);
            ServerPlayer player = survivor(helper);
            carry(player, player.getInventory().getSelectedSlot(), Items.IRON_PICKAXE, 1);
            press(helper, player, Action.PUT_ALL, FIRST);
            helper.assertTrue(chest.isEmpty(), "the pickaxe should stay in the hand");
            done(helper, player);
        });
        tests.put("put_all_fills_the_next_chest", helper -> {
            Container first = container(helper, FIRST, Blocks.HOPPER);
            Container second = container(helper, SECOND, Blocks.BARREL);
            ServerPlayer player = survivor(helper);
            for (int i = 0; i < 7; i++) {
                carry(player, BACKPACK + i, Items.DIRT, 64);
            }
            press(helper, player, Action.PUT_ALL, FIRST, SECOND);
            carries(helper, player, Items.DIRT, 0);
            equal(helper, first.countItem(Items.DIRT) + second.countItem(Items.DIRT), 7 * 64, "dirt in both");
            helper.assertTrue(second.countItem(Items.DIRT) >= 2 * 64, "the barrel should take what the hopper cannot");
            done(helper, player);
        });
        tests.put("take_all_only_from_what_opens", helper -> {
            Container pot = container(helper, FIRST, Blocks.DECORATED_POT);
            pot.setItem(0, new ItemStack(Items.DIAMOND, 5));
            ServerPlayer player = survivor(helper);
            press(helper, player, Action.TAKE_ALL, FIRST);
            carries(helper, player, Items.DIAMOND, 0);
            done(helper, player);
        });
        tests.put("buttons_respect_a_refused_click", helper -> {
            Container chest = container(helper, FIRST, Blocks.CHEST);
            chest.setItem(0, new ItemStack(Items.DIAMOND, 5));
            BlockPos pos = helper.absolutePos(FIRST);
            TransferTests.REFUSED.add(pos);
            ServerPlayer player = survivor(helper);
            press(helper, player, Action.TAKE_ALL, FIRST);
            TransferTests.REFUSED.remove(pos);
            carries(helper, player, Items.DIAMOND, 0);
            done(helper, player);
        });
        tests.put("take_all_from_a_brewing_stand", helper -> {
            Container stand = container(helper, FIRST, Blocks.BREWING_STAND);
            stand.setItem(3, new ItemStack(Items.NETHER_WART, 5));
            stand.setItem(4, new ItemStack(Items.BLAZE_POWDER, 2));
            ServerPlayer player = survivor(helper);
            press(helper, player, Action.TAKE_ALL, FIRST);
            carries(helper, player, Items.NETHER_WART, 5);
            carries(helper, player, Items.BLAZE_POWDER, 2);
            helper.assertTrue(stand.isEmpty(), "the stand should be empty");
            done(helper, player);
        });
    }

    private static void otherMods(Map<String, Consumer<GameTestHelper>> tests) {
        tests.put("take_all_from_a_machine_takes_its_output", helper -> {
            TestMachine machine = MachineTests.machine(helper, FIRST, Layout.OPEN_HANDLER);
            machine.set(0, new ItemStack(Items.RAW_IRON, 4));
            machine.set(2, new ItemStack(Items.IRON_INGOT, 3));
            machine.set(3, new ItemStack(Items.NETHER_STAR, 1));
            ServerPlayer player = survivor(helper);
            press(helper, player, Action.TAKE_ALL, FIRST);
            carries(helper, player, Items.IRON_INGOT, 3);
            carries(helper, player, Items.RAW_IRON, 0);
            carries(helper, player, Items.NETHER_STAR, 0);
            done(helper, player);
        });
        tests.put("put_all_into_a_machine_uses_the_hand", helper -> {
            TestMachine machine = MachineTests.machine(helper, FIRST, Layout.OPEN_HANDLER);
            ServerPlayer player = survivor(helper);
            carry(player, player.getInventory().getSelectedSlot(), Items.RAW_IRON, 4);
            carry(player, BACKPACK, Items.NETHER_STAR, 1);
            press(helper, player, Action.PUT_ALL, FIRST);
            equal(helper, machine.get(0).getCount(), 4, "ore in the machine");
            carries(helper, player, Items.NETHER_STAR, 1);
            done(helper, player);
        });
        tests.put("lootr_gives_each_player_their_own_loot", helper -> {
            if (!lootrIsLoaded()) {
                QuickHands.LOGGER.info("Lootr is not loaded, so there is nothing to test. Run with -Plootr.");
                helper.succeed();
                return;
            }
            Block block = BuiltInRegistries.BLOCK.getValue(LOOTR_CHEST);
            Container chest = container(helper, FIRST, block);
            ((RandomizableContainer) chest).setLootTable(BuiltInLootTables.SIMPLE_DUNGEON);
            ServerPlayer first = survivor(helper);
            ServerPlayer second = survivor(helper);
            press(helper, first, Action.TAKE_ALL, FIRST);
            int firstLoot = carried(first);
            helper.assertTrue(firstLoot > 0, "the first player should have loot");
            press(helper, first, Action.TAKE_ALL, FIRST);
            equal(helper, carried(first), firstLoot, "items after taking twice");
            helper.assertTrue(first.containerMenu == first.inventoryMenu, "no screen should be open");
            press(helper, second, Action.TAKE_ALL, FIRST);
            helper.assertTrue(carried(second) > 0, "the second player should have loot too");
            // Nothing goes in, neither by a button nor by a drag.
            carry(first, first.getInventory().getSelectedSlot(), Items.BEDROCK, 5);
            press(helper, first, Action.PUT_ALL, FIRST);
            ServerSweeps.touch(first, new Payloads.TouchBlocks(List.of(new Touch(helper.absolutePos(FIRST), Direction.NORTH))));
            ServerSweeps.release(first, new Payloads.Release(first.getInventory().getSelectedSlot(), false));
            carries(helper, first, Items.BEDROCK, 5);
            QuickHands.LOGGER.info("Lootr gave {} and {} items", firstLoot, carried(second));
            helper.getLevel().getServer().getPlayerList().remove(second);
            done(helper, first);
        });
    }

    private static int carried(ServerPlayer player) {
        return player.getInventory().getNonEquipmentItems().stream().mapToInt(ItemStack::getCount).sum();
    }
}
