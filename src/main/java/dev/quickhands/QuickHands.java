package dev.quickhands;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class QuickHands {
    public static final String MOD_ID = "quickhands";
    public static final Logger LOGGER = LoggerFactory.getLogger("Quick Hands");

    private static Platform platform;
    private static QuickHandsConfig config;

    private QuickHands() {
    }

    public static void init(Platform platform) {
        QuickHands.platform = platform;
        config = QuickHandsConfig.load(platform.configDir().resolve("quickhands.json"));
    }

    public static Platform platform() {
        return platform;
    }

    public static QuickHandsConfig config() {
        return config;
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
