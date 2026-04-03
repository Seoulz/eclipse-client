package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

public final class Jesus extends Module {

    public enum JesusMode { SOLID, DOLPHIN }

    private final EnumSetting<JesusMode> mode = addSetting(
            new EnumSetting<>("Mode", "Water walking method", JesusMode.SOLID, JesusMode.class));

    public Jesus() {
        super("Jesus", "Walk on water and lava", Category.MOVEMENT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        LocalPlayer player = PlayerUtil.player();
        Minecraft mc = Minecraft.getInstance();

        if (player.isInWater() || player.isInLava()) {
            switch (mode.get()) {
                case SOLID -> {
                    player.setDeltaMovement(
                            player.getDeltaMovement().x,
                            0.11,
                            player.getDeltaMovement().z
                    );
                }
                case DOLPHIN -> {
                    Vec3 look = player.getLookAngle();
                    double sp = 1.5;
                    player.setDeltaMovement(
                            look.x * sp,
                            look.y * sp * 0.5 + 0.05,
                            look.z * sp
                    );
                    player.setSprinting(true);
                }
            }
            return;
        }

        if (mode.get() != JesusMode.SOLID) return;

        BlockPos belowFeet = new BlockPos(
                player.getBlockX(),
                (int) Math.floor(player.getY() - 0.5),
                player.getBlockZ()
        );

        if (isLiquid(mc, belowFeet) && player.getDeltaMovement().y <= 0) {
            player.setDeltaMovement(player.getDeltaMovement().x, 0, player.getDeltaMovement().z);
            player.setOnGround(true);
        }
    }

    private boolean isLiquid(Minecraft mc, BlockPos pos) {
        FluidState fluid = mc.level.getBlockState(pos).getFluidState();
        return !fluid.isEmpty();
    }

    @Override
    public String getDisplayInfo() {
        return mode.get().name();
    }
}
