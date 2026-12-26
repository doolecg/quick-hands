package dev.quickhands.gametest;

import static dev.quickhands.gametest.TestSupport.done;
import static dev.quickhands.gametest.TestSupport.equal;
import static dev.quickhands.gametest.TestSupport.named;
import static dev.quickhands.gametest.TestSupport.outputs;
import static dev.quickhands.gametest.TestSupport.player;

import dev.quickhands.QuickHands;
import dev.quickhands.gametest.TestMachine.Layout;
import dev.quickhands.item.ItemPort;
import dev.quickhands.item.ModdedContainerPort;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

/** Machines from other mods, reached through each loader's item transfer API. */
public final class MachineTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);
    public static TestMachine.Factory factory;

    private MachineTests() {
    }

    static TestMachine machine(GameTestHelper helper, BlockPos relative, Layout layout) {
        helper.setBlock(relative, layout.hasMenu() ? TestMachineBlock.instance : TestMachine.BLOCK);
        TestMachine machine = factory.create(helper.absolutePos(relative), layout);
        TestMachineBlock.place(helper.absolutePos(relative), machine, layout);
        if (layout == Layout.MACHINE || layout == Layout.NORTH_ONLY) {
            machine.set(3, new ItemStack(Items.DIRT, 64));
        }
        return machine;
    }

    private static ItemPort port(GameTestHelper helper, Direction face) {
        return port(helper, face, null);
    }

    private static ItemPort port(GameTestHelper helper, Direction face, @Nullable ServerPlayer player) {
        ItemPort port = QuickHands.platform().findHandler(helper.getLevel(), helper.absolutePos(POS), face, player);
        helper.assertTrue(port != null, "the machine was not found");
        return port;
    }

    private static void holds(GameTestHelper helper, TestMachine machine, int slot, Item item, int count) {
        ItemStack stack = machine.get(slot);
        helper.assertTrue(count == 0 ? stack.isEmpty() : stack.is(item) && stack.getCount() == count,
                "slot " + slot + " should hold " + count + " " + item + " but holds " + stack);
    }

    private static Container view(TestMachine machine) {
        return new SimpleContainer(4) {
            @Override
            public ItemStack getItem(int slot) {
                return machine.get(slot);
            }
        };
    }

    static void addTo(Map<String, Consumer<GameTestHelper>> tests) {
        tests.put("machine_coal_goes_to_fuel_slot", helper -> {
            TestMachine machine = machine(helper, POS, Layout.MACHINE);
            equal(helper, port(helper, Direction.UP).insert(new ItemStack(Items.COAL, 5), 5, false), 5, "moved");
            holds(helper, machine, 1, Items.COAL, 5);
            helper.succeed();
        });
        tests.put("food_slot_is_not_a_fuel_slot", helper -> {
            TestMachine machine = machine(helper, POS, Layout.COOKER);
            equal(helper, port(helper, Direction.UP).insert(new ItemStack(Items.COAL, 5), 5, false), 5, "moved");
            holds(helper, machine, 1, Items.COAL, 5);
            helper.succeed();
        });
        tests.put("machine_logs_prefer_fuel_slot", helper -> {
            TestMachine machine = machine(helper, POS, Layout.MACHINE);
            // The input slot already holds logs, and the fuel slot still comes first.
            machine.set(0, new ItemStack(Items.OAK_LOG, 1));
            equal(helper, port(helper, Direction.UP).insert(new ItemStack(Items.OAK_LOG, 4), 4, false), 4, "moved");
            holds(helper, machine, 1, Items.OAK_LOG, 4);
            holds(helper, machine, 0, Items.OAK_LOG, 1);
            // Once there is fuel in it, it is still known as the fuel slot.
            equal(helper, port(helper, Direction.UP).insert(new ItemStack(Items.OAK_LOG, 4), 4, false), 4, "moved again");
            holds(helper, machine, 1, Items.OAK_LOG, 8);
            helper.succeed();
        });
        tests.put("machine_forced_logs_go_to_input", helper -> {
            TestMachine machine = machine(helper, POS, Layout.MACHINE);
            equal(helper, port(helper, Direction.UP).insert(new ItemStack(Items.OAK_LOG, 4), 4, true), 4, "moved");
            holds(helper, machine, 0, Items.OAK_LOG, 4);
            holds(helper, machine, 1, Items.AIR, 0);
            helper.succeed();
        });
        tests.put("machine_iron_goes_to_input", helper -> {
            TestMachine machine = machine(helper, POS, Layout.MACHINE);
            ItemStack iron = named(Items.RAW_IRON, 5, "Special");
            equal(helper, port(helper, Direction.UP).insert(iron, 5, false), 5, "moved");
            holds(helper, machine, 0, Items.RAW_IRON, 5);
            equal(helper, machine.get(0).get(DataComponents.CUSTOM_NAME), iron.get(DataComponents.CUSTOM_NAME), "name");
            equal(helper, iron.getCount(), 5, "the stack passed in");
            helper.succeed();
        });
        tests.put("machine_collects_only_output", helper -> {
            TestMachine machine = machine(helper, POS, Layout.MACHINE);
            ServerPlayer player = player(helper, new BlockPos(4, 1, 4), GameType.SURVIVAL);
            machine.set(0, new ItemStack(Items.RAW_IRON, 64));
            machine.set(1, new ItemStack(Items.COAL, 64));
            machine.set(2, new ItemStack(Items.IRON_INGOT, 64));
            List<ItemStack> taken = outputs(port(helper, Direction.UP), player);
            helper.assertTrue(taken.size() == 1 && taken.getFirst().is(Items.IRON_INGOT)
                    && taken.getFirst().getCount() == 64, "took " + taken);
            holds(helper, machine, 0, Items.RAW_IRON, 64);
            holds(helper, machine, 1, Items.COAL, 64);
            holds(helper, machine, 2, Items.AIR, 0);
            holds(helper, machine, 3, Items.DIRT, 64);
            done(helper, player);
        });
        tests.put("machine_sided_only", helper -> {
            TestMachine machine = machine(helper, POS, Layout.NORTH_ONLY);
            ServerPlayer player = player(helper, new BlockPos(4, 1, 4), GameType.SURVIVAL);
            equal(helper, port(helper, Direction.SOUTH).insert(new ItemStack(Items.COAL, 5), 5, false), 5, "moved");
            holds(helper, machine, 1, Items.COAL, 5);
            machine.set(2, new ItemStack(Items.IRON_INGOT, 3));
            equal(helper, outputs(port(helper, Direction.SOUTH), player).size(), 1, "stacks taken");
            done(helper, player);
        });
        tests.put("machine_full_storage_is_not_output", helper -> {
            TestMachine machine = machine(helper, POS, Layout.STORAGE);
            ServerPlayer player = player(helper, new BlockPos(4, 1, 4), GameType.SURVIVAL);
            machine.set(0, new ItemStack(Items.IRON_INGOT, 64));
            helper.assertTrue(outputs(port(helper, Direction.UP), player).isEmpty(), "storage gave something");
            holds(helper, machine, 0, Items.IRON_INGOT, 64);
            equal(helper, port(helper, Direction.UP).insert(new ItemStack(Items.IRON_INGOT, 5), 5, false), 0, "moved");
            done(helper, player);
        });
        tests.put("storage_with_an_output_side_is_not_output", helper -> {
            TestMachine machine = machine(helper, POS, Layout.BOTTOM_GIVES);
            ServerPlayer player = player(helper, new BlockPos(4, 1, 4), GameType.SURVIVAL);
            machine.set(0, new ItemStack(Items.IRON_INGOT, 64));
            helper.assertTrue(outputs(port(helper, Direction.UP), player).isEmpty(), "storage gave something");
            holds(helper, machine, 0, Items.IRON_INGOT, 64);
            done(helper, player);
        });
        tests.put("machine_output_that_is_also_an_ingredient", helper -> {
            // Slot 3 would take the ingots, and slot 2 is an output all the same.
            TestMachine machine = machine(helper, POS, Layout.MACHINE);
            machine.set(3, ItemStack.EMPTY);
            machine.set(2, new ItemStack(Items.IRON_INGOT, 6));
            ServerPlayer player = player(helper, new BlockPos(4, 1, 4), GameType.SURVIVAL);
            equal(helper, outputs(port(helper, Direction.UP), player).size(), 1, "stacks taken");
            holds(helper, machine, 2, Items.AIR, 0);
            done(helper, player);
        });
        tests.put("menu_decides_what_goes_in", helper -> {
            TestMachine machine = machine(helper, POS, Layout.OPEN_HANDLER);
            ServerPlayer player = player(helper, new BlockPos(4, 1, 4), GameType.SURVIVAL);
            ItemPort port = port(helper, Direction.UP, player);
            equal(helper, port.insert(new ItemStack(Items.DIAMOND, 5), 5, false), 0, "diamonds moved");
            equal(helper, port.insert(new ItemStack(Items.COAL, 5), 5, false), 5, "coal moved");
            holds(helper, machine, 1, Items.COAL, 5);
            equal(helper, port.insert(new ItemStack(Items.OAK_LOG, 5), 5, true), 5, "logs moved");
            holds(helper, machine, 0, Items.OAK_LOG, 5);
            holds(helper, machine, 2, Items.AIR, 0);
            equal(helper, port.insert(new ItemStack(Items.RAW_IRON, 5), 5, false), 0, "iron moved onto logs");
            done(helper, player);
        });
        tests.put("menu_decides_what_comes_out", helper -> {
            TestMachine machine = machine(helper, POS, Layout.OPEN_HANDLER);
            ServerPlayer player = player(helper, new BlockPos(4, 1, 4), GameType.SURVIVAL);
            machine.set(0, new ItemStack(Items.RAW_IRON, 5));
            machine.set(1, new ItemStack(Items.COAL, 5));
            machine.set(2, new ItemStack(Items.IRON_INGOT, 5));
            machine.set(3, new ItemStack(Items.NETHER_STAR));
            List<ItemStack> taken = outputs(port(helper, Direction.UP, player), player);
            helper.assertTrue(taken.size() == 1 && taken.getFirst().is(Items.IRON_INGOT) && taken.getFirst().getCount() == 5, "took " + taken);
            holds(helper, machine, 0, Items.RAW_IRON, 5);
            holds(helper, machine, 1, Items.COAL, 5);
            holds(helper, machine, 2, Items.AIR, 0);
            holds(helper, machine, 3, Items.NETHER_STAR, 1);
            done(helper, player);
        });
        tests.put("closed_machine_is_filled_by_hand", helper -> {
            TestMachine machine = machine(helper, POS, Layout.CLOSED_HANDLER);
            ServerPlayer player = player(helper, new BlockPos(4, 1, 4), GameType.SURVIVAL);
            ItemPort port = port(helper, Direction.UP, player);
            equal(helper, port.insert(new ItemStack(Items.OAK_LOG, 5), 5, false), 5, "logs moved");
            holds(helper, machine, 1, Items.OAK_LOG, 5);
            equal(helper, port.insert(new ItemStack(Items.OAK_LOG, 5), 3, true), 3, "logs moved to the input");
            holds(helper, machine, 0, Items.OAK_LOG, 3);
            equal(helper, port.insert(new ItemStack(Items.OAK_LOG, 64), 64, true), 61, "logs that fit");
            // Only the filter would take these, and it would swallow them.
            equal(helper, port.insert(new ItemStack(Items.DIAMOND, 5), 5, false), 0, "diamonds moved");
            helper.assertTrue(TestMachineBlock.filter(helper.absolutePos(POS)).isEmpty(), "the filter was changed");
            done(helper, player);
        });
        tests.put("closed_machine_is_emptied_by_hand", helper -> {
            TestMachine machine = machine(helper, POS, Layout.CLOSED_HANDLER);
            ServerPlayer player = player(helper, new BlockPos(4, 1, 4), GameType.SURVIVAL);
            machine.set(0, new ItemStack(Items.RAW_IRON, 5));
            machine.set(1, new ItemStack(Items.COAL, 5));
            machine.set(2, named(Items.IRON_INGOT, 5, "Special"));
            TestMachineBlock.filter(helper.absolutePos(POS)).setItem(3, new ItemStack(Items.IRON_INGOT));
            List<ItemStack> taken = outputs(port(helper, Direction.UP, player), player);
            helper.assertTrue(taken.size() == 1 && ItemStack.matches(taken.getFirst(), named(Items.IRON_INGOT, 5, "Special")), "took " + taken);
            holds(helper, machine, 0, Items.RAW_IRON, 5);
            holds(helper, machine, 1, Items.COAL, 5);
            holds(helper, machine, 2, Items.AIR, 0);
            equal(helper, TestMachineBlock.filter(helper.absolutePos(POS)).getItem(3).getCount(), 1, "items in the filter");
            done(helper, player);
        });
        tests.put("upgrade_is_not_taken_by_hand", helper -> {
            TestMachine machine = machine(helper, POS, Layout.OPEN_HANDLER);
            ServerPlayer player = player(helper, new BlockPos(4, 1, 4), GameType.SURVIVAL);
            machine.set(2, new ItemStack(Items.IRON_INGOT, 5));
            machine.set(3, new ItemStack(Items.NETHER_STAR));
            ItemPort port = new ModdedContainerPort(view(machine), helper.getLevel(), helper.absolutePos(POS), player);
            equal(helper, outputs(port, player).size(), 1, "stacks taken");
            holds(helper, machine, 3, Items.NETHER_STAR, 1);
            done(helper, player);
        });
        tests.put("silo_with_a_window_is_storage", helper -> {
            TestMachine machine = machine(helper, POS, Layout.SILO);
            ServerPlayer player = player(helper, new BlockPos(4, 1, 4), GameType.SURVIVAL);
            ItemPort port = port(helper, Direction.UP, player);
            equal(helper, port.insert(new ItemStack(Items.IRON_INGOT, 5), 5, false), 5, "moved");
            holds(helper, machine, 0, Items.IRON_INGOT, 5);
            helper.assertTrue(outputs(port, player).isEmpty(), "storage gave something");
            holds(helper, machine, 0, Items.IRON_INGOT, 5);
            done(helper, player);
        });
        tests.put("container_machine_follows_its_menu", helper -> {
            TestMachine machine = machine(helper, POS, Layout.CLOSED_HANDLER);
            ServerPlayer player = player(helper, new BlockPos(4, 1, 4), GameType.SURVIVAL);
            ItemPort port = new ModdedContainerPort(view(machine), helper.getLevel(), helper.absolutePos(POS), player);
            equal(helper, port.insert(new ItemStack(Items.COAL, 5), 5, false), 5, "coal moved");
            holds(helper, machine, 1, Items.COAL, 5);
            equal(helper, port.insert(new ItemStack(Items.DIAMOND, 5), 5, false), 0, "diamonds moved");
            machine.set(2, new ItemStack(Items.IRON_INGOT, 5));
            equal(helper, outputs(port, player).size(), 1, "stacks taken");
            holds(helper, machine, 1, Items.COAL, 5);
            done(helper, player);
        });
        tests.put("broken_menu_is_ignored", helper -> {
            TestMachine machine = machine(helper, POS, Layout.BROKEN_MENU);
            ServerPlayer player = player(helper, new BlockPos(4, 1, 4), GameType.SURVIVAL);
            ItemPort port = port(helper, Direction.UP, player);
            equal(helper, port.insert(new ItemStack(Items.COAL, 5), 5, false), 5, "moved");
            holds(helper, machine, 1, Items.COAL, 5);
            machine.set(2, new ItemStack(Items.IRON_INGOT, 5));
            equal(helper, outputs(port, player).size(), 1, "stacks taken");
            done(helper, player);
        });
        tests.put("block_without_items_is_no_machine", helper -> {
            helper.setBlock(POS, Blocks.STONE);
            helper.assertTrue(QuickHands.platform().findHandler(helper.getLevel(), helper.absolutePos(POS), Direction.UP, null) == null,
                    "stone was taken for a machine");
            helper.succeed();
        });
    }
}
