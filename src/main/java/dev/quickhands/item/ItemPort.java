package dev.quickhands.item;

import java.util.function.Consumer;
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

    /**
     * Takes out everything in the output slots, and nothing from storage. Each stack is handed over as soon as it has
     * left the block, so that nothing is lost when a machine from another mod fails halfway.
     */
    void takeOutputs(ServerPlayer player, Consumer<ItemStack> receiver);
}
