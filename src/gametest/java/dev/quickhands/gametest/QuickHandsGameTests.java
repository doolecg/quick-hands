package dev.quickhands.gametest;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

/** The in-game tests of the shared code. */
public final class QuickHandsGameTests {
    private static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();
    public static final String EMPTY = "quickhands_test:empty";
    /** Long enough for the test of the 60 second limit. The others finish at once. */
    public static final int MAX_TICKS = 1400;

    static {
        TESTS.put("harness_runs", helper -> {
            BlockPos pos = new BlockPos(1, 1, 1);
            helper.setBlock(pos, Blocks.FURNACE);
            helper.assertTrue(helper.getBlockEntity(pos) instanceof AbstractFurnaceBlockEntity, "no furnace");
            helper.succeed();
        });
        PortTests.addTo(TESTS);
        MachineTests.addTo(TESTS);
        TransferTests.addTo(TESTS);
        ButtonTests.addTo(TESTS);
    }

    /** Public for Fabric, which makes one of these. */
    public QuickHandsGameTests() {
    }

    /** Each loader hands this class to the game, which then asks for the tests. */
    @GameTestGenerator
    public static List<TestFunction> all() {
        return TESTS.entrySet().stream().map(test -> new TestFunction("quickhands", test.getKey(), EMPTY, MAX_TICKS, 0, true, test.getValue()))
                .toList();
    }
}
