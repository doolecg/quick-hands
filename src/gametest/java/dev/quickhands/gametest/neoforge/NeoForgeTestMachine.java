package dev.quickhands.gametest.neoforge;

import dev.quickhands.gametest.TestMachine;
import dev.quickhands.gametest.TestMachineBlock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.ForwardingItemHandler;

final class NeoForgeTestMachine extends ItemStackHandler implements TestMachine {
    private static final Map<BlockPos, NeoForgeTestMachine> PLACED = new ConcurrentHashMap<>();

    private final Layout layout;

    private final IItemHandler giving = new ForwardingItemHandler(this) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }
    };
    private final IItemHandler taking = new ForwardingItemHandler(this) {
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }
    };

    private NeoForgeTestMachine(Layout layout) {
        super(layout.slots());
        this.layout = layout;
    }

    static TestMachine create(BlockPos pos, Layout layout) {
        NeoForgeTestMachine machine = new NeoForgeTestMachine(layout);
        PLACED.put(pos.immutable(), machine);
        return machine;
    }

    static void register(RegisterCapabilitiesEvent event) {
        event.registerBlock(Capabilities.ItemHandler.BLOCK, (level, pos, state, blockEntity, side) -> {
            NeoForgeTestMachine machine = PLACED.get(pos);
            if (machine == null || machine.layout == Layout.NORTH_ONLY && side != Direction.NORTH) {
                return null;
            }
            return machine.layout != Layout.BOTTOM_GIVES ? machine : side == Direction.DOWN ? machine.giving : machine.taking;
        }, BLOCK, TestMachineBlock.instance);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (layout == Layout.THROWS && stack.is(Items.COAL)) {
            throw new IllegalStateException("broken on purpose");
        }
        return super.insertItem(slot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (layout == Layout.THROWS && slot > 0) {
            throw new IllegalStateException("broken on purpose");
        }
        return layout == Layout.CLOSED_HANDLER ? ItemStack.EMPTY : super.extractItem(slot, amount, simulate);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return layout.accepts(slot, stack);
    }

    @Override
    public ItemStack get(int slot) {
        return getStackInSlot(slot);
    }

    @Override
    public void set(int slot, ItemStack stack) {
        setStackInSlot(slot, stack);
    }
}
