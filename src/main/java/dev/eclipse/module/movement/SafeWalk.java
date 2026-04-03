package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

public final class SafeWalk extends Module {

    public SafeWalk() {
        super("SafeWalk", "Prevents walking off edges", Category.MOVEMENT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        LocalPlayer player = PlayerUtil.player();
        if (!player.onGround() || player.isCrouching() || player.input == null) return;

        Minecraft mc = Minecraft.getInstance();
        AABB box = player.getBoundingBox();

        double stepX = player.getDeltaMovement().x;
        double stepZ = player.getDeltaMovement().z;

        double increment = 0.05;

        while (stepX != 0 && !hasBlocksBelow(mc, box.move(stepX, -1.0, 0))) {
            if (Math.abs(stepX) < increment) {
                stepX = 0;
                break;
            }
            stepX -= Math.signum(stepX) * increment;
        }

        while (stepZ != 0 && !hasBlocksBelow(mc, box.move(0, -1.0, stepZ))) {
            if (Math.abs(stepZ) < increment) {
                stepZ = 0;
                break;
            }
            stepZ -= Math.signum(stepZ) * increment;
        }

        if (stepX != 0 && stepZ != 0 && !hasBlocksBelow(mc, box.move(stepX, -1.0, stepZ))) {
            stepX = 0;
            stepZ = 0;
        }

        player.setDeltaMovement(stepX, player.getDeltaMovement().y, stepZ);
    }

    private boolean hasBlocksBelow(Minecraft mc, AABB box) {
        int minX = (int) Math.floor(box.minX);
        int maxX = (int) Math.floor(box.maxX);
        int y = (int) Math.floor(box.minY);
        int minZ = (int) Math.floor(box.minZ);
        int maxZ = (int) Math.floor(box.maxZ);

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                if (!mc.level.getBlockState(new BlockPos(x, y, z)).isAir()) {
                    return true;
                }
            }
        }
        return false;
    }
}
