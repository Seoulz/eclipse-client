package dev.eclipse.module.misc;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ClickTP extends Module {

    private final DoubleSetting maxRange = addSetting(
            new DoubleSetting("Max Range", "Maximum teleport distance", 200.0, 100.0, 500.0));

    private boolean wasClicking;

    public ClickTP() {
        super("ClickTP", "Teleport to clicked position", Category.MISC, -1);
    }

    @Override
    protected void onDisable() {
        wasClicking = false;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        boolean clicking = mc.options.keyUse.isDown();

        if (clicking && !wasClicking && mc.screen == null) {
            HitResult hit = mc.player.pick(maxRange.get(), 1.0f, false);
            if (hit.getType() != HitResult.Type.MISS) {
                Vec3 pos = hit.getLocation();
                mc.player.setPos(pos.x, pos.y, pos.z);
            }
        }

        wasClicking = clicking;
    }

    @Override
    public String getDisplayInfo() {
        return String.format("%.0f", maxRange.get());
    }
}
