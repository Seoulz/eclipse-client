package dev.eclipse.module.render;

import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.FloatSetting;

public final class HandView extends Module {

    private final FloatSetting mainX = addSetting(
            new FloatSetting("MainX", "Main hand X offset", 0.0f, -2.0f, 2.0f));
    private final FloatSetting mainY = addSetting(
            new FloatSetting("MainY", "Main hand Y offset", 0.0f, -2.0f, 2.0f));
    private final FloatSetting mainZ = addSetting(
            new FloatSetting("MainZ", "Main hand Z offset", 0.0f, -2.0f, 2.0f));
    private final FloatSetting scale = addSetting(
            new FloatSetting("Scale", "Held item scale", 1.0f, 0.1f, 2.0f));

    public HandView() {
        super("HandView", "Customizes first-person held item transform", Category.RENDER, -1);
    }

    public float getMainX() {
        return mainX.get();
    }

    public float getMainY() {
        return mainY.get();
    }

    public float getMainZ() {
        return mainZ.get();
    }

    public float getScale() {
        return scale.get();
    }
}
