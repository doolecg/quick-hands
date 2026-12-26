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
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

final class NeoForgeTestMachine extends ItemStacksResourceHandler implements TestMachine {
    private static final Map<BlockPos, NeoForgeTestMachine> PLACED = new ConcurrentHashMap<>();

    private final Layout layout;

    private final ResourceHandler<ItemResource> giving = new DelegatingResourceHandler<>(this) {
        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }
    };
    private final ResourceHandler<ItemResource> taking = new DelegatingResourceHandler<>(this) {
        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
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
        event.registerBlock(Capabilities.Item.BLOCK, (level, pos, state, blockEntity, side) -> {
            NeoForgeTestMachine machine = PLACED.get(pos);
            if (machine == null || machine.layout == Layout.NORTH_ONLY && side != Direction.NORTH) {
                return null;
            }
            return machine.layout != Layout.BOTTOM_GIVES ? machine : side == Direction.DOWN ? machine.giving : machine.taking;
        }, BLOCK, TestMachineBlock.instance);
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (layout == Layout.THROWS && resource.is(Items.COAL)) {
            throw new IllegalStateException("broken on purpose");
        }
        return super.insert(index, resource, amount, transaction);
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (layout == Layout.THROWS && index > 0) {
            throw new IllegalStateException("broken on purpose");
        }
        return layout == Layout.CLOSED_HANDLER ? 0 : super.extract(index, resource, amount, transaction);
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return layout.accepts(index, resource.toStack());
    }

    @Override
    public ItemStack get(int slot) {
        return getResource(slot).toStack(getAmountAsInt(slot));
    }

    @Override
    public void set(int slot, ItemStack stack) {
        set(slot, ItemResource.of(stack), stack.getCount());
    }
}
