package dev.quickhands.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import dev.quickhands.QuickHands;
import dev.quickhands.item.Action;
import dev.quickhands.item.Supply;
import dev.quickhands.logic.CursorPath;
import dev.quickhands.logic.EvenSplit;
import dev.quickhands.logic.Sweep;
import dev.quickhands.network.Payloads;
import dev.quickhands.network.Touch;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.jspecify.annotations.Nullable;

/**
 * A free cursor over a camera that stands still. No screen is opened: NeoForge switches the movement keys off while one
 * is open, and without one walking, the hotbar, the inventory key and chat all work as they always do.
 */
public final class MouseMode {
    private static final MouseMode INSTANCE = new MouseMode();
    /** The server passes over blocks further away than this when the button is let go. */
    private static final double MAX_DISTANCE = 32;
    private static final float PREVIEW_ALPHA = 0.75f;
    private static final int MAX_TRAIL = 200;
    /** How long the cursor rests on a block before its buttons appear. */
    private static final long REST_MILLIS = 250;
    /** In GUI units. A hand is never quite still. */
    private static final double REST_DISTANCE = 1.5;

    /** What the loaders do differently on the client. */
    public interface Link {
        boolean serverHasMod();

        void send(CustomPacketPayload payload);
    }

    private enum Drag {
        NONE,
        INSERT,
        COLLECT,
        /** With one of the buttons. */
        ACT
    }

    private final Popups popups = new Popups();
    private final Sweep<BlockPos> sweep = new Sweep<>();
    /** Those of the sweep that the server would fill now, in order. The others stay in the sweep and can come back. */
    private List<Spot> inPlay = List.of();
    /** The blocks of the sweep by their key. */
    private final Map<BlockPos, Spot> spots = new HashMap<>();
    /** The face each block was last touched on, to put its number there when the answer comes. */
    private final Map<BlockPos, Direction> faces = new HashMap<>();
    /** Touched since the last tick. */
    private final List<Touch> pending = new ArrayList<>();
    /** Sent at the end of the tick, after the game has told the server which hotbar slot is selected. */
    private final List<CustomPacketPayload> outbox = new ArrayList<>();

    private Link link;
    private boolean active;
    private Drag drag = Drag.NONE;
    private @Nullable Level level;
    private @Nullable Spot hovered;
    private boolean hoveredInReach;
    /** Where the cursor was last looked at, in window pixels. */
    private double cursorX;
    private double cursorY;
    /** Where it went since. A slow frame can hold a whole swipe with a corner in it. */
    private final List<CursorPath.Point> trail = new ArrayList<>();
    private @Nullable ButtonPanel panel;
    /** The button being held during {@link Drag#ACT}. */
    private Action action = Action.TAKE_ALL;
    /** Where the cursor came to rest, in GUI units. */
    private CursorPath.Point rest = new CursorPath.Point(0, 0);
    private long restingSince;
    private final HeldKey takeAll = new HeldKey(Action.TAKE_ALL, Keys::takeAll);
    private final HeldKey putAll = new HeldKey(Action.PUT_ALL, Keys::putAll);
    private final ViewPath viewPath = new ViewPath();
    /** What the crosshair is on, outside mouse mode. */
    private @Nullable Spot lookedAt;
    private long lookedAtSince;

    private MouseMode() {
    }

    public static MouseMode get() {
        return INSTANCE;
    }

    public void setLink(Link link) {
        this.link = link;
    }

    public boolean active() {
        return active;
    }

    /** Where a button is in the window, in pixels, or null when it is not shown. The tests in the game click it there. */
    public CursorPath.@Nullable Point button(Action action) {
        Window window = Minecraft.getInstance().getWindow();
        CursorPath.Point center = panel == null ? null : panel.center(action);
        return center == null ? null : new CursorPath.Point(center.x() * window.getScreenWidth() / window.getGuiScaledWidth(),
                center.y() * window.getScreenHeight() / window.getGuiScaledHeight());
    }

    /** How many blocks would get a share if the button were let go now. */
    public int selected() {
        return inPlay.size();
    }

    public void toggle() {
        if (active) {
            leave();
        } else {
            enter(Minecraft.getInstance());
        }
    }

    private void enter(Minecraft minecraft) {
        if (!QuickHands.config().enabled() || minecraft.gui.screen() != null || !usable(minecraft.player)) {
            return;
        }
        if (!link.serverHasMod()) {
            minecraft.gui.hud.setOverlayMessage(Component.translatable("quickhands.not_on_server"), false);
            return;
        }
        active = true;
        // Otherwise a button held down now would go on breaking or using blocks.
        letGo(minecraft.options.keyAttack);
        letGo(minecraft.options.keyUse);
        minecraft.mouseHandler.releaseMouse();
    }

