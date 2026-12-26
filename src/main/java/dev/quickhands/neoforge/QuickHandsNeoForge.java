package dev.quickhands.neoforge;

import dev.quickhands.QuickHands;
import dev.quickhands.network.Payloads;
import dev.quickhands.server.ServerSweeps;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

@Mod(QuickHands.MOD_ID)
public final class QuickHandsNeoForge {
    /** Set by the client, whose classes a server must not load. */
    static Consumer<Payloads.Result> onResult = message -> {
    };

    public QuickHandsNeoForge(IEventBus modBus) {
        QuickHands.init(new NeoForgePlatform());
        if (QuickHands.platform().isDedicatedServer() && !QuickHands.config().enabled()) {
            // With no channels, clients see a server without the mod and say so.
            QuickHands.LOGGER.info("Switched off in config/quickhands.json");
            return;
        }
        modBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("2").optional()
                .playToServer(Payloads.TouchBlocks.TYPE, Payloads.TouchBlocks.CODEC, handler(ServerSweeps::touch))
                .playToServer(Payloads.Release.TYPE, Payloads.Release.CODEC, handler(ServerSweeps::release))
                .playToServer(Payloads.Cancel.TYPE, Payloads.Cancel.CODEC, handler((player, message) -> ServerSweeps.cancel(player)))
                .playToServer(Payloads.Collect.TYPE, Payloads.Collect.CODEC, handler(ServerSweeps::collect))
                .playToServer(Payloads.Act.TYPE, Payloads.Act.CODEC, handler(ServerSweeps::act))
                .playToClient(Payloads.Result.TYPE, Payloads.Result.CODEC, (message, context) -> onResult.accept(message)));
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class, event -> ServerSweeps.forget(event.getEntity().getUUID()));
    }

    private static <T extends CustomPacketPayload> IPayloadHandler<T> handler(BiConsumer<ServerPlayer, T> action) {
        return (message, context) -> action.accept((ServerPlayer) context.player(), message);
    }
}
