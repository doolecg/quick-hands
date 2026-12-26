package dev.quickhands.server;

import dev.quickhands.QuickHands;
import dev.quickhands.item.Action;
import dev.quickhands.item.FurnacePort;
import dev.quickhands.item.Fuels;
import dev.quickhands.item.Supply;
import dev.quickhands.logic.EvenSplit;
import dev.quickhands.network.Payloads.Moved;
import dev.quickhands.network.Touch;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.jspecify.annotations.Nullable;

/** Moves the items of one request. The caller has already checked the distance. */
public final class Transfers {
    /** What the button for fuel puts in without being asked for it by name: not planks, nor a wooden pickaxe. */
    public static final TagKey<Item> FURNACE_FUEL = TagKey.create(Registries.ITEM, QuickHands.id("furnace_fuel"));

    private record Stop(Touch touch, Target target) {
    }

    /** How much went into or came out of each block, in the order it was touched. */
    private static final class Tally {
        private final Map<Stop, Integer> counts = new LinkedHashMap<>();

        Tally(List<Stop> stops) {
            stops.forEach(stop -> counts.put(stop, 0));
        }

        void add(Stop stop, int count) {
            counts.merge(stop, count, Integer::sum);
        }

        int of(Stop stop) {
            return counts.get(stop);
        }

        /** Without the zeros. Piglins mind that a chest was opened. */
        List<Moved> finish(ServerPlayer player) {
            counts.values().removeIf(count -> count == 0);
            if (counts.keySet().stream().anyMatch(stop -> angersPiglins(player.level().getBlockState(stop.touch().pos()).getBlock()))) {
                PiglinAi.angerNearbyPiglins(player.level(), player, true);
            }
            return counts.entrySet().stream().map(entry -> new Moved(entry.getKey().touch().pos(), entry.getValue())).toList();
        }
    }

    private Transfers() {
    }

    /**
     * Shares the item in the player's selected slot among the blocks, with every other stack of it the player carries. Returns what went
     * into each, leaving out zeros.
     */
    public static List<Moved> insert(ServerPlayer player, List<Touch> touches, int slot, boolean forceInput) {
        Inventory inventory = player.getInventory();
        if (slot != inventory.getSelectedSlot() || inventory.getSelectedItem().isEmpty()) {
            return List.of();
        }
        List<Stop> stops = usable(player, touches);
        Tally tally = new Tally(stops);
        // Read after the checks, which let other mods run code.
        share(new Supply(inventory), stops, forceInput, tally);
        return tally.finish(player);
    }

    private static void share(Supply supply, List<Stop> stops, boolean forceInput, Tally tally) {
        EvenSplit.distribute(supply.count(), stops.stream().map(stop -> (EvenSplit.Sink) amount -> {
            int[] taken = {0};
            guarded(stop, () -> taken[0] = stop.target().port().insert(supply.kind(), amount, forceInput));
            // At once, so the inventory is right whatever happens at the next block.
            supply.take(taken[0]);
            tally.add(stop, taken[0]);
            return taken[0];
        }).toList());
    }

    /** Does what a take button says. Returns what came out of each block, leaving out zeros. */
    public static List<Moved> take(ServerPlayer player, List<Touch> touches, Action action) {
        List<Stop> stops = usable(player, touches);
        Tally tally = new Tally(stops);
        for (Stop stop : stops) {
            guarded(stop, () -> stop.target().port().take(action, player, stack -> room(player.getInventory(), stack), stack -> {
                tally.add(stop, stack.getCount());
                give(player, stack);
            }));
        }
        return tally.finish(player);
    }

    /**
     * Does what a put button says. Furnaces get ore and fuel, storage gets the backpack, and a machine from another mod
     * gets what is in the hand. Returns what went into each block, leaving out zeros.
     *
     * @param hotbarToo empties the hotbar into storage as well
     */
    public static List<Moved> put(ServerPlayer player, List<Touch> touches, Action action, int slot, boolean hotbarToo) {
        Inventory inventory = player.getInventory();
        if (slot != inventory.getSelectedSlot()) {
            return List.of();
        }
        List<Stop> stops = usable(player, touches);
        Tally tally = new Tally(stops);
        List<Stop> furnaces = new ArrayList<>();
        List<Stop> storage = new ArrayList<>();
        List<Stop> machines = new ArrayList<>();
        for (Stop stop : stops) {
            boolean[] holdsAnything = {false};
            guarded(stop, () -> holdsAnything[0] = stop.target().port().isStorage());
            (stop.target().port() instanceof FurnacePort ? furnaces : holdsAnything[0] ? storage : machines).add(stop);
        }
        if (action != Action.PUT_INPUT) {
            load(player, furnaces, false, false, tally);
        }
        if (action != Action.PUT_FUEL) {
            // With both, what burns in the hand has gone in as fuel.
            load(player, furnaces, true, action == Action.PUT_INPUT, tally);
        }
        if (action == Action.PUT_ALL) {
            if (!machines.isEmpty() && !inventory.getSelectedItem().isEmpty()) {
                share(new Supply(inventory), machines, false, tally);
            }
            store(inventory, storage, hotbarToo, tally);
        }
        return tally.finish(player);
    }

