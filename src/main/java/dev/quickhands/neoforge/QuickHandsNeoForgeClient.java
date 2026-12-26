package dev.quickhands.neoforge;

import dev.quickhands.QuickHands;
import dev.quickhands.client.Keys;
import dev.quickhands.client.MouseMode;
import dev.quickhands.client.SettingsScreen;
import dev.quickhands.network.Payloads;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

@Mod(value = QuickHands.MOD_ID, dist = Dist.CLIENT)
public final class QuickHandsNeoForgeClient {
    public QuickHandsNeoForgeClient(IEventBus modBus, ModContainer container) {
        IConfigScreenFactory settings = (mod, parent) -> new SettingsScreen(parent);
        container.registerExtensionPoint(IConfigScreenFactory.class, settings);
        MouseMode mouseMode = MouseMode.get();
        mouseMode.setLink(new MouseMode.Link() {
            @Override
            public boolean serverHasMod() {
                var connection = Minecraft.getInstance().getConnection();
                return connection != null && connection.hasChannel(Payloads.Act.TYPE);
            }

            @Override
            public void send(CustomPacketPayload payload) {
                PacketDistributor.sendToServer(payload);
            }
        });
        modBus.addListener(RegisterKeyMappingsEvent.class, event -> Keys.create().forEach(event::register));
        QuickHandsNeoForge.onResult = mouseMode::onResult;
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> mouseMode.tick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(RenderGuiEvent.Post.class, event -> mouseMode.draw(event.getGuiGraphics()));
    }
}
