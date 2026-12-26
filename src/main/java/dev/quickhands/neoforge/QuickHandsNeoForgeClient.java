package dev.quickhands.neoforge;

import dev.quickhands.QuickHands;
import dev.quickhands.client.Keys;
import dev.quickhands.client.MouseMode;
import dev.quickhands.network.Payloads;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderHudEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = QuickHands.MOD_ID, dist = Dist.CLIENT)
public final class QuickHandsNeoForgeClient {
    public QuickHandsNeoForgeClient(IEventBus modBus) {
        MouseMode mouseMode = MouseMode.get();
        mouseMode.setLink(new MouseMode.Link() {
            @Override
            public boolean serverHasMod() {
                var connection = Minecraft.getInstance().getConnection();
                return connection != null && connection.hasChannel(Payloads.Release.TYPE);
            }

            @Override
            public void send(CustomPacketPayload payload) {
                ClientPacketDistributor.sendToServer(payload);
            }
        });
        modBus.addListener(RegisterKeyMappingsEvent.class, event -> {
            KeyMapping toggle = Keys.create(KeyMapping.Category::new);
            event.registerCategory(toggle.getCategory());
            event.register(toggle);
        });
        modBus.addListener(RegisterClientPayloadHandlersEvent.class, event ->
                event.register(Payloads.Result.TYPE, (message, context) -> mouseMode.onResult(message)));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> mouseMode.tick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(RenderHudEvent.Post.class, event -> mouseMode.draw(event.getGuiGraphics()));
    }
}
