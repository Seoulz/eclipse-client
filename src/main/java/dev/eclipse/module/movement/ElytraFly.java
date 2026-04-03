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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public final class ElytraFly extends Module {

    public enum ElytraMode { VANILLA, BOOST, CONTROL }

    private final DoubleSetting speed = addSetting(
            new DoubleSetting("Speed", "Elytra flight speed", 1.5, 0.5, 5.0));
    private final EnumSetting<ElytraMode> mode = addSetting(
            new EnumSetting<>("Mode", "Elytra flight method", ElytraMode.CONTROL, ElytraMode.class));

    public ElytraFly() {
        super("ElytraFly", "Enhanced elytra flight", Category.MOVEMENT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        LocalPlayer player = PlayerUtil.player();
        Minecraft mc = Minecraft.getInstance();

        if (!player.isFallFlying()) return;
        if (!player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) return;

        Vec3 look = player.getLookAngle();
        double sp = speed.get();

        switch (mode.get()) {
            case VANILLA -> {
                Vec3 motion = player.getDeltaMovement();
                double horizLen = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
                if (horizLen < sp * 0.5) {
                    player.setDeltaMovement(
                            motion.x + look.x * 0.02 * sp,
                            motion.y,
                            motion.z + look.z * 0.02 * sp
                    );
                }
            }
            case BOOST -> {
                player.setDeltaMovement(
                        look.x * sp,
                        look.y * sp,
                        look.z * sp
                );
            }
            case CONTROL -> {
                float forward = player.input != null ? player.input.forwardImpulse : 0;
                float strafe = player.input != null ? player.input.leftImpulse : 0;
                float yaw = player.getYRot();
                double rad = Math.toRadians(yaw);

                double vY = 0;
                if (mc.options.keyJump.isDown()) vY = sp * 0.5;
                else if (mc.options.keyShift.isDown()) vY = -sp * 0.5;

                if (forward != 0 || strafe != 0) {
                    double mx = (-Math.sin(rad) * forward + Math.cos(rad) * strafe) * sp;
                    double mz = (Math.cos(rad) * forward + Math.sin(rad) * strafe) * sp;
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
