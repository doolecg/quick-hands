package dev.quickhands.neoforge;

import dev.quickhands.Platform;
import dev.quickhands.item.ItemPort;
import java.nio.file.Path;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.Nullable;

final class NeoForgePlatform implements Platform {
    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isDedicatedServer() {
        return FMLEnvironment.getDist() == Dist.DEDICATED_SERVER;
    }

    @Override
    public @Nullable ItemPort findHandler(Level level, BlockPos pos, Direction face, @Nullable ServerPlayer player) {
        return NeoForgeHandlerPort.find(level, pos, face, player);
    }

    @Override
    public boolean allowsUse(ServerPlayer player, BlockHitResult hit) {
        var event = CommonHooks.onRightClickBlock(player, InteractionHand.MAIN_HAND, hit.getBlockPos(), hit);
        return !event.isCanceled() && !event.getUseBlock().isFalse();
    }

    @Override
    public boolean isFuel(Level level, ItemStack stack) {
        return stack.getBurnTime(null, level.fuelValues()) > 0;
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if (player.connection.hasChannel(payload.type())) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }
}
