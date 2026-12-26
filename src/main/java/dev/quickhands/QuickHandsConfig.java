package dev.quickhands;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** The settings in {@code config/quickhands.json}. A file that cannot be used is left alone and the defaults apply. */
public final class QuickHandsConfig {
    private static final long MAX_FILE_BYTES = 16 * 1024;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private final FileLayout values;

    private QuickHandsConfig(FileLayout values) {
        this.values = values;
    }

    /** The master switch. On a server it switches the mod off for everyone. */
    public boolean enabled() {
        return values.enabled;
    }

    public boolean sound() {
        return values.sound;
    }

    public boolean numbers() {
        return values.numbers;
    }

    public boolean outlines() {
        return values.outlines;
    }

    static QuickHandsConfig load(Path file) {
        FileLayout layout = null;
        if (Files.isRegularFile(file)) {
            layout = read(file);
        } else {
            writeDefaults(file);
        }
        return new QuickHandsConfig(layout != null ? layout : new FileLayout());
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

    private static void writeDefaults(Path file) {
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(new FileLayout(), writer);
            }
        } catch (IOException | RuntimeException e) {
            QuickHands.LOGGER.warn("Could not create {}: {}", file.getFileName(), e.toString());
        }
    }

    /** The file as Gson reads and writes it. An option missing from the file keeps the value given here. */
    private static final class FileLayout {
        boolean enabled = true;
        boolean sound = true;
        boolean numbers = true;
        boolean outlines = true;
    }
}
