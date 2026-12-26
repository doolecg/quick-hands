package dev.quickhands.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.KeyMapping;

public final class Keys {
    private static final String CATEGORY = "key.category.quickhands.main";

    private static KeyMapping toggle;
    private static KeyMapping takeAll;
    private static KeyMapping putAll;

    private Keys() {
    }

    public static List<KeyMapping> create() {
        toggle = new KeyMapping("key.quickhands.toggle", InputConstants.Type.KEYSYM, InputConstants.KEY_V, CATEGORY);
        takeAll = new KeyMapping("key.quickhands.take_all", InputConstants.Type.KEYSYM, InputConstants.KEY_G, CATEGORY);
        putAll = new KeyMapping("key.quickhands.put_all", InputConstants.Type.KEYSYM, InputConstants.KEY_H, CATEGORY);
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
