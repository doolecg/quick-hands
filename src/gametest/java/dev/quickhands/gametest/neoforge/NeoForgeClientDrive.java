package dev.quickhands.gametest.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import dev.quickhands.QuickHands;
import dev.quickhands.client.Keys;
import dev.quickhands.client.MouseMode;
import dev.quickhands.client.ScreenProjector;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Container;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;
import org.joml.Vector2f;

/**
 * NeoForge has no client test API like Fabric's, so this plays the main steps in a real client, takes pictures and
 * closes the game. Started by {@code runClientDrive}. The log says whether it passed.
 */
@Mod(value = NeoForgeGameTests.MOD_ID, dist = Dist.CLIENT)
public final class NeoForgeClientDrive {
    private static final int LOADING_TICKS = 100;

    private record Step(int delay, Runnable action) {
    }

    private final Queue<Step> steps = new ArrayDeque<>();
    private int wait = LOADING_TICKS;

    public NeoForgeClientDrive() {
        if (!Boolean.getBoolean("quickhands.drive")) {
            return;
        }
        script();
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> tick());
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
        then(3, () -> KeyMapping.click(Keys.toggle().getKey()));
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
            picture("neoforge-1-selected");
        });
        then(8, () -> button(InputConstants.MOUSE_BUTTON_LEFT, false));
        then(5, () -> {
            picture("neoforge-2-filled");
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
        then(4, () -> picture("neoforge-3-collected"));
        then(4, () -> button(InputConstants.MOUSE_BUTTON_RIGHT, false));
        then(3, () -> {
            int ingots = server().getPlayerList().getPlayers().getFirst().getInventory().countItem(Items.IRON_INGOT);
            check(ingots == 32, "collected " + ingots + " of 32 ingots");
        });
        then(3, () -> Minecraft.getInstance().pauseGame(false));
        then(2, () -> {
            check(!MouseMode.get().active() && Minecraft.getInstance().gui.screen() == null, "Esc did not leave mouse mode");
            check(Minecraft.getInstance().mouseHandler.isMouseGrabbed(), "the mouse was not taken back");
            QuickHands.LOGGER.info("CLIENT DRIVE PASSED");
            Minecraft.getInstance().stop();
        });
    }

    /** Runs the action, then waits before the next one. */
    private void then(int ticksAfter, Runnable action) {
        steps.add(new Step(ticksAfter, action));
    }

    private void tick() {
        if (Minecraft.getInstance().player == null || steps.isEmpty() || --wait > 0) {
            return;
        }
        Step step = steps.remove();
        wait = step.delay();
        try {
            step.action().run();
        } catch (AssertionError e) {
            QuickHands.LOGGER.error("CLIENT DRIVE FAILED: {}", e.getMessage());
            picture("neoforge-failed");
            steps.clear();
            steps.add(new Step(1, () -> Minecraft.getInstance().stop()));
            wait = 5;
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message + " (window active: " + Minecraft.getInstance().isWindowActive() + ")");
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
        Minecraft minecraft = Minecraft.getInstance();
        var camera = minecraft.gameRenderer.mainCamera();
        Vector2f at = new ScreenProjector(camera.getViewRotationProjectionMatrix(new Matrix4f()), camera.position(),
                minecraft.getWindow().getScreenWidth(), minecraft.getWindow().getScreenHeight())
                .project(Vec3.atCenterOf(pos(index)).add(0, 0, -0.5));
        minecraft.mouseHandler.onMove(minecraft.getWindow().handle(), at.x, at.y, 0, 0);
    }

    private static void button(int button, boolean pressed) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.mouseHandler.onButton(minecraft.getWindow().handle(), new MouseButtonInfo(button, 0), pressed ? 1 : 0);
    }

    private static void picture(String name) {
        Minecraft minecraft = Minecraft.getInstance();
        Screenshot.grab(minecraft.gameDirectory, name + ".png", minecraft.gameRenderer.mainRenderTarget(), 1, message -> {
        });
    }
}
