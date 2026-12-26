package dev.quickhands.fabric;

import dev.quickhands.item.Action;
import dev.quickhands.item.Fuels;
import dev.quickhands.item.ItemPort;
import dev.quickhands.item.MenuSlots;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** A modded block that shows its items through Fabric's Transfer API. */
final class FabricHandlerPort implements ItemPort {
    /** Anything larger is storage, such as a whole item network, and trying out every slot of it would be slow. */
    private static final int MAX_MACHINE_SLOTS = 64;

    private final Level level;
    private final BlockPos pos;
    private final @Nullable ServerPlayer player;
    /** The same block seen from each side worth trying, best first. */
    private final List<Storage<ItemVariant>> storages;

    private FabricHandlerPort(Level level, BlockPos pos, @Nullable ServerPlayer player, List<Storage<ItemVariant>> storages) {
        this.level = level;
        this.pos = pos;
        this.player = player;
        this.storages = storages;
    }

    static @Nullable ItemPort find(Level level, BlockPos pos, Direction face, @Nullable ServerPlayer player) {
        List<@Nullable Direction> sides = new ArrayList<>();
        sides.add(null);
        sides.add(face);
        Collections.addAll(sides, Direction.values());
        Set<Storage<ItemVariant>> storages = new LinkedHashSet<>();
        for (Direction side : sides) {
            Storage<ItemVariant> storage = ItemStorage.SIDED.find(level, pos, side);
            if (storage != null) {
                storages.add(storage);
            }
        }
        return storages.isEmpty() ? null : new FabricHandlerPort(level, pos, player, List.copyOf(storages));
    }

    private int size() {
        return storages.stream()
                .mapToInt(storage -> storage instanceof SlottedStorage<ItemVariant> slotted ? slotted.getSlotCount() : 0)
                .max().orElse(0);
    }

    private MenuSlots openMenu() {
        return size() > MAX_MACHINE_SLOTS ? MenuSlots.none() : MenuSlots.open(player, level, pos, size());
    }

    @Override
    public int insert(ItemStack stack, int amount, boolean forceInput) {
        ItemVariant variant = ItemVariant.of(stack);
        boolean fuel = Fuels.isFuel(level, stack);
        try (MenuSlots menu = openMenu()) {
            for (Storage<ItemVariant> storage : storages) {
                List<? extends Storage<ItemVariant>> targets = storage instanceof SlottedStorage<ItemVariant> slotted
                        ? order(menu, slotted, stack, amount, fuel, forceInput)
                        : MenuSlots.take(shown(menu, menu.contents(), storage, variant, amount), stack) ? List.of(storage) : List.of();
                try (Transaction transaction = Transaction.openOuter()) {
                    long moved = 0;
                    for (Storage<ItemVariant> target : targets) {
                        if (moved < amount) {
                            moved += target.insert(variant, amount - moved, transaction);
                        }
                    }
                    if (moved > 0) {
                        transaction.commit();
                        return (int) moved;
                    }
                }
            }
            return menu.insertByHand(stack, amount, fuel, forceInput, this::shown);
        }
    }

    private int shown(ItemStack stack) {
        long count = 0;
        for (Storage<ItemVariant> storage : storages) {
            for (StorageView<ItemVariant> view : storage.nonEmptyViews()) {
                count += view.getResource().matches(stack) ? view.getAmount() : 0;
            }
        }
        return (int) Math.min(count, Integer.MAX_VALUE);
    }

    /** Where in the menu the items would turn up. */
    private static List<Slot> shown(MenuSlots menu, List<ItemStack> contents, Storage<ItemVariant> storage, ItemVariant variant, int amount) {
        try (Transaction attempt = Transaction.openOuter()) {
            storage.insert(variant, amount, attempt);
            return menu.changedSince(contents);
        }
    }

    /**
     * The slots that may take the item. Fuel slots first for a burnable item, and slots that already hold the item
     * before the others.
     */
    private static List<Storage<ItemVariant>> order(MenuSlots menu, SlottedStorage<ItemVariant> storage, ItemStack stack, int amount,
            boolean fuel, boolean forceInput) {
        ItemVariant variant = ItemVariant.of(stack);
        List<ItemStack> contents = menu.contents();
        List<Integer> fuelSlots = new ArrayList<>();
        List<Integer> others = new ArrayList<>();
        for (int index = 0; index < storage.getSlotCount(); index++) {
            List<Slot> shown = shown(menu, contents, storage.getSlot(index), variant, amount);
            boolean fuelSlot = fuel && (isFuelSlot(storage, index, variant) || MenuSlots.areForFuel(shown, stack));
            if (MenuSlots.take(shown, stack) && (!fuelSlot || !forceInput)) {
                List<Integer> group = fuelSlot ? fuelSlots : others;
                group.add(index);
            }
        }
        List<Storage<ItemVariant>> order = new ArrayList<>();
        for (List<Integer> group : List.of(fuelSlots, others)) {
            group.stream().map(storage::getSlot).filter(slot -> slot.getResource().equals(variant)).forEach(order::add);
            group.stream().map(storage::getSlot).filter(slot -> !slot.getResource().equals(variant)).forEach(order::add);
        }
        return order;
    }

    /** Fabric has no way to ask what a slot accepts, so the slot is emptied and tried, and everything is undone. */
    private static boolean isFuelSlot(SlottedStorage<ItemVariant> storage, int index, ItemVariant fuel) {
        var slot = storage.getSlot(index);
        try (Transaction transaction = Transaction.openOuter()) {
            if (!slot.isResourceBlank()) {
                slot.extract(slot.getResource(), slot.getAmount(), transaction);
                if (!slot.isResourceBlank()) {
                    return false;
                }
            }
            return accepts(slot, fuel, transaction)
                    && Fuels.NOT_FUEL.stream().noneMatch(item -> accepts(slot, ItemVariant.of(item), transaction));
        }
    }

