package dev.quickhands.fabric;

import dev.quickhands.QuickHands;
import dev.quickhands.client.Keys;
import dev.quickhands.client.MouseMode;
import dev.quickhands.network.Payloads;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class QuickHandsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MouseMode mouseMode = MouseMode.get();
        mouseMode.setLink(new MouseMode.Link() {
            @Override
            public boolean serverHasMod() {
                return ClientPlayNetworking.canSend(Payloads.Act.TYPE);
            }

            @Override
            public void send(CustomPacketPayload payload) {
                ClientPlayNetworking.send(payload);
            }
        });
        Keys.create(KeyMapping.Category::register).forEach(KeyMappingHelper::registerKeyMapping);
        ClientPlayNetworking.registerGlobalReceiver(Payloads.Result.TYPE, (message, context) -> mouseMode.onResult(message));
        ClientTickEvents.END_CLIENT_TICK.register(mouseMode::tick);
        HudElementRegistry.addLast(QuickHands.id("overlay"), (graphics, delta) -> mouseMode.draw(graphics));
    }
}
