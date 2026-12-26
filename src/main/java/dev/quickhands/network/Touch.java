package dev.quickhands.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.StreamCodec;

/** A block the cursor passed over, and the face it passed over. */
public record Touch(BlockPos pos, Direction face) {
    public static final StreamCodec<ByteBuf, Touch> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, Touch::pos,
            Direction.STREAM_CODEC, Touch::face,
            Touch::new);
}
