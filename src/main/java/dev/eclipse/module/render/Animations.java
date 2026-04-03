package dev.eclipse.module.render;

import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.setting.FloatSetting;

public final class Animations extends Module {

    public enum Mode { NORMAL, OLD_1_7 }

    private final EnumSetting<Mode> mode = addSetting(
            new EnumSetting<>("Mode", "Animation style", Mode.NORMAL, Mode.class));
    private final FloatSetting swingSpeed = addSetting(
            new FloatSetting("SwingSpeed", "Hand swing animation speed multiplier", 1.0f, 0.5f, 2.0f));

    public Animations() {
        super("Animations", "Customizes hand and item animations", Category.RENDER, -1);
    }

    public Mode getMode() {
        return mode.get();
    }

    public float getSwingSpeed() {
        return swingSpeed.get();
    }

    public boolean isOldAnimations() {
        return isEnabled() && mode.get() == Mode.OLD_1_7;
    }

    public int getModifiedSwingDuration(int original) {
        if (!isEnabled()) return original;
        return Math.max(1, Math.round(original / swingSpeed.get()));
    }

    @Override
    public String getDisplayInfo() {
        return mode.get().name();
    }
}
