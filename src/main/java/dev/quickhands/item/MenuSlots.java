package dev.quickhands.item;

import dev.quickhands.QuickHands;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import org.jspecify.annotations.Nullable;

/**
 * What a block's own menu says about its slots. Many machines let pipes put anything anywhere, and only their menu
 * knows which slot is for an ingredient, which for an upgrade and which only gives. The menu is made as if the player
 * had opened the block, and is never shown.
 */
public final class MenuSlots implements AutoCloseable {
    /** Worth nothing, for the blocks that turn what they are given into something else at once. */
    private static final Item MARKER = Items.BARRIER;

    private final @Nullable ServerPlayer player;
    private final @Nullable AbstractContainerMenu menu;

    private MenuSlots(@Nullable ServerPlayer player, @Nullable AbstractContainerMenu menu) {
        this.player = player;
        this.menu = menu;
    }

    /** For a block whose slots need no second opinion. */
    public static MenuSlots none() {
        return new MenuSlots(null, null);
    }

    /** @param size how many slots the block has */
    public static MenuSlots open(@Nullable ServerPlayer player, Level level, BlockPos pos, int size) {
        // Opening a chest would play its sound, and a chest has no slots with rules.
        if (player == null || level.getBlockEntity(pos) instanceof LidBlockEntity) {
            return none();
        }
        try {
            MenuProvider provider = level.getBlockState(pos).getMenuProvider(level, pos);
            if (provider == null && level.getBlockEntity(pos) instanceof MenuProvider blockEntity) {
                provider = blockEntity;
            }
            if (provider == null) {
                return none();
            }
            MenuSlots menu = new MenuSlots(player, provider.createMenu(0, player.getInventory(), player));
            // Storage with a slot or two that show what is inside. They say nothing about the rest.
            if (menu.ownSlots().count() * 2 < size) {
                menu.close();
                return none();
            }
            return menu;
        } catch (RuntimeException e) {
            QuickHands.LOGGER.debug("The menu of the block at {} could not be read", pos, e);
            return none();
        }
    }

    /** Whether a player can open the block and put anything in any of its slots, as in a chest. */
    public static boolean isStorage(@Nullable ServerPlayer player, Level level, BlockPos pos, int size) {
        if (player == null) {
            return false;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof LidBlockEntity) {
            return true;
        }
        try {
            if (!(blockEntity instanceof MenuProvider) && level.getBlockState(pos).getMenuProvider(level, pos) == null) {
                return false;
            }
        } catch (RuntimeException e) {
            return false;
        }
        try (MenuSlots menu = open(player, level, pos, size)) {
            return menu.menu != null && menu.ownSlots().findAny().isPresent()
                    && menu.ownSlots().allMatch(slot -> takesAnything(slot) && slot.mayPickup(player));
        }
    }

    /** What every slot holds now, to be handed to {@link #changedSince}. */
    public List<ItemStack> contents() {
        return menu == null ? List.of() : menu.slots.stream().map(slot -> slot.getItem().copy()).toList();
    }

    /** The slots that show a change. Empty when the menu does not show the place where it happened. */
    public List<Slot> changedSince(List<ItemStack> contents) {
        return IntStream.range(0, contents.size())
                .filter(index -> !ItemStack.matches(contents.get(index), menu.slots.get(index).getItem()))
                .mapToObj(index -> menu.slots.get(index))
                .toList();
    }

    /** The slots that show this very stack. */
    public List<Slot> showing(ItemStack held) {
        List<Slot> same = ownSlots().filter(slot -> slot.getItem() == held).toList();
        // Some blocks only hand out copies.
        return same.isEmpty() ? ownSlots().filter(slot -> ItemStack.matches(slot.getItem(), held)).toList() : same;
    }

    /**
     * For each place in the block, the slots that show it. An empty place is found by putting something in the empty
     * slots of the menu for a moment, because an item handler can only be asked and not tried out.
     */
    public List<List<Slot>> showing(int size, IntFunction<ItemStack> places) {
        List<List<Slot>> shown = new ArrayList<>();
        for (int index = 0; index < size; index++) {
            ItemStack held = places.apply(index);
            shown.add(held.isEmpty() ? new ArrayList<>() : showing(held));
        }
        List<Integer> empty = IntStream.range(0, size).filter(index -> places.apply(index).isEmpty()).boxed().toList();
        for (Slot slot : ownSlots().filter(slot -> !slot.hasItem()).toList()) {
            try {
                slot.set(new ItemStack(MARKER));
                empty.stream().filter(index -> places.apply(index).is(MARKER)).forEach(index -> shown.get(index).add(slot));
            } catch (RuntimeException e) {
                QuickHands.LOGGER.debug("A slot could not be tried out", e);
            } finally {
                clear(slot);
            }
        }
        return shown;
    }

    private static void clear(Slot slot) {
        try {
            slot.set(ItemStack.EMPTY);
        } catch (RuntimeException e) {
            QuickHands.LOGGER.debug("A slot could not be cleared", e);
        }
    }

    /** Whether a player could put the stack there by hand. True when the menu shows nothing. */
    public static boolean take(List<Slot> slots, ItemStack stack) {
        return slots.stream().allMatch(slot -> slot.mayPlace(stack));
    }

