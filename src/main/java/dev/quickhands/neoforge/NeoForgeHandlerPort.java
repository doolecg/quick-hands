package dev.quickhands.neoforge;

import dev.quickhands.QuickHands;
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
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.jspecify.annotations.Nullable;

/** A modded block that shows its items through NeoForge's item capability. */
final class NeoForgeHandlerPort implements ItemPort {
    /** Anything larger is storage, such as a whole item network, and trying out every slot of it would be slow. */
    private static final int MAX_MACHINE_SLOTS = 64;

    /** One slot of the block, seen from one side. */
    private record Place(IItemHandler handler, int index) {
        boolean accepts(ItemStack stack) {
            return handler.isItemValid(index, stack) && handler.insertItem(index, stack, true).getCount() < stack.getCount();
        }
    }

    private final Level level;
    private final BlockPos pos;
    private final @Nullable ServerPlayer player;
    /** The same block seen from each side worth trying, best first. */
    private final List<IItemHandler> handlers;

    private NeoForgeHandlerPort(Level level, BlockPos pos, @Nullable ServerPlayer player, List<IItemHandler> handlers) {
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
        Set<IItemHandler> handlers = new LinkedHashSet<>();
        for (Direction side : sides) {
            IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
            if (handler != null) {
                handlers.add(handler);
            }
        }
        return handlers.isEmpty() ? null : new NeoForgeHandlerPort(level, pos, player, List.copyOf(handlers));
    }

    private int size() {
        return handlers.stream().mapToInt(IItemHandler::getSlots).max().orElse(0);
    }

    private MenuSlots openMenu() {
        return size() > MAX_MACHINE_SLOTS ? MenuSlots.none() : MenuSlots.open(player, level, pos, size());
    }

    @Override
    public int insert(ItemStack stack, int amount, boolean forceInput) {
        boolean fuel = Fuels.isFuel(level, stack);
        try (MenuSlots menu = openMenu()) {
            for (IItemHandler handler : handlers) {
                int moved = 0;
                for (int index : order(menu, handler, stack, amount, fuel, forceInput)) {
                    try {
                        moved += insert(handler, index, stack, amount - moved);
                    } catch (RuntimeException e) {
                        if (moved == 0) {
                            throw e;
                        }
                        // What went in before must still be counted, or it would stay in the hand as well.
                        QuickHands.LOGGER.error("The block at {} failed while items were put in", pos, e);
                        return moved;
                    }
                }
                if (moved > 0) {
                    return moved;
                }
            }
            return menu.insertByHand(stack, amount, fuel, forceInput, this::shown);
        }
    }

    /** A stack at a time, because a handler need not expect more. */
    private static int insert(IItemHandler handler, int index, ItemStack stack, int amount) {
        int moved = 0;
        while (moved < amount) {
            int offered = Math.min(amount - moved, stack.getMaxStackSize());
            int left = handler.insertItem(index, stack.copyWithCount(offered), false).getCount();
            moved += offered - left;
            if (left > 0) {
                break;
            }
        }
        return moved;
    }

    private int shown(ItemStack stack) {
        int count = 0;
        for (IItemHandler handler : handlers) {
            for (int index = 0; index < handler.getSlots(); index++) {
                ItemStack held = handler.getStackInSlot(index);
                count += ItemStack.isSameItemSameComponents(held, stack) ? held.getCount() : 0;
            }
        }
        return count;
    }

    /**
     * The slots that may take the item. Fuel slots first for a burnable item, and slots that already hold the item
     * before the others.
     */
    private static List<Integer> order(MenuSlots menu, IItemHandler handler, ItemStack stack, int amount, boolean fuel, boolean forceInput) {
        ItemStack offered = stack.copyWithCount(Math.min(amount, stack.getMaxStackSize()));
        List<Integer> open = new ArrayList<>();
        for (int index = 0; index < handler.getSlots(); index++) {
            if (handler.insertItem(index, offered, true).getCount() < offered.getCount()) {
                open.add(index);
            }
        }
        if (open.isEmpty()) {
            return open;
        }
        List<List<Slot>> shownAt = menu.showing(handler.getSlots(), handler::getStackInSlot);
        List<Integer> fuelSlots = new ArrayList<>();
        List<Integer> others = new ArrayList<>();
        for (int index : open) {
            List<Slot> shown = shownAt.get(index);
            boolean fuelSlot = fuel && (isFuelSlot(handler, index, stack) || MenuSlots.areForFuel(shown, stack));
            if (MenuSlots.take(shown, stack) && (!fuelSlot || !forceInput)) {
                List<Integer> group = fuelSlot ? fuelSlots : others;
                group.add(index);
            }
        }
        List<Integer> order = new ArrayList<>();
        for (List<Integer> group : List.of(fuelSlots, others)) {
            group.stream().filter(index -> !handler.getStackInSlot(index).isEmpty()).forEach(order::add);
            group.stream().filter(index -> handler.getStackInSlot(index).isEmpty()).forEach(order::add);
        }
        return order;
    }

