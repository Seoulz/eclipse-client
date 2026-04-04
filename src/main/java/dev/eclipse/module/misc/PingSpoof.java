package dev.eclipse.module.misc;

import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.IntSetting;

/** Display offset applied in {@link dev.eclipse.gui.hud.elements.PingElement}. */
public final class PingSpoof extends Module {

    private static PingSpoof INSTANCE;

    private final IntSetting addMs =
            addSetting(new IntSetting("Add MS", "Added to displayed ping", 0, -500, 2000));

    public PingSpoof() {
        super("PingSpoof", "Offsets displayed ping on HUD", Category.MISC, -1);
        INSTANCE = this;
    }

    public static int displayOffsetMs() {
        return INSTANCE != null && INSTANCE.isEnabled() ? INSTANCE.addMs.get() : 0;
    }
}