    private static void letGo(KeyMapping key) {
        key.setDown(false);
        if (key.isDown()) {
            // Set to toggle in the controls, where only another press switches it off.
            key.setDown(true);
        }
    }

    public void leave() {
        if (!active) {
            return;
        }
        cancelSweep();
        active = false;
        hovered = null;
        panel = null;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui.screen() == null && minecraft.player != null) {
            minecraft.mouseHandler.grabMouse();
        }
    }

    private static boolean usable(@Nullable LocalPlayer player) {
        return player != null && player.isAlive() && !player.isSpectator();
    }

    /** At the end of each client tick. */
    public void tick(Minecraft minecraft) {
        while (Keys.toggle().consumeClick()) {
            toggle();
        }
        if (minecraft.level != level) {
            leave();
            level = minecraft.level;
            popups.clear();
            faces.clear();
            outbox.clear();
        }
        if (active) {
            // The game takes the mouse back by itself whenever a screen closes, even one that was never seen.
            if (minecraft.gui.screen() != null || minecraft.gui.overlay() != null || !usable(minecraft.player)
                    || minecraft.mouseHandler.isMouseGrabbed()) {
                leave();
            } else if (!minecraft.isWindowActive()) {
                // Not left, because the mouse cannot be taken back while another window has it.
                cancelSweep();
            } else {
                followCursor(minecraft);
                findInPlay(minecraft);
                queuePending();
            }
        }
        lookAhead(minecraft);
        List<Spot> passed = passedByView(minecraft);
        useKey(minecraft, takeAll, passed);
        useKey(minecraft, putAll, passed);
        if (minecraft.player != null && link.serverHasMod()) {
            outbox.forEach(link::send);
        }
        outbox.clear();
        popups.update(minecraft, Util.getMillis());
    }

    private void lookAhead(Minecraft minecraft) {
        Spot before = lookedAt;
        lookedAt = !active && QuickHands.config().enabled() && usable(minecraft.player) && minecraft.gui.screen() == null
                && minecraft.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                ? Spot.at(minecraft.level, hit.getBlockPos(), hit.getDirection()) : null;
        if (lookedAt != null && (before == null || !before.target().key().equals(lookedAt.target().key()))) {
            lookedAtSince = Util.getMillis();
        }
    }

    /** Take all and Put all by key: the block under the crosshair, or under the cursor in mouse mode. */
    private void useKey(Minecraft minecraft, HeldKey key, List<Spot> passed) {
        List<Spot> spots = key.tick(() -> {
            Spot present = !active ? lookedAt : hoveredInReach && drag == Drag.NONE ? hovered : null;
            List<Spot> all = new ArrayList<>(passed);
            if (present != null) {
                all.add(present);
            }
            return all;
        });
        if (spots.isEmpty()) {
            return;
        }
        if (!link.serverHasMod()) {
            minecraft.gui.hud.setOverlayMessage(Component.translatable("quickhands.not_on_server"), false);
            return;
        }
        spots.forEach(spot -> faces.put(spot.pos(), spot.face()));
        outbox.add(new Payloads.Act(key.action(), spots.stream().map(spot -> new Touch(spot.pos(), spot.face())).toList(),
                minecraft.player.getInventory().getSelectedSlot(), minecraft.player.isShiftKeyDown()));
    }

    /** What the crosshair went over since the last tick, looked up only while one of the keys is held. */
    private List<Spot> passedByView(Minecraft minecraft) {
        if (minecraft.player == null) {
            return List.of();
        }
        if (minecraft.gui.screen() != null || active || !QuickHands.config().enabled() || !usable(minecraft.player)
                || !takeAll.key().isDown() && !putAll.key().isDown()) {
            viewPath.reset(minecraft.player);
            return List.of();
        }
        return viewPath.passed(minecraft.player);
    }

    /** Returns true when the button belongs to mouse mode and the game must not see it. */
    public boolean onButton(int button, boolean pressed) {
        if (!active) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (button == InputConstants.MOUSE_BUTTON_LEFT) {
            if (pressed && drag == Drag.NONE && panel != null && panel.contains(guiX(minecraft), guiY(minecraft))) {
                pressPanel(minecraft);
            } else if (!pressed && drag == Drag.ACT) {
                followCursor(minecraft);
                outbox.add(new Payloads.Act(action, List.copyOf(pending), minecraft.player.getInventory().getSelectedSlot(),
                        minecraft.player.isShiftKeyDown()));
                // Mouse mode stays on, because one button is often followed by another.
                endSweep();
            } else if (pressed && drag == Drag.NONE && !minecraft.player.getMainHandItem().isEmpty()) {
                startSweep(minecraft, Drag.INSERT);
            } else if (!pressed && drag == Drag.INSERT) {
                followCursor(minecraft);
                queuePending();
                if (sweep.targets().isEmpty()) {
                    cancelSweep();
                } else {
                    outbox.add(new Payloads.Release(minecraft.player.getInventory().getSelectedSlot(), minecraft.player.isShiftKeyDown()));
                    finishSweep();
                }
            }
        } else if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
            if (pressed && (drag == Drag.INSERT || drag == Drag.ACT)) {
                cancelSweep();
            } else if (pressed && drag == Drag.NONE) {
                startSweep(minecraft, Drag.COLLECT);
            } else if (!pressed && drag == Drag.COLLECT) {
                followCursor(minecraft);
                queuePending();
                finishSweep();
            }
        } else {
            // Passed on by hand, because the game takes the mouse back on any click it sees without a screen.
            InputConstants.Key key = InputConstants.Type.MOUSE.getOrCreate(button);
            KeyMapping.set(key, pressed);
            if (pressed) {
                KeyMapping.click(key);
            }
        }
        return true;
    }

    /** The block of the buttons is the first of the sweep, and dragging on adds others. */
    private void pressPanel(Minecraft minecraft) {
        Action pressed = panel.at(guiX(minecraft), guiY(minecraft));
        if (pressed != null) {
            action = pressed;
            startSweep(minecraft, Drag.ACT);
            add(panel.spot());
            findInPlay(minecraft);
        }
    }

    /** Esc cancels a sweep, or leaves mouse mode. Returns true when the game must not open its pause menu. */
    public boolean onPause() {
        if (!active) {
            return false;
        }
        if (!Minecraft.getInstance().isWindowActive()) {
            leave();
            return false;
        }
        if (drag == Drag.NONE) {
            leave();
        } else {
            cancelSweep();
        }
        return true;
    }

    private void startSweep(Minecraft minecraft, Drag kind) {
        endSweep();
        // Only from here on: the way the cursor came does not count.
        cursorX = windowX(minecraft);
        cursorY = windowY(minecraft);
        trail.clear();
        drag = kind;
        followCursor(minecraft);
    }

    /** The button was let go. A drag that found nothing to do does not end mouse mode. */
    private void finishSweep() {
        boolean foundBlocks = !inPlay.isEmpty();
        endSweep();
        if (foundBlocks && QuickHands.config().leaveAfterDrag()) {
            leave();
        }
    }

    private void endSweep() {
        drag = Drag.NONE;
        sweep.clear();
        spots.clear();
        inPlay = List.of();
        pending.clear();
    }

    private void cancelSweep() {
        if (drag == Drag.INSERT) {
            outbox.add(new Payloads.Cancel());
        }
        endSweep();
    }

    private void queuePending() {
        // The blocks of a button are sent together, when it is let go.
        if (!pending.isEmpty() && drag != Drag.ACT) {
            List<Touch> touches = List.copyOf(pending);
            outbox.add(drag == Drag.INSERT ? new Payloads.TouchBlocks(touches) : new Payloads.Collect(touches));
            pending.clear();
        }
    }

    /** On every movement the window reports, which can be many in one frame. */
    public void onMove() {
        if (active && drag != Drag.NONE) {
            Minecraft minecraft = Minecraft.getInstance();
            CursorPath.Point last = trail.isEmpty() ? new CursorPath.Point(cursorX, cursorY) : trail.getLast();
            double x = windowX(minecraft);
            double y = windowY(minecraft);
            if (trail.size() < MAX_TRAIL && Math.hypot(x - last.x(), y - last.y()) >= CursorPath.STEP) {
                trail.add(new CursorPath.Point(x, y));
            }
        }
    }

    /** Looks at every block between where the cursor was and where it is. The camera may have moved instead. */
    private void followCursor(Minecraft minecraft) {
        double x = windowX(minecraft);
        double y = windowY(minecraft);
        if (drag == Drag.NONE) {
            look(minecraft, x, y);
        } else {
            trail.add(new CursorPath.Point(x, y));
            int before = pending.size();
            for (CursorPath.Point corner : trail) {
                for (CursorPath.Point point : CursorPath.between(cursorX, cursorY, corner.x(), corner.y())) {
                    look(minecraft, point.x(), point.y());
                }
                cursorX = corner.x();
                cursorY = corner.y();
            }
            trail.clear();
            if (pending.size() > before) {
                findInPlay(minecraft);
            }
        }
    }

    /** The game only gives the cursor in GUI units, which are too coarse for following it. */
    private static double windowX(Minecraft minecraft) {
        Window window = minecraft.getWindow();
        return minecraft.mouseHandler.getScaledXPos(window) * window.getScreenWidth() / window.getGuiScaledWidth();
    }

    private static double windowY(Minecraft minecraft) {
        Window window = minecraft.getWindow();
        return minecraft.mouseHandler.getScaledYPos(window) * window.getScreenHeight() / window.getGuiScaledHeight();
    }

    private static double guiX(Minecraft minecraft) {
        return minecraft.mouseHandler.getScaledXPos(minecraft.getWindow());
    }

    private static double guiY(Minecraft minecraft) {
        return minecraft.mouseHandler.getScaledYPos(minecraft.getWindow());
    }

    /** Shows the buttons of a block once the cursor rests on it, and hides them once it has gone elsewhere. */
    private void updatePanel(Minecraft minecraft) {
        double x = guiX(minecraft);
        double y = guiY(minecraft);
        long now = Util.getMillis();
        if (Math.hypot(x - rest.x(), y - rest.y()) > REST_DISTANCE) {
            rest = new CursorPath.Point(x, y);
            restingSince = now;
        }
        if (drag == Drag.ACT) {
            return;
        }
        if (panel != null) {
            boolean stays = QuickHands.config().buttons() && drag == Drag.NONE
                    && (panel.isNear(x, y) || hovered != null && hovered.target().key().equals(panel.spot().target().key()))
                    && minecraft.player.isWithinBlockInteractionRange(panel.spot().pos(), 0)
                    && Spot.at(minecraft.level, panel.spot().pos(), panel.spot().face()) != null;
            if (!stays) {
                panel = null;
                restingSince = now;
            }
        } else if (QuickHands.config().buttons() && drag == Drag.NONE && hovered != null && hoveredInReach
                && now - restingSince >= REST_MILLIS && !hovered.target().port().actions().isEmpty()) {
            Window window = minecraft.getWindow();
            panel = new ButtonPanel(hovered, minecraft.font, x, y, window.getGuiScaledWidth(), window.getGuiScaledHeight());
        }
    }

    private boolean onPanel(Minecraft minecraft, double windowX, double windowY) {
        if (panel == null || drag == Drag.INSERT || drag == Drag.COLLECT) {
            return false;
        }
        Window window = minecraft.getWindow();
        double x = windowX * window.getGuiScaledWidth() / window.getScreenWidth();
        double y = windowY * window.getGuiScaledHeight() / window.getScreenHeight();
        // Once pressed, only its button counts. The blocks behind the others are part of the drag.
        return drag == Drag.ACT ? panel.isNear(action, x, y) : panel.contains(x, y);
    }

    private void look(Minecraft minecraft, double x, double y) {
        if (onPanel(minecraft, x, y)) {
            // Not what lies behind it.
            hovered = panel.spot();
            hoveredInReach = true;
            return;
        }
        if (drag == Drag.ACT) {
            // Away from the button once, the blocks behind it count as well.
            panel = null;
        }
        BlockHitResult hit = CursorRay.pick(minecraft, x, y);
        hovered = hit == null ? null : Spot.at(minecraft.level, hit.getBlockPos(), hit.getDirection());
        if (hovered == null) {
            return;
        }
        hoveredInReach = minecraft.player.isWithinBlockInteractionRange(hovered.pos(), 0);
        if (drag != Drag.NONE && hoveredInReach && isUseful(hovered)) {
            add(hovered);
        }
    }

    private boolean isUseful(Spot spot) {
        return switch (drag) {
            case NONE, INSERT -> true;
            case COLLECT -> spot.collects();
            case ACT -> spot.target().port().actions().contains(action);
        };
    }

    private void add(Spot spot) {
        if (sweep.add(spot.target().key())) {
            spots.put(spot.target().key(), spot);
            faces.put(spot.pos(), spot.face());
            pending.add(new Touch(spot.pos(), spot.face()));
        }
    }

    /** The checks the server makes when the button is let go: near enough, still the block that was touched, and of use. */
    private void findInPlay(Minecraft minecraft) {
        inPlay = sweep.targets().stream().map(spots::get)
                .filter(spot -> spot.pos().closerToCenterThan(minecraft.player.position(), MAX_DISTANCE)
                        && minecraft.level.getBlockState(spot.pos()).is(spot.block())
                        && Spot.at(minecraft.level, spot.pos(), spot.face()) != null
                        && (drag != Drag.INSERT || takesHeldItem(minecraft, spot))
                        && (drag != Drag.ACT || minecraft.player.isWithinBlockInteractionRange(spot.pos(), 0)))
                .toList();
    }

    private static boolean takesHeldItem(Minecraft minecraft, Spot spot) {
        return spot.target().port().accepts(minecraft.player.getMainHandItem(), minecraft.player.isShiftKeyDown());
    }

    public void onResult(Payloads.Result result) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        long now = Util.getMillis();
        for (Payloads.Moved moved : result.moved()) {
            Direction face = faces.getOrDefault(moved.pos(), Direction.UP);
            Spot spot = Spot.at(minecraft.level, moved.pos(), face);
            if (spot != null) {
                popups.add(spot.label(), moved.count(), result.insert() ? Overlay.IN : Overlay.OUT, now);
            }
        }
    }

    /** Once a frame, over the HUD. */
    public void draw(GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        if (active && minecraft.gui.screen() == null) {
            followCursor(minecraft);
            updatePanel(minecraft);
        }
        if (minecraft.gui.hud.isHidden()) {
            return;
        }
        Camera camera = minecraft.gameRenderer.mainCamera();
        ScreenProjector projector = new ScreenProjector(camera.getViewRotationProjectionMatrix(new Matrix4f()),
                camera.position(), graphics.guiWidth(), graphics.guiHeight());
        if (active) {
            drawSweep(minecraft, graphics, camera, projector);
            Overlay.modeIcon(graphics, minecraft);
        } else if (lookedAt != null && minecraft.gui.screen() == null && QuickHands.config().keyHints() && link.serverHasMod()
                && Util.getMillis() - lookedAtSince >= REST_MILLIS) {
            List<Action> offered = lookedAt.target().port().actions();
            Overlay.keyHints(graphics, minecraft.font, Stream.of(takeAll, putAll)
                    .filter(key -> offered.contains(key.action()) && !key.key().isUnbound()).toList());
        }
        long now = Util.getMillis();
        popups.update(minecraft, now);
        popups.draw(graphics, minecraft.font, projector, now);
        if (active && panel != null && (drag == Drag.NONE || panel.contains(guiX(minecraft), guiY(minecraft)))) {
            graphics.nextStratum();
            panel.draw(graphics, minecraft.font, guiX(minecraft), guiY(minecraft));
        }
    }

    /** False while a button that takes something is held or under the cursor. */
    private boolean puts(Minecraft minecraft) {
        Action button = drag == Drag.ACT ? action
                : drag == Drag.NONE && panel != null ? panel.at(guiX(minecraft), guiY(minecraft)) : null;
        return button == null || button.puts();
    }

    private void drawSweep(Minecraft minecraft, GuiGraphicsExtractor graphics, Camera camera, ScreenProjector projector) {
        if (QuickHands.config().outlines()) {
            int color = drag == Drag.COLLECT || !puts(minecraft) ? Overlay.OUT : Overlay.IN;
            for (Spot spot : inPlay) {
                Overlay.outline(graphics, projector, camera.position(), spot, color);
            }
            boolean refused = hovered != null && drag == Drag.INSERT && !takesHeldItem(minecraft, hovered);
            if (hovered != null && (refused || !sweep.contains(hovered.target().key())) && isUseful(hovered)) {
                Overlay.outline(graphics, projector, camera.position(), hovered, hoveredInReach && !refused ? color : Overlay.UNUSABLE);
            }
        }
        if (drag == Drag.INSERT && QuickHands.config().numbers()) {
            Supply supply = new Supply(minecraft.player.getInventory());
            int[] shares = EvenSplit.shares(supply.count(),
                    inPlay.stream().mapToInt(spot -> spot.target().port().most(supply.kind())).toArray());
            for (int i = 0; i < shares.length; i++) {
                Vector2f at = projector.project(inPlay.get(i).label());
                if (at != null) {
                    Overlay.label(graphics, minecraft.font, String.valueOf(shares[i]), at.x, at.y, Overlay.IN, PREVIEW_ALPHA);
                }
            }
        }
    }
}
