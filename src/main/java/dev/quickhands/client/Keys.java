package dev.quickhands.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.quickhands.QuickHands;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class Keys {
    private static KeyMapping toggle;
    private static KeyMapping takeAll;
    private static KeyMapping putAll;

    private Keys() {
    }

    /** Each loader registers the category its own way. */
    public static List<KeyMapping> create(Function<Identifier, KeyMapping.Category> register) {
        KeyMapping.Category category = register.apply(QuickHands.id("main"));
        toggle = new KeyMapping("key.quickhands.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_V, category, 0);
        takeAll = new KeyMapping("key.quickhands.take_all", InputConstants.Type.KEYBOARD, InputConstants.KEY_G, category, 1);
        putAll = new KeyMapping("key.quickhands.put_all", InputConstants.Type.KEYBOARD, InputConstants.KEY_H, category, 2);
        return List.of(toggle, takeAll, putAll);
    }

    /** Switches mouse mode. */
    public static KeyMapping toggle() {
        return toggle;
    }

    /** Works on the block being looked at, without mouse mode. */
    public static KeyMapping takeAll() {
        return takeAll;
    }

    /** Works on the block being looked at, without mouse mode. */
    public static KeyMapping putAll() {
        return putAll;
    }
}
