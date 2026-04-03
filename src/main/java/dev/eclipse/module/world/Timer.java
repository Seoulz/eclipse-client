package dev.eclipse.module.world;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.mixin.accessor.IMinecraftAccessor;
import dev.eclipse.mixin.accessor.ITimerAccessor;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.FloatSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;

public class Timer extends Module {

    private final FloatSetting speed = addSetting(
            new FloatSetting("Speed", "Game speed multiplier", 2.0f, 0.1f, 10.0f));

    public Timer() {
        super("Timer", "Modifies game tick speed", Category.WORLD, -1);
    }

    @Override
    protected void onDisable() {
        setTimerSpeed(1.0f);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        setTimerSpeed(speed.get());
    }

    private void setTimerSpeed(float multiplier) {
        Minecraft mc = PlayerUtil.mc();
        Object timer = ((IMinecraftAccessor) mc).eclipse$getTimer();
        ((ITimerAccessor) timer).eclipse$setMsPerTick(50.0f / multiplier);
    }

    @Override
    public String getDisplayInfo() {
        return String.format("%.1fx", speed.get());
    }
}
