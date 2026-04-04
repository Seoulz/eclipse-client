package dev.eclipse.module.player;

import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;

/** Extra interaction reach via {@link dev.eclipse.mixin.MixinPlayerEntity}. */
public final class GhostHand extends Module {

    private static GhostHand INSTANCE;

    private final DoubleSetting blockExtra =
            addSetting(new DoubleSetting("Block Extra", "Added block reach", 3.0, 0.5, 8.0));
    private final DoubleSetting entityExtra =
            addSetting(new DoubleSetting("Entity Extra", "Added entity reach", 1.0, 0.0, 4.0));

    public GhostHand() {
        super("GhostHand", "Reach through walls to containers", Category.PLAYER, -1);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    public static double getBlockBonus() {
        return INSTANCE != null && INSTANCE.isEnabled() ? INSTANCE.blockExtra.get() : 0;
    }

    public static double getEntityBonus() {
        return INSTANCE != null && INSTANCE.isEnabled() ? INSTANCE.entityExtra.get() : 0;
    }
}
