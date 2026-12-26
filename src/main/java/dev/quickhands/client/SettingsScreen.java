package dev.quickhands.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.quickhands.QuickHands;
import dev.quickhands.QuickHandsConfig;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** The settings, opened from the list of mods. They apply at once and are saved when the screen closes. */
public final class SettingsScreen extends OptionsSubScreen {
    /** As wide as a big option, and as two small ones with the gap between them. */
    private static final int ROW_WIDTH = 310;

    private final Map<KeyMapping, Button> keyButtons = new HashMap<>();
    /** The next key or mouse button becomes the key for this. */
    private @Nullable KeyMapping choosing;

    public SettingsScreen(Screen parent) {
        super(parent, Minecraft.getInstance().options, Component.translatable("quickhands.settings"));
    }

    @Override
    protected void addOptions() {
        QuickHandsConfig config = QuickHands.config();
        choosing = null;
        list.addSmall(keyButton(Keys.toggle(), ROW_WIDTH), null);
        list.addSmall(keyButton(Keys.takeAll(), Button.DEFAULT_WIDTH), keyButton(Keys.putAll(), Button.DEFAULT_WIDTH));
        list.addBig(option("leave_after_drag", config.leaveAfterDrag(), config::setLeaveAfterDrag));
        list.addBig(option("buttons", config.buttons(), config::setButtons));
        list.addBig(option("key_hints", config.keyHints(), config::setKeyHints));
        list.addSmall(
                option("enabled", config.enabled(), config::setEnabled),
                option("sound", config.sound(), config::setSound),
                option("numbers", config.numbers(), config::setNumbers),
                option("outlines", config.outlines(), config::setOutlines));
    }

    private static OptionInstance<Boolean> option(String name, boolean value, Consumer<Boolean> setter) {
        String key = "quickhands.settings." + name;
        return OptionInstance.createBoolean(key,
                OptionInstance.cachedConstantTooltip(Component.translatable(key + ".tooltip")), value, setter::accept);
    }

    private Button keyButton(KeyMapping mapping, int width) {
        Button button = Button.builder(keyLabel(mapping), pressed -> {
            choosing = mapping;
            pressed.setMessage(keyLabel(mapping));
        }).width(width).build();
        keyButtons.put(mapping, button);
        return button;
    }

    private Component keyLabel(KeyMapping mapping) {
        Component key = mapping.getTranslatedKeyMessage();
        // As the game's own controls screen shows it.
        return Component.translatable("quickhands.settings.key", Component.translatable(mapping.getName()), choosing == mapping
                ? Component.literal("> ").append(key.copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE)).append(" <")
                        .withStyle(ChatFormatting.YELLOW)
                : key);
    }

    private void choose(InputConstants.Key key) {
        KeyMapping chosen = choosing;
        chosen.setKey(key);
        KeyMapping.resetMapping();
        choosing = null;
        keyButtons.get(chosen).setMessage(keyLabel(chosen));
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (choosing == null) {
            return super.keyPressed(event);
        }
        choose(event.isEscape() ? InputConstants.UNKNOWN : InputConstants.getKey(event));
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (choosing == null) {
            return super.mouseClicked(event, doubleClick);
        }
        choose(InputConstants.Type.MOUSE.getOrCreate(event.button()));
        return true;
    }

    @Override
    public void removed() {
        super.removed();
        QuickHands.config().save();
    }
}
