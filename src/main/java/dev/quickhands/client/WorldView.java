package dev.quickhands.client;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

/** How the world was last drawn, for one player and one window. The camera itself does not know its field of view. */
public final class WorldView {
    private static final Matrix4f VIEW_PROJECTION = new Matrix4f();

    private WorldView() {
    }

    public static void set(Matrix4fc projection, Matrix4fc rotation) {
        projection.mul(rotation, VIEW_PROJECTION);
    }

    public static Matrix4f viewProjection() {
        return new Matrix4f(VIEW_PROJECTION);
    }

    /** Where a position on the screen looks to, with both sides of the screen at 1 from the middle and up positive. */
    static Vec3 direction(float x, float y) {
        Vector3f near = VIEW_PROJECTION.invert(new Matrix4f()).transformProject(new Vector3f(x, y, -1));
        Vector3f far = VIEW_PROJECTION.invert(new Matrix4f()).transformProject(new Vector3f(x, y, 0.9f));
        return new Vec3(far.sub(near)).normalize();
    }
}
