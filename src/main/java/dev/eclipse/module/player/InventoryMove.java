package dev.eclipse.module.player;

import dev.eclipse.module.Category;
import dev.eclipse.module.Module;

/**
 * Movement while containers are open is applied via {@link dev.eclipse.mixin.MixinKeyboardInput}.
 */
public final class InventoryMove extends Module {

    private static InventoryMove INSTANCE;

    public InventoryMove() {
        super("InventoryMove", "Move with WASD while inventory is open", Category.PLAYER, -1);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }
}
