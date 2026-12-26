package dev.quickhands.server;

import dev.quickhands.item.ItemPort;
import net.minecraft.core.BlockPos;

/**
 * A block the mod can act on.
 *
 * @param key the same for both halves of a double chest, so that it counts once
 */
public record Target(BlockPos key, Kind kind, ItemPort port) {
    public enum Kind {
        FURNACE,
        VANILLA_CONTAINER,
        LOOTR,
        HANDLER,
        MODDED_CONTAINER
    }
}
