package dev.quickhands.gametest;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** A test machine that can also be opened by hand. */
public final class TestMachineBlock extends Block {
    /** Registered by each loader's test glue. */
    public static Block instance;

    private record Placed(TestMachine machine, TestMachine.Layout layout, SimpleContainer filter) {
    }

    private static final Map<BlockPos, Placed> PLACED = new ConcurrentHashMap<>();

    public TestMachineBlock(Properties properties) {
        super(properties);
    }

    static void place(BlockPos pos, TestMachine machine, TestMachine.Layout layout) {
        PLACED.put(pos.immutable(), new Placed(machine, layout, new SimpleContainer(4)));
    }

    /** What the filter slot of the menu shows. */
    static SimpleContainer filter(BlockPos pos) {
        return PLACED.get(pos).filter;
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        Placed placed = PLACED.get(pos);
        return new SimpleMenuProvider((id, inventory, player) -> {
            if (placed.layout == TestMachine.Layout.BROKEN_MENU) {
                throw new IllegalStateException("broken on purpose");
            }
            return new Menu(id, placed);
        }, Component.empty());
    }

    private static final class Menu extends AbstractContainerMenu {
        private Menu(int id, Placed placed) {
            super(null, id);
            for (int index = 0; index < placed.layout.slotsInMenu(); index++) {
                addSlot(new Slot(placed.filter, index, 0, 0, Slot.Section.CONTAINER) {
                    private boolean isFilter() {
                        return placed.layout.isFilter(getContainerSlot());
                    }

                    @Override
                    public ItemStack getItem() {
                        return isFilter() ? super.getItem() : placed.machine.get(getContainerSlot());
                    }

                    @Override
                    public void set(ItemStack stack) {
                        if (isFilter()) {
                            super.set(stack);
                        } else {
                            placed.machine.set(getContainerSlot(), stack);
                        }
                    }

                    @Override
                    public ItemStack remove(int amount) {
                        ItemStack left = getItem().copy();
                        ItemStack removed = left.split(amount);
                        set(left);
                        return removed;
                    }

                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        // Room for one upgrade, and like many machines it says so by refusing a second.
                        return placed.layout.acceptsByHand(getContainerSlot(), stack) && (getContainerSlot() != 3 || !hasItem());
                    }
                });
            }
        }

        @Override
        public ItemStack quickMoveStack(Player player, int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }
}
