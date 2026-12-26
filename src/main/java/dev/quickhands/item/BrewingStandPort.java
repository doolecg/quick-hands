package dev.quickhands.item;

import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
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
}
