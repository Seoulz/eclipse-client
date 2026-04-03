package dev.eclipse.module.player;

import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.FloatSetting;

public class Rotation extends Module {

    private final FloatSetting smoothSpeed = addSetting(
            new FloatSetting("Smooth Speed", "Rotation speed in degrees per tick", 45f, 1f, 180f));
    private final BoolSetting bodySync = addSetting(
            new BoolSetting("Body Sync", "Sync body rotation with head", true));
    private final BoolSetting silent = addSetting(
            new BoolSetting("Silent", "Send rotation packets without visual change", true));

    public Rotation() {
        super("Rotation", "Global rotation configuration", Category.PLAYER, -1);
    }

    public float getSmoothSpeed() {
        return smoothSpeed.get();
    }

    public boolean isBodySync() {
        return bodySync.get();
    }

    public boolean isSilent() {
        return silent.get();
    }
}
