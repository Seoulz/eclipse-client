package dev.eclipse.module.world;

import dev.eclipse.module.Category;
import dev.eclipse.module.Module;

/** When enabled, {@link AirPlace} uses extra block reach for awkward placements. */
public final class ForcePlace extends Module {

    private static ForcePlace INSTANCE;

    public ForcePlace() {
        super(
                "ForcePlace",
                "Extends AirPlace reach (+2 blocks) when both modules are enabled",
                Category.WORLD,
                -1);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }
}
