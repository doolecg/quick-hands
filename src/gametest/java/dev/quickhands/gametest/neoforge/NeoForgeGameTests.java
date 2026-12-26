package dev.quickhands.gametest.neoforge;

import dev.quickhands.gametest.MachineTests;
import dev.quickhands.gametest.QuickHandsGameTests;
import dev.quickhands.gametest.TestMachineBlock;
import dev.quickhands.gametest.TransferTests;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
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
        blocks.registerBlock("machine", properties -> TestMachineBlock.instance = new TestMachineBlock(properties));
        blocks.register(modBus);

        DeferredRegister<Consumer<GameTestHelper>> functions = DeferredRegister.create(Registries.TEST_FUNCTION, MOD_ID);
        QuickHandsGameTests.ALL.forEach((name, test) -> functions.register(name, () -> test));
        functions.register(modBus);

        modBus.addListener(RegisterGameTestsEvent.class, event -> {
            var environment = event.registerEnvironment(id("default"));
            for (String name : QuickHandsGameTests.ALL.keySet()) {
                event.registerTest(id(name), new FunctionGameTestInstance(
                        ResourceKey.create(Registries.TEST_FUNCTION, id(name)),
                        new TestData<>(environment, id("empty"), QuickHandsGameTests.MAX_TICKS, 0, true)));
            }
        });
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
