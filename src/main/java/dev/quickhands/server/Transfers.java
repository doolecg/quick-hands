package dev.quickhands.server;

import dev.quickhands.QuickHands;
import dev.quickhands.logic.EvenSplit;
import dev.quickhands.network.Payloads.Moved;
import dev.quickhands.network.Touch;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.jspecify.annotations.Nullable;

/** Moves the items of one request. The caller has already checked the distance. */
public final class Transfers {
    private record Stop(Touch touch, Target target) {
    }

    private Transfers() {
    }

    /** Shares the stack in the player's selected slot among the blocks. Returns what went into each, leaving out zeros. */
    public static List<Moved> insert(ServerPlayer player, List<Touch> touches, int slot, boolean forceInput) {
        Inventory inventory = player.getInventory();
        if (slot != inventory.getSelectedSlot() || inventory.getSelectedItem().isEmpty()) {
            return List.of();
        }
        List<Stop> stops = usable(player, touches);
        // Read after the checks, which let other mods run code.
        ItemStack held = inventory.getSelectedItem();
        ItemStack offered = held.copy();
        int[] moved = EvenSplit.distribute(held.getCount(), stops.stream().map(stop -> (EvenSplit.Sink) amount -> {
            int[] taken = {0};
            guarded(stop, () -> taken[0] = stop.target().port().insert(offered, amount, forceInput));
            // At once, so the hand is right whatever happens at the next block.
            held.shrink(taken[0]);
            return taken[0];
        }).toList());

        List<Moved> results = new ArrayList<>();
        boolean openedStorage = false;
        for (int i = 0; i < moved.length; i++) {
            if (moved[i] > 0) {
                BlockPos pos = stops.get(i).touch().pos();
                results.add(new Moved(pos, moved[i]));
                openedStorage |= angersPiglins(player.level().getBlockState(pos).getBlock());
            }
        }
        if (openedStorage) {
            PiglinAi.angerNearbyPiglins(player.level(), player, true);
        }
        return results;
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
