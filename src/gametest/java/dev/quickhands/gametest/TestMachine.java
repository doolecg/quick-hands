package dev.quickhands.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Stands in for a machine from another mod: a block that is no container and shows its items only through the loader's
 * item transfer API. A vanilla block plays the part, so nothing has to be registered.
 */
public interface TestMachine {
    Block BLOCK = Blocks.SPONGE;

    enum Layout {
        /** Slot 0 takes ingredients, 1 takes fuel, 2 is output only, 3 is storage that takes anything. */
        MACHINE,
        /** The same, but slot 0 cooks food, and coal as well. */
        COOKER,
        /** The same, reached through the north face only. */
        NORTH_ONLY,
        /** One slot that takes anything. */
        STORAGE,
        /** Storage that takes from any side but the bottom, and gives through the bottom only. */
        BOTTOM_GIVES,
        /** Breaks when anything is put in, and after its first output slot when anything is taken out. */
        THROWS,
        /**
         * Slot 0 takes ingredients, 1 takes fuel, 2 is output only and 3 takes an upgrade, but only the menu says so.
         * The item handler takes anything in the first three and calls nothing valid in the last.
         */
        OPEN_HANDLER,
        /**
         * Slots as in MACHINE for a player, but the item handler only shows them. In the menu the last slot is a filter:
         * it takes a picture of any item and holds nothing.
         */
        CLOSED_HANDLER,
        /** Storage, with a menu that only shows its first slot. */
        SILO,
        /** Slots as in MACHINE, and a menu that cannot be made. */
        BROKEN_MENU;

        boolean hasMenu() {
            return this == OPEN_HANDLER || this == CLOSED_HANDLER || this == SILO || this == BROKEN_MENU;
        }

        boolean isFilter(int slot) {
            return this == CLOSED_HANDLER && slot == 3;
        }

        int slotsInMenu() {
            return this == SILO ? 1 : slots();
        }

        boolean acceptsByHand(int slot, ItemStack stack) {
            if (this == SILO) {
                return false;
            }
            return slot == 3 ? isFilter(slot) || stack.is(Items.NETHER_STAR) : MACHINE.accepts(slot, stack);
        }

        public int slots() {
            return this == STORAGE || this == BOTTOM_GIVES ? 1 : 4;
        }

        public boolean accepts(int slot, ItemStack stack) {
            if (this == STORAGE || this == BOTTOM_GIVES || this == SILO) {
                return true;
            }
            if (this == THROWS || this == CLOSED_HANDLER) {
                return false;
            }
            if (this == OPEN_HANDLER) {
                return slot < 3;
            }
            return switch (slot) {
                case 0 -> this == COOKER ? stack.is(Items.BEEF) || stack.is(Items.COAL) : stack.is(Items.RAW_IRON) || stack.is(Items.OAK_LOG);
                case 1 -> burns(stack);
                case 2 -> false;
                default -> true;
            };
        }

        /** The fuels the tests use. There is no level here to ask for the full list. */
        private static boolean burns(ItemStack stack) {
            return stack.is(ItemTags.COALS) || stack.is(ItemTags.LOGS_THAT_BURN) || stack.is(ItemTags.PLANKS)
                    || stack.is(Items.COAL_BLOCK) || stack.is(Items.BLAZE_ROD) || stack.is(Items.LAVA_BUCKET);
        }
    }

    ItemStack get(int slot);

    void set(int slot, ItemStack stack);

    /** Set by each loader's test glue. */
    interface Factory {
        TestMachine create(BlockPos pos, Layout layout);
    }
}
