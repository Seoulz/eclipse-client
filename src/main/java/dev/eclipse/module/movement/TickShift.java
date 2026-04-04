package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.mixin.accessor.IMinecraftAccessor;
import dev.eclipse.mixin.accessor.ITimerAccessor;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.FloatSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

/**
 * Slows client timer while sneaking (bank), speeds while sprinting (spend).
 */
public final class TickShift extends Module {

    private final FloatSetting bankRate =
            addSetting(new FloatSetting("Bank Rate", "Slowdown while sneaking", 0.85f, 0.5f, 0.99f));
    private final FloatSetting spendRate =
            addSetting(new FloatSetting("Spend Rate", "Speedup while sprinting", 1.15f, 1.01f, 2.0f));

    private float bank;

    public TickShift() {
        super("TickShift", "Variable timer speed for burst movement", Category.MOVEMENT, -1);
    }

    @Override
    protected void onDisable() {
        bank = 0;
        setSpeed(1.0f);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        LocalPlayer p = PlayerUtil.player();
        if (p.isShiftKeyDown()) {
            bank = Mth.clamp(bank + 0.04f, 0f, 1f);
            setSpeed(bankRate.get());
        } else if (p.isSprinting() && bank > 0.05f) {
            bank = Mth.clamp(bank - 0.06f, 0f, 1f);
            setSpeed(spendRate.get());
        } else {
            setSpeed(1.0f);
        }
    }

    private void setSpeed(float mult) {
        Minecraft mc = PlayerUtil.mc();
        Object timer = ((IMinecraftAccessor) mc).eclipse$getTimer();
        ((ITimerAccessor) timer).eclipse$setMsPerTick(50.0f / mult);
    }

    @Override
    public String getDisplayInfo() {
        return String.format("%.0f%%", bank * 100f);
    }
}
