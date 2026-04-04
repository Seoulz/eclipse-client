package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public final class Parkour extends Module {

    public Parkour() {
        super("Parkour", "Auto-jump at block edges while moving forward", Category.MOVEMENT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;
        if (!player.onGround() || !mc.options.keyUp.isDown()) {
            return;
        }

        Direction dir = Direction.fromYRot(player.getYRot());
        BlockPos feet = player.blockPosition();
        BlockPos ahead = feet.relative(dir);
        BlockPos belowAhead = ahead.below();
        BlockState groundHere = mc.level.getBlockState(feet.below());
        BlockState aheadState = mc.level.getBlockState(ahead);
        BlockState belowNext = mc.level.getBlockState(belowAhead);

        if (groundHere.isAir()) {
            return;
        }
        if (!aheadState.isAir()) {
            return;
        }
        if (!belowNext.isAir()) {
            return;
        }

        player.jumpFromGround();
    }
}
