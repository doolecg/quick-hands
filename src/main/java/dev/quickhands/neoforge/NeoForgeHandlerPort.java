package dev.quickhands.neoforge;

import dev.quickhands.item.Action;
import dev.quickhands.item.Fuels;
import dev.quickhands.item.ItemPort;
import dev.quickhands.item.MenuSlots;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

/** A modded block that shows its items through NeoForge's item capability. */
final class NeoForgeHandlerPort implements ItemPort {
    /** Anything larger is storage, such as a whole item network, and trying out every slot of it would be slow. */
    private static final int MAX_MACHINE_SLOTS = 64;

    private final Level level;
    private final BlockPos pos;
    private final @Nullable ServerPlayer player;
    /** The same block seen from each side worth trying, best first. */
    private final List<ResourceHandler<ItemResource>> handlers;

    private NeoForgeHandlerPort(Level level, BlockPos pos, @Nullable ServerPlayer player, List<ResourceHandler<ItemResource>> handlers) {
        this.level = level;
        this.pos = pos;
        this.player = player;
        this.handlers = handlers;
    }

    static @Nullable ItemPort find(Level level, BlockPos pos, Direction face, @Nullable ServerPlayer player) {
        List<@Nullable Direction> sides = new ArrayList<>();
        sides.add(null);
        sides.add(face);
        Collections.addAll(sides, Direction.values());
        Set<ResourceHandler<ItemResource>> handlers = new LinkedHashSet<>();
        for (Direction side : sides) {
            ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, pos, side);
            if (handler != null) {
                handlers.add(handler);
            }
        }
        return handlers.isEmpty() ? null : new NeoForgeHandlerPort(level, pos, player, List.copyOf(handlers));
    }

    private int size() {
        return handlers.stream().mapToInt(ResourceHandler::size).max().orElse(0);
    }

    private MenuSlots openMenu() {
        return size() > MAX_MACHINE_SLOTS ? MenuSlots.none() : MenuSlots.open(player, level, pos, size());
    }

    @Override
    public int insert(ItemStack stack, int amount, boolean forceInput) {
        ItemResource resource = ItemResource.of(stack);
        boolean fuel = Fuels.isFuel(level, stack);
        try (MenuSlots menu = openMenu()) {
            for (ResourceHandler<ItemResource> handler : handlers) {
                List<Integer> order = order(menu, handler, stack, amount, fuel, forceInput);
                try (Transaction transaction = Transaction.openRoot()) {
                    int moved = 0;
                    for (int index : order) {
                        if (moved < amount) {
                            moved += handler.insert(index, resource, amount - moved, transaction);
                        }
                    }
                    if (moved > 0) {
                        transaction.commit();
                        return moved;
                    }
                }
            }
            return menu.insertByHand(stack, amount, fuel, forceInput, this::shown);
        }
    }

    private int shown(ItemStack stack) {
        int count = 0;
        for (ResourceHandler<ItemResource> handler : handlers) {
            for (int index = 0; index < handler.size(); index++) {
                count += handler.getResource(index).matches(stack) ? handler.getAmountAsInt(index) : 0;
            }
        }
        return count;
    }

    /**
     * The slots that may take the item. Fuel slots first for a burnable item, and slots that already hold the item
     * before the others.
     */
    private static List<Integer> order(MenuSlots menu, ResourceHandler<ItemResource> handler, ItemStack stack, int amount, boolean fuel,
            boolean forceInput) {
        ItemResource resource = ItemResource.of(stack);
        List<ItemStack> contents = menu.contents();
        List<Integer> fuelSlots = new ArrayList<>();
        List<Integer> others = new ArrayList<>();
        for (int index = 0; index < handler.size(); index++) {
            List<Slot> shown;
            try (Transaction attempt = Transaction.openRoot()) {
                handler.insert(index, resource, amount, attempt);
                shown = menu.changedSince(contents);
            }
            boolean fuelSlot = fuel && (isFuelSlot(handler, index, resource) || MenuSlots.areForFuel(shown, stack));
            if (MenuSlots.take(shown, stack) && (!fuelSlot || !forceInput)) {
                List<Integer> group = fuelSlot ? fuelSlots : others;
                group.add(index);
            }
        }
        List<Integer> order = new ArrayList<>();
        for (List<Integer> group : List.of(fuelSlots, others)) {
            group.stream().filter(index -> handler.getResource(index).equals(resource)).forEach(order::add);
            group.stream().filter(index -> !handler.getResource(index).equals(resource)).forEach(order::add);
        }
        return order;
    }

    private static boolean isFuelSlot(ResourceHandler<ItemResource> handler, int index, ItemResource fuel) {
        return handler.isValid(index, fuel)
                && Fuels.NOT_FUEL.stream().noneMatch(item -> handler.isValid(index, ItemResource.of(item)));
    }

    @Override
    public void takeOutputs(ServerPlayer player, Consumer<ItemStack> receiver) {
        if (size() > MAX_MACHINE_SLOTS) {
            return;
        }
        try (MenuSlots menu = openMenu()) {
            for (ResourceHandler<ItemResource> handler : handlers) {
                boolean took = false;
                for (int index = 0; index < handler.size(); index++) {
                    ItemResource resource = handler.getResource(index);
                    int amount = handler.getAmountAsInt(index);
                    if (!resource.isEmpty() && amount > 0 && isOutput(menu, handler, index, resource, amount)) {
                        int extracted;
                        try (Transaction transaction = Transaction.openRoot()) {
                            extracted = handler.extract(index, resource, amount, transaction);
                            transaction.commit();
                        }
                        if (extracted > 0) {
                            receiver.accept(resource.toStack(extracted));
                            took = true;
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
        for (ResourceHandler<ItemResource> handler : handlers) {
            boolean took = false;
            for (int index = 0; index < handler.size(); index++) {
                ItemResource resource = handler.getResource(index);
                int amount = resource.isEmpty() ? 0 : Math.min(handler.getAmountAsInt(index), room.applyAsInt(resource.toStack(1)));
                if (amount > 0) {
                    int extracted;
                    try (Transaction transaction = Transaction.openRoot()) {
                        extracted = handler.extract(index, resource, amount, transaction);
                        transaction.commit();
                    }
                    if (extracted > 0) {
                        receiver.accept(resource.toStack(extracted));
                        took = true;
                    }
                }
            }
            if (took) {
                return;
            }
        }
    }

    private boolean isOutput(MenuSlots menu, ResourceHandler<ItemResource> handler, int index, ItemResource resource, int amount) {
        List<ItemStack> contents = menu.contents();
        ItemStack held = resource.toStack(amount);
        List<Slot> shown;
        boolean takenBack;
        try (Transaction attempt = Transaction.openRoot()) {
            if (handler.extract(index, resource, amount, attempt) <= 0) {
                return false;
            }
            shown = menu.changedSince(contents);
            takenBack = MenuSlots.takeBack(shown, held);
        }
        return menu.areOutput(shown, held, takenBack, refusesBack(handler, index, resource, amount));
    }

    /**
     * Takes the items out and offers them back from every side. A slot that is merely full, or that one side only gives
     * from, fills up again and is storage. Everything is undone.
     */
    private boolean refusesBack(ResourceHandler<ItemResource> handler, int index, ItemResource resource, int amount) {
        try (Transaction transaction = Transaction.openRoot()) {
            int extracted = handler.extract(index, resource, amount, transaction);
            long left = handler.getAmountAsLong(index);
            for (ResourceHandler<ItemResource> side : handlers) {
                for (int slot = 0; slot < side.size(); slot++) {
                    try (Transaction attempt = Transaction.open(transaction)) {
                        // Another slot may well take the items: an output can be an ingredient too.
                        if (side.insert(slot, resource, extracted, attempt) > 0
                                && handler.getResource(index).equals(resource) && handler.getAmountAsLong(index) > left) {
                            return false;
                        }
                    }
                }
            }
            return true;
        }
    }
}
