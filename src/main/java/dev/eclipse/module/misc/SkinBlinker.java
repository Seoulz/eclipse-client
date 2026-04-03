package dev.eclipse.module.misc;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.TimerUtil;
import net.minecraft.world.entity.player.PlayerModelPart;

public class SkinBlinker extends Module {

    private final IntSetting delay = addSetting(
            new IntSetting("Delay", "Toggle delay in ms", 200, 50, 1000));

    private final TimerUtil timer = new TimerUtil();
    private boolean showLayers = true;

    public SkinBlinker() {
        super("SkinBlinker", "Toggles skin layers rapidly", Category.MISC, -1);
    }

    @Override
    protected void onDisable() {
        for (PlayerModelPart part : PlayerModelPart.values()) {
            PlayerUtil.mc().options.toggleModelPart(part, true);
        }
        showLayers = true;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;
        if (!timer.hasElapsed(delay.get())) return;

        timer.reset();
        showLayers = !showLayers;

        for (PlayerModelPart part : PlayerModelPart.values()) {
            PlayerUtil.mc().options.toggleModelPart(part, showLayers);
        }
    }
}
