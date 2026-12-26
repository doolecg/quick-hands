package dev.quickhands.logic;

/** When each floating number starts, how far along it is, and how high its tick sounds. */
public final class PopTiming {
    public static final long STEP_MS = 50;
    public static final long LIFE_MS = 900;

    private static final float PITCH_STEP = 0.04f;
    private static final float MAX_PITCH = 1.8f;

    private PopTiming() {
    }

    public static long startDelay(int index) {
        return index * STEP_MS;
    }

    public static float pitch(int index) {
        return Math.min(MAX_PITCH, 1.0f + index * PITCH_STEP);
    }

    /** Below 0 before the start, 1 at the end. */
    public static float progress(long nowMs, long startMs) {
        return Math.min(1.0f, (nowMs - startMs) / (float) LIFE_MS);
    }
}
