package dev.quickhands.fabric.gametest;

import dev.quickhands.gametest.client.ClientDrive;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;

public final class FabricClientDrive implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        if (ClientDrive.wanted()) {
            ClientDrive drive = new ClientDrive("fabric", FabricLoader.getInstance().isModLoaded("lootr"));
            ClientTickEvents.END_CLIENT_TICK.register(minecraft -> drive.tick());
        }
    }
}
