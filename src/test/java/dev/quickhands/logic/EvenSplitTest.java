package dev.quickhands.logic;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class EvenSplitTest {
    /** Takes at most a fixed number of items in total. */
    private static final class Room implements EvenSplit.Sink {
        private final int capacity;
        private int held;

        Room(int capacity) {
            this.capacity = capacity;
        }

        @Override
        public int insert(int amount) {
            int taken = Math.min(amount, capacity - held);
            held += taken;
            return taken;
        }
    }

    private static Room room(int capacity) {
        return new Room(capacity);
    }

    @Test
    void extrasGoToTheFirstTargets() {
        assertArrayEquals(new int[] {3, 3, 2, 2}, EvenSplit.shares(10, 4));
    }

    @Test
    void fewerItemsThanTargetsGivesTheFirstOneEach() {
        assertArrayEquals(new int[] {1, 1, 1, 0, 0}, EvenSplit.shares(3, 5));
    }

    @Test
    void noTargetsGivesNoShares() {
        assertArrayEquals(new int[] {}, EvenSplit.shares(5, 0));
    }

    @Test
    void sharesStopAtWhatATargetCanHold() {
        assertArrayEquals(new int[] {64, 64}, EvenSplit.shares(320, new int[] {64, 64}));
        assertArrayEquals(new int[] {64, 136}, EvenSplit.shares(200, new int[] {64, Integer.MAX_VALUE}));
    }

    @Test
    void whatOneCannotTakeIsSharedByTheRest() {
        assertArrayEquals(new int[] {1, 5, 4}, EvenSplit.distribute(10, List.of(room(1), room(64), room(64))));
    }

    @Test
    void nothingMovesWhenEverythingIsFull() {
        assertArrayEquals(new int[] {0, 0}, EvenSplit.distribute(10, List.of(room(0), room(0))));
    }

    @Test
    void aFullFirstTargetPassesItsItemsOn() {
        assertArrayEquals(new int[] {0, 1, 1}, EvenSplit.distribute(2, List.of(room(0), room(64), room(64))));
    }

    @Test
    void neverCreatesOrLosesItems() {
        Random random = new Random(42);
        for (int count = 0; count <= 130; count++) {
            for (int targets = 0; targets <= 12; targets++) {
                List<Room> rooms = new ArrayList<>();
                int total = 0;
                for (int i = 0; i < targets; i++) {
                    Room room = room(random.nextInt(0, 70));
                    rooms.add(room);
                    total += room.capacity;
                }
                int[] moved = EvenSplit.distribute(count, rooms);
                assertEquals(Math.min(count, total), Arrays.stream(moved).sum());
                for (int i = 0; i < targets; i++) {
                    assertEquals(rooms.get(i).held, moved[i]);
                    assertTrue(moved[i] <= rooms.get(i).capacity);
                }
            }
        }
    }
}
