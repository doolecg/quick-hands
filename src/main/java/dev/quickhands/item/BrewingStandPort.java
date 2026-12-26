package dev.quickhands.item;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;

/** Fills a brewing stand as a shift-click in its menu does. Its container rules alone allow a stack of bottles in a slot. */
public final class BrewingStandPort implements ItemPort {
    private static final int BOTTLES = 3;
    private static final int INGREDIENT = 3;
    private static final int FUEL = 4;

    private final BrewingStandBlockEntity stand;

    public BrewingStandPort(BrewingStandBlockEntity stand) {
        this.stand = stand;
    }

    @Override
    public int insert(ItemStack stack, int amount, boolean forceInput) {
        // Blaze powder is both, and the menu fills the fuel slot first.
        int moved = forceInput ? 0 : Slots.put(stand, FUEL, stack, amount);
        moved += Slots.put(stand, INGREDIENT, stack, amount - moved);
        for (int slot = 0; slot < BOTTLES; slot++) {
            moved += Slots.put(stand, slot, stack, Math.min(1, amount - moved));
        }
        return moved;
    }

    @Override
    public void takeOutputs(ServerPlayer player, Consumer<ItemStack> receiver) {
        // The potions share their slots with the bottles put in, so there is no output to collect.
    }

    @Override
    public List<Action> actions() {
        return List.of(Action.TAKE_ALL, Action.PUT_ALL);
    }

    @Override
    public void take(Action action, ServerPlayer player, ToIntFunction<ItemStack> room, Consumer<ItemStack> receiver) {
        AbstractContainerMenu menu = action == Action.TAKE_ALL ? stand.createMenu(0, player.getInventory(), player) : null;
        if (menu == null) {
            return;
        }
        // The menu's own slots give the advancement for a potion.
        for (Slot slot : menu.slots) {
            if (slot.container == stand && slot.hasItem()) {
                ItemStack taken = slot.safeTake(Math.min(slot.getItem().getCount(), room.applyAsInt(slot.getItem())), Integer.MAX_VALUE, player);
                if (!taken.isEmpty()) {
                    receiver.accept(taken);
                }
            }
        }
        menu.removed(player);
    }
}
