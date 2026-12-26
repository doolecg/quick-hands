package dev.quickhands.fabric.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import dev.quickhands.client.Keys;
import dev.quickhands.client.MouseMode;
import dev.quickhands.client.ScreenProjector;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector2f;

/** Plays the mod with the real mouse and keys in front of a wall of eight furnaces, and takes pictures on the way. */
public final class MouseModeClientTest implements FabricClientGameTest {
    static final int LEFT = InputConstants.MOUSE_BUTTON_LEFT;
    static final int RIGHT = InputConstants.MOUSE_BUTTON_RIGHT;

    @Override
    public void runTest(ClientGameTestContext context) {
        context.runOnClient(minecraft -> {
            minecraft.options.guiScale().set(3);
            minecraft.resizeGui();
        });
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            Wall wall = new Wall(context, world.getServer(), world.getConnection());
            wall.build();
            entering(context, wall);
            filling(context, wall);
            collecting(context, wall);
            movingAround(context, wall);
            escape(context, wall);
            openingChat(context, wall);
            waysOut(context, wall);
            thereAndBack(context, wall);
            wrongItem(context, wall);
            longWall(context, wall);
        }
    }

    private static void entering(ClientGameTestContext context, Wall wall) {
        wall.setUp("coal 64");
        float yaw = context.computeOnClient(minecraft -> minecraft.player.getYRot());
        context.getInput().pressKey(Keys.toggle());
        context.waitTicks(2);
        check(active(context), "mouse mode did not start");
        check(!grabbed(context), "the cursor is not free");
        wall.point(0);
        context.waitTicks(2);
        wall.point(7);
        context.waitTicks(2);
        check(yaw == context.computeOnClient(minecraft -> minecraft.player.getYRot()), "the camera turned");
        context.takeScreenshot("1-hover");
    }

    private static void filling(ClientGameTestContext context, Wall wall) {
        wall.point(0);
        context.waitTick();
        context.getInput().holdMouse(LEFT);
        context.waitTick();
        // One jump across the row: the furnaces between have to be found on the way.
        wall.point(3);
        context.waitTicks(2);
        check(selected(context) == 4, "a flick selected " + selected(context) + " of 4 furnaces");
        wall.point(7);
        wall.point(4);
        context.waitTicks(3);
        check(selected(context) == 8, "selected " + selected(context) + " of 8 furnaces");
        context.takeScreenshot("2-selected");
        context.getInput().releaseMouse(LEFT);
        context.waitTicks(8);
        context.takeScreenshot("3-filled");
        context.waitTicks(5);
        wall.expect(1, 8, 8, 8, 8, 8, 8, 8, 8);
        check(wall.carried() == 0, "coal was left in the hand");
        check(active(context), "mouse mode ended after a sweep");
    }

    private static void collecting(ClientGameTestContext context, Wall wall) {
        wall.command("item replace entity @a weapon.mainhand with air");
        for (int i = 0; i < 8; i++) {
            wall.command("item replace block " + wall.at(i) + " container.2 with iron_ingot 4");
        }
        context.waitTicks(3);
        wall.point(0);
        context.waitTicks(20);
        context.getInput().holdMouse(RIGHT);
        context.waitTick();
        wall.point(3);
        context.waitTick();
        wall.point(7);
        wall.point(4);
        context.waitTicks(6);
        context.takeScreenshot("4-collected");
        context.getInput().releaseMouse(RIGHT);
        context.waitTicks(3);
        wall.expect(2, 0, 0, 0, 0, 0, 0, 0, 0);
        check(wall.onServer(player -> player.getInventory().countItem(Items.IRON_INGOT)) == 32, "not all ingots were collected");
        check(wall.onServer(player -> player.containerMenu == player.inventoryMenu), "a right-click opened a furnace");
    }

    private static void movingAround(ClientGameTestContext context, Wall wall) {
        double z = context.computeOnClient(minecraft -> minecraft.player.getZ());
        context.getInput().holdKeyFor(options -> options.keyDown, 5);
        check(context.computeOnClient(minecraft -> minecraft.player.getZ()) < z - 0.2, "walking does not work in mouse mode");
        context.getInput().pressKey(options -> options.keyHotbarSlots[2]);
        context.waitTicks(2);
        check(context.computeOnClient(minecraft -> minecraft.player.getInventory().getSelectedSlot()) == 2, "number keys do not work");
        check(active(context) && !grabbed(context), "walking or number keys ended mouse mode");
        context.getInput().pressKey(options -> options.keyHotbarSlots[0]);
        // The server has to know before the next command fills the hand.
        context.waitTicks(5);
    }

    private static void escape(ClientGameTestContext context, Wall wall) {
        wall.setUp("coal 64");
        startSweep(context, wall);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitTicks(2);
        check(active(context), "the first Esc should only cancel the sweep");
        check(selected(context) == 0, "the sweep was not cancelled");
        context.getInput().releaseMouse(LEFT);
        context.waitTicks(4);
        wall.expect(1, 0, 0, 0, 0, 0, 0, 0, 0);

        startSweep(context, wall);
        context.getInput().pressMouse(RIGHT);
        context.waitTicks(2);
        check(selected(context) == 0, "the right button did not cancel the sweep");
        context.getInput().releaseMouse(LEFT);
        context.waitTicks(4);
        wall.expect(1, 0, 0, 0, 0, 0, 0, 0, 0);

        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitTicks(2);
        check(!active(context), "the second Esc should leave mouse mode");
        check(context.computeOnClient(minecraft -> minecraft.gui.screen() == null), "Esc opened the pause menu");
        check(grabbed(context), "the mouse was not taken back");
        context.takeScreenshot("5-left");
    }

    private static void openingChat(ClientGameTestContext context, Wall wall) {
        context.getInput().pressKey(Keys.toggle());
        context.waitTicks(2);
        startSweep(context, wall);
        context.getInput().pressKey(options -> options.keyChat);
        context.waitForScreen(ChatScreen.class);
        context.waitTicks(2);
        check(!active(context), "opening chat should leave mouse mode");
        context.getInput().releaseMouse(LEFT);
        context.waitTicks(4);
        wall.expect(1, 0, 0, 0, 0, 0, 0, 0, 0);
        context.setScreen(() -> null);
        context.waitTicks(2);
        check(grabbed(context), "the mouse was not taken back after chat");
    }

    /** Every other thing that can happen in the middle of a drag. All are tried before the test fails. */
    private static void waysOut(ClientGameTestContext context, Wall wall) {
        List<String> problems = new ArrayList<>();

        dragging(context, wall);
        focus(context, false);
        context.waitTicks(3);
        focus(context, true);
        context.waitTicks(2);
        note(problems, "a short alt-tab left the mouse free with mouse mode off", active(context) != grabbed(context));
        note(problems, "alt-tab did not cancel the sweep", selected(context) == 0);
        finish(context, wall, problems, "alt-tab");

        dragging(context, wall);
        context.setScreen(() -> null);
        context.waitTicks(3);
        note(problems, "mouse mode stayed on with the mouse taken back", active(context) != grabbed(context));
        finish(context, wall, problems, "a closed screen");

        dragging(context, wall);
        context.runOnClient(minecraft -> minecraft.reloadResourcePacks());
        context.waitTicks(3);
        context.getInput().releaseMouse(LEFT);
        context.waitFor(minecraft -> minecraft.gui.overlay() == null);
        context.waitTicks(3);
        note(problems, "a resource reload left the drag running", selected(context) == 0);
        finish(context, wall, problems, "a resource reload");

        dragging(context, wall);
        wall.command("kill @a");
        context.waitForScreen(DeathScreen.class);
        context.getInput().releaseMouse(LEFT);
        context.waitTicks(3);
        note(problems, "mouse mode survived a death", !active(context));
        context.runOnClient(minecraft -> minecraft.player.respawn());
        context.waitTicks(10);
        finish(context, wall, problems, "a death");

        dragging(context, wall);
        wall.command("execute in minecraft:the_nether run tp @a 0.5 128 0.5");
        context.waitTicks(40);
        note(problems, "mouse mode survived a change of dimension", !active(context));
        context.getInput().releaseMouse(LEFT);
        wall.command("execute in minecraft:overworld run tp @a 0.5 -60 0.5 0 0");
        context.waitTicks(40);
        finish(context, wall, problems, "a change of dimension");

        context.runOnClient(minecraft -> {
            minecraft.options.toggleUse().set(true);
            minecraft.options.keyUse.setDown(true);
        });
        context.getInput().pressKey(Keys.toggle());
        context.waitTicks(2);
        note(problems, "a toggled use key went on using blocks", !context.computeOnClient(minecraft -> minecraft.options.keyUse.isDown()));
        context.runOnClient(minecraft -> minecraft.options.toggleUse().set(false));
        context.getInput().pressKey(Keys.toggle());
        context.waitTicks(2);

        check(problems.isEmpty(), String.join("; ", problems));
    }

    /** What the player sees has to match what the server will fill, also after walking off and coming back. */
    private static void thereAndBack(ClientGameTestContext context, Wall wall) {
        dragging(context, wall);
        wall.command("tp @a 0.5 -60 -39.5 0 0");
        context.waitTicks(5);
        check(selected(context) == 0, "blocks 40 away still show a share");
        wall.command("tp @a 0.5 -60 0.5 0 0");
        context.waitTicks(5);
        check(selected(context) == 4, "after coming back " + selected(context) + " of 4 show a share");
        context.takeScreenshot("8-back-again");
        context.getInput().releaseMouse(LEFT);
        context.waitTicks(5);
        wall.expect(1, 16, 16, 16, 16, 0, 0, 0, 0);
        context.getInput().pressKey(Keys.toggle());
        context.waitTicks(2);
    }

    /** A furnace that cannot smelt what is held gets no share, and the rest of the wall is not short-changed for it. */
    private static void wrongItem(ClientGameTestContext context, Wall wall) {
        wall.setUp("iron_ingot 64");
        wall.command("setblock " + wall.at(1) + " chest[facing=north]");
        context.getInput().pressKey(Keys.toggle());
        context.waitTicks(2);
        wall.point(0);
        context.waitTick();
        context.getInput().holdMouse(LEFT);
        context.waitTick();
        wall.point(3);
        context.waitTicks(2);
        check(selected(context) == 1, "iron ingots get a share in " + selected(context) + " blocks, not only in the chest");
        context.takeScreenshot("9-wrong-item");
        context.getInput().releaseMouse(LEFT);
        context.waitTicks(5);
        wall.expect(0, 0, 64, 0, 0, 0, 0, 0, 0);
        context.getInput().pressKey(Keys.toggle());
        context.waitTicks(2);
    }

    private static void note(List<String> problems, String problem, boolean fine) {
        if (!fine) {
            problems.add(problem);
        }
    }

    private static void dragging(ClientGameTestContext context, Wall wall) {
        wall.setUp("coal 64");
        if (!active(context)) {
            context.getInput().pressKey(Keys.toggle());
            context.waitTicks(2);
        }
        startSweep(context, wall);
    }

    /** Lets go, checks that nothing moved, and leaves mouse mode with the mouse where it belongs. */
    private static void finish(ClientGameTestContext context, Wall wall, List<String> problems, String after) {
        context.getInput().releaseMouse(LEFT);
        context.waitTicks(4);
        note(problems, "items moved after " + after, wall.counts(1).stream().allMatch(count -> count == 0));
        if (active(context)) {
            context.getInput().pressKey(Keys.toggle());
            context.waitTicks(2);
        }
        context.setScreen(() -> null);
        context.waitTicks(2);
        note(problems, "the mouse was not taken back after " + after + context.computeOnClient(minecraft ->
                " (health " + minecraft.player.getHealth() + ", screen " + minecraft.gui.screen() + ")"), grabbed(context));
    }

    /** The test framework reports the window as always in front, so the game is told directly. */
    private static void focus(ClientGameTestContext context, boolean focused) {
        context.runOnClient(minecraft -> {
            try {
                var field = Window.class.getDeclaredField("focused");
                field.setAccessible(true);
                field.setBoolean(minecraft.getWindow(), focused);
            } catch (ReflectiveOperationException e) {
                throw new AssertionError(e);
            }
        });
    }

    /** One drag, held still while walking past a row of furnaces longer than reach. */
    private static void longWall(ClientGameTestContext context, Wall wall) {
        wall.command("fill -12 -59 3 12 -58 3 air");
        wall.command("fill -12 -58 2 12 -58 2 furnace[facing=north]");
        wall.command("tp @a 10.5 -60 0.5 0 0");
        wall.command("item replace entity @a weapon.mainhand with coal 64");
        context.waitTicks(10);
        context.getInput().pressKey(Keys.toggle());
        context.waitTicks(2);
        wall.pointAt(new Vec3(10.5, -57.5, 2));
        context.waitTicks(2);
        context.getInput().holdMouse(LEFT);
        // Facing south, right is towards lower x.
        context.getInput().holdKeyFor(options -> options.keyRight, 80);
        int count = selected(context);
        check(count >= 14, "walking along the wall selected only " + count);
        context.takeScreenshot("6-long-wall");
        context.getInput().releaseMouse(LEFT);
        context.waitTicks(6);
        List<Integer> filled = wall.onServer(player -> {
            List<Integer> counts = new ArrayList<>();
            for (int x = 10; x > 10 - count; x--) {
                counts.add(((Container) player.level().getBlockEntity(new BlockPos(x, -58, 2))).getItem(1).getCount());
            }
            return counts;
        });
        check(filled.stream().mapToInt(Integer::intValue).sum() == 64, "the long wall got " + filled);
        check(filled.getFirst() - filled.getLast() <= 1 && filled.getLast() > 0, "uneven split along the long wall: " + filled);
        context.getInput().pressKey(Keys.toggle());
        context.waitTicks(2);
        check(!active(context) && grabbed(context), "the key does not leave mouse mode");
    }

    private static void startSweep(ClientGameTestContext context, Wall wall) {
        wall.point(0);
        context.waitTick();
        context.getInput().holdMouse(LEFT);
        context.waitTick();
        wall.point(3);
        context.waitTicks(2);
        int count = selected(context);
        if (count != 4) {
            context.takeScreenshot("failed");
            throw new AssertionError("the sweep holds " + count + ", in the hand "
                    + context.computeOnClient(minecraft -> minecraft.player.getMainHandItem().toString()) + ", active " + active(context));
        }
    }

    static boolean active(ClientGameTestContext context) {
        return context.computeOnClient(minecraft -> MouseMode.get().active());
    }

    private static boolean grabbed(ClientGameTestContext context) {
        return context.computeOnClient(minecraft -> minecraft.mouseHandler.isMouseGrabbed());
    }

    static int selected(ClientGameTestContext context) {
        return context.computeOnClient(minecraft -> MouseMode.get().selected());
    }

    static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /** Two rows of four furnaces, counted from the top left, in front of the player. */
    record Wall(ClientGameTestContext context, TestServerContext server, TestServerConnection connection) {
        void build() {
            command("gamemode survival @a");
            command("time set noon");
            command("tp @a 0.5 -60 0.5 0 0");
            for (int i = 0; i < 8; i++) {
                command("setblock " + at(i) + " furnace[facing=north]");
            }
            context.waitTicks(20);
            connection.waitForChunksRender();
        }

        /** Empty furnaces, the player back in front of them, and this in the hand. */
        void setUp(String held) {
            command("tp @a 0.5 -60 0.5 0 0");
            for (int i = 0; i < 8; i++) {
                command("setblock " + at(i) + " air");
                command("setblock " + at(i) + " furnace[facing=north]");
            }
            command("clear @a");
            command("item replace entity @a weapon.mainhand with " + held);
            context.waitTicks(5);
        }

        /** Facing south, so the leftmost furnace has the highest x. */
        private static BlockPos pos(int index) {
            return new BlockPos(2 - index % 4, -58 - index / 4, 3);
        }

        String at(int index) {
            BlockPos pos = pos(index);
            return pos.getX() + " " + pos.getY() + " " + pos.getZ();
        }

        void command(String command) {
            server.runCommand(command);
        }

        /** Puts the cursor on the front of a furnace. */
        void point(int index) {
            pointAt(Vec3.atCenterOf(pos(index)).add(0, 0, -0.5));
        }

        void pointAt(Vec3 point) {
            Vector2f at = context.computeOnClient(minecraft -> {
                var camera = minecraft.gameRenderer.mainCamera();
                return new ScreenProjector(camera.getViewRotationProjectionMatrix(new Matrix4f()), camera.position(),
                        minecraft.getWindow().getScreenWidth(), minecraft.getWindow().getScreenHeight()).project(point);
            });
            context.getInput().setCursorPos(at.x, at.y);
        }

        void expect(int slot, Integer... counts) {
            List<Integer> found = counts(slot);
            check(found.equals(List.of(counts)), "slot " + slot + " should hold " + List.of(counts) + " but holds " + found);
        }

        List<Integer> counts(int slot) {
            return onServer(player -> {
                List<Integer> held = new ArrayList<>();
                for (int i = 0; i < 8; i++) {
                    held.add(((Container) player.level().getServer().overworld().getBlockEntity(pos(i))).getItem(slot).getCount());
                }
                return held;
            });
        }

        int carried() {
            return onServer(player -> player.getInventory().countItem(Items.COAL));
        }

        <T> T onServer(Function<ServerPlayer, T> question) {
            return server.computeOnServer(minecraftServer -> question.apply(minecraftServer.getPlayerList().getPlayers().getFirst()));
        }
    }
}
