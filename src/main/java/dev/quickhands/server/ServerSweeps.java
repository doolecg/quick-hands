package dev.quickhands.server;

import dev.quickhands.QuickHands;
import dev.quickhands.logic.RateLimiter;
import dev.quickhands.logic.Sweep;
import dev.quickhands.network.Payloads;
import dev.quickhands.network.Payloads.Moved;
import dev.quickhands.network.Touch;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * Remembers what each player's left-drag has touched. Reach is checked as each touch arrives, so a player can walk along
 * a wall longer than their reach and fill all of it. Runs on the server thread only.
 */
public final class ServerSweeps {
    private static final int REQUESTS_PER_SECOND = 20;
    /** Three seconds' worth, because everything sent during a server hang arrives at once. */
    private static final int BURST = 3 * REQUESTS_PER_SECOND;
    private static final int MAX_AGE_TICKS = 60 * 20;
    private static final double MAX_DISTANCE = 32;

    private static final Map<UUID, ServerSweeps> PLAYERS = new HashMap<>();

    private final RateLimiter limiter = new RateLimiter(REQUESTS_PER_SECOND, BURST);
    private record Touched(Direction face, Block block) {
    }

    private final Map<BlockPos, Touched> touched = new LinkedHashMap<>();
    /** A new one after a death, which ends the sweep. */
    private ServerPlayer player;
    private Level level;
    private long startTick;

    private ServerSweeps() {
    }

    public static void touch(ServerPlayer player, Payloads.TouchBlocks message) {
        ServerSweeps sweep = request(player);
        if (sweep == null) {
            return;
        }
        for (Touch touch : message.blocks()) {
            if (Access.inReach(player, touch.pos()) && sweep.touched.size() < Sweep.MAX) {
                if (sweep.touched.isEmpty()) {
                    sweep.startTick = player.level().getGameTime();
                }
                sweep.touched.putIfAbsent(touch.pos().immutable(),
                        new Touched(touch.face(), player.level().getBlockState(touch.pos()).getBlock()));
            }
        }
    }

    public static void release(ServerPlayer player, Payloads.Release message) {
        ServerSweeps sweep = request(player);
        if (sweep == null) {
            // Too many requests: what was touched must not be left for the next sweep.
            cancel(player);
            return;
        }
        List<Touch> touches = new ArrayList<>();
        sweep.touched.forEach((pos, before) -> {
            if (pos.closerToCenterThan(player.position(), MAX_DISTANCE) && player.level().isLoaded(pos)
                    && player.level().getBlockState(pos).is(before.block())) {
                touches.add(new Touch(pos, before.face()));
            }
        });
        sweep.touched.clear();
        answer(player, true, Transfers.insert(player, touches, message.slot(), message.forceInput()));
    }

    public static void cancel(ServerPlayer player) {
        ServerSweeps sweep = PLAYERS.get(player.getUUID());
        if (sweep != null) {
            sweep.touched.clear();
        }
    }

    public static void collect(ServerPlayer player, Payloads.Collect message) {
        if (request(player) != null) {
            answer(player, false, Transfers.collect(player,
                    message.blocks().stream().filter(touch -> Access.inReach(player, touch.pos())).toList()));
        }
    }

    public static void act(ServerPlayer player, Payloads.Act message) {
        if (request(player) != null) {
            List<Touch> touches = message.blocks().stream().filter(touch -> Access.inReach(player, touch.pos())).toList();
            answer(player, message.action().puts(), message.action().puts()
                    ? Transfers.put(player, touches, message.action(), message.slot(), message.hotbarToo())
                    : Transfers.take(player, touches, message.action()));
        }
    }

    public static void forget(UUID player) {
        PLAYERS.remove(player);
    }

    /** The player's sweep with anything out of date cleared, or null when this request is not allowed. */
    private static ServerSweeps request(ServerPlayer player) {
        if (!QuickHands.config().enabled()) {
            return null;
        }
        ServerSweeps sweep = PLAYERS.computeIfAbsent(player.getUUID(), id -> new ServerSweeps());
        if (!sweep.limiter.tryAcquire(System.nanoTime())) {
            return null;
        }
        if (sweep.player != player || sweep.level != player.level()
                || player.level().getGameTime() - sweep.startTick > MAX_AGE_TICKS) {
            sweep.touched.clear();
        }
        sweep.player = player;
        sweep.level = player.level();
        return sweep;
    }

    private static void answer(ServerPlayer player, boolean insert, List<Moved> moved) {
        if (!moved.isEmpty()) {
            QuickHands.platform().sendToPlayer(player, new Payloads.Result(insert, moved));
        }
    }
}
