package dev.quickhands.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class SweepTest {
    @Test
    void keepsTheOrderAndIgnoresRepeats() {
        Sweep<String> sweep = new Sweep<>();
        assertTrue(sweep.add("b"));
        assertTrue(sweep.add("a"));
        assertFalse(sweep.add("b"));
        assertEquals(List.of("b", "a"), sweep.targets());
        assertTrue(sweep.contains("a"));
    }

    @Test
    void stopsAtTheLimit() {
        Sweep<Integer> sweep = new Sweep<>();
        for (int i = 0; i < 256; i++) {
            assertTrue(sweep.add(i));
        }
        assertFalse(sweep.add(256));
        assertEquals(256, sweep.targets().size());
    }

    @Test
    void canBeUsedAgain() {
        Sweep<Integer> sweep = new Sweep<>();
        sweep.add(1);
        sweep.clear();
        assertTrue(sweep.targets().isEmpty());
        assertTrue(sweep.add(1));
    }
}
