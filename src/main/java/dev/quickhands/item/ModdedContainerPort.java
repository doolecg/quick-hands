package dev.quickhands.item;

import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** A block from another mod that is a plain container. Its menu tells a machine from a chest. */
public final class ModdedContainerPort implements ItemPort {
    private final Container container;
    private final Level level;
    private final BlockPos pos;
    private final @Nullable ServerPlayer player;

    public ModdedContainerPort(Container container, Level level, BlockPos pos, @Nullable ServerPlayer player) {
        this.container = container;
        this.level = level;
        this.pos = pos;
        this.player = player;
    }

    @Override
    public int insert(ItemStack stack, int amount, boolean forceInput) {
        try (MenuSlots menu = MenuSlots.open(player, level, pos, container.getContainerSize())) {
            return menu.isEmpty()
                    ? new ContainerPort(container, false).insert(stack, amount, forceInput)
                    : menu.insertByHand(stack, amount, Fuels.isFuel(level, stack), forceInput, this::shown);
        }
    }

    @Override
    public void takeOutputs(ServerPlayer player, Consumer<ItemStack> receiver) {
        try (MenuSlots menu = MenuSlots.open(player, level, pos, container.getContainerSize())) {
            menu.takeByHand(receiver, this::shown);
        }
    }

    @Override
    public void take(Action action, ServerPlayer player, ToIntFunction<ItemStack> room, Consumer<ItemStack> receiver) {
        if (action == Action.TAKE_ALL && isStorage()) {
            Slots.takeAll(container, room, receiver);
        } else {
            takeOutputs(player, receiver);
        }
    }

    @Override
    public boolean isStorage() {
        return MenuSlots.isStorage(player, level, pos, container.getContainerSize());
    }

    private int shown(ItemStack stack) {
        int count = 0;
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack held = container.getItem(slot);
            count += ItemStack.isSameItemSameComponents(held, stack) ? held.getCount() : 0;
        }
        return count;
    }
}
