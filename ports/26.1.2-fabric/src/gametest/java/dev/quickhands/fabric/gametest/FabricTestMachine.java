package dev.quickhands.fabric.gametest;

import dev.quickhands.gametest.TestMachine;
import dev.quickhands.gametest.TestMachineBlock;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.item.base.SingleItemStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedSlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class FabricTestMachine implements TestMachine {
    private static final Map<BlockPos, FabricTestMachine> PLACED = new ConcurrentHashMap<>();

    private final Layout layout;
    private final List<Slot> slots;
    private final Storage<ItemVariant> storage;

    private FabricTestMachine(Layout layout, boolean slotted) {
        this.layout = layout;
        slots = IntStream.range(0, layout.slots()).mapToObj(index -> new Slot(layout, index)).toList();
        storage = slotted ? new CombinedSlottedStorage<>(slots) : new CombinedStorage<>(slots);
    }

    static TestMachine create(BlockPos pos, Layout layout) {
        return create(pos, layout, true);
    }

    static TestMachine create(BlockPos pos, Layout layout, boolean slotted) {
        FabricTestMachine machine = new FabricTestMachine(layout, slotted);
        PLACED.put(pos.immutable(), machine);
        return machine;
    }

    static void register() {
        ItemStorage.SIDED.registerForBlocks((level, pos, state, blockEntity, side) -> {
            FabricTestMachine machine = PLACED.get(pos);
            if (machine == null || machine.layout == Layout.NORTH_ONLY && side != Direction.NORTH) {
                return null;
            }
            return machine.layout != Layout.BOTTOM_GIVES ? machine.storage
                    : machine.slots.getFirst().oneWay(side == Direction.DOWN);
        }, BLOCK, TestMachineBlock.instance);
    }

    @Override
    public ItemStack get(int slot) {
        Slot held = slots.get(slot);
        return held.amount == 0 ? ItemStack.EMPTY : held.variant.toStack((int) held.amount);
    }

    @Override
    public void set(int slot, ItemStack stack) {
        slots.get(slot).variant = ItemVariant.of(stack);
        slots.get(slot).amount = stack.getCount();
    }

    private static final class Slot extends SingleItemStorage {
        private final Layout layout;
        private final int index;

        private Slot(Layout layout, int index) {
            this.layout = layout;
            this.index = index;
        }

        /** The same slot seen from a side that only gives, or only takes. */
        private Storage<ItemVariant> oneWay(boolean gives) {
            Slot slot = this;
            return new SingleSlotStorage<>() {
                @Override
                public long insert(ItemVariant variant, long amount, TransactionContext transaction) {
                    return gives ? 0 : slot.insert(variant, amount, transaction);
                }

                @Override
                public long extract(ItemVariant variant, long amount, TransactionContext transaction) {
                    return gives ? slot.extract(variant, amount, transaction) : 0;
                }

                @Override
                public boolean isResourceBlank() {
                    return slot.isResourceBlank();
                }

                @Override
                public ItemVariant getResource() {
                    return slot.getResource();
                }

                @Override
                public long getAmount() {
                    return slot.getAmount();
                }

                @Override
                public long getCapacity() {
                    return slot.getCapacity();
                }
            };
        }

        @Override
        public long insert(ItemVariant variant, long amount, TransactionContext transaction) {
            if (layout == Layout.THROWS && variant.getItem() == Items.COAL) {
                throw new IllegalStateException("broken on purpose");
            }
            return super.insert(variant, amount, transaction);
        }

        @Override
        public long extract(ItemVariant variant, long amount, TransactionContext transaction) {
            if (layout == Layout.THROWS && index > 0) {
                throw new IllegalStateException("broken on purpose");
            }
            return layout == Layout.CLOSED_HANDLER ? 0 : super.extract(variant, amount, transaction);
        }

        @Override
        protected long getCapacity(ItemVariant variant) {
            return 64;
        }

        @Override
        protected boolean canInsert(ItemVariant variant) {
            return layout.accepts(index, variant.toStack());
        }
    }
}
