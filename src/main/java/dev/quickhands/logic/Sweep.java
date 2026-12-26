package dev.quickhands.logic;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** The targets of one drag, in the order they were touched, each of them once. */
public final class Sweep<T> {
    public static final int MAX = 256;

    private final Set<T> targets = new LinkedHashSet<>();

    /** Returns false when the target was already in, or the sweep is full. */
    public boolean add(T target) {
        return targets.size() < MAX && targets.add(target);
    }

    public boolean contains(T target) {
        return targets.contains(target);
    }

    public List<T> targets() {
        return List.copyOf(targets);
    }

    public void clear() {
        targets.clear();
    }
}
