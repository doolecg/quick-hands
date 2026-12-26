package dev.quickhands.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.junit.jupiter.api.Test;

class ScreenProjectorTest {
    private static final Vec3 CAMERA = new Vec3(1000, 64, -1000);

    /** Looks down -Z with a 90 degree view on a screen of 200 by 100. */
    private final ScreenProjector projector = new ScreenProjector(
            new Matrix4f().perspective((float) Math.toRadians(90), 2, 0.05f, 100), CAMERA, 200, 100);

    @Test
    void straightAheadIsTheMiddle() {
        Vector2f point = projector.project(CAMERA.add(0, 0, -5));
        assertEquals(100, point.x, 0.01);
        assertEquals(50, point.y, 0.01);
    }

    @Test
    void upIsUpAndRightIsRight() {
        Vector2f point = projector.project(CAMERA.add(5, 2.5, -5));
        assertEquals(150, point.x, 0.01);
        assertEquals(25, point.y, 0.01);
    }

    @Test
    void behindTheCameraIsNothing() {
        assertNull(projector.project(CAMERA.add(0, 0, 5)));
        assertNull(projector.project(CAMERA));
    }

    @Test
    void offTheScreenIsStillAPosition() {
        assertTrue(projector.project(CAMERA.add(50, 0, -5)).x > 200);
    }
}
