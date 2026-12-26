package dev.quickhands.item;

import java.util.List;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Everything a player carries of one item, often the one in the hand. */
public final class Supply {
    private final Inventory inventory;
    /** A copy, because the stack in the hand turns into air when it runs out. */
    private final ItemStack kind;

    /** Of the item in the player's hand. */
    public Supply(Inventory inventory) {
        this(inventory, inventory.getSelectedItem());
    }

    public Supply(Inventory inventory, ItemStack kind) {
        this.inventory = inventory;
        this.kind = kind.copy();
    }

    public ItemStack kind() {
        return kind;
    }

    public int count() {
        int count = 0;
        for (ItemStack stack : inventory.getNonEquipmentItems()) {
            count += matches(stack) ? stack.getCount() : 0;
        }
        return count;
    }

    /** Takes from the backpack first, then from the hotbar, and from the hand last. */
    public void take(int amount) {
        List<ItemStack> stacks = inventory.getNonEquipmentItems();
        int left = amount;
        // The hotbar is at the front of the list.
        for (int slot = stacks.size() - 1; slot >= 0 && left > 0; slot--) {
            if (slot != inventory.getSelectedSlot()) {
                left -= takeFrom(stacks.get(slot), left);
            }
        }
        takeFrom(inventory.getSelectedItem(), left);
    }

    private int takeFrom(ItemStack stack, int amount) {
        int taken = matches(stack) ? Math.min(amount, stack.getCount()) : 0;
        stack.shrink(taken);
        return taken;
    }

    private boolean matches(ItemStack stack) {
        return !stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, kind);
    }
}
