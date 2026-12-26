package dev.quickhands.gametest.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.quickhands.QuickHands;
import dev.quickhands.client.Keys;
import dev.quickhands.client.MouseMode;
import dev.quickhands.client.ScreenProjector;
import dev.quickhands.client.SettingsScreen;
import dev.quickhands.client.WorldView;
import dev.quickhands.item.Action;
import dev.quickhands.logic.CursorPath;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.Screenshot;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;
import org.jspecify.annotations.Nullable;

/**
 * This version has no client test API, so this plays the main steps in a real client, takes pictures and closes the
 * game. Started by {@code runClientDrive} of each loader. The log says whether it passed.
 */
public final class ClientDrive {
    /** Empty when the game was started to be played. */
    private static final String MODE = System.getProperty("quickhands.drive", "");
    private static final int LOADING_TICKS = 100;

    /** How long the server may take to answer. */
    private static final int ANSWER_TICKS = 40;

    /** @param tries how many ticks in a row the action is tried until it no longer fails */
    private record Step(int delay, Runnable action, int tries) {
    }

    private final Queue<Step> steps = new ArrayDeque<>();
    private int wait = LOADING_TICKS;
    /** Where the drive put the cursor. */
    private static CursorPath.@Nullable Point pointer;
    private static boolean realMouseMoved;
    /** Of the current step. */
    private int failures;

    private final String loader;
    private final boolean lootr;

    /** @param loader the start of the names of the pictures */
    public ClientDrive(String loader, boolean lootr) {
        this.loader = loader;
        this.lootr = lootr;
        if (MODE.equals("world")) {
            script();
        } else {
            visit(MODE.equals("with"));
        }
    }

    public static boolean wanted() {
        return !MODE.isEmpty();
    }

    /** On a real server. Without the mod there, the keys must do nothing but say so. */
    private void visit(boolean serverHasMod) {
        then(20, () -> KeyMapping.click(Keys.toggle().getDefaultKey()));
        then(5, () -> {
            check(MouseMode.get().active() == serverHasMod, "mouse mode on this server: " + MouseMode.get().active());
            picture("13-server-" + MODE + "-the-mod");
        });
        then(20, () -> {
            MouseMode.get().leave();
            KeyMapping.click(Keys.takeAll().getDefaultKey());
        });
        then(2, () -> {
            check(Minecraft.getInstance().getConnection() != null, "the key ended the connection");
            pass();
        });
    }

    private static void pass() {
        QuickHands.LOGGER.info("CLIENT DRIVE PASSED");
        Minecraft.getInstance().stop();
    }

    private void script() {
        then(20, () -> {
            command("gamemode survival @a");
            command("tp @a 0.5 -60 0.5 0 0");
            command("fill -12 -60 1 12 -55 5 air");
            for (int i = 0; i < 8; i++) {
                command("setblock " + at(i) + " furnace[facing=north]");
            }
            command("clear @a");
            command("item replace entity @a weapon.mainhand with coal 60");
        });
        then(3, () -> {
            // Off for the first drag, on for the second.
            QuickHands.config().setLeaveAfterDrag(false);
            KeyMapping.click(Keys.toggle().getDefaultKey());
        });
        then(3, () -> check(MouseMode.get().active(), "mouse mode did not start"));
        then(2, () -> point(0));
        then(2, () -> button(InputConstants.MOUSE_BUTTON_LEFT, true));
        then(2, () -> point(3));
        then(2, () -> {
            check(MouseMode.get().selected() == 4, "a flick selected " + MouseMode.get().selected() + " of 4");
            point(7);
            point(4);
        });
        then(3, () -> {
            check(MouseMode.get().selected() == 8, "selected " + MouseMode.get().selected() + " of 8");
            picture("1-selected");
        });
        then(8, () -> button(InputConstants.MOUSE_BUTTON_LEFT, false));
        then(5, () -> picture("2-filled"));
        eventually(() -> {
            check(held(1).equals(List.of(8, 8, 8, 8, 7, 7, 7, 7)), "fuel is " + held(1));
        });
        then(5, () -> {
            command("item replace entity @a weapon.mainhand with air");
            for (int i = 0; i < 8; i++) {
                command("item replace block " + at(i) + " container.2 with iron_ingot 4");
            }
            point(0);
        });
        then(20, () -> Minecraft.getInstance().options.keyDown.setDown(true));
        then(2, () -> Minecraft.getInstance().options.keyDown.setDown(false));
        then(5, () -> {
            check(Minecraft.getInstance().player.getZ() < 0.4, "walking does not work in mouse mode");
            command("tp @a 0.5 -60 0.5 0 0");
        });
        then(2, () -> point(0));
        then(2, () -> button(InputConstants.MOUSE_BUTTON_RIGHT, true));
        then(2, () -> point(3));
        then(6, () -> {
            point(7);
            point(4);
        });
        then(4, () -> picture("3-collected"));
        then(4, () -> {
            QuickHands.config().setLeaveAfterDrag(true);
            button(InputConstants.MOUSE_BUTTON_RIGHT, false);
        });
        eventually(() -> {
            int ingots = server().getPlayerList().getPlayers().getFirst().getInventory().countItem(Items.IRON_INGOT);
            check(ingots == 32, "collected " + ingots + " of 32 ingots, left are " + held(2));
            check(!MouseMode.get().active(), "letting go did not leave mouse mode");
        });
        then(5, () -> Minecraft.getInstance().setScreen(new SettingsScreen(null)));
        then(5, () -> picture("4-settings"));
        then(3, () -> Minecraft.getInstance().setScreen(null));
        then(3, () -> KeyMapping.click(Keys.toggle().getDefaultKey()));
        then(3, () -> check(MouseMode.get().active(), "mouse mode did not start again"));
        buttons();
        then(3, () -> Minecraft.getInstance().pauseGame(false));
        then(2, () -> {
            check(!MouseMode.get().active() && Minecraft.getInstance().screen == null, "Esc did not leave mouse mode");
            check(Minecraft.getInstance().mouseHandler.isMouseGrabbed(), "the mouse was not taken back");
        });
        keys();
        then(2, ClientDrive::pass);
    }