    public static boolean areForFuel(List<Slot> slots, ItemStack fuel) {
        return !slots.isEmpty() && take(slots, fuel)
                && slots.stream().noneMatch(slot -> Fuels.NOT_FUEL.stream().anyMatch(item -> slot.mayPlace(new ItemStack(item))));
    }

    /** Whether any of the slots, just emptied, would take the stack back. A full upgrade slot may refuse what it holds. */
    public static boolean takeBack(List<Slot> slots, ItemStack held) {
        return slots.stream().anyMatch(slot -> slot.mayPlace(held));
    }

    /** The same for full slots, which are emptied for a moment. */
    public static boolean takeBackWhenEmpty(List<Slot> slots, ItemStack held) {
        return slots.stream().anyMatch(slot -> {
            ItemStack before = slot.getItem();
            try {
                slot.set(ItemStack.EMPTY);
            } catch (RuntimeException e) {
                // It can only be read.
                return false;
            }
            try {
                return slot.mayPlace(held);
            } finally {
                slot.set(before);
            }
        });
    }

    /**
     * Whether the slots are an output.
     *
     * @param takenBack what {@link #takeBack} said while they were empty
     * @param refused whether the item handler refuses to take the stack back, which decides when the menu does not
     */
    public boolean areOutput(List<Slot> slots, ItemStack held, boolean takenBack, boolean refused) {
        if (!slots.isEmpty() && !takenBack && slots.stream().noneMatch(slot -> slot.mayPlace(held))) {
            return slots.stream().allMatch(slot -> slot.mayPickup(player));
        }
        // A slot that takes this item and not just any item is for an ingredient or an upgrade.
        return refused && slots.stream().allMatch(MenuSlots::takesAnything);
    }

    private static boolean takesAnything(Slot slot) {
        return Fuels.NOT_FUEL.stream().allMatch(item -> slot.mayPlace(new ItemStack(item)));
    }

    /** Whether there is nothing to go by. */
    public boolean isEmpty() {
        return menu == null || usable().isEmpty();
    }

    /**
     * Puts items in the way a click in the menu does, for a machine that pipes cannot fill. Returns how many went in.
     *
     * @param shown how many of an item the block itself shows, which tells its slots from filters that only show a picture
     */
    public int insertByHand(ItemStack stack, int amount, boolean fuel, boolean forceInput, ToIntFunction<ItemStack> shown) {
        List<Slot> fuelSlots = new ArrayList<>();
        List<Slot> others = new ArrayList<>();
        for (Slot slot : usable()) {
            if (slot.mayPlace(stack)) {
                (fuel && areForFuel(List.of(slot), stack) ? fuelSlots : others).add(slot);
            }
        }
        // The slots that already hold the item come before the others.
        Comparator<Slot> toppingUp = Comparator.comparing(slot -> !ItemStack.isSameItemSameComponents(slot.getItem(), stack));
        fuelSlots.sort(toppingUp);
        others.sort(toppingUp);
        if (forceInput) {
            fuelSlots.clear();
        }
        fuelSlots.addAll(others);
        int moved = 0;
        for (Slot slot : fuelSlots) {
            if (moved < amount) {
                try {
                    moved += insertByHand(slot, stack.copyWithCount(amount - moved), shown);
                } catch (RuntimeException e) {
                    // What went in before must still be counted, or it would stay in the hand as well.
                    QuickHands.LOGGER.error("A slot failed while items were put in", e);
                    return moved;
                }
            }
        }
        return moved;
    }

    private static int insertByHand(Slot slot, ItemStack offered, ToIntFunction<ItemStack> shown) {
        ItemStack before = slot.getItem().copy();
        ItemStack kind = offered.copy();
        int count = offered.getCount();
        int shownBefore = shown.applyAsInt(kind);
        int moved = count - slot.safeInsert(offered).getCount();
        if (moved > 0 && shown.applyAsInt(kind) - shownBefore < moved) {
            slot.set(before);
            return 0;
        }
        return moved;
    }

    /** Empties the output slots the way a click in the menu does, for a machine that pipes cannot empty. */
    public void takeByHand(Consumer<ItemStack> receiver, ToIntFunction<ItemStack> shown) {
        for (Slot slot : usable()) {
            ItemStack held = slot.getItem().copy();
            if (held.isEmpty() || slot.mayPlace(held)) {
                continue;
            }
            int shownBefore = shown.applyAsInt(held);
            ItemStack taken = slot.tryRemove(held.getCount(), Integer.MAX_VALUE, player).orElse(ItemStack.EMPTY);
            if (taken.isEmpty()) {
                continue;
            }
            if (shownBefore - shown.applyAsInt(held) < taken.getCount() || takeBack(List.of(slot), held)) {
                slot.set(held);
                continue;
            }
            try {
                slot.onTake(player, taken);
            } finally {
                receiver.accept(taken);
            }
        }
    }

    /** The slots of the block that the menu has in use. A furnace with several modes hides those of the other modes. */
    private List<Slot> usable() {
        return ownSlots().filter(Slot::isActive).toList();
    }

    private Stream<Slot> ownSlots() {
        return menu == null ? Stream.empty() : menu.slots.stream().filter(slot -> !(slot.container instanceof Inventory));
    }

    /** Never fails, because items may already have been moved. */
    @Override
    public void close() {
        if (menu != null) {
            try {
                menu.removed(player);
            } catch (RuntimeException e) {
                QuickHands.LOGGER.debug("A menu could not be closed", e);
            }
        }
    }
}
