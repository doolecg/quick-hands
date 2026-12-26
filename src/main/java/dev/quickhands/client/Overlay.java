package dev.quickhands.client;

import dev.quickhands.QuickHands;
import java.util.List;
import java.util.Set;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;

/** Draws on top of the world, in screen space. */
final class Overlay {
    static final int IN = 0xFF55AAFF;
    static final int OUT = 0xFFFFAA33;
    /** Too far away, or no place for the held item. */
    static final int UNUSABLE = 0xFF9A9A9A;

    private static final Identifier MODE_ICON = QuickHands.id("mouse_mode");
    private static final int ICON_WIDTH = 17;
    private static final int ICON_HEIGHT = 13;
    private static final int HOTBAR_HALF_WIDTH = 91;
    private static final int HOTBAR_HEIGHT = 22;
    private static final int ICON_GAP = 7;
    /** What the game's attack indicator takes up beside the hotbar. */
    private static final int ATTACK_INDICATOR_WIDTH = 24;

    /** From the crosshair down, past the game's own attack indicator. */
    private static final int HINT_DISTANCE = 22;
    private static final int HINT_GAP = 10;
    private static final int HINT_MARGIN = 3;
    private static final int HINT_BACKGROUND = 0xB0101113;
    private static final int HINT_TEXT = 0xFFE4E6EA;

    /** The numbers. The normal size is hard to read on top of stone. */
    private static final float NUMBER_SIZE = 1.4f;
    /** The hints must leave the block they belong to visible. */
    private static final float HINT_SIZE = 0.6f;
    /** With less than two pixels for each of its dots the font is hard to read. */
    private static final int MIN_DOT = 2;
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

    /** Beside the hotbar, on the side the off hand does not use. */
    static void modeIcon(GuiGraphicsExtractor graphics, Minecraft minecraft) {
        int gap = HOTBAR_HALF_WIDTH + ICON_GAP
                + (minecraft.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR ? ATTACK_INDICATOR_WIDTH : 0);
        int center = graphics.guiWidth() / 2;
        int x = minecraft.player.getMainArm() == HumanoidArm.RIGHT ? center + gap : center - gap - ICON_WIDTH;
        int y = graphics.guiHeight() - (HOTBAR_HEIGHT + ICON_HEIGHT) / 2;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, MODE_ICON, x, y, ICON_WIDTH, ICON_HEIGHT);
    }

    /** The nearest scale at which the dots of the font are whole pixels, so that small text stays sharp. */
    static float scale(float size) {
        int gui = Minecraft.getInstance().getWindow().getGuiScale();
        return (float) Math.max(Math.min(MIN_DOT, gui), Math.round(gui * size)) / gui;
    }

    /** Each key and what it does, side by side under the crosshair. */
    static void keyHints(GuiGraphicsExtractor graphics, Font font, List<HeldKey> keys) {
        if (keys.isEmpty()) {
            return;
        }
        int width = -HINT_GAP;
        for (HeldKey key : keys) {
            width += font.width(key.key().getTranslatedKeyMessage()) + 3 * HINT_MARGIN + font.width(name(key)) + HINT_GAP;
        }
        float scale = scale(HINT_SIZE);
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(graphics.guiWidth() / 2f, graphics.guiHeight() / 2f + HINT_DISTANCE);
        pose.scale(scale, scale);
        int x = -width / 2;
        int y = 0;
        for (HeldKey key : keys) {
            Component keyName = key.key().getTranslatedKeyMessage();
            int box = font.width(keyName) + 2 * HINT_MARGIN;
            graphics.fill(x, y - 2, x + box, y + font.lineHeight + 1, HINT_BACKGROUND);
            graphics.text(font, keyName, x + HINT_MARGIN, y, key.action().puts() ? IN : OUT, false);
            graphics.text(font, name(key), x + box + HINT_MARGIN, y, HINT_TEXT, true);
            x += box + HINT_MARGIN + font.width(name(key)) + HINT_GAP;
        }
        pose.popMatrix();
    }

    private static Component name(HeldKey key) {
        return Component.translatable(key.key().getName());
    }

    static void label(GuiGraphicsExtractor graphics, Font font, String text, float x, float y, int color, float alpha) {
        if (alpha < MIN_ALPHA) {
            return;
        }
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(x, y);
        float scale = scale(NUMBER_SIZE);
        pose.scale(scale, scale);
        pose.translate(-font.width(text) / 2f, -font.lineHeight / 2f);
        graphics.text(font, text, 0, 0, Math.round(alpha * 0xFF) << 24 | color & 0xFFFFFF, true);
        pose.popMatrix();
    }
}
