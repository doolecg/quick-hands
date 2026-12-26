package dev.quickhands.item;

import dev.quickhands.QuickHands;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Whether an item burns in a furnace. In its own file because older Minecraft versions decide this another way. */
public final class Fuels {
    /**
     * Common ingredients that do not burn. Modded machines do not say which slot is for fuel, so a slot that takes a
     * burnable item and refuses all of these is taken for one.
     */
    public static final List<Item> NOT_FUEL = List.of(Items.RAW_IRON, Items.COBBLESTONE, Items.SAND, Items.BEEF);

    private Fuels() {
    }

    public static boolean isFuel(Level level, ItemStack stack) {
        return QuickHands.platform().isFuel(level, stack);
    }
}
