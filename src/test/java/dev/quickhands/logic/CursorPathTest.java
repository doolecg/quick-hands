package dev.quickhands.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.quickhands.logic.CursorPath.Point;
import java.util.List;
import org.junit.jupiter.api.Test;

class CursorPathTest {
    @Test
    void aStillCursorGivesItsOwnPosition() {
        assertEquals(List.of(new Point(10, 0)), CursorPath.between(10, 0, 10, 0));
    }

    @Test
    void aFlickIsFilledIn() {
        List<Point> path = CursorPath.between(0, 0, 600, 0);
        assertEquals(100, path.size());
        assertEquals(new Point(6, 0), path.getFirst());
        assertEquals(new Point(600, 0), path.getLast());
    }

    @Test
    void stepsAreShortInEveryDirection() {
        List<Point> path = CursorPath.between(100, 200, 40, 20);
        Point last = new Point(100, 200);
        for (Point point : path) {
            assertTrue(Math.hypot(point.x() - last.x(), point.y() - last.y()) <= 6.0001);
            last = point;
        }
        assertEquals(new Point(40, 20), last);
    }

    @Test
    void aHugeJumpIsLimited() {
        List<Point> path = CursorPath.between(0, 0, 100_000, 0);
        assertEquals(200, path.size());
        assertEquals(new Point(100_000, 0), path.getLast());
    }
}
