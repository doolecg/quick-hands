package dev.quickhands.item;

import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

/** Moves items into and out of the slots of a container, by the container's own rules. */
final class Slots {
    private Slots() {
    }

    /** Returns how many of the {@code amount} went in. Never changes the stack passed in. */
    static int put(Container container, int slot, ItemStack stack, int amount) {
        if (amount <= 0 || !accepts(container, slot, stack)) {
            return 0;
        }
        ItemStack held = container.getItem(slot);
        if (!held.isEmpty() && !ItemStack.isSameItemSameComponents(held, stack)) {
            return 0;
        }
        int moved = Math.min(amount, limit(container, stack) - held.getCount());
        if (moved <= 0) {
            return 0;
        }
        container.setItem(slot, stack.copyWithCount(held.getCount() + moved));
        container.setChanged();
        return moved;
    }

    /** Takes as much out of a slot as there is room for. */
    static void take(Container container, int slot, ToIntFunction<ItemStack> room, Consumer<ItemStack> receiver) {
        ItemStack held = container.getItem(slot);
        int amount = held.isEmpty() ? 0 : Math.min(held.getCount(), room.applyAsInt(held));
        if (amount > 0) {
            ItemStack taken = container.removeItem(slot, amount);
            container.setChanged();
            receiver.accept(taken);
        }
    }

    static void takeAll(Container container, ToIntFunction<ItemStack> room, Consumer<ItemStack> receiver) {
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            take(container, slot, room, receiver);
        }
    }

    /** How many of the item one slot holds. */
    static int limit(Container container, ItemStack stack) {
        return Math.min(container.getMaxStackSize(stack), stack.getMaxStackSize());
    }

    private static boolean accepts(Container container, int slot, ItemStack stack) {
        return container.canPlaceItem(slot, stack)
                // A shulker box refuses other shulker boxes only through its sided rule and its menu.
                && (!(container instanceof ShulkerBoxBlockEntity box) || box.canPlaceItemThroughFace(slot, stack, null));
    }
}
