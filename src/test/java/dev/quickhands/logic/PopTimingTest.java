package dev.quickhands.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PopTimingTest {
    @Test
    void popsFollowEachOther() {
        assertEquals(0, PopTiming.startDelay(0));
        assertEquals(150, PopTiming.startDelay(3));
    }

    @Test
    void pitchRisesUpToALimit() {
        assertEquals(1.0f, PopTiming.pitch(0));
        assertEquals(1.08f, PopTiming.pitch(2), 0.0001f);
        assertEquals(1.8f, PopTiming.pitch(100));
    }

    @Test
    void progressRunsFromStartToEnd() {
        assertTrue(PopTiming.progress(999, 1000) < 0);
        assertEquals(0.5f, PopTiming.progress(1450, 1000));
        assertEquals(1.0f, PopTiming.progress(5000, 1000));
    }
}