    private static boolean isFuelSlot(IItemHandler handler, int index, ItemStack fuel) {
        return handler.isItemValid(index, fuel)
                && Fuels.NOT_FUEL.stream().noneMatch(item -> handler.isItemValid(index, new ItemStack(item)));
    }

    @Override
    public void takeOutputs(ServerPlayer player, Consumer<ItemStack> receiver) {
        if (size() > MAX_MACHINE_SLOTS) {
            return;
        }
        try (MenuSlots menu = openMenu()) {
            for (IItemHandler handler : handlers) {
                boolean took = false;
                for (int index = 0; index < handler.getSlots(); index++) {
                    ItemStack held = handler.getStackInSlot(index);
                    if (!held.isEmpty() && isOutput(menu, new Place(handler, index), held, receiver)) {
                        extract(handler, index, handler.getStackInSlot(index).getCount(), receiver);
                        took = true;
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
        for (IItemHandler handler : handlers) {
            boolean took = false;
            for (int index = 0; index < handler.getSlots(); index++) {
                ItemStack held = handler.getStackInSlot(index);
                took |= !held.isEmpty() && extract(handler, index, Math.min(held.getCount(), room.applyAsInt(held)), receiver);
            }
            if (took) {
                return;
            }
        }
    }

    /** A handler gives no more than a stack at once, even from a slot that holds more. */
    private static boolean extract(IItemHandler handler, int index, int amount, Consumer<ItemStack> receiver) {
        int taken = 0;
        while (taken < amount) {
            ItemStack stack = handler.extractItem(index, amount - taken, false);
            if (stack.isEmpty()) {
                break;
            }
            taken += stack.getCount();
            receiver.accept(stack);
        }
        return taken > 0;
    }

    /** @param receiver gets what had to be taken out to be sure, and only when the slot is an output */
    private boolean isOutput(MenuSlots menu, Place place, ItemStack held, Consumer<ItemStack> receiver) {
        if (place.handler().extractItem(place.index(), 1, true).isEmpty()) {
            return false;
        }
        List<Slot> shown = menu.showing(held);
        ItemStack kind = held.copy();
        boolean takenBack = MenuSlots.takeBack(shown, kind) || MenuSlots.takeBackWhenEmpty(shown, kind);
        // The menu decides if it can. Otherwise the slot has to be tried out, which is left for last.
        return menu.areOutput(shown, kind, takenBack, true)
                && (!shown.isEmpty() && !takenBack || refusesBack(place, held, receiver));
    }

    /**
     * Whether no side puts the item back where it is. A slot that is merely full, or that one side only gives from, is
     * storage. A handler says what goes in only when there is room, so one item is taken out of a full slot.
     */
    private boolean refusesBack(Place place, ItemStack held, Consumer<ItemStack> receiver) {
        List<Place> sides = new ArrayList<>(List.of(place));
        for (IItemHandler side : handlers) {
            if (side != place.handler()) {
                // Another slot may well take the items: an output can be an ingredient too.
                List<Place> same = places(side, stack -> stack == held);
                // Some blocks only hand out copies.
                sides.addAll(same.isEmpty() ? places(side, stack -> ItemStack.matches(stack, held)) : same);
            }
        }
        ItemStack one = held.copyWithCount(1);
        if (sides.stream().noneMatch(side -> side.handler().isItemValid(side.index(), one))) {
            return true;
        }
        if (held.getCount() < Math.min(place.handler().getSlotLimit(place.index()), held.getMaxStackSize())) {
            return sides.stream().noneMatch(side -> side.accepts(one));
        }
        ItemStack out = place.handler().extractItem(place.index(), 1, false);
        for (Place side : sides) {
            if (!out.isEmpty() && side.accepts(out)) {
                out = side.handler().insertItem(side.index(), out, false);
                if (out.isEmpty()) {
                    return false;
                }
            }
        }
        if (out.isEmpty()) {
            return false;
        }
        receiver.accept(out);
        return true;
    }

    private static List<Place> places(IItemHandler side, Predicate<ItemStack> held) {
        return IntStream.range(0, side.getSlots()).filter(index -> held.test(side.getStackInSlot(index)))
                .mapToObj(index -> new Place(side, index)).toList();
    }
}
