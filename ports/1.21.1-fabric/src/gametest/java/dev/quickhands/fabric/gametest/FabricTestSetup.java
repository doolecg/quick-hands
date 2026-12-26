package dev.quickhands.fabric.gametest;

import dev.quickhands.gametest.MachineTests;
import dev.quickhands.gametest.TestMachineBlock;
import dev.quickhands.gametest.TransferTests;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class FabricTestSetup implements ModInitializer {
    @Override
    public void onInitialize() {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("quickhands_test", "machine"));
        TestMachineBlock.instance = Registry.register(BuiltInRegistries.BLOCK, key,
                new TestMachineBlock(BlockBehaviour.Properties.of()));
        FabricTestMachine.register();
        MachineTests.factory = FabricTestMachine::create;
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            TransferTests.ON_CLICK.getOrDefault(hit.getBlockPos(), () -> {
            }).run();
            return TransferTests.REFUSED.contains(hit.getBlockPos()) ? InteractionResult.FAIL : InteractionResult.PASS;
        });
    }
}
