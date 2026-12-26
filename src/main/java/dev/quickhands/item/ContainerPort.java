package dev.quickhands.item;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** Storage: items go in, and only the button for it takes them out. */
public final class ContainerPort implements ItemPort {
    private final Container container;
    private final boolean opens;

    /** @param opens whether a player can open it, unlike a jukebox or a decorated pot */
    public ContainerPort(Container container, boolean opens) {
        this.container = container;
        this.opens = opens;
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
    public int most(ItemStack stack) {
        return container.getContainerSize() * Slots.limit(container, stack);
    }

    @Override
    public void takeOutputs(ServerPlayer player, Consumer<ItemStack> receiver) {
        // Storage is never collected from.
    }

    @Override
    public List<Action> actions() {
        return opens ? List.of(Action.TAKE_ALL, Action.PUT_ALL) : List.of();
    }

    @Override
    public void take(Action action, ServerPlayer player, ToIntFunction<ItemStack> room, Consumer<ItemStack> receiver) {
        if (opens && action == Action.TAKE_ALL) {
            Slots.takeAll(container, room, receiver);
        }
    }

    @Override
    public boolean isStorage() {
        return opens;
    }
}
