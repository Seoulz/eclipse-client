package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.FloatSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public final class Strafe extends Module {

    private final FloatSetting speed = addSetting(
            new FloatSetting("Speed", "Air strafe speed factor", 1.0f, 0.5f, 2.0f));

    public Strafe() {
        super("Strafe", "Better mid-air directional control", Category.MOVEMENT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        LocalPlayer player = PlayerUtil.player();
        if (player.onGround() || player.input == null) return;

        float forward = player.input.forwardImpulse;
        float strafe = player.input.leftImpulse;
        if (forward == 0 && strafe == 0) return;

        Vec3 motion = player.getDeltaMovement();
        double currentSpeed = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        double targetSpeed = Math.max(currentSpeed, 0.2873 * speed.get());

        float yaw = player.getYRot();
        if (forward != 0) {
            if (strafe > 0) yaw += forward > 0 ? -45 : 45;
            else if (strafe < 0) yaw += forward > 0 ? 45 : -45;
            strafe = 0;
            forward = forward > 0 ? 1 : -1;
        }

        double rad = Math.toRadians(yaw);
        double sin = -Math.sin(rad);
        double cos = Math.cos(rad);

        player.setDeltaMovement(
                (forward * sin + strafe * cos) * targetSpeed,
                motion.y,
                (forward * cos - strafe * sin) * targetSpeed
        );
    }
}
