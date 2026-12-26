package dev.quickhands.server;

import dev.quickhands.QuickHands;
import dev.quickhands.item.BrewingStandPort;
import dev.quickhands.item.ContainerPort;
import dev.quickhands.item.FurnacePort;
import dev.quickhands.item.ItemPort;
import dev.quickhands.item.Lootr;
import dev.quickhands.item.LootrPort;
import dev.quickhands.item.ModdedContainerPort;
import dev.quickhands.server.Target.Kind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.jspecify.annotations.Nullable;

/** Decides which blocks count and how their items are reached. Both sides use it, the client only to draw outlines. */
public final class Targets {
    /** Lets a pack switch the mod off for a block. */
    public static final TagKey<Block> IGNORED = TagKey.create(Registries.BLOCK, QuickHands.id("ignored"));

    private Targets() {
    }

    public static @Nullable Target find(Level level, BlockPos pos, Direction face) {
        return find(level, pos, face, null);
    }

    /** @param player who moves the items, or null when nothing will be moved */
    static @Nullable Target find(Level level, BlockPos pos, Direction face, @Nullable ServerPlayer player) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.is(IGNORED)) {
            return null;
        }
        BlockPos key = key(state, pos);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof AbstractFurnaceBlockEntity furnace) {
            return new Target(key, Kind.FURNACE, new FurnacePort(furnace));
        }
        if (Lootr.owns(blockEntity)) {
            // Under something solid it could not be opened by hand either.
            return state.getBlock() instanceof ChestBlock && ChestBlock.isChestBlockedAt(level, pos) ? null
                    : new Target(key, Kind.LOOTR, new LootrPort(pos.immutable()));
        }
        boolean vanilla = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE);
        if (blockEntity instanceof BrewingStandBlockEntity stand) {
            return new Target(key, Kind.VANILLA_CONTAINER, new BrewingStandPort(stand));
        }
        // Before the item handler, because the loaders wrap these in one too and they must never be collected from.
        if (vanilla && blockEntity instanceof Container) {
            return container(level, pos, state, blockEntity, key, Kind.VANILLA_CONTAINER, player);
        }
        ItemPort handler = QuickHands.platform().findHandler(level, pos, face, player);
        if (handler != null) {
            return new Target(key, Kind.HANDLER, handler);
        }
        return blockEntity instanceof Container ? container(level, pos, state, blockEntity, key, Kind.MODDED_CONTAINER, player) : null;
    }

    private static @Nullable Target container(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity, BlockPos key, Kind kind,
            @Nullable ServerPlayer player) {
        // For a chest this joins both halves, and gives nothing when it is blocked and could not be opened by hand.
        Container container = state.getBlock() instanceof ChestBlock chest
                ? ChestBlock.getContainer(chest, state, level, pos, false)
                : (Container) blockEntity;
        if (container == null) {
            return null;
        }
        return new Target(key, kind, kind == Kind.VANILLA_CONTAINER ? new ContainerPort(container, blockEntity instanceof MenuProvider)
                : new ModdedContainerPort(container, level, pos, player));
    }

    private static BlockPos key(BlockState state, BlockPos pos) {
        BlockPos other = otherHalf(state, pos);
        return (other != null && other.compareTo(pos) < 0 ? other : pos).immutable();
    }

    /** The other half of a double chest, or null. */
    public static @Nullable BlockPos otherHalf(BlockState state, BlockPos pos) {
        return state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE
                ? pos.relative(ChestBlock.getConnectedDirection(state))
                : null;
    }
}
