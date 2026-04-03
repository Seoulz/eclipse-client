package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public final class Flight extends Module {

    public enum FlightMode { VANILLA, CREATIVE, GLIDE }

    private final DoubleSetting speed = addSetting(
            new DoubleSetting("Speed", "Flight speed", 2.0, 0.5, 10.0));
    private final EnumSetting<FlightMode> mode = addSetting(
            new EnumSetting<>("Mode", "Flight method", FlightMode.VANILLA, FlightMode.class));

    public Flight() {
        super("Flight", "Allows you to fly", Category.MOVEMENT, -1);
    }

    @Override
    protected void onEnable() {
        if (!PlayerUtil.isInGame()) return;
        LocalPlayer player = PlayerUtil.player();
        if (mode.get() == FlightMode.VANILLA || mode.get() == FlightMode.CREATIVE) {
            player.getAbilities().mayfly = true;
        }
    }

    @Override
    protected void onDisable() {
        if (!PlayerUtil.isInGame()) return;
        LocalPlayer player = PlayerUtil.player();
        Minecraft mc = Minecraft.getInstance();
        if (!mc.player.isCreative() && !mc.player.isSpectator()) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
        }
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        LocalPlayer player = PlayerUtil.player();
        Minecraft mc = Minecraft.getInstance();
        float flySpeed = (float) (speed.get() / 20.0);

        if (!mc.player.isCreative() && !mc.player.isSpectator()) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
        }

        switch (mode.get()) {
            case VANILLA -> {
                player.getAbilities().mayfly = true;
                player.getAbilities().setFlyingSpeed(flySpeed);
            }
            case CREATIVE -> {
                player.getAbilities().mayfly = true;
                player.getAbilities().flying = true;
                player.getAbilities().setFlyingSpeed(flySpeed);
            }
            case GLIDE -> {
                Vec3 motion = player.getDeltaMovement();
                double horizontal = speed.get() * 0.2873;
                float yaw = player.getYRot();
                float forward = player.input != null ? player.input.forwardImpulse : 0;
                float strafe = player.input != null ? player.input.leftImpulse : 0;
                double rad = Math.toRadians(yaw);

                double vY = -0.04;
                if (mc.options.keyJump.isDown()) vY = speed.get() * 0.1;
                else if (mc.options.keyShift.isDown()) vY = -speed.get() * 0.1;

                if (forward != 0 || strafe != 0) {
                    double mx = (-Math.sin(rad) * forward + Math.cos(rad) * strafe) * horizontal;
                    double mz = (Math.cos(rad) * forward + Math.sin(rad) * strafe) * horizontal;
                    player.setDeltaMovement(mx, vY, mz);
                } else {
                    player.setDeltaMovement(0, vY, 0);
                }
            }
        }
    }

    @Override
    public String getDisplayInfo() {
        return mode.get().name();
    }
}