    private static boolean accepts(Storage<ItemVariant> slot, ItemVariant variant, Transaction parent) {
        try (Transaction attempt = Transaction.openNested(parent)) {
            return slot.insert(variant, 1, attempt) > 0;
        }
    }

    @Override
    public void takeOutputs(ServerPlayer player, Consumer<ItemStack> receiver) {
        if (size() > MAX_MACHINE_SLOTS) {
            return;
        }
        try (MenuSlots menu = openMenu()) {
            for (Storage<ItemVariant> storage : storages) {
                boolean took = false;
                if (storage instanceof SlottedStorage<ItemVariant> slotted) {
                    for (int index = 0; index < slotted.getSlotCount(); index++) {
                        var slot = slotted.getSlot(index);
                        Held held = new Held(slot.getResource(), slot.getAmount());
                        if (!held.variant().isBlank() && held.amount() > 0 && isOutput(menu, slot, held, () -> refusesBack(slot))) {
                            took |= take(slot, held.variant(), held.amount(), receiver);
                        }
                    }
                } else {
                    for (Held held : contents(storage)) {
                        if (isOutput(menu, storage, held, () -> refusesBack(storage, held))) {
                            took |= take(storage, held.variant(), held.amount(), receiver);
                        }
                    }
                }
                if (took) {
                    break;
                }
            }
            menu.takeByHand(receiver, this::shown);
        }
    }

    @Override
    public boolean isStorage() {
        return MenuSlots.isStorage(player, level, pos, size());
    }

    @Override
    public void take(Action action, ServerPlayer player, ToIntFunction<ItemStack> room, Consumer<ItemStack> receiver) {
        if (action != Action.TAKE_ALL || !isStorage()) {
            takeOutputs(player, receiver);
            return;
        }
        for (Storage<ItemVariant> storage : storages) {
            // Listed first, because a storage may not be changed while its views are being read.
            Set<ItemVariant> variants = new LinkedHashSet<>();
            storage.nonEmptyViews().forEach(view -> variants.add(view.getResource()));
            boolean took = false;
            for (ItemVariant variant : variants) {
                int amount = room.applyAsInt(variant.toStack(1));
                took |= amount > 0 && take(storage, variant, amount, receiver);
            }
            if (took) {
                return;
            }
        }
    }

    private static boolean isOutput(MenuSlots menu, Storage<ItemVariant> from, Held held, BooleanSupplier refusesBack) {
        List<ItemStack> contents = menu.contents();
        ItemStack stack = held.variant().toStack((int) Math.min(held.amount(), Integer.MAX_VALUE));
        List<Slot> shown;
        boolean takenBack;
        try (Transaction attempt = Transaction.openOuter()) {
            if (from.extract(held.variant(), held.amount(), attempt) <= 0) {
                return false;
            }
            shown = menu.changedSince(contents);
            takenBack = MenuSlots.takeBack(shown, stack);
        }
        return menu.areOutput(shown, stack, takenBack, refusesBack.getAsBoolean());
    }

    private record Held(ItemVariant variant, long amount) {
    }

    /** Listed first, because a storage may not be changed while its views are being read. */
    private static List<Held> contents(Storage<ItemVariant> storage) {
        List<Held> contents = new ArrayList<>();
        for (StorageView<ItemVariant> view : storage.nonEmptyViews()) {
            if (contents.size() == MAX_MACHINE_SLOTS) {
                return List.of();
            }
            contents.add(new Held(view.getResource(), view.getAmount()));
        }
        return contents;
    }

    private static boolean take(Storage<ItemVariant> from, ItemVariant variant, long amount, Consumer<ItemStack> receiver) {
        long extracted;
        try (Transaction transaction = Transaction.openOuter()) {
            extracted = from.extract(variant, Math.min(amount, Integer.MAX_VALUE), transaction);
            transaction.commit();
        }
        if (extracted > 0) {
            receiver.accept(variant.toStack((int) extracted));
        }
        return extracted > 0;
    }

    /**
     * Takes the items out and offers them back from every side. A slot that is merely full, or that one side only gives
     * from, fills up again and is storage. Everything is undone.
     */
    private boolean refusesBack(SingleSlotStorage<ItemVariant> slot) {
        ItemVariant variant = slot.getResource();
        try (Transaction transaction = Transaction.openOuter()) {
            long extracted = slot.extract(variant, slot.getAmount(), transaction);
            long left = slot.getAmount();
            for (Storage<ItemVariant> side : storages) {
                List<? extends Storage<ItemVariant>> targets = side instanceof SlottedStorage<ItemVariant> slotted
                        ? slotted.getSlots() : List.of(side);
                for (Storage<ItemVariant> target : targets) {
                    try (Transaction attempt = Transaction.openNested(transaction)) {
                        // Another slot may well take the items: an output can be an ingredient too.
                        if (target.insert(variant, extracted, attempt) > 0
                                && slot.getResource().equals(variant) && slot.getAmount() > left) {
                            return false;
                        }
                    }
                }
            }
            return true;
        }
    }

    /** Without slots there is no telling where the items went back to, so nothing at all may accept them. */
    private boolean refusesBack(Storage<ItemVariant> from, Held held) {
        try (Transaction transaction = Transaction.openOuter()) {
            from.extract(held.variant(), held.amount(), transaction);
            return storages.stream().noneMatch(side -> accepts(side, held.variant(), transaction));
        }
    }
}