    /** Take all and Put all by looking at a block and pressing a key, without mouse mode. */
    private void keys() {
        then(10, () -> {
            command("clear @a");
            for (int i = 0; i < 8; i++) {
                command("item replace block " + at(i) + " container.2 with iron_ingot 4");
            }
            command("setblock 3 -59 3 barrel[facing=north]");
            command("setblock 3 -59 3 lootr:lootr_chest[facing=north]{LootTable:\"minecraft:chests/simple_dungeon\"}");
            lookAt(new Vec3(-2.5, -59.5, 3));
        });
        then(3, () -> picture("9-key-hints"));
        then(1, () -> KeyMapping.click(Keys.takeAll().getDefaultKey()));
        eventually(() -> check(inventory(Items.COBBLESTONE) == 40 && inventory(Items.IRON_INGOT) > 0,
                "the key took " + inventory(Items.COBBLESTONE) + " of 40 from the barrel"));
        then(8, () -> {
            check(!MouseMode.get().active(), "the key started mouse mode");
            picture("10-key-taken");
        });
        then(5, () -> KeyMapping.click(Keys.putAll().getDefaultKey()));
        eventually(() -> check(inventory(Items.IRON_INGOT) == 0, "the key did not put away what is in the hand"));
        then(5, () -> {
            check(inventory(Items.COBBLESTONE) == 40, "the key emptied the hotbar as well");
            lookAt(new Vec3(2.5, -57.5, 3));
        });
        // Held: the furnace it was pressed on, then each one the view goes over, however quickly.
        then(1, () -> KeyMapping.set(Keys.takeAll().getDefaultKey(), true));
        then(10, () -> lookAt(new Vec3(-0.5, -57.5, 3)));
        then(5, () -> KeyMapping.set(Keys.takeAll().getDefaultKey(), false));
        eventually(() -> check(held(2).equals(List.of(0, 0, 0, 0, 4, 4, 4, 4)), "ingots left after holding the key: " + held(2)));
        then(8, () -> {
            command("clear @a");
            lookAt(new Vec3(3.5, -58.5, 3));
        });
        then(8, () -> picture("11-key-chest"));
        then(8, () -> KeyMapping.click(Keys.takeAll().getDefaultKey()));
        then(1, () -> {
            boolean loot = !server().getPlayerList().getPlayers().getFirst().getInventory().isEmpty();
            check(loot == lootr, "loot was taken by key: " + loot);
            picture("12-key-chest-taken");
        });
    }

    private static void lookAt(Vec3 point) {
        Minecraft.getInstance().player.lookAt(EntityAnchorArgument.Anchor.EYES, point);
    }

    private static int inventory(Item item) {
        return server().getPlayerList().getPlayers().getFirst().getInventory().countItem(item);
    }

