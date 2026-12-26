package dev.quickhands.network;

import dev.quickhands.QuickHands;
import dev.quickhands.item.Action;
import dev.quickhands.logic.Sweep;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Everything the two sides tell each other. A list longer than one sweep may be is refused while it is read. */
public final class Payloads {
    private static final StreamCodec<ByteBuf, List<Touch>> TOUCHES = Touch.CODEC.apply(ByteBufCodecs.list(Sweep.MAX));

    private Payloads() {
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String name) {
        return new CustomPacketPayload.Type<>(QuickHands.id(name));
    }

    /** To the server: blocks a left-drag passed over since the last tick. */
    public record TouchBlocks(List<Touch> blocks) implements CustomPacketPayload {
        public static final Type<TouchBlocks> TYPE = Payloads.type("touch");
        public static final StreamCodec<ByteBuf, TouchBlocks> CODEC = TOUCHES.map(TouchBlocks::new, TouchBlocks::blocks);

        @Override
        public Type<TouchBlocks> type() {
            return TYPE;
        }
    }

    /** To the server: the left button was let go, so share the item in this hotbar slot. */
    public record Release(int slot, boolean forceInput) implements CustomPacketPayload {
        public static final Type<Release> TYPE = Payloads.type("release");
        public static final StreamCodec<ByteBuf, Release> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Release::slot,
                ByteBufCodecs.BOOL, Release::forceInput,
                Release::new);

        @Override
        public Type<Release> type() {
            return TYPE;
        }
    }

    /** To the server: forget the left-drag. */
    public record Cancel() implements CustomPacketPayload {
        public static final Type<Cancel> TYPE = Payloads.type("cancel");
        public static final StreamCodec<ByteBuf, Cancel> CODEC = StreamCodec.unit(new Cancel());

        @Override
        public Type<Cancel> type() {
            return TYPE;
        }
    }

    /** To the server: blocks a right-drag passed over since the last tick. */
    public record Collect(List<Touch> blocks) implements CustomPacketPayload {
        public static final Type<Collect> TYPE = Payloads.type("collect");
        public static final StreamCodec<ByteBuf, Collect> CODEC = TOUCHES.map(Collect::new, Collect::blocks);

        @Override
        public Type<Collect> type() {
            return TYPE;
        }
    }

    /**
     * To the server: a button beside a block was pressed, and maybe dragged over other blocks.
     *
     * @param slot the hotbar slot of the item in the hand
     * @param hotbarToo empties the hotbar into a chest as well
     */
    public record Act(Action action, List<Touch> blocks, int slot, boolean hotbarToo) implements CustomPacketPayload {
        public static final Type<Act> TYPE = Payloads.type("act");
        public static final StreamCodec<ByteBuf, Act> CODEC = StreamCodec.composite(
                Action.CODEC, Act::action,
                TOUCHES, Act::blocks,
                ByteBufCodecs.VAR_INT, Act::slot,
                ByteBufCodecs.BOOL, Act::hotbarToo,
                Act::new);

        @Override
        public Type<Act> type() {
            return TYPE;
        }
    }

    /** To the client: what really moved, in sweep order. */
    public record Result(boolean insert, List<Moved> moved) implements CustomPacketPayload {
        public static final Type<Result> TYPE = Payloads.type("result");
        public static final StreamCodec<ByteBuf, Result> CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, Result::insert,
                Moved.CODEC.apply(ByteBufCodecs.list(Sweep.MAX)), Result::moved,
                Result::new);

        @Override
        public Type<Result> type() {
            return TYPE;
        }
    }

    public record Moved(BlockPos pos, int count) {
        static final StreamCodec<ByteBuf, Moved> CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, Moved::pos,
                ByteBufCodecs.VAR_INT, Moved::count,
                Moved::new);
    }
}
