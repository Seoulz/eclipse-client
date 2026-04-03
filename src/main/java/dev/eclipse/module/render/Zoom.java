package dev.eclipse.module.render;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.util.Animation;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;

public final class Zoom extends Module {

    private final DoubleSetting factor = addSetting(
            new DoubleSetting("Factor", "Zoom magnification", 4.0, 2.0, 20.0));
    private final BoolSetting smooth = addSetting(
            new BoolSetting("Smooth", "Smooth zoom transition", true));

    private int originalFov = -1;
    private double currentFov;
    private boolean initialized;

    public Zoom() {
        super("Zoom", "Zooms in the camera view", Category.RENDER, -1);
    }

    @Override
    protected void onEnable() {
        Minecraft mc = PlayerUtil.mc();
        originalFov = mc.options.fov().get();
        currentFov = originalFov;
        initialized = false;
    }

    @Override
    protected void onDisable() {
        if (originalFov > 0) {
            Minecraft mc = PlayerUtil.mc();
            mc.options.fov().set(originalFov);
            originalFov = -1;
        }
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) return;
        Minecraft mc = PlayerUtil.mc();

        double targetFov = originalFov / factor.get();
        targetFov = Math.max(30, Math.min(110, targetFov));

        if (smooth.get()) {
            currentFov = Animation.animate("zoom_fov", currentFov, targetFov,
                    initialized ? 8.0 : 20.0);
            initialized = true;
        } else {
            currentFov = targetFov;
        }

        mc.options.fov().set((int) Math.round(currentFov));
    }

    public void adjustFactor(double delta) {
        double newFactor = factor.get() + delta;
        newFactor = Math.max(2.0, Math.min(20.0, newFactor));
        factor.set(newFactor);
    }

    @Override
    public String getDisplayInfo() {
        return String.format("%.1fx", factor.get());
    }
}
