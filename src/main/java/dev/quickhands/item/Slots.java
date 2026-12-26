package dev.quickhands.item;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

/** Puts items into one slot of a container, by the container's own rules. */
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
        int limit = Math.min(container.getMaxStackSize(stack), stack.getMaxStackSize());
        int moved = Math.min(amount, limit - held.getCount());
        if (moved <= 0) {
            return 0;
        }
        container.setItem(slot, stack.copyWithCount(held.getCount() + moved));
        container.setChanged();
        return moved;
    }

    private static boolean accepts(Container container, int slot, ItemStack stack) {
        return container.canPlaceItem(slot, stack)
                // A shulker box refuses other shulker boxes only through its sided rule and its menu.
                && (!(container instanceof ShulkerBoxBlockEntity box) || box.canPlaceItemThroughFace(slot, stack, null));
    }
}
