package dev.quickhands.gametest;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

/** The in-game tests of the shared code. Each loader registers every entry of {@link #ALL}. */
public final class QuickHandsGameTests {
    private static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();
    public static final Map<String, Consumer<GameTestHelper>> ALL = Collections.unmodifiableMap(TESTS);
    /** Long enough for the test of the 60 second limit. The others finish at once. */
    public static final int MAX_TICKS = 1400;

    static {
        TESTS.put("harness_runs", helper -> {
            BlockPos pos = new BlockPos(1, 1, 1);
            helper.setBlock(pos, Blocks.FURNACE);
            helper.getBlockEntity(pos, AbstractFurnaceBlockEntity.class);
            helper.succeed();
        });
        PortTests.addTo(TESTS);
        MachineTests.addTo(TESTS);
        TransferTests.addTo(TESTS);
        ButtonTests.addTo(TESTS);
    }

    private QuickHandsGameTests() {
    }
}
