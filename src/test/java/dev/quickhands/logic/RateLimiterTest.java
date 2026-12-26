package dev.quickhands.logic;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RateLimiterTest {
    private static final long MS = 1_000_000L;

    private static void useAll(RateLimiter limiter, long now) {
        for (int i = 0; i < 20; i++) {
            assertTrue(limiter.tryAcquire(now), "request " + i);
        }
        assertFalse(limiter.tryAcquire(now));
    }

    @Test
    void allowsABurstThenOneEveryFiftyMilliseconds() {
        RateLimiter limiter = new RateLimiter(20, 20);
        useAll(limiter, 0);
        assertTrue(limiter.tryAcquire(50 * MS));
        assertFalse(limiter.tryAcquire(50 * MS));
    }

    @Test
    void idleTimeDoesNotBuildUpBeyondTheBurst() {
        RateLimiter limiter = new RateLimiter(20, 20);
        useAll(limiter, 0);
        useAll(limiter, 10_000 * MS);
    }

    @Test
    void worksWithAClockThatStartsAnywhere() {
        useAll(new RateLimiter(20, 20), -5_000_000_000L);
    }
}
