package dev.quickhands.gametest.neoforge;

import dev.quickhands.gametest.MachineTests;
import dev.quickhands.gametest.QuickHandsGameTests;
import dev.quickhands.gametest.TestMachineBlock;
import dev.quickhands.gametest.TransferTests;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(NeoForgeGameTests.MOD_ID)
public final class NeoForgeGameTests {
    static final String MOD_ID = "quickhands_test";

    public NeoForgeGameTests(IEventBus modBus) {
        MachineTests.factory = NeoForgeTestMachine::create;
        modBus.addListener(RegisterCapabilitiesEvent.class, NeoForgeTestMachine::register);
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.RightClickBlock.class,
                event -> {
                    TransferTests.ON_CLICK.getOrDefault(event.getPos(), () -> {
                    }).run();
                    event.setCanceled(event.isCanceled() || TransferTests.REFUSED.contains(event.getPos()));
                });

        DeferredRegister.Blocks blocks = DeferredRegister.createBlocks(MOD_ID);
        blocks.registerBlock("machine", properties -> TestMachineBlock.instance = new TestMachineBlock(properties), BlockBehaviour.Properties.of());
        blocks.register(modBus);

        modBus.addListener(RegisterGameTestsEvent.class, event -> event.register(QuickHandsGameTests.class));
    }
}
