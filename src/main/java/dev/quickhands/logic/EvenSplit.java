package dev.quickhands.logic;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

/** Shares a number of items evenly. What does not divide goes one each to the first targets. */
public final class EvenSplit {
    private EvenSplit() {
    }

    /** Somewhere items can go. */
    public interface Sink {
        /** Puts in up to {@code amount} items and returns how many went in. */
        int insert(int amount);
    }

    public static int[] shares(int count, int targets) {
        int[] shares = new int[targets];
        if (targets > 0) {
            Arrays.fill(shares, count / targets);
            for (int i = 0; i < count % targets; i++) {
                shares[i]++;
            }
        }
        return shares;
    }

    /** The shares when each target holds no more than its {@code most}. What one has no room for goes to the others. */
    public static int[] shares(int count, int[] most) {
        int[] room = most.clone();
        return distribute(count, IntStream.range(0, room.length).mapToObj(i -> (Sink) amount -> {
            int moved = Math.min(amount, room[i]);
            room[i] -= moved;
            return moved;
        }).toList());
    }

    /** Puts {@code count} items into the sinks and returns how many each took. What fits nowhere is not counted. */
    public static int[] distribute(int count, List<? extends Sink> sinks) {
        int[] moved = new int[sinks.size()];
        int[] active = new int[sinks.size()];
        for (int i = 0; i < active.length; i++) {
            active[i] = i;
        }
        // What the active sinks hold between them once everything left has gone in.
        int pool = count;
        boolean itemsLeft = count > 0;
        while (itemsLeft && active.length > 0) {
            // Shares are worked out on the totals, not on what is left, so a leftover evens the sinks out.
            int[] totals = shares(pool, active.length);
            int[] stillActive = new int[active.length];
            int stillActiveCount = 0;
            itemsLeft = false;
            for (int i = 0; i < active.length; i++) {
                int sink = active[i];
                int offered = totals[i] - moved[sink];
                moved[sink] += offered == 0 ? 0 : sinks.get(sink).insert(offered);
                if (moved[sink] == totals[i]) {
                    stillActive[stillActiveCount++] = sink;
                } else {
                    // It is full: it keeps what it took and the next round shares the rest among the others.
                    pool -= moved[sink];
                    itemsLeft = true;
                }
            }
            active = Arrays.copyOf(stillActive, stillActiveCount);
        }
        return moved;
    }
}
