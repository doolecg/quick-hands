package dev.quickhands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class QuickHandsConfigTest {
    @TempDir
    Path folder;

    private static void assertDefaults(QuickHandsConfig config) {
        assertTrue(config.enabled());
        assertTrue(config.leaveAfterDrag());
        assertTrue(config.sound());
        assertTrue(config.numbers());
        assertTrue(config.outlines());
        assertTrue(config.buttons());
        assertTrue(config.keyHints());
    }

    @Test
    void aMissingFileIsWrittenWithTheDefaults() throws IOException {
        Path file = folder.resolve("config/quickhands.json");
        assertDefaults(QuickHandsConfig.load(file));
        String text = Files.readString(file);
        for (String option : new String[] {"enabled", "leaveAfterDrag", "sound", "numbers", "outlines", "buttons", "keyHints"}) {
            assertTrue(text.contains("\"" + option + "\": true"), option);
        }
    }

    @Test
    void optionsLeftOutKeepTheirDefaults() throws IOException {
        Path file = Files.writeString(folder.resolve("a.json"), "{\"sound\": false}");
        QuickHandsConfig config = QuickHandsConfig.load(file);
        assertFalse(config.sound());
        assertTrue(config.enabled());
        assertTrue(config.numbers());
        assertTrue(config.outlines());
    }

    @Test
    void aBrokenFileIsLeftAlone() throws IOException {
        Path file = Files.writeString(folder.resolve("b.json"), "{\"sound\": fal");
        assertDefaults(QuickHandsConfig.load(file));
        assertEquals("{\"sound\": fal", Files.readString(file));
    }

    @Test
    void savedSettingsAreReadBack() {
        Path file = folder.resolve("e.json");
        QuickHandsConfig config = QuickHandsConfig.load(file);
        config.setLeaveAfterDrag(false);
        config.setNumbers(false);
        config.save();
        QuickHandsConfig again = QuickHandsConfig.load(file);
        assertFalse(again.leaveAfterDrag());
        assertFalse(again.numbers());
        assertTrue(again.sound());
    }

    @Test
    void savingKeepsABrokenFileUnderAnotherName() throws IOException {
        Path file = Files.writeString(folder.resolve("f.json"), "{\"sound\": fal");
        QuickHandsConfig config = QuickHandsConfig.load(file);
        config.setSound(false);
        config.save();
        assertEquals("{\"sound\": fal", Files.readString(folder.resolve("f.json.broken")));
        assertFalse(QuickHandsConfig.load(file).sound());
    }

    @Test
    void anEmptyFileGivesTheDefaults() throws IOException {
        assertDefaults(QuickHandsConfig.load(Files.writeString(folder.resolve("c.json"), "")));
    }

    @Test
    void aHugeFileGivesTheDefaults() throws IOException {
        Path file = Files.writeString(folder.resolve("d.json"), "{\"sound\": false}" + " ".repeat(17 * 1024));
        assertDefaults(QuickHandsConfig.load(file));
    }
}
