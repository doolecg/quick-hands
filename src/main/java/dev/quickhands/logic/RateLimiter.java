package dev.quickhands.logic;

/** Allows a steady number of requests a second, with a short burst on top. */
public final class RateLimiter {
    private static final double NANOS = 1_000_000_000.0;

    private final double perSecond;
    private final double burst;
    private double available;
    private long last;
    private boolean started;

    public RateLimiter(int perSecond, int burst) {
        this.perSecond = perSecond;
        this.burst = burst;
        available = burst;
    }

    public boolean tryAcquire(long nanoTime) {
        if (started) {
            available = Math.min(burst, available + Math.max(0, nanoTime - last) / NANOS * perSecond);
        }
        started = true;
        last = nanoTime;
        if (available < 1) {
            return false;
        }
        available--;
        return true;
    }
}
