package dev.quickhands.client;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Finds the block under a position in the window. */
public final class CursorRay {
    private static final double RANGE = 32;

    private CursorRay() {
    }

    public static @Nullable BlockHitResult pick(Minecraft minecraft, double windowX, double windowY) {
        Window window = minecraft.getWindow();
        Camera camera = minecraft.gameRenderer.getMainCamera();
        float x = (float) (2 * windowX / window.getScreenWidth() - 1);
        float y = (float) (1 - 2 * windowY / window.getScreenHeight());
        Vec3 direction = camera.getNearPlane(camera.getFov()).getPointOnPlane(x, y).normalize();
        Vec3 from = camera.position();
        // In third person the camera stands behind the player, so the player's distance is added.
        double range = RANGE + from.distanceTo(minecraft.player.getEyePosition());
        BlockHitResult hit = minecraft.level.clip(new ClipContext(from, from.add(direction.scale(range)),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, minecraft.player));
        return hit.getType() == HitResult.Type.BLOCK ? hit : null;
    }
}