    /** Rests the cursor on a block, waits for its buttons and presses them. */
    private void buttons() {
        then(5, () -> {
            command("clear @a");
            for (int i = 0; i < 8; i++) {
                command("item replace block " + at(i) + " container.1 with coal 3");
                command("item replace block " + at(i) + " container.2 with iron_ingot 4");
            }
            command("setblock -3 -60 3 barrel[facing=north]");
            // Stays a barrel without Lootr. With it: ./gradlew runClientDrive -Plootr
            command("setblock -3 -59 3 barrel[facing=north]");
            command("setblock -3 -59 3 lootr:lootr_chest[facing=north]{LootTable:\"minecraft:chests/simple_dungeon\"}");
            point(5);
        });
        then(12, () -> point(5));
        then(2, () -> {
            for (Action action : Action.values()) {
                check(MouseMode.get().button(action) != null, "no button for " + action);
            }
            point(Action.TAKE_OUTPUT);
        });
        then(4, () -> picture("5-buttons"));
        then(2, () -> button(InputConstants.MOUSE_BUTTON_LEFT, true));
        then(2, () -> point(6));
        then(4, () -> picture("6-button-dragged"));
        then(5, () -> button(InputConstants.MOUSE_BUTTON_LEFT, false));
        eventually(() -> check(held(2).equals(List.of(4, 4, 4, 4, 4, 0, 0, 4)), "ingots left are " + held(2)));
        then(2, () -> {
            check(MouseMode.get().active(), "a button should not end mouse mode");
            point(0);
        });
        then(12, () -> point(0));
        // Straight across the other buttons: the block behind them is not left out.
        then(2, () -> point(Action.TAKE_ALL));
        then(2, () -> {
            CursorPath.Point across = MouseMode.get().button(Action.PUT_ALL);
            button(InputConstants.MOUSE_BUTTON_LEFT, true);
            // Past the right edge of the box at the same height, which leads over the second furnace.
            moveTo(across.x() + 0.12 * Minecraft.getInstance().getWindow().getScreenWidth(), across.y());
            point(3);
            point(7);
            point(4);
        });
        then(2, () -> {
            check(MouseMode.get().selected() == 8, "from a button over all eight furnaces: " + MouseMode.get().selected());
            button(InputConstants.MOUSE_BUTTON_RIGHT, true);
            button(InputConstants.MOUSE_BUTTON_RIGHT, false);
            button(InputConstants.MOUSE_BUTTON_LEFT, false);
            point(0);
        });
        then(12, () -> point(0));
        then(2, () -> click(Action.TAKE_ALL));
        eventually(() -> check(held(1).getFirst() == 0 && held(2).getFirst() == 0,
                "the furnace is not empty: " + held(1) + held(2)));
        then(5, () -> {
            command("item replace entity @a inventory.3 with cobblestone 40");
            pointAt(new Vec3(-2.5, -59.5, 3));
        });
        then(12, () -> pointAt(new Vec3(-2.5, -59.5, 3)));
        then(2, () -> {
            check(MouseMode.get().button(Action.PUT_FUEL) == null, "a barrel takes no fuel");
            click(Action.PUT_ALL);
        });
        eventually(() -> {
            int stored = server().submit(() -> ((Container) server().overworld().getBlockEntity(new BlockPos(-3, -60, 3)))
                    .countItem(Items.COBBLESTONE)).join();
            check(stored == 40, "cobblestone in the barrel: " + stored);
        });
        then(5, () -> {
            command("clear @a");
            pointAt(new Vec3(-2.5, -58.5, 3));
        });
        then(12, () -> pointAt(new Vec3(-2.5, -58.5, 3)));
        then(4, () -> picture("7-chest"));
        then(10, () -> {
            if (lootr) {
                check(MouseMode.get().button(Action.PUT_ALL) == null, "nothing should go into a chest of Lootr");
                click(Action.TAKE_ALL);
            }
        });
        then(8, () -> {
            boolean loot = !server().getPlayerList().getPlayers().getFirst().getInventory().isEmpty();
            check(loot == lootr, "loot was taken: " + loot);
            QuickHands.LOGGER.info("Loot from a chest of Lootr: {}", loot);
            picture("8-chest-taken");
        });
    }

    private static void point(Action action) {
        CursorPath.Point at = MouseMode.get().button(action);
        check(at != null, "no button for " + action);
        moveTo(at.x(), at.y());
    }

