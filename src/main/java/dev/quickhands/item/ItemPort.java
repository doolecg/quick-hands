package dev.quickhands.item;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** The way items go into and come out of one block. */
public interface ItemPort {
    /**
     * Puts in up to {@code amount} of the stack and returns how many went in. Never changes the stack passed in.
     *
     * @param forceInput keeps a burnable item out of the fuel slot
     */
    int insert(ItemStack stack, int amount, boolean forceInput);

    /**
     * Whether this kind of item has a place here at all, full or not. The client asks, to show no share where nothing
     * would go in. True when it cannot tell.
     */
    default boolean accepts(ItemStack stack, boolean forceInput) {
        return true;
    }

    /** The most of this item the block could hold if it were empty. The client asks, to show no share above it. */
    default int most(ItemStack stack) {
        return Integer.MAX_VALUE;
    }

    /**
     * Takes out everything in the output slots, and nothing from storage. Each stack is handed over as soon as it has
     * left the block, so that nothing is lost when a machine from another mod fails halfway.
     */
    void takeOutputs(ServerPlayer player, Consumer<ItemStack> receiver);

    /** The buttons that make sense for this block. The client asks. */
    default List<Action> actions() {
        return List.of(Action.TAKE_ALL, Action.TAKE_OUTPUT, Action.PUT_ALL);
    }

    /**
     * Does what a take button says. Nothing is taken out of storage or an input slot that the player has no room for.
     *
     * @param room how many more of an item the player can carry
     */
    default void take(Action action, ServerPlayer player, ToIntFunction<ItemStack> room, Consumer<ItemStack> receiver) {
        takeOutputs(player, receiver);
    }

    /** Whether it holds anything, as a chest does. Only the server can tell. */
    default boolean isStorage() {
        return false;
    }
}
