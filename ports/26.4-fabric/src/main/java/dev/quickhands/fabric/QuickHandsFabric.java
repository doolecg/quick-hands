package dev.quickhands.fabric;

import dev.quickhands.QuickHands;
import dev.quickhands.network.Payloads;
import dev.quickhands.server.ServerSweeps;
import java.util.function.BiConsumer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class QuickHandsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        QuickHands.init(new FabricPlatform());
        if (QuickHands.platform().isDedicatedServer() && !QuickHands.config().enabled()) {
            // With no channels, clients see a server without the mod and say so.
            QuickHands.LOGGER.info("Switched off in config/quickhands.json");
            return;
        }
        receive(Payloads.TouchBlocks.TYPE, Payloads.TouchBlocks.CODEC, ServerSweeps::touch);
        receive(Payloads.Release.TYPE, Payloads.Release.CODEC, ServerSweeps::release);
        receive(Payloads.Cancel.TYPE, Payloads.Cancel.CODEC, (player, message) -> ServerSweeps.cancel(player));
        receive(Payloads.Collect.TYPE, Payloads.Collect.CODEC, ServerSweeps::collect);
        receive(Payloads.Act.TYPE, Payloads.Act.CODEC, ServerSweeps::act);
        PayloadTypeRegistry.clientboundPlay().register(Payloads.Result.TYPE, Payloads.Result.CODEC);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> ServerSweeps.forget(handler.getPlayer().getUUID()));
    }

    private static <T extends CustomPacketPayload> void receive(CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec, BiConsumer<ServerPlayer, T> action) {
        PayloadTypeRegistry.serverboundPlay().register(type, codec);
        ServerPlayNetworking.registerGlobalReceiver(type, (message, context) -> action.accept(context.player(), message));
    }
}
