package dev.quickhands.logic;

import java.util.ArrayList;
import java.util.List;

/** Fills in the positions a fast cursor jumps over between two frames, so that no block on the way is missed. */
public final class CursorPath {
    /** In window pixels. */
    public static final double STEP = 6;
    private static final int MAX_POINTS = 200;

    public record Point(double x, double y) {
    }

    private CursorPath() {
    }

    /** Points from the first position (left out) to the second (included). */
    public static List<Point> between(double fromX, double fromY, double toX, double toY) {
        double distance = Math.hypot(toX - fromX, toY - fromY);
        int count = Math.clamp((int) Math.ceil(distance / STEP), 1, MAX_POINTS);
        List<Point> points = new ArrayList<>(count);
        for (int i = 1; i < count; i++) {
            double part = (double) i / count;
            points.add(new Point(fromX + (toX - fromX) * part, fromY + (toY - fromY) * part));
        }
        points.add(new Point(toX, toY));
        return points;
    }
}
