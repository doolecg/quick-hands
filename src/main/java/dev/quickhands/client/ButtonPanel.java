package dev.quickhands.client;

import dev.quickhands.item.Action;
import dev.quickhands.logic.CursorPath;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** The buttons beside a block the cursor rests on: what can be taken on the left, what can be put in on the right. */
final class ButtonPanel {
    private static final int BUTTON_HEIGHT = 14;
    private static final int GAP = 1;
    private static final int PADDING = 3;
    private static final int TEXT_MARGIN = 6;
    private static final int ACCENT_WIDTH = 2;
    /** From the cursor to the panel, near enough to reach without closing it on the way. */
    private static final int DISTANCE = 6;
    /** Of the normal text size, so that the blocks around stay visible. */
    private static final float SIZE = 0.75f;
    /** The hotbar, hearts and experience must stay readable. */
    private static final int BOTTOM_MARGIN = 42;
    /** How far the cursor may stray before the panel closes. */
    private static final int SLACK = 12;
    /** How far a hand may slip off a button it presses before that is a drag. */
    private static final int SLIP = 4;

    private static final int BACKGROUND = 0xE0101113;
    private static final int BUTTON = 0xFF24262B;
    private static final int BUTTON_LIT = 0xFF3A3E47;
    private static final int TEXT = 0xFFE4E6EA;
    private static final int TEXT_LIT = 0xFFFFFFFF;

    private record Button(Action action, Component label, int x, int y, int width) {
        boolean contains(double atX, double atY) {
            return within(atX, atY, 0);
        }

        boolean within(double atX, double atY, int margin) {
            return atX >= x - margin && atX < x + width + margin && atY >= y - margin && atY < y + BUTTON_HEIGHT + margin;
        }
    }

    private final Spot spot;
    /** From GUI units to those of the panel. Everything in here is in its own units. */
    private final float scale = Overlay.scale(SIZE);
    private final List<Button> buttons = new ArrayList<>();
    private final int x;
    private final int y;
    private final int width;
    private final int height;

    ButtonPanel(Spot spot, Font font, double cursorX, double cursorY, int guiWidth, int guiHeight) {
        this.spot = spot;
        List<Action> actions = spot.target().port().actions();
        List<List<Action>> columns = List.of(
                actions.stream().filter(action -> !action.puts()).toList(),
                actions.stream().filter(Action::puts).toList());
        int[] widths = columns.stream()
                .mapToInt(column -> column.stream().mapToInt(action -> font.width(label(action))).max().orElse(-1))
                .map(text -> text < 0 ? 0 : text + 2 * TEXT_MARGIN + ACCENT_WIDTH).toArray();
        int rows = columns.stream().mapToInt(List::size).max().orElse(0);
        width = widths[0] + widths[1] + (widths[0] > 0 && widths[1] > 0 ? GAP : 0) + 2 * PADDING;
        height = rows * (BUTTON_HEIGHT + GAP) - GAP + 2 * PADDING;
        // To the other side of the cursor where there is no room.
        double atX = cursorX / scale;
        x = (int) (atX + DISTANCE + width <= guiWidth / scale ? atX + DISTANCE : Math.max(0, atX - DISTANCE - width));
        y = (int) Math.max(0, Math.min(cursorY / scale + DISTANCE, (guiHeight - BOTTOM_MARGIN) / scale - height));
        int left = x + PADDING;
        for (int column = 0; column < columns.size(); column++) {
            for (int row = 0; row < columns.get(column).size(); row++) {
                Action action = columns.get(column).get(row);
                buttons.add(new Button(action, label(action), left, y + PADDING + row * (BUTTON_HEIGHT + GAP), widths[column]));
            }
            left += widths[column] > 0 ? widths[column] + GAP : 0;
        }
    }

    private static Component label(Action action) {
        return Component.translatable("quickhands.action." + action.id());
    }

    Spot spot() {
        return spot;
    }

    boolean contains(double atX, double atY) {
        return within(atX, atY, 0);
    }

    boolean isNear(double atX, double atY) {
        return within(atX, atY, SLACK);
    }

    /** Whether a position is on a button, or only just off it. */
    boolean isNear(Action action, double atX, double atY) {
        return buttons.stream().anyMatch(button -> button.action() == action && button.within(atX / scale, atY / scale, SLIP));
    }

    private boolean within(double atX, double atY, int margin) {
        double ownX = atX / scale;
        double ownY = atY / scale;
        return ownX >= x - margin && ownX < x + width + margin && ownY >= y - margin && ownY < y + height + margin;
    }

    CursorPath.@Nullable Point center(Action action) {
        return buttons.stream().filter(button -> button.action() == action)
                .map(button -> new CursorPath.Point((button.x() + button.width() / 2.0) * scale,
                        (button.y() + BUTTON_HEIGHT / 2.0) * scale))
                .findFirst().orElse(null);
    }

    @Nullable
    Action at(double atX, double atY) {
        return buttons.stream().filter(button -> button.contains(atX / scale, atY / scale)).map(Button::action).findFirst().orElse(null);
    }

    void draw(GuiGraphicsExtractor graphics, Font font, double cursorX, double cursorY) {
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.scale(scale, scale);
        graphics.fill(x, y, x + width, y + height, BACKGROUND);
        for (Button button : buttons) {
            boolean lit = button.contains(cursorX / scale, cursorY / scale);
            int right = button.x() + button.width();
            int bottom = button.y() + BUTTON_HEIGHT;
            graphics.fill(button.x(), button.y(), right, bottom, lit ? BUTTON_LIT : BUTTON);
            graphics.fill(button.x(), button.y(), button.x() + ACCENT_WIDTH, bottom, button.action().puts() ? Overlay.IN : Overlay.OUT);
            graphics.text(font, button.label(), button.x() + ACCENT_WIDTH + TEXT_MARGIN, button.y() + (BUTTON_HEIGHT - font.lineHeight) / 2 + 1,
                    lit ? TEXT_LIT : TEXT, false);
        }
        pose.popMatrix();
    }
}
