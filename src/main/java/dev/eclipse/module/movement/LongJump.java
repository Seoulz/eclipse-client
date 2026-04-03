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

public final class LongJump extends Module {

    public enum LongJumpMode { VANILLA, BOOST }

    private final DoubleSetting boost = addSetting(
            new DoubleSetting("Boost", "Horizontal velocity multiplier on jump", 1.5, 0.5, 3.0));
    private final EnumSetting<LongJumpMode> mode = addSetting(
            new EnumSetting<>("Mode", "Long jump method", LongJumpMode.BOOST, LongJumpMode.class));

    private boolean wasOnGround;

    public LongJump() {
        super("LongJump", "Jump further than normal", Category.MOVEMENT, -1);
    }

    @Override
    protected void onEnable() {
        wasOnGround = false;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        LocalPlayer player = PlayerUtil.player();
        Vec3 motion = player.getDeltaMovement();

        if (!player.onGround() && wasOnGround && motion.y > 0) {
            double factor = boost.get();
            switch (mode.get()) {
                case VANILLA -> {
                    player.setDeltaMovement(motion.x * factor, motion.y, motion.z * factor);
                }
                case BOOST -> {
                    double yaw = Math.toRadians(player.getYRot());
                    double extraSpeed = (factor - 1.0) * 0.2;
                    player.setDeltaMovement(
                            motion.x * factor + (-Math.sin(yaw) * extraSpeed),
                            motion.y * 1.05,
                            motion.z * factor + (Math.cos(yaw) * extraSpeed)
                    );
                }
            }
        }

        wasOnGround = player.onGround();
    }

    @Override
    public String getDisplayInfo() {
        return mode.get().name();
    }
}
