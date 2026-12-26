package dev.quickhands.client;

import dev.quickhands.item.Action;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;

/**
 * A key that does something with the block being looked at. While it is held, each other block looked at gets the same,
 * but no block gets it twice.
 */
final class HeldKey {
    /** A short press is meant for one block, even when the view is turning. */
    private static final int TICKS_FOR_MORE = 6;

    private final Action action;
    private final Supplier<KeyMapping> key;
    private final Set<BlockPos> done = new HashSet<>();
    /** Passed before it was clear that the key is being held. */
    private final List<Spot> waiting = new ArrayList<>();
    private int ticks;

    HeldKey(Action action, Supplier<KeyMapping> key) {
        this.action = action;
        this.key = key;
    }

    Action action() {
        return action;
    }

    KeyMapping key() {
        return key.get();
    }

    /**
     * Once a tick. Returns the blocks to act on now.
     *
     * @param passed what was looked at since the last tick, the present block last. Only asked for while the key is down
     */
    List<Spot> tick(Supplier<List<Spot>> passed) {
        boolean pressed = false;
        // The keyboard repeats a held key.
        while (key().consumeClick()) {
            pressed = true;
        }
        if (!pressed && !key().isDown()) {
            done.clear();
            waiting.clear();
            ticks = 0;
            return List.of();
        }
        for (Spot spot : passed.get()) {
            if (spot.target().port().actions().contains(action) && done.add(spot.target().key())) {
                waiting.add(spot);
            }
        }
        ticks++;
        if (ticks > 1 && ticks <= TICKS_FOR_MORE) {
            return List.of();
        }
        List<Spot> now = List.copyOf(waiting);
        waiting.clear();
        return now;
    }
}
