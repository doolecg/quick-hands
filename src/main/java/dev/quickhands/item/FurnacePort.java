package dev.quickhands.item;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

/** Furnaces, blast furnaces, smokers, and modded furnaces built on them. */
public final class FurnacePort implements ItemPort {
    private static final int INPUT = 0;
    private static final int FUEL = 1;
    private static final int RESULT = 2;

    private final AbstractFurnaceBlockEntity furnace;

    public FurnacePort(AbstractFurnaceBlockEntity furnace) {
        this.furnace = furnace;
    }

    @Override
    public int insert(ItemStack stack, int amount, boolean forceInput) {
        if (goesToFuel(stack, forceInput)) {
            return Slots.put(furnace, FUEL, stack, amount);
        }
        return Smelting.accepts(furnace, stack) ? Slots.put(furnace, INPUT, stack, amount) : 0;
    }

    @Override
    public boolean accepts(ItemStack stack, boolean forceInput) {
        return goesToFuel(stack, forceInput) || Smelting.accepts(furnace, stack);
    }

    @Override
    public int most(ItemStack stack) {
        return Slots.limit(furnace, stack);
    }

    private boolean goesToFuel(ItemStack stack, boolean forceInput) {
        return !forceInput && Fuels.isFuel(furnace.getLevel(), stack);
    }

    @Override
    public void takeOutputs(ServerPlayer player, Consumer<ItemStack> receiver) {
        // The menu's own slot gives the experience, unlocks the recipes and tells other mods, as a click would.
        FurnaceResultSlot slot = new FurnaceResultSlot(player, furnace, RESULT, 0, 0);
        if (!slot.hasItem()) {
            return;
        }
        ItemStack taken = slot.remove(slot.getItem().getCount());
        try {
            slot.onTake(player, taken);
        } finally {
            receiver.accept(taken);
        }
    }

    @Override
    public List<Action> actions() {
        return List.of(Action.values());
    }

    @Override
    public void take(Action action, ServerPlayer player, ToIntFunction<ItemStack> room, Consumer<ItemStack> receiver) {
        if (action != Action.TAKE_INPUT) {
            takeOutputs(player, receiver);
        }
        if (action != Action.TAKE_OUTPUT) {
            Slots.take(furnace, INPUT, room, receiver);
        }
        if (action == Action.TAKE_ALL) {
            Slots.take(furnace, FUEL, room, receiver);
        }
    }
}
