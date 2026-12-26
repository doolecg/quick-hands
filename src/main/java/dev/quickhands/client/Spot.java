package dev.quickhands.client;

import dev.quickhands.server.Target;
import dev.quickhands.server.Targets;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** A usable block under the cursor, and what is needed to draw on it. */
record Spot(BlockPos pos, Block block, Direction face, Target target, AABB box, Set<Direction> openSides, Vec3 label) {
    /** Lifts the number off the face, so it does not sink into blocks that stick out. */
    private static final double LABEL_GAP = 0.05;

    static @Nullable Spot at(Level level, BlockPos pos, Direction face) {
        Target target = Targets.find(level, pos, face);
        if (target == null) {
            return null;
        }
        AABB box = box(level, pos);
        BlockPos other = Targets.otherHalf(level.getBlockState(pos), pos);
        if (other != null) {
            box = box.minmax(box(level, other));
        }
        return new Spot(pos.immutable(), level.getBlockState(pos).getBlock(), face, target, box, openSides(level, pos), label(box, face));
    }

    /** The middle of the face the cursor touched. In a wall of furnaces the top is hidden by the one above. */
    static Vec3 label(AABB box, Direction face) {
        Vec3 center = box.getCenter();
        return center.add(
                face.getStepX() * (box.getXsize() / 2 + LABEL_GAP),
                face.getStepY() * (box.getYsize() / 2 + LABEL_GAP),
                face.getStepZ() * (box.getZsize() / 2 + LABEL_GAP));
    }

    /** The sides that are not hidden by a solid block, so a wall of furnaces is outlined on its front only. */
    private static Set<Direction> openSides(Level level, BlockPos pos) {
        Set<Direction> open = EnumSet.allOf(Direction.class);
        open.removeIf(side -> level.getBlockState(pos.relative(side)).isSolidRender(level, pos.relative(side)));
        return open;
    }

    private static AABB box(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        VoxelShape shape = state.getShape(level, pos);
        return shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos);
    }

    boolean collects() {
        return target.kind() == Target.Kind.FURNACE || target.kind() == Target.Kind.HANDLER;
    }
}
