package dev.quickhands.fabric.gametest;

import dev.quickhands.QuickHands;
import dev.quickhands.gametest.QuickHandsGameTests;
import dev.quickhands.gametest.TestMachine;
import dev.quickhands.gametest.TestMachine.Layout;
import dev.quickhands.gametest.TestSupport;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/** Only Fabric has storage that does not show its slots. */
public final class FabricOnlyGameTests implements FabricGameTest {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    @GameTest(template = QuickHandsGameTests.EMPTY, timeoutTicks = QuickHandsGameTests.MAX_TICKS)
    public void machine_without_slots(GameTestHelper helper) {
        helper.setBlock(POS, TestMachine.BLOCK);
        TestMachine machine = FabricTestMachine.create(helper.absolutePos(POS), Layout.MACHINE, false);
        ServerPlayer player = TestSupport.player(helper, new BlockPos(4, 1, 4), GameType.SURVIVAL);
        machine.set(0, new ItemStack(Items.RAW_IRON, 64));
        machine.set(2, new ItemStack(Items.IRON_INGOT, 9));
        machine.set(3, new ItemStack(Items.DIRT, 64));
        var port = QuickHands.platform().findHandler(helper.getLevel(), helper.absolutePos(POS), Direction.UP, null);

        TestSupport.equal(helper, port.insert(new ItemStack(Items.COAL, 5), 5, false), 5, "moved");
        TestSupport.equal(helper, machine.get(1).getCount(), 5, "coal in the fuel slot");
        List<ItemStack> taken = TestSupport.outputs(port, player);
        helper.assertTrue(taken.size() == 1 && taken.getFirst().is(Items.IRON_INGOT) && taken.getFirst().getCount() == 9,
                "took " + taken);
        TestSupport.equal(helper, machine.get(0).getCount(), 64, "iron in the input slot");
        TestSupport.equal(helper, machine.get(3).getCount(), 64, "dirt in the storage slot");
        TestSupport.done(helper, player);
    }
}
