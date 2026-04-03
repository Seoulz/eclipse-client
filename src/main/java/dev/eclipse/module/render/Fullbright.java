package dev.eclipse.module.render;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class Fullbright extends Module {

    public enum Mode { GAMMA, POTION }

    private final EnumSetting<Mode> mode = addSetting(
            new EnumSetting<>("Mode", "Fullbright method", Mode.GAMMA, Mode.class));

    private double previousGamma = -1;

    public Fullbright() {
        super("Fullbright", "See in the dark", Category.RENDER, -1);
    }

    @Override
    protected void onEnable() {
        Minecraft mc = PlayerUtil.mc();
        previousGamma = mc.options.gamma().get();
        if (mode.get() == Mode.GAMMA) {
            mc.options.gamma().set(16.0);
        }
    }

    @Override
    protected void onDisable() {
        Minecraft mc = PlayerUtil.mc();
        if (previousGamma >= 0) {
            mc.options.gamma().set(previousGamma);
            previousGamma = -1;
        }
        if (mc.player != null) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
        }
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.POST || !PlayerUtil.isInGame()) return;
        Minecraft mc = PlayerUtil.mc();

        if (mode.get() == Mode.GAMMA) {
            if (mc.player != null) {
                mc.player.removeEffect(MobEffects.NIGHT_VISION);
            }
            mc.options.gamma().set(16.0);
        } else {
            if (previousGamma >= 0) {
                mc.options.gamma().set(previousGamma);
            }
            mc.player.addEffect(new MobEffectInstance(
                    MobEffects.NIGHT_VISION, 400, 0, false, false, false));
        }
    }

    @Override
    public String getDisplayInfo() {
        return mode.get().name();
    }
}
