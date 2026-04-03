package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class EntitySpeed extends Module {

    private final DoubleSetting speed = addSetting(
            new DoubleSetting("Speed", "Mounted entity speed multiplier", 3.0, 1.0, 10.0));

    public EntitySpeed() {
        super("EntitySpeed", "Speed up mounted entities", Category.MOVEMENT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        LocalPlayer player = PlayerUtil.player();
        Entity vehicle = player.getVehicle();
        if (vehicle == null) return;

        float forward = player.input != null ? player.input.forwardImpulse : 0;
        float strafe = player.input != null ? player.input.leftImpulse : 0;
        if (forward == 0 && strafe == 0) return;

        float yaw = player.getYRot();
        double rad = Math.toRadians(yaw);
        double factor = speed.get() * 0.1;

        double mx = (-Math.sin(rad) * forward + Math.cos(rad) * strafe) * factor;
        double mz = (Math.cos(rad) * forward + Math.sin(rad) * strafe) * factor;

        Vec3 motion = vehicle.getDeltaMovement();
        vehicle.setDeltaMovement(mx, motion.y, mz);
    }
}
