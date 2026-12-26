package dev.quickhands.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.quickhands.QuickHands;
import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class Keys {
    private static KeyMapping toggle;

    private Keys() {
    }

    /** Each loader registers the category its own way. */
    public static KeyMapping create(Function<Identifier, KeyMapping.Category> category) {
        toggle = new KeyMapping("key.quickhands.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_V,
                category.apply(QuickHands.id("main")));
        return toggle;
    }

    public static KeyMapping toggle() {
        return toggle;
    }
}
