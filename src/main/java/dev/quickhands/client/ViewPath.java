package dev.quickhands.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Every block the crosshair went over, because a quick turn passes several in one tick. */
final class ViewPath {
    /** In degrees. A block at the end of the reach is more than ten wide. */
    private static final float STEP = 2;
    /** Further than this is not a hand on the mouse but a teleport. */
    private static final float MAX_TURN = 120;

    private float yaw;
    private float pitch;

    /** Forgets the way here, so that the next turn starts from the present view. */
    void reset(LocalPlayer player) {
        yaw = player.getYRot();
        pitch = player.getXRot();
    }

    /** The usable blocks between the last view and this one, without the present one. */
    List<Spot> passed(LocalPlayer player) {
        float turnedYaw = Mth.wrapDegrees(player.getYRot() - yaw);
        float turnedPitch = player.getXRot() - pitch;
        float turned = Math.max(Math.abs(turnedYaw), Math.abs(turnedPitch));
        List<Spot> spots = new ArrayList<>();
        if (turned <= MAX_TURN) {
            int steps = Mth.ceil(turned / STEP);
            for (int i = 1; i < steps; i++) {
                float part = (float) i / steps;
                Spot spot = at(player, yaw + turnedYaw * part, pitch + turnedPitch * part);
                if (spot != null) {
                    spots.add(spot);
                }
            }
        }
        reset(player);
        return spots;
    }

    private static @Nullable Spot at(LocalPlayer player, float yaw, float pitch) {
        Vec3 from = player.getEyePosition();
        Vec3 to = from.add(Vec3.directionFromRotation(pitch, yaw).scale(player.blockInteractionRange()));
        BlockHitResult hit = player.level().clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        return hit.getType() == HitResult.Type.BLOCK ? Spot.at(player.level(), hit.getBlockPos(), hit.getDirection()) : null;
    }
}
