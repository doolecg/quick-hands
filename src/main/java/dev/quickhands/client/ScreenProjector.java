package dev.quickhands.client;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

/** Works out where a point in the world is on the screen, for one frame. */
public final class ScreenProjector {
    private static final float NEAR = 0.05f;

    private final Matrix4f viewProjection;
    private final Vec3 camera;
    private final int guiWidth;
    private final int guiHeight;

    public ScreenProjector(Matrix4f viewProjection, Vec3 camera, int guiWidth, int guiHeight) {
        this.viewProjection = viewProjection;
        this.camera = camera;
        this.guiWidth = guiWidth;
        this.guiHeight = guiHeight;
    }

    /** The GUI position of a world point, or null when it is behind the camera. */
    public @Nullable Vector2f project(Vec3 point) {
        Vec3 offset = point.subtract(camera);
        Vector4f clip = viewProjection.transform(new Vector4f((float) offset.x, (float) offset.y, (float) offset.z, 1));
        if (clip.w < NEAR) {
            return null;
        }
        return new Vector2f((clip.x / clip.w + 1) / 2 * guiWidth, (1 - clip.y / clip.w) / 2 * guiHeight);
    }
}
