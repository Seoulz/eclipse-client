package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;

public final class BoatFly extends Module {

    private final DoubleSetting speed = addSetting(
            new DoubleSetting("Speed", "Horizontal flight speed", 2.0, 0.5, 5.0));
    private final DoubleSetting upSpeed = addSetting(
            new DoubleSetting("Up Speed", "Vertical ascent speed", 1.0, 0.5, 3.0));

    public BoatFly() {
        super("BoatFly", "Fly while riding a boat", Category.MOVEMENT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        LocalPlayer player = PlayerUtil.player();
        Minecraft mc = Minecraft.getInstance();
        Entity vehicle = player.getVehicle();

        if (!(vehicle instanceof Boat boat)) return;

        float forward = player.input != null ? player.input.forwardImpulse : 0;
        float strafe = player.input != null ? player.input.leftImpulse : 0;
        float yaw = player.getYRot();
        double rad = Math.toRadians(yaw);

        double vY = 0;
        if (mc.options.keyJump.isDown()) vY = upSpeed.get() * 0.5;
        else if (mc.options.keyShift.isDown()) vY = -upSpeed.get() * 0.5;

        double sp = speed.get() * 0.5;
        if (forward != 0 || strafe != 0) {
            double mx = (-Math.sin(rad) * forward + Math.cos(rad) * strafe) * sp;
            double mz = (Math.cos(rad) * forward + Math.sin(rad) * strafe) * sp;
            boat.setDeltaMovement(mx, vY, mz);
        } else {
            boat.setDeltaMovement(0, vY, 0);
        }

        boat.fallDistance = 0;
    }
}
