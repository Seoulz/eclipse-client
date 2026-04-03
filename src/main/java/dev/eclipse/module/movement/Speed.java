package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public final class Speed extends Module {

    public enum SpeedMode { STRAFE, VANILLA }

    private final DoubleSetting speed = addSetting(
            new DoubleSetting("Speed", "Movement speed multiplier", 2.0, 1.0, 10.0));
    private final EnumSetting<SpeedMode> mode = addSetting(
            new EnumSetting<>("Mode", "Speed method", SpeedMode.STRAFE, SpeedMode.class));

    public Speed() {
        super("Speed", "Increases movement speed", Category.MOVEMENT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        LocalPlayer player = PlayerUtil.player();
        if (player.input == null) return;

        float forward = player.input.forwardImpulse;
        float strafe = player.input.leftImpulse;
        if (forward == 0 && strafe == 0) return;

        switch (mode.get()) {
            case STRAFE -> applyStrafe(player, forward, strafe);
            case VANILLA -> applyVanilla(player);
        }
    }

    private void applyStrafe(LocalPlayer player, float forward, float strafe) {
        float yaw = player.getYRot();

        if (forward != 0) {
            if (strafe > 0) yaw += forward > 0 ? -45 : 45;
            else if (strafe < 0) yaw += forward > 0 ? 45 : -45;
            strafe = 0;
            forward = forward > 0 ? 1 : -1;
        }

        double baseSpeed = speed.get() * 0.2873;
        double rad = Math.toRadians(yaw);
        double sin = -Math.sin(rad);
        double cos = Math.cos(rad);

        player.setDeltaMovement(
                (forward * sin + strafe * cos) * baseSpeed,
                player.getDeltaMovement().y,
                (forward * cos - strafe * sin) * baseSpeed
        );
    }

    private void applyVanilla(LocalPlayer player) {
        Vec3 motion = player.getDeltaMovement();
        double factor = speed.get();
        player.setDeltaMovement(motion.x * factor, motion.y, motion.z * factor);
    }

    @Override
    public String getDisplayInfo() {
        return mode.get().name();
    }
}
