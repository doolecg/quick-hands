package dev.quickhands.gametest.neoforge;

import dev.quickhands.gametest.client.ClientDrive;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = NeoForgeGameTests.MOD_ID, dist = Dist.CLIENT)
public final class NeoForgeClientDrive {
    public NeoForgeClientDrive() {
        if (ClientDrive.wanted()) {
            ClientDrive drive = new ClientDrive("neoforge", ModList.get().isLoaded("lootr"));
            NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> drive.tick());
        }
    }
}
