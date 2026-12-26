package dev.quickhands.client;

import java.util.Set;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;

/** Draws on top of the world, in screen space. */
final class Overlay {
    static final int IN = 0xFF55AAFF;
    static final int OUT = 0xFFFFAA33;
    /** Too far away, or no place for the held item. */
    static final int UNUSABLE = 0xFF9A9A9A;

    /** The normal size is hard to read on top of stone. */
    private static final float TEXT_SCALE = 2;
    /** Below this the font draws solid text instead of nearly invisible text. */
    private static final float MIN_ALPHA = 0.05f;

    /** Corners are numbered with bit 0 for x, bit 1 for y and bit 2 for z. An edge joins two that differ in one bit. */
    private static final int CORNERS = 8;
    private static final int AXES = 3;

    private Overlay() {
    }

    /** Outlines the sides of a block that can be seen. */
    static void outline(GuiGraphicsExtractor graphics, ScreenProjector projector, Vec3 camera, Spot spot, int color) {
        AABB box = spot.box();
        Set<Direction> open = spot.openSides();
        boolean[][] visible = {
                {camera.x < box.minX && open.contains(Direction.WEST), camera.x > box.maxX && open.contains(Direction.EAST)},
                {camera.y < box.minY && open.contains(Direction.DOWN), camera.y > box.maxY && open.contains(Direction.UP)},
                {camera.z < box.minZ && open.contains(Direction.NORTH), camera.z > box.maxZ && open.contains(Direction.SOUTH)},
        };
        Vector2f[] corners = new Vector2f[CORNERS];
        for (int i = 0; i < CORNERS; i++) {
            corners[i] = projector.project(new Vec3(
                    (i & 1) == 0 ? box.minX : box.maxX,
                    (i & 2) == 0 ? box.minY : box.maxY,
                    (i & 4) == 0 ? box.minZ : box.maxZ));
        }
        for (int from = 0; from < CORNERS; from++) {
            for (int axis = 0; axis < AXES; axis++) {
                int to = from | 1 << axis;
                if (to != from && corners[from] != null && corners[to] != null && edgeVisible(visible, from, axis)) {
                    line(graphics, corners[from], corners[to], color);
                }
            }
        }
    }

    /** An edge belongs to the two sides that lie across the other two axes. */
    private static boolean edgeVisible(boolean[][] visible, int corner, int along) {
        for (int axis = 0; axis < AXES; axis++) {
            if (axis != along && visible[axis][corner >> axis & 1]) {
                return true;
            }
        }
        return false;
    }

    private static void line(GuiGraphicsExtractor graphics, Vector2f from, Vector2f to, int color) {
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(from.x, from.y);
        pose.rotate((float) Math.atan2(to.y - from.y, to.x - from.x));
        // Stretched to the exact length, because rectangles only come in whole pixels.
        pose.scale(from.distance(to), 1);
        graphics.fill(0, -1, 1, 1, color);
        pose.popMatrix();
    }

    static void label(GuiGraphicsExtractor graphics, Font font, String text, float x, float y, int color, float alpha) {
        if (alpha < MIN_ALPHA) {
            return;
        }
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(x, y);
        pose.scale(TEXT_SCALE, TEXT_SCALE);
        pose.translate(-font.width(text) / 2f, -font.lineHeight / 2f);
        graphics.text(font, text, 0, 0, Math.round(alpha * 0xFF) << 24 | color & 0xFFFFFF, true);
        pose.popMatrix();
    }
}