    /**
     * Shares fuel or ingredients among the furnaces, one kind after the other. The one in the hand comes first.
     *
     * @param burnableHeld whether something burnable in the hand counts as an ingredient, as a log does for charcoal
     */
    private static void load(ServerPlayer player, List<Stop> furnaces, boolean input, boolean burnableHeld, Tally tally) {
        Inventory inventory = player.getInventory();
        List<Stop> waiting = new ArrayList<>(furnaces);
        ItemStack held = inventory.getSelectedItem().copy();
        List<ItemStack> kinds = new ArrayList<>();
        boolean burns = Fuels.isFuel(player.level(), held);
        if (!held.isEmpty() && !held.isDamageableItem() && (input ? !burns || burnableHeld : burns)) {
            kinds.add(held);
        }
        List<ItemStack> carried = inventory.getNonEquipmentItems();
        IntStream.concat(IntStream.range(Inventory.getSelectionSize(), carried.size()), IntStream.range(0, Inventory.getSelectionSize()))
                .mapToObj(carried::get)
                .filter(stack -> !stack.isEmpty() && (input
                        // A log would become charcoal, and a pickaxe a nugget.
                        ? !stack.isDamageableItem() && !Fuels.isFuel(player.level(), stack)
                        : stack.is(FURNACE_FUEL)))
                .map(ItemStack::copy).forEach(kinds::add);
        for (ItemStack kind : kinds) {
            List<Stop> takers = waiting.stream().filter(stop -> stop.target().port().accepts(kind, input)).toList();
            Map<Stop, Integer> before = new LinkedHashMap<>();
            takers.forEach(stop -> before.put(stop, tally.of(stop)));
            share(new Supply(inventory, kind), takers, input, tally);
            waiting.removeIf(stop -> before.containsKey(stop) && tally.of(stop) > before.get(stop));
        }
    }

    /** Fills one block after the other with the backpack, and with the item in the hand if it stacks. */
    private static void store(Inventory inventory, List<Stop> storage, boolean hotbarToo, Tally tally) {
        List<ItemStack> carried = inventory.getNonEquipmentItems();
        ItemStack held = inventory.getSelectedItem().copy();
        for (int slot = 0; slot < carried.size(); slot++) {
            ItemStack stack = carried.get(slot);
            boolean goes = hotbarToo || !Inventory.isHotbarSlot(slot)
                    || held.isStackable() && ItemStack.isSameItemSameComponents(stack, held);
            for (Stop stop : storage) {
                if (goes && !stack.isEmpty()) {
                    int[] moved = {0};
                    guarded(stop, () -> moved[0] = stop.target().port().insert(stack, stack.getCount(), false));
                    stack.shrink(moved[0]);
                    tally.add(stop, moved[0]);
                }
            }
        }
    }

    /** Empties the output slots of the blocks. Returns what came out of each, leaving out zeros. */
    public static List<Moved> collect(ServerPlayer player, List<Touch> touches) {
        List<Moved> results = new ArrayList<>();
        for (Stop stop : usable(player, touches)) {
            int[] count = {0};
            guarded(stop, () -> stop.target().port().takeOutputs(player, stack -> {
                count[0] += stack.getCount();
                give(player, stack);
            }));
            if (count[0] > 0) {
                results.add(new Moved(stop.touch().pos(), count[0]));
            }
        }
        return results;
    }

    /** A machine from another mod that fails must not take the rest of the sweep, or the items on their way, with it. */
    private static void guarded(Stop stop, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            QuickHands.LOGGER.error("The block at {} failed while items were moved", stop.touch().pos(), e);
        }
    }

    private static List<Stop> usable(ServerPlayer player, List<Touch> touches) {
        List<Touch> allowed = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        for (Touch touch : touches) {
            Target target = find(player, touch);
            if (target != null && seen.add(target.key()) && Access.mayUse(player, touch.pos(), touch.face())) {
                unpackLoot(player, touch.pos());
                allowed.add(touch);
            }
        }
        // Looked up again once every listener has run, because one of them may have changed a block.
        List<Stop> stops = new ArrayList<>();
        for (Touch touch : allowed) {
            Target target = find(player, touch);
            if (target != null) {
                stops.add(new Stop(touch, target));
            }
        }
        return stops;
    }

    /** Never loads a chunk to look at a block. */
    private static @Nullable Target find(ServerPlayer player, Touch touch) {
        return player.level().isLoaded(touch.pos()) ? Targets.find(player.level(), touch.pos(), touch.face(), player) : null;
    }

    private static void unpackLoot(ServerPlayer player, BlockPos pos) {
        unpackLootAt(player, pos);
        unpackLootAt(player, Targets.otherHalf(player.level().getBlockState(pos), pos));
    }

    private static void unpackLootAt(ServerPlayer player, @Nullable BlockPos pos) {
        if (pos != null && player.level().getBlockEntity(pos) instanceof RandomizableContainer container) {
            container.unpackLootTable(player);
        }
    }

    private static boolean angersPiglins(Block block) {
        return block instanceof ChestBlock || block instanceof BarrelBlock || block instanceof ShulkerBoxBlock;
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        // Counted first, because the inventory of a creative player swallows what does not fit.
        int fits = Math.min(stack.getCount(), room(player.getInventory(), stack));
        if (fits > 0) {
            ItemStack kept = stack.split(fits);
            player.getInventory().add(kept);
        }
        ServerLevel level = player.level();
        while (!stack.isEmpty()) {
            ItemStack dropped = stack.split(stack.getMaxStackSize());
            ItemEntity entity = new ItemEntity(level, player.getX(), player.getY(), player.getZ(), dropped, 0, 0, 0);
            entity.setDefaultPickUpDelay();
            level.addFreshEntity(entity);
        }
    }

    private static int room(Inventory inventory, ItemStack stack) {
        int max = Math.min(inventory.getMaxStackSize(stack), stack.getMaxStackSize());
        int room = 0;
        for (ItemStack held : inventory.getNonEquipmentItems()) {
            if (held.isEmpty()) {
                room += max;
            } else if (ItemStack.isSameItemSameComponents(held, stack)) {
                room += Math.max(0, max - held.getCount());
            }
        }
        return room;
    }
}
