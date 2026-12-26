package dev.quickhands.gametest;

import static dev.quickhands.gametest.TestSupport.container;
import static dev.quickhands.gametest.TestSupport.done;
import static dev.quickhands.gametest.TestSupport.equal;
import static dev.quickhands.gametest.TestSupport.furnace;
import static dev.quickhands.gametest.TestSupport.moveTo;
import static dev.quickhands.gametest.TestSupport.named;
import static dev.quickhands.gametest.TestSupport.player;

import dev.quickhands.network.Payloads;
import dev.quickhands.network.Touch;
import dev.quickhands.server.ServerSweeps;
import dev.quickhands.server.Transfers;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.LockCode;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.AABB;

/** Whole sweeps, as the server sees them. */
public final class TransferTests {
    /** Each loader's test glue refuses right-clicks on these, as a claim mod would. */
    public static final Set<BlockPos> REFUSED = ConcurrentHashMap.newKeySet();

    /** Run when a block is right-clicked, as another mod's listener might. */
    public static final Map<BlockPos, Runnable> ON_CLICK = new ConcurrentHashMap<>();

    private static final BlockPos STAND = new BlockPos(3, 1, 3);
    private static final int FUEL = 1;

    private TransferTests() {
    }

    /** Up to eight spots, two rows of four, all within reach of {@link #STAND}. */
    private static BlockPos spot(int index) {
        return new BlockPos(1 + index % 4, 1 + index / 4, 5);
    }

