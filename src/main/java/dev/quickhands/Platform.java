package dev.quickhands;

import dev.quickhands.item.ItemPort;
import java.nio.file.Path;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/** What the two loaders do differently. */
public interface Platform {
    Path configDir();

    boolean isDedicatedServer();

    /**
     * The items of a modded block through the loader's item transfer API, or null when it offers none.
     *
     * @param player who moves the items, or null on a client, where nothing is moved
     */
    @Nullable
    ItemPort findHandler(Level level, BlockPos pos, Direction face, @Nullable ServerPlayer player);

    /** Posts the loader's right-click event. False when another mod refused or claimed the click. */
    boolean allowsUse(ServerPlayer player, BlockHitResult hit);

    /** Whether a furnace burns the item, with what other mods added through the loader. */
    boolean isFuel(Level level, ItemStack stack);

    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);
}
