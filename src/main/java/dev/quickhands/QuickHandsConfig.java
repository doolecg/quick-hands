package dev.quickhands;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * The settings in {@code config/quickhands.json}. A file that cannot be used is left alone and the defaults apply,
 * until settings are saved from the game. It is then kept under another name.
 */
public final class QuickHandsConfig {
    private static final long MAX_FILE_BYTES = 16 * 1024;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private final Path file;
    private final FileLayout values;
    private boolean fileUnusable;

    private QuickHandsConfig(Path file, FileLayout values, boolean fileUnusable) {
        this.file = file;
        this.values = values;
        this.fileUnusable = fileUnusable;
    }

    /** The master switch. On a server it switches the mod off for everyone. */
    public boolean enabled() {
        return values.enabled;
    }

    public void setEnabled(boolean enabled) {
        values.enabled = enabled;
    }

    /** Whether letting go of the button after a drag also leaves mouse mode. */
    public boolean leaveAfterDrag() {
        return values.leaveAfterDrag;
    }

    public void setLeaveAfterDrag(boolean leaveAfterDrag) {
        values.leaveAfterDrag = leaveAfterDrag;
    }

    public boolean sound() {
        return values.sound;
    }

    public void setSound(boolean sound) {
        values.sound = sound;
    }

    public boolean numbers() {
        return values.numbers;
    }

    public void setNumbers(boolean numbers) {
        values.numbers = numbers;
    }

    public boolean outlines() {
        return values.outlines;
    }

    public void setOutlines(boolean outlines) {
        values.outlines = outlines;
    }

    /** Whether buttons appear beside a block the cursor rests on. */
    public boolean buttons() {
        return values.buttons;
    }

    public void setButtons(boolean buttons) {
        values.buttons = buttons;
    }

    /** Whether the keys that take and put everything are shown under the crosshair. */
    public boolean keyHints() {
        return values.keyHints;
    }

    public void setKeyHints(boolean keyHints) {
        values.keyHints = keyHints;
    }

    static QuickHandsConfig load(Path file) {
        if (!Files.isRegularFile(file)) {
            QuickHandsConfig defaults = new QuickHandsConfig(file, new FileLayout(), false);
            defaults.save();
            return defaults;
        }
        FileLayout layout = read(file);
        return new QuickHandsConfig(file, layout != null ? layout : new FileLayout(), layout == null);
    }

    public void save() {
        try {
            Files.createDirectories(file.getParent());
            if (fileUnusable) {
                Files.move(file, file.resolveSibling(file.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
                fileUnusable = false;
            }
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(values, writer);
            }
        } catch (IOException | RuntimeException e) {
            QuickHands.LOGGER.warn("Could not write {}: {}", file.getFileName(), e.toString());
        }
    }

    private static FileLayout read(Path file) {
        try {
            if (Files.size(file) > MAX_FILE_BYTES) {
                QuickHands.LOGGER.warn("{} is too large to be a settings file, using defaults", file.getFileName());
                return null;
            }
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                return GSON.fromJson(reader, FileLayout.class);
            }
        } catch (IOException | RuntimeException e) {
            QuickHands.LOGGER.warn("Could not read {}, using defaults: {}", file.getFileName(), e.toString());
            return null;
        }
    }

    /**
     * The file as Gson reads and writes it. An option missing from the file keeps the value given here. Volatile, because
     * in singleplayer the server reads what the settings screen changes.
     */
    private static final class FileLayout {
        volatile boolean enabled = true;
        volatile boolean leaveAfterDrag = true;
        volatile boolean sound = true;
        volatile boolean numbers = true;
        volatile boolean outlines = true;
        volatile boolean buttons = true;
        volatile boolean keyHints = true;
    }
}