    private static List<AbstractFurnaceBlockEntity> furnaces(GameTestHelper helper, int count) {
        List<AbstractFurnaceBlockEntity> furnaces = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            furnaces.add(furnace(helper, spot(i)));
        }
        return furnaces;
    }

    private static ServerPlayer holding(GameTestHelper helper, Item item, int count) {
        ServerPlayer player = player(helper, STAND, GameType.SURVIVAL);
        player.getInventory().setItem(player.getInventory().getSelectedSlot(), new ItemStack(item, count));
        return player;
    }

    private static List<Touch> touches(GameTestHelper helper, BlockPos... spots) {
        return Arrays.stream(spots).map(spot -> new Touch(helper.absolutePos(spot), Direction.NORTH)).toList();
    }

    private static BlockPos[] spots(int count) {
        BlockPos[] spots = new BlockPos[count];
        Arrays.setAll(spots, TransferTests::spot);
        return spots;
    }

    private static void touch(GameTestHelper helper, ServerPlayer player, BlockPos... spots) {
        ServerSweeps.touch(player, new Payloads.TouchBlocks(touches(helper, spots)));
    }

    private static void release(ServerPlayer player) {
        ServerSweeps.release(player, new Payloads.Release(player.getInventory().getSelectedSlot(), false));
    }

    private static void fuel(GameTestHelper helper, List<? extends Container> furnaces, Integer... expected) {
        equal(helper, furnaces.stream().map(furnace -> furnace.getItem(FUEL).getCount()).toList(), List.of(expected), "fuel");
    }

    private static void input(GameTestHelper helper, List<? extends Container> furnaces, Integer... expected) {
        equal(helper, furnaces.stream().map(furnace -> furnace.getItem(0).getCount()).toList(), List.of(expected), "input");
    }

    private static void inHand(GameTestHelper helper, ServerPlayer player, int expected) {
        equal(helper, player.getMainHandItem().getCount(), expected, "items left in the hand");
    }

    private static int carried(ServerPlayer player, Item item) {
        return player.getInventory().countItem(item);
    }

    private static int onGround(GameTestHelper helper, Item item) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(STAND)).inflate(4)).stream()
                .filter(entity -> entity.getItem().is(item)).mapToInt(entity -> entity.getItem().getCount()).sum();
    }

    static void addTo(Map<String, Consumer<GameTestHelper>> tests) {
        tests.put("split_ten_over_four", helper -> {
            var furnaces = furnaces(helper, 4);
            ServerPlayer player = holding(helper, Items.COAL, 10);
            touch(helper, player, spots(4));
            release(player);
            fuel(helper, furnaces, 3, 3, 2, 2);
            inHand(helper, player, 0);
            done(helper, player);
        });
        tests.put("split_follows_touch_order", helper -> {
            var furnaces = furnaces(helper, 4);
            ServerPlayer player = holding(helper, Items.COAL, 10);
            touch(helper, player, spot(3), spot(2));
            touch(helper, player, spot(1), spot(0), spot(3));
            release(player);
            fuel(helper, furnaces, 2, 2, 3, 3);
            done(helper, player);
        });
        tests.put("split_three_over_five", helper -> {
            var furnaces = furnaces(helper, 5);
            ServerPlayer player = holding(helper, Items.COAL, 3);
            touch(helper, player, spots(5));
            release(player);
            fuel(helper, furnaces, 1, 1, 1, 0, 0);
            done(helper, player);
        });
        tests.put("split_overflow_returns", helper -> {
            var furnaces = furnaces(helper, 3);
            furnaces.getFirst().setItem(0, new ItemStack(Items.RAW_IRON, 63));
            ServerPlayer player = holding(helper, Items.RAW_IRON, 10);
            touch(helper, player, spots(3));
            release(player);
            input(helper, furnaces, 64, 5, 4);
            inHand(helper, player, 0);
            done(helper, player);
        });
        tests.put("split_other_ore_passes_share_on", helper -> {
            var furnaces = furnaces(helper, 3);
            furnaces.get(1).setItem(0, new ItemStack(Items.RAW_GOLD, 1));
            ServerPlayer player = holding(helper, Items.RAW_IRON, 9);
            touch(helper, player, spots(3));
            release(player);
            input(helper, furnaces, 5, 1, 4);
            helper.assertTrue(furnaces.get(1).getItem(0).is(Items.RAW_GOLD), "the gold was replaced");
            done(helper, player);
        });
        tests.put("split_skips_what_cannot_smelt_it", helper -> {
            var furnaces = furnaces(helper, 2);
            Container smoker = container(helper, spot(2), Blocks.SMOKER);
            Container chest = container(helper, spot(3), Blocks.CHEST);
            ServerPlayer player = holding(helper, Items.RAW_IRON, 9);
            touch(helper, player, spots(4));
            release(player);
            input(helper, furnaces, 3, 3);
            equal(helper, smoker.getItem(0).getCount(), 0, "raw iron in the smoker");
            equal(helper, chest.countItem(Items.RAW_IRON), 3, "raw iron in the chest");
            done(helper, player);
        });
        tests.put("split_leftover_stays_in_hand", helper -> {
            var furnaces = furnaces(helper, 1);
            furnaces.getFirst().setItem(0, new ItemStack(Items.RAW_IRON, 60));
            ServerPlayer player = holding(helper, Items.RAW_IRON, 64);
            touch(helper, player, spot(0));
            release(player);
            input(helper, furnaces, 64);
            inHand(helper, player, 60);
            done(helper, player);
        });
        tests.put("split_uses_every_stack_of_the_item", helper -> {
            var furnaces = furnaces(helper, 4);
            ServerPlayer player = holding(helper, Items.COAL, 10);
            int other = (player.getInventory().getSelectedSlot() + 1) % 9;
            player.getInventory().setItem(other, new ItemStack(Items.COAL, 64));
            player.getInventory().setItem(20, new ItemStack(Items.COAL, 64));
            player.getInventory().setItem(21, new ItemStack(Items.CHARCOAL, 64));
            player.getInventory().setItem(22, named(Items.COAL, 5, "Keep"));
            touch(helper, player, spots(4));
            release(player);
            fuel(helper, furnaces, 35, 35, 34, 34);
            equal(helper, carried(player, Items.COAL), 5, "coal left, all of it named");
            equal(helper, carried(player, Items.CHARCOAL), 64, "charcoal left");
            done(helper, player);
        });
        tests.put("split_empties_the_hand_last", helper -> {
            var furnaces = furnaces(helper, 2);
            ServerPlayer player = holding(helper, Items.RAW_IRON, 40);
            int other = (player.getInventory().getSelectedSlot() + 1) % 9;
            player.getInventory().setItem(other, new ItemStack(Items.RAW_IRON, 64));
            player.getInventory().setItem(20, new ItemStack(Items.RAW_IRON, 64));
            touch(helper, player, spots(2));
            release(player);
            input(helper, furnaces, 64, 64);
            inHand(helper, player, 40);
            equal(helper, carried(player, Items.RAW_IRON), 40, "raw iron left");
            done(helper, player);
        });
        tests.put("chest_takes_every_stack_of_the_item", helper -> {
            Container chest = container(helper, spot(0), Blocks.CHEST);
            ServerPlayer player = holding(helper, Items.COBBLESTONE, 64);
            player.getInventory().setItem(20, new ItemStack(Items.COBBLESTONE, 64));
            player.getInventory().setItem(21, new ItemStack(Items.DIRT, 64));
            touch(helper, player, spot(0));
            release(player);
            equal(helper, chest.countItem(Items.COBBLESTONE), 128, "cobblestone in the chest");
            equal(helper, carried(player, Items.DIRT), 64, "dirt left");
            done(helper, player);
        });
        tests.put("forced_logs_go_to_input", helper -> {
            var furnaces = furnaces(helper, 2);
            ServerPlayer player = holding(helper, Items.OAK_LOG, 6);
            touch(helper, player, spots(2));
            ServerSweeps.release(player, new Payloads.Release(player.getInventory().getSelectedSlot(), true));
            input(helper, furnaces, 3, 3);
            fuel(helper, furnaces, 0, 0);
            done(helper, player);
        });
        tests.put("double_chest_counts_once", helper -> {
            var left = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH).setValue(ChestBlock.TYPE, ChestType.LEFT);
            BlockPos first = spot(0);
            BlockPos second = first.relative(ChestBlock.getConnectedDirection(left));
            helper.setBlock(first, left);
            helper.setBlock(second, left.setValue(ChestBlock.TYPE, ChestType.RIGHT));
            var furnace = furnace(helper, spot(3));
            ServerPlayer player = holding(helper, Items.COAL, 10);
            touch(helper, player, first, second, spot(3));
            release(player);
            fuel(helper, List.of(furnace), 5);
            int inChests = ((Container) helper.getLevel().getBlockEntity(helper.absolutePos(first))).countItem(Items.COAL)
                    + ((Container) helper.getLevel().getBlockEntity(helper.absolutePos(second))).countItem(Items.COAL);
            equal(helper, inChests, 5, "coal in the double chest");
            done(helper, player);
        });
        tests.put("machine_and_furnace_share", helper -> {
            TestMachine machine = MachineTests.machine(helper, spot(0), TestMachine.Layout.MACHINE);
            var furnace = furnace(helper, spot(1));
            ServerPlayer player = holding(helper, Items.COAL, 10);
            touch(helper, player, spots(2));
            release(player);
            equal(helper, machine.get(1).getCount(), 5, "fuel in the machine");
            fuel(helper, List.of(furnace), 5);
            done(helper, player);
        });
        tests.put("split_survives_a_broken_machine", helper -> {
            var furnaces = furnaces(helper, 2);
            MachineTests.machine(helper, spot(2), TestMachine.Layout.THROWS);
            var last = furnace(helper, spot(3));
            ServerPlayer player = holding(helper, Items.COAL, 60);
            touch(helper, player, spots(4));
            release(player);
            fuel(helper, List.of(furnaces.get(0), furnaces.get(1), last), 20, 20, 20);
            inHand(helper, player, 0);
            done(helper, player);
        });
        tests.put("collect_survives_a_broken_machine", helper -> {
            TestMachine machine = MachineTests.machine(helper, spot(0), TestMachine.Layout.THROWS);
            machine.set(0, new ItemStack(Items.IRON_INGOT, 7));
            machine.set(1, new ItemStack(Items.IRON_INGOT, 9));
            var furnace = furnace(helper, spot(1));
            furnace.setItem(2, new ItemStack(Items.IRON_INGOT, 4));
            ServerPlayer player = player(helper, STAND, GameType.SURVIVAL);
            var moved = Transfers.collect(player, touches(helper, spots(2)));
            equal(helper, moved.stream().map(Payloads.Moved::count).toList(), List.of(7, 4), "results");
            equal(helper, carried(player, Items.IRON_INGOT), 11, "ingots carried");
            equal(helper, machine.get(0).getCount() + machine.get(1).getCount(), 9, "ingots left in the machine");
            done(helper, player);
        });
        tests.put("block_changed_by_a_click_listener", helper -> {
            var furnaces = furnaces(helper, 3);
            BlockPos first = helper.absolutePos(spot(0));
            ON_CLICK.put(helper.absolutePos(spot(1)), () -> helper.getLevel().setBlockAndUpdate(first, Blocks.AIR.defaultBlockState()));
            ServerPlayer player = holding(helper, Items.COAL, 10);
            touch(helper, player, spots(3));
            release(player);
            fuel(helper, List.of(furnaces.get(1), furnaces.get(2)), 5, 5);
            inHand(helper, player, 0);
            done(helper, player);
        });
        tests.put("replaced_by_another_usable_block", helper -> {
            var furnaces = furnaces(helper, 2);
            ServerPlayer player = holding(helper, Items.COAL, 9);
            touch(helper, player, spots(2));
            Container chest = container(helper, spot(0), Blocks.CHEST);
            release(player);
            equal(helper, chest.countItem(Items.COAL), 0, "coal in the chest that was never touched");
            fuel(helper, List.of(furnaces.get(1)), 9);
            done(helper, player);
        });
        tests.put("burst_after_a_stall", helper -> {
            var furnaces = furnaces(helper, 8);
            ServerPlayer player = holding(helper, Items.COAL, 64);
            // What piles up while the server hangs for two seconds: one message a tick.
            for (int i = 0; i < 40; i++) {
                touch(helper, player, spot(i % 8));
            }
            release(player);
            fuel(helper, furnaces, 8, 8, 8, 8, 8, 8, 8, 8);
            done(helper, player);
        });
        tests.put("brewing_stand_takes_one_bottle_a_slot", helper -> {
            Container stand = container(helper, spot(0), Blocks.BREWING_STAND);
            ServerPlayer player = holding(helper, Items.GLASS_BOTTLE, 64);
            touch(helper, player, spot(0));
            release(player);
            equal(helper, IntStream.range(0, 5).mapToObj(i -> stand.getItem(i).getCount()).toList(), List.of(1, 1, 1, 0, 0), "slots");
            inHand(helper, player, 61);
            done(helper, player);
        });
        tests.put("brewing_stand_blaze_powder_is_fuel_first", helper -> {
            Container empty = container(helper, spot(2), Blocks.BREWING_STAND);
            Container stand = container(helper, spot(0), Blocks.BREWING_STAND);
            stand.setItem(4, new ItemStack(Items.BLAZE_POWDER, 60));
            ServerPlayer player = holding(helper, Items.BLAZE_POWDER, 20);
            touch(helper, player, spot(0), spot(2));
            release(player);
            equal(helper, IntStream.range(0, 5).mapToObj(i -> empty.getItem(i).getCount()).toList(), List.of(0, 0, 0, 0, 10), "empty stand");
            equal(helper, IntStream.range(0, 5).mapToObj(i -> stand.getItem(i).getCount()).toList(), List.of(0, 0, 0, 6, 64), "slots");
            done(helper, player);
        });
        tests.put("brewing_stand_forced_powder_is_ingredient", helper -> {
            Container stand = container(helper, spot(0), Blocks.BREWING_STAND);
            ServerPlayer player = holding(helper, Items.BLAZE_POWDER, 10);
            touch(helper, player, spot(0));
            ServerSweeps.release(player, new Payloads.Release(player.getInventory().getSelectedSlot(), true));
            equal(helper, IntStream.range(0, 5).mapToObj(i -> stand.getItem(i).getCount()).toList(), List.of(0, 0, 0, 10, 0), "slots");
            done(helper, player);
        });
        tests.put("collect_eight", helper -> {
            var furnaces = furnaces(helper, 8);
            furnaces.forEach(furnace -> furnace.setItem(2, new ItemStack(Items.IRON_INGOT, 4)));
            ServerPlayer player = player(helper, STAND, GameType.SURVIVAL);
            var moved = Transfers.collect(player, touches(helper, spots(8)));
            equal(helper, moved.stream().map(Payloads.Moved::count).toList(), List.of(4, 4, 4, 4, 4, 4, 4, 4), "results");
            equal(helper, carried(player, Items.IRON_INGOT), 32, "ingots carried");
            equal(helper, onGround(helper, Items.IRON_INGOT), 0, "ingots on the ground");
            done(helper, player);
        });
        for (GameType gameType : List.of(GameType.SURVIVAL, GameType.CREATIVE)) {
            tests.put("collect_full_inventory_drops_" + gameType.getName(), helper -> {
                furnaces(helper, 2).forEach(furnace -> furnace.setItem(2, new ItemStack(Items.IRON_INGOT, 40)));
                ServerPlayer player = player(helper, STAND, gameType);
                for (int i = 0; i < 36; i++) {
                    player.getInventory().setItem(i, new ItemStack(Items.DIRT, 64));
                }
                // Room for 10 of the 80.
                player.getInventory().setItem(20, new ItemStack(Items.IRON_INGOT, 54));
                ServerSweeps.collect(player, new Payloads.Collect(touches(helper, spots(2))));
                equal(helper, carried(player, Items.IRON_INGOT), 64, "ingots carried");
                equal(helper, onGround(helper, Items.IRON_INGOT), 70, "ingots on the ground");
                done(helper, player);
            });
        }
        tests.put("collect_leaves_storage_alone", helper -> {
            Container chest = container(helper, spot(0), Blocks.CHEST);
            for (int i = 0; i < 27; i++) {
                chest.setItem(i, new ItemStack(Items.DIRT, 64));
            }
            ServerPlayer player = player(helper, STAND, GameType.SURVIVAL);
            helper.assertTrue(Transfers.collect(player, touches(helper, spot(0))).isEmpty(), "a chest was collected from");
            equal(helper, chest.countItem(Items.DIRT), 27 * 64, "dirt in the chest");
            done(helper, player);
        });
        tests.put("out_of_reach_touch_ignored", helper -> {
            BlockPos far = new BlockPos(11, 1, 11);
            var furnace = furnace(helper, far);
            furnace.setItem(2, new ItemStack(Items.IRON_INGOT, 4));
            ServerPlayer player = holding(helper, Items.COAL, 10);
            touch(helper, player, far);
            moveTo(helper, player, new BlockPos(10, 1, 9));
            release(player);
            fuel(helper, List.of(furnace), 0);
            moveTo(helper, player, STAND);
            ServerSweeps.collect(player, new Payloads.Collect(touches(helper, far)));
            equal(helper, furnace.getItem(2).getCount(), 4, "ingots left in the furnace");
            done(helper, player);
        });
        tests.put("walked_away_still_fills", helper -> {
            var furnaces = furnaces(helper, 1);
            ServerPlayer player = holding(helper, Items.COAL, 10);
            touch(helper, player, spot(0));
            moveTo(helper, player, STAND.offset(20, 0, 0));
            release(player);
            fuel(helper, furnaces, 10);
            done(helper, player);
        });
        tests.put("walked_too_far_does_not_fill", helper -> {
            var furnaces = furnaces(helper, 1);
            ServerPlayer player = holding(helper, Items.COAL, 10);
            touch(helper, player, spot(0));
            moveTo(helper, player, STAND.offset(40, 0, 0));
            release(player);
            fuel(helper, furnaces, 0);
            inHand(helper, player, 10);
            done(helper, player);
        });
        tests.put("broken_block_skipped", helper -> {
            var furnaces = furnaces(helper, 3);
            ServerPlayer player = holding(helper, Items.COAL, 9);
            touch(helper, player, spots(3));
            helper.setBlock(spot(1), Blocks.AIR);
            release(player);
            fuel(helper, List.of(furnaces.get(0), furnaces.get(2)), 5, 4);
            done(helper, player);
        });
        tests.put("replaced_block_checked_again", helper -> {
            var furnaces = furnaces(helper, 2);
            ServerPlayer player = holding(helper, Items.COAL, 9);
            touch(helper, player, spots(2));
            helper.setBlock(spot(0), Blocks.STONE);
            release(player);
            fuel(helper, List.of(furnaces.get(1)), 9);
            done(helper, player);
        });
        tests.put("locked_chest_skipped", helper -> {
            Container chest = container(helper, spot(0), Blocks.CHEST);
            ItemStack locked = new ItemStack(Items.CHEST);
            locked.set(DataComponents.LOCK, new LockCode(
                    ItemPredicate.Builder.item().of(BuiltInRegistries.ITEM, Items.TRIPWIRE_HOOK).build()));
            ((BaseContainerBlockEntity) chest).applyComponentsFromItemStack(locked);
            var furnace = furnace(helper, spot(2));
            ServerPlayer player = holding(helper, Items.COAL, 10);
            touch(helper, player, spot(0), spot(2));
            release(player);
            equal(helper, chest.countItem(Items.COAL), 0, "coal in the locked chest");
            fuel(helper, List.of(furnace), 10);
            done(helper, player);
        });
        tests.put("blocked_chest_skipped", helper -> {
            Container chest = container(helper, spot(0), Blocks.CHEST);
            helper.setBlock(spot(0).above(), Blocks.STONE);
            ServerPlayer player = holding(helper, Items.COAL, 10);
            touch(helper, player, spot(0));
            release(player);
            equal(helper, chest.countItem(Items.COAL), 0, "coal in the blocked chest");
            inHand(helper, player, 10);
            done(helper, player);
        });
        tests.put("ignored_tag_skipped", helper -> {
            Container dropper = container(helper, spot(0), Blocks.DROPPER);
            ServerPlayer player = holding(helper, Items.COAL, 10);
            touch(helper, player, spot(0));
            release(player);
            equal(helper, dropper.countItem(Items.COAL), 0, "coal in the ignored dropper");
            done(helper, player);
        });
        tests.put("loot_chest_makes_its_loot_first", helper -> {
            if (ButtonTests.lootrIsLoaded()) {
                // It puts a chest of its own in the place of this one.
                helper.succeed();
                return;
            }
            Container chest = container(helper, spot(0), Blocks.CHEST);
            ((RandomizableContainer) chest).setLootTable(BuiltInLootTables.SIMPLE_DUNGEON);
            ServerPlayer player = holding(helper, Items.COAL, 1);
            touch(helper, player, spot(0));
            release(player);
            helper.assertTrue(((RandomizableContainer) chest).getLootTable() == null, "the loot was not made");
            long stacks = IntStream.range(0, 27).filter(i -> !chest.getItem(i).isEmpty()).count();
            helper.assertTrue(stacks > 1, "the chest holds only what was put in");
            done(helper, player);
        });
        tests.put("dimension_change_forgets", helper -> {
            var furnaces = furnaces(helper, 1);
            ServerPlayer player = holding(helper, Items.COAL, 10);
            touch(helper, player, spot(0));
            var nether = helper.getLevel().getServer().getLevel(Level.NETHER);
            helper.assertTrue(nether != null, "the test server has no Nether");
            BlockPos at = helper.absolutePos(STAND);
            player.teleportTo(nether, at.getX(), 100, at.getZ(), Set.of(), 0, 0, true);
            release(player);
            player.teleportTo(helper.getLevel(), at.getX(), at.getY(), at.getZ(), Set.of(), 0, 0, true);
            release(player);
            fuel(helper, furnaces, 0);
            inHand(helper, player, 10);
            done(helper, player);
        });
        tests.put("sweep_expires", helper -> {
            var furnaces = furnaces(helper, 1);
            ServerPlayer player = holding(helper, Items.COAL, 10);
            touch(helper, player, spot(0));
            helper.runAfterDelay(1201, () -> {
                moveTo(helper, player, STAND);
                release(player);
                fuel(helper, furnaces, 0);
                done(helper, player);
            });
        });
        tests.put("cancel_forgets", helper -> {
            var furnaces = furnaces(helper, 1);
            ServerPlayer player = holding(helper, Items.COAL, 10);
            touch(helper, player, spot(0));
            ServerSweeps.cancel(player);
            release(player);
            fuel(helper, furnaces, 0);
            done(helper, player);
        });
        tests.put("wrong_slot_refused", helper -> {
            var furnaces = furnaces(helper, 1);
            ServerPlayer player = holding(helper, Items.COAL, 10);
            int other = (player.getInventory().getSelectedSlot() + 1) % 9;
            player.getInventory().setItem(other, new ItemStack(Items.COAL, 10));
            touch(helper, player, spot(0));
            ServerSweeps.release(player, new Payloads.Release(other, false));
            fuel(helper, furnaces, 0);
            equal(helper, carried(player, Items.COAL), 20, "coal carried");
            done(helper, player);
        });
        tests.put("creative_uses_items", helper -> {
            var furnaces = furnaces(helper, 2);
            ServerPlayer player = holding(helper, Items.COAL, 10);
            player.setGameMode(GameType.CREATIVE);
            touch(helper, player, spots(2));
            release(player);
            fuel(helper, furnaces, 5, 5);
            inHand(helper, player, 0);
            done(helper, player);
        });
        tests.put("spectator_refused", helper -> {
            var furnaces = furnaces(helper, 1);
            furnaces.getFirst().setItem(2, new ItemStack(Items.IRON_INGOT, 4));
            ServerPlayer player = holding(helper, Items.COAL, 10);
            player.setGameMode(GameType.SPECTATOR);
            touch(helper, player, spot(0));
            release(player);
            ServerSweeps.collect(player, new Payloads.Collect(touches(helper, spot(0))));
            fuel(helper, furnaces, 0);
            equal(helper, furnaces.getFirst().getItem(2).getCount(), 4, "ingots left in the furnace");
            done(helper, player);
        });
        tests.put("refused_click_skipped", helper -> {
            var furnaces = furnaces(helper, 2);
            furnaces.getFirst().setItem(2, new ItemStack(Items.IRON_INGOT, 4));
            REFUSED.add(helper.absolutePos(spot(0)));
            ServerPlayer player = holding(helper, Items.COAL, 10);
            touch(helper, player, spots(2));
            release(player);
            fuel(helper, furnaces, 0, 10);
            ServerSweeps.collect(player, new Payloads.Collect(touches(helper, spot(0))));
            equal(helper, furnaces.getFirst().getItem(2).getCount(), 4, "ingots left in the furnace");
            done(helper, player);
        });
        tests.put("two_players_one_furnace", helper -> {
            var furnaces = furnaces(helper, 1);
            furnaces.getFirst().setItem(1, new ItemStack(Items.COAL, 60));
            ServerPlayer first = holding(helper, Items.COAL, 10);
            ServerPlayer second = holding(helper, Items.COAL, 10);
            touch(helper, first, spot(0));
            touch(helper, second, spot(0));
            release(first);
            release(second);
            fuel(helper, furnaces, 64);
            inHand(helper, first, 6);
            inHand(helper, second, 10);
            helper.getLevel().getServer().getPlayerList().remove(second);
            done(helper, first);
        });
    }
}