    private static void click(Action action) {
        point(action);
        button(InputConstants.MOUSE_BUTTON_LEFT, true);
        button(InputConstants.MOUSE_BUTTON_LEFT, false);
    }

    /** Runs the action, then waits before the next one. */
    private void then(int ticksAfter, Runnable action) {
        steps.add(new Step(ticksAfter, action, 1));
    }

    /** Waits for something the server does. A slow frame runs several client ticks before the server has had one. */
    private void eventually(Runnable check) {
        steps.add(new Step(1, check, ANSWER_TICKS));
    }

    /** At the end of each client tick. */
    public void tick() {
        watchForRealMouse();
        if (Minecraft.getInstance().player == null || steps.isEmpty() || --wait > 0) {
            return;
        }
        Step step = steps.element();
        wait = step.delay();
        try {
            step.action().run();
            steps.remove();
            failures = 0;
        } catch (AssertionError e) {
            if (++failures < step.tries()) {
                wait = 1;
                return;
            }
            QuickHands.LOGGER.error("CLIENT DRIVE FAILED: {}", e.getMessage());
            picture("failed");
            steps.clear();
            failures = 0;
            steps.add(new Step(1, () -> Minecraft.getInstance().stop(), 1));
            wait = 5;
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message + " (window active: " + Minecraft.getInstance().isWindowActive()
                    + ", real mouse moved: " + realMouseMoved + ")");
        }
    }

    private static MinecraftServer server() {
        return Minecraft.getInstance().getSingleplayerServer();
    }

    private static void command(String command) {
        server().execute(() -> server().getCommands().performPrefixedCommand(server().createCommandSourceStack(), command));
    }

    /** Two rows of four, counted from the top left as the player sees them. */
    private static BlockPos pos(int index) {
        return new BlockPos(2 - index % 4, -58 - index / 4, 3);
    }

    private static String at(int index) {
        BlockPos pos = pos(index);
        return pos.getX() + " " + pos.getY() + " " + pos.getZ();
    }

    private static List<Integer> held(int slot) {
        List<Integer> held = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            BlockPos pos = pos(i);
            held.add(server().submit(() -> ((Container) server().overworld().getBlockEntity(pos)).getItem(slot).getCount()).join());
        }
        return held;
    }

    private static void point(int index) {
        pointAt(Vec3.atCenterOf(pos(index)).add(0, 0, -0.5));
    }

    private static void pointAt(Vec3 point) {
        Minecraft minecraft = Minecraft.getInstance();
        var camera = minecraft.gameRenderer.getMainCamera();
        Vector2f at = new ScreenProjector(WorldView.viewProjection(), camera.getPosition(),
                minecraft.getWindow().getScreenWidth(), minecraft.getWindow().getScreenHeight())
                .project(point);
        moveTo(at.x, at.y);
    }

    private static void moveTo(double x, double y) {
        Minecraft minecraft = Minecraft.getInstance();
        mouse("onMove", new Class<?>[] {long.class, double.class, double.class}, minecraft.getWindow().getWindow(), x, y);
        pointer = new CursorPath.Point(x, y);
    }

    /** A hand on the real mouse spoils the run, and must not look like a fault of the mod. */
    private static void watchForRealMouse() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!MouseMode.get().active()) {
            pointer = null;
            return;
        }
        double x = minecraft.mouseHandler.xpos();
        double y = minecraft.mouseHandler.ypos();
        if (pointer != null && Math.hypot(x - pointer.x(), y - pointer.y()) > 1) {
            QuickHands.LOGGER.warn("The real mouse moved the cursor from {}, {} to {}, {}", pointer.x(), pointer.y(), x, y);
            realMouseMoved = true;
            pointer = null;
        }
    }

    private static void button(int button, boolean pressed) {
        Minecraft minecraft = Minecraft.getInstance();
        mouse("onPress", new Class<?>[] {long.class, int.class, int.class, int.class}, minecraft.getWindow().getWindow(), button,
                pressed ? 1 : 0, 0);
    }

    /** What the window calls. These methods are private in this version of the game. */
    private static void mouse(String name, Class<?>[] types, Object... values) {
        try {
            var method = MouseHandler.class.getDeclaredMethod(name, types);
            method.setAccessible(true);
            method.invoke(Minecraft.getInstance().mouseHandler, values);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private void picture(String name) {
        Minecraft minecraft = Minecraft.getInstance();
        Screenshot.grab(minecraft.gameDirectory, loader + "-" + name + ".png", minecraft.getMainRenderTarget(), message -> {
        });
    }
}
