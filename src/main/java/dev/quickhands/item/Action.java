package dev.quickhands.item;

import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;

/** What the buttons beside a block do. */
public enum Action {
    TAKE_ALL("take_all", false),
    TAKE_OUTPUT("take_output", false),
    TAKE_INPUT("take_input", false),
    PUT_ALL("put_all", true),
    PUT_INPUT("put_input", true),
    PUT_FUEL("put_fuel", true);

    private static final IntFunction<Action> BY_ID = ByIdMap.continuous(Action::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, Action> CODEC = ByteBufCodecs.idMapper(BY_ID, Action::ordinal);

    private final String id;
    private final boolean puts;

    Action(String id, boolean puts) {
        this.id = id;
        this.puts = puts;
    }

    public String id() {
        return id;
    }

    /** Whether items go from the player into the block. */
    public boolean puts() {
        return puts;
    }
}
