package dev.eclipse.module.render;

import dev.eclipse.module.Category;
import dev.eclipse.module.Module;

public final class CameraClip extends Module {

    public CameraClip() {
        super("CameraClip", "Prevents third-person camera from clipping into blocks", Category.RENDER, -1);
    }

    public boolean shouldPreventClip() {
        return isEnabled();
    }
}
