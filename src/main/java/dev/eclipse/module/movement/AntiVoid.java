package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public final class AntiVoid extends Module {

    private final DoubleSetting fallDistance = addSetting(
            new DoubleSetting("Fall Distance", "Max fall distance before recovery", 10.0, 5.0, 100.0));

    private Vec3 lastSafePos;

    public AntiVoid() {
        super("AntiVoid", "Prevents falling into the void", Category.MOVEMENT, -1);
    }

    @Override
    protected void onEnable() {
        lastSafePos = null;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        LocalPlayer player = PlayerUtil.player();
        Minecraft mc = Minecraft.getInstance();

        if (player.onGround() && player.getY() > mc.level.getMinBuildHeight() + 2) {
            lastSafePos = player.position();
        }

        boolean tooFar = player.fallDistance > fallDistance.get();
        boolean inVoid = player.getY() < mc.level.getMinBuildHeight();

        if (lastSafePos != null && (tooFar || inVoid)) {
            player.setPos(lastSafePos.x, lastSafePos.y, lastSafePos.z);
            player.setDeltaMovement(Vec3.ZERO);
            player.fallDistance = 0;
            lastSafePos = null;
        }
    }
}
