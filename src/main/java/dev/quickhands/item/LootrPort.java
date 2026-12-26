package dev.quickhands.item;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/**
 * A chest, barrel or shulker box of the mod Lootr, which holds other loot for each player. Things can be taken from it,
 * but nothing goes in: it would be gone when the loot is renewed.
 */
public final class LootrPort implements ItemPort {
    private final BlockPos pos;

    public LootrPort(BlockPos pos) {
        this.pos = pos;
    }

    @Override
    public int insert(ItemStack stack, int amount, boolean forceInput) {
        return 0;
    }

    @Override
    public boolean accepts(ItemStack stack, boolean forceInput) {
        return false;
    }

    @Override
    public void takeOutputs(ServerPlayer player, Consumer<ItemStack> receiver) {
        // Storage is never collected from.
    }

    @Override
    public List<Action> actions() {
        return List.of(Action.TAKE_ALL);
    }

    @Override
    public void take(Action action, ServerPlayer player, ToIntFunction<ItemStack> room, Consumer<ItemStack> receiver) {
        Container loot = action == Action.TAKE_ALL ? Lootr.open(player, pos) : null;
        if (loot != null) {
            Slots.takeAll(loot, room, receiver);
        }
    }
}
