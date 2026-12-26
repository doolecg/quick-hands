package dev.quickhands.item;

import dev.quickhands.QuickHands;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

/** The few calls into the mod Lootr, by name, because it need not be there. They are the same on both loaders. */
public final class Lootr {
    private static final String API = "noobanidus.mods.lootr.common.api.";

    private static final @Nullable Class<?> BLOCK_ENTITY = find("data.blockentity.ILootrBlockEntity");

    private Lootr() {
    }

    /** Whether the block is a chest or the like that belongs to Lootr. Its pots and its sand are not opened by hand. */
    public static boolean owns(@Nullable BlockEntity blockEntity) {
        return BLOCK_ENTITY != null && BLOCK_ENTITY.isInstance(blockEntity) && blockEntity instanceof MenuProvider;
    }

    /**
     * What the container holds for this player, or null when it cannot be opened. Lootr does all it does when a player
     * opens it, such as filling it, counting it and starting its timers, but shows no screen.
     */
    static @Nullable Container open(ServerPlayer player, BlockPos pos) {
        try {
            Class<?> api = Class.forName(API + "LootrAPI");
            Class<?> container = Class.forName(API + "data.ILootrContainerInstance");
            Class<?> menuBuilder = Class.forName(API + "interfaces.container.IMenuBuilder");
            Object instance = instance(container, player.level(), pos);
            if (instance == null || !(boolean) container.getMethod("canPlayerOpen", ServerPlayer.class).invoke(instance, player)) {
                return null;
            }
            boolean withoutScreen = true;
            Method open = Class.forName(API + "interfaces.lootr.ILootrAPI")
                    .getMethod("handleInstanceOpen", container, ServerPlayer.class, menuBuilder, boolean.class);
            try {
                open.invoke(api.getField("INSTANCE").get(null), instance, player, null, withoutScreen);
            } catch (InvocationTargetException e) {
                // It shows the lid as opened near the end. The loot is there all the same.
                QuickHands.LOGGER.warn("Lootr did not finish opening the container at {}", pos, e.getCause());
            }
            // A container that has decayed is gone by now.
            instance = owns(player.level().getBlockEntity(pos)) ? instance(container, player.level(), pos) : null;
            return instance == null ? null
                    : (Container) api.getMethod("getInventory", container, ServerPlayer.class).invoke(null, instance, player);
        } catch (ReflectiveOperationException e) {
            QuickHands.LOGGER.error("Lootr's container at {} could not be opened. This version of Lootr may not fit.", pos, e);
            return null;
        }
    }

    private static @Nullable Object instance(Class<?> container, Level level, BlockPos pos) throws ReflectiveOperationException {
        return container.getMethod("of", BlockPos.class, Level.class).invoke(null, pos, level);
    }

    private static @Nullable Class<?> find(String name) {
        try {
            return Class.forName(API + name, false, Lootr.class.getClassLoader());
        } catch (ClassNotFoundException | LinkageError e) {
            return null;
        }
    }
}
