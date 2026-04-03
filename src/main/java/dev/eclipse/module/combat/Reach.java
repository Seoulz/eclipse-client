package dev.eclipse.module.combat;

import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;

public class Reach extends Module {

    private static Reach INSTANCE;

    private final DoubleSetting reach = addSetting(new DoubleSetting("Reach", "Entity interaction range", 3.5, 3.0, 6.0));

    public Reach() {
        super("Reach", "Extends entity interaction range", Category.COMBAT, -1);
        INSTANCE = this;
    }

    @Override
    public String getDisplayInfo() {
        return String.format("%.1f", reach.get());
    }

    public static double getReachDistance() {
        if (INSTANCE != null && INSTANCE.isEnabled()) {
            return INSTANCE.reach.get();
        }
        return 3.0;
    }

    public static Reach getInstance() {
        return INSTANCE;
    }

    public static double getEntityReach() {
        return getReachDistance();
    }

    public static double getBlockReach() {
        if (INSTANCE != null && INSTANCE.isEnabled()) {
            return INSTANCE.reach.get() + 1.5;
        }
        return 4.5;
    }
}
