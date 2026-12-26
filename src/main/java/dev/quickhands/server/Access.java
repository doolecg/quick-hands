package dev.quickhands.server;

import dev.quickhands.QuickHands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Whether a player could reach and open a block by hand. */
final class Access {
    /** The slack the game itself allows for a player who is moving. */
    private static final double REACH_SLACK = 1.0;

    private Access() {
    }

    static boolean inReach(ServerPlayer player, BlockPos pos) {
        return player.level().isLoaded(pos) && player.isWithinBlockInteractionRange(pos, REACH_SLACK);
    }

    /** Everything except distance. Posts a right-click, so other mods can refuse, as a claim mod does. */
    static boolean mayUse(ServerPlayer player, BlockPos pos, Direction face) {
        ServerLevel level = player.level();
        if (!player.isAlive() || player.isSpectator() || !level.isLoaded(pos) || !player.mayInteract(level, pos)
                || !unlocked(player, pos) || !unlocked(player, Targets.otherHalf(level.getBlockState(pos), pos))) {
            return false;
        }
        Vec3 point = Vec3.atCenterOf(pos).relative(face, 0.5);
        return QuickHands.platform().allowsUse(player, new BlockHitResult(point, face, pos, false));
    }

    private static boolean unlocked(ServerPlayer player, @Nullable BlockPos pos) {
        return pos == null || !(player.level().getBlockEntity(pos) instanceof BaseContainerBlockEntity container)
                || container.canOpen(player);
    }
}
