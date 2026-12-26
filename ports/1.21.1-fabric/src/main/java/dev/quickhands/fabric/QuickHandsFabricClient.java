package dev.quickhands.fabric;

import dev.quickhands.client.Keys;
import dev.quickhands.client.MouseMode;
import dev.quickhands.network.Payloads;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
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
        Keys.create().forEach(KeyBindingHelper::registerKeyBinding);
        ClientPlayNetworking.registerGlobalReceiver(Payloads.Result.TYPE, (message, context) -> mouseMode.onResult(message));
        ClientTickEvents.END_CLIENT_TICK.register(mouseMode::tick);
        HudRenderCallback.EVENT.register((graphics, delta) -> mouseMode.draw(graphics));
    }
}
