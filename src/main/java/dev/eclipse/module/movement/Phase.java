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

public final class Phase extends Module {

    private final DoubleSetting speed = addSetting(
            new DoubleSetting("Speed", "Phase movement speed", 1.0, 0.5, 5.0));

    public Phase() {
        super("Phase", "Clip through blocks", Category.MOVEMENT, -1);
    }

    @Override
    protected void onEnable() {
        if (!PlayerUtil.isInGame()) return;
        PlayerUtil.player().noPhysics = true;
    }

    @Override
    protected void onDisable() {
        if (!PlayerUtil.isInGame()) return;
        PlayerUtil.player().noPhysics = false;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        LocalPlayer player = PlayerUtil.player();
        Minecraft mc = Minecraft.getInstance();
        player.noPhysics = true;

        float forward = player.input != null ? player.input.forwardImpulse : 0;
        float strafe = player.input != null ? player.input.leftImpulse : 0;

        if (forward == 0 && strafe == 0) {
            player.setDeltaMovement(Vec3.ZERO);
            return;
        }

        double sp = speed.get() * 0.15;
        double yaw = Math.toRadians(player.getYRot());

        double mx = (-Math.sin(yaw) * forward + Math.cos(yaw) * strafe) * sp;
        double mz = (Math.cos(yaw) * forward + Math.sin(yaw) * strafe) * sp;

        double vY = 0;
        if (mc.options.keyJump.isDown()) vY = sp;
        else if (mc.options.keyShift.isDown()) vY = -sp;

        player.setDeltaMovement(mx, vY, mz);
    }
}
