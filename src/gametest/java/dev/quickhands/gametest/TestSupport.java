package dev.quickhands.gametest;

import com.mojang.authlib.GameProfile;
import dev.quickhands.item.ItemPort;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

/** What several tests need: a real player, blocks with items in them, and readable checks. */
public final class TestSupport {
    private TestSupport() {
    }

    /** A connected player, standing on the given spot. */
    public static ServerPlayer player(GameTestHelper helper, BlockPos relative, GameType gameType) {
        var server = helper.getLevel().getServer();
        var cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "quick-hands"), false);
        ServerPlayer player = new ServerPlayer(server, helper.getLevel(), cookie.gameProfile(), cookie.clientInformation());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        server.getPlayerList().placeNewPlayer(connection, player, cookie);
        player.setGameMode(gameType);
        moveTo(helper, player, relative);
        return player;
    }

    public static void moveTo(GameTestHelper helper, ServerPlayer player, BlockPos relative) {
        BlockPos pos = helper.absolutePos(relative);
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
    }

    /** Players stay in the world after a test unless they are taken out. */
    public static void done(GameTestHelper helper, ServerPlayer player) {
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.succeed();
    }

    public static AbstractFurnaceBlockEntity furnace(GameTestHelper helper, BlockPos relative) {
        helper.setBlock(relative, Blocks.FURNACE);
        return helper.getBlockEntity(relative, AbstractFurnaceBlockEntity.class);
    }

    public static Container container(GameTestHelper helper, BlockPos relative, Block block) {
        helper.setBlock(relative, block);
        return (Container) helper.getLevel().getBlockEntity(helper.absolutePos(relative));
    }

    public static List<ItemStack> outputs(ItemPort port, ServerPlayer player) {
        List<ItemStack> taken = new ArrayList<>();
        port.takeOutputs(player, taken::add);
        return taken;
    }

    public static ItemStack named(ItemLike item, int count, String name) {
        ItemStack stack = new ItemStack(item, count);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        return stack;
    }

    public static void slot(GameTestHelper helper, Container container, int slot, ItemLike item, int count) {
        ItemStack stack = container.getItem(slot);
        helper.assertTrue(stack.is(item.asItem()) && stack.getCount() == count,
                "slot " + slot + " should hold " + count + " " + item.asItem() + " but holds " + stack);
    }

    public static void empty(GameTestHelper helper, Container container, int slot) {
        helper.assertTrue(container.getItem(slot).isEmpty(),
                "slot " + slot + " should be empty but holds " + container.getItem(slot));
    }

    public static void equal(GameTestHelper helper, Object actual, Object expected, String what) {
        helper.assertTrue(expected.equals(actual), what + " should be " + expected + " but is " + actual);
    }
}
