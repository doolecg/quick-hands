package dev.quickhands.client;

import dev.quickhands.QuickHands;
import dev.quickhands.logic.PopTiming;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;

/** The numbers that float up from a block, each with its tick. */
final class Popups {
    private static final float VOLUME = 0.25f;
    private static final float RISE = 14;
    private static final float FADE_FROM = 2 / 3f;

    private static final class Popup {
        private final Vec3 at;
        private final String text;
        private final int color;
        private final long start;
        private final float pitch;
        private boolean ticked;

        private Popup(Vec3 at, String text, int color, long start, float pitch) {
            this.at = at;
            this.text = text;
            this.color = color;
            this.start = start;
            this.pitch = pitch;
        }
    }

    private final List<Popup> popups = new ArrayList<>();
    /** Where the last one starts, so that a second answer queues up behind the first. */
    private long lastStart;
    private int run;

    void add(Vec3 at, int count, int color, long now) {
        if (now > lastStart + PopTiming.LIFE_MS) {
            run = 0;
        }
        // An older number on the same spot would make both unreadable.
        popups.removeIf(popup -> popup.ticked && popup.at.equals(at));
        long start = Math.max(now, lastStart + PopTiming.startDelay(1));
        popups.add(new Popup(at, "+" + count, color, start, PopTiming.pitch(run++)));
        lastStart = start;
    }

    void clear() {
        popups.clear();
        lastStart = 0;
    }

    /** Plays the ticks that are due. Apart from drawing, because nothing is drawn while the HUD is hidden. */
    void update(Minecraft minecraft, long now) {
        for (Popup popup : popups) {
            if (!popup.ticked && now >= popup.start) {
                popup.ticked = true;
                if (QuickHands.config().sound()) {
                    minecraft.getSoundManager().play(SimpleSoundInstance.forUI(
                            BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.ITEM_PICKUP), popup.pitch, VOLUME));
                }
            }
        }
        popups.removeIf(popup -> PopTiming.progress(now, popup.start) >= 1);
    }

    void draw(GuiGraphicsExtractor graphics, Font font, ScreenProjector projector, long now) {
        if (!QuickHands.config().numbers()) {
            return;
        }
        for (Popup popup : popups) {
            float progress = PopTiming.progress(now, popup.start);
            Vector2f at = progress < 0 ? null : projector.project(popup.at);
            if (at != null) {
                float fade = progress < FADE_FROM ? 1 : (1 - progress) / (1 - FADE_FROM);
                // Quick at first and slowing down, so the number is easy to read at the end.
                float rise = RISE * (1 - (1 - progress) * (1 - progress));
                Overlay.label(graphics, font, popup.text, at.x, at.y - rise, popup.color, fade);
            }
        }
    }
}
