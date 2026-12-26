package dev.quickhands.item;

import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** Storage: items go in, and nothing is ever collected from it. */
public final class ContainerPort implements ItemPort {
    private final Container container;

    public ContainerPort(Container container) {
        this.container = container;
    }

    @Override
    public int insert(ItemStack stack, int amount, boolean forceInput) {
        int moved = 0;
        for (boolean toppingUp : new boolean[] {true, false}) {
            for (int slot = 0; slot < container.getContainerSize() && moved < amount; slot++) {
                if (container.getItem(slot).isEmpty() != toppingUp) {
                    moved += Slots.put(container, slot, stack, amount - moved);
                }
            }
        }
        return moved;
    }

    @Override
    public void takeOutputs(ServerPlayer player, Consumer<ItemStack> receiver) {
        // Storage is never collected from.
    }
}
