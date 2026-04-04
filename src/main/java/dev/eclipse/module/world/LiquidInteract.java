package dev.eclipse.module.world;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Raycasts including fluids; if you hit fluid, places on the first solid block below it.
 */
public final class LiquidInteract extends Module {

    public LiquidInteract() {
        super("LiquidInteract", "Place blocks through fluids onto support below", Category.WORLD, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;
        if (!(player.getMainHandItem().getItem() instanceof BlockItem) || !mc.options.keyUse.isDown()) {
            return;
        }
        if (mc.screen != null) {
            return;
        }

        double reach = player.blockInteractionRange();
        Vec3 eyes = player.getEyePosition();
        Vec3 end = eyes.add(player.getViewVector(1.0f).scale(reach));
        BlockHitResult hit =
                mc.level.clip(
                        new ClipContext(
                                eyes,
                                end,
                                ClipContext.Block.OUTLINE,
                                ClipContext.Fluid.ANY,
                                player));

        if (hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        BlockPos fluidPos = hit.getBlockPos();
        BlockState fluidState = mc.level.getBlockState(fluidPos);
        if (fluidState.getFluidState().isEmpty()) {
            return;
        }

        BlockPos solid = fluidPos;
        for (int i = 0; i < 32; i++) {
            solid = solid.below();
            BlockState below = mc.level.getBlockState(solid);
            if (!below.isAir() && below.getFluidState().isEmpty()) {
                BlockHitResult place =
                        new BlockHitResult(
                                Vec3.atCenterOf(solid),
                                Direction.UP,
                                solid,
                                false);
                mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, place);
                player.swing(InteractionHand.MAIN_HAND);
                return;
            }
            if (solid.getY() < mc.level.getMinY()) {
                return;
            }
        }
    }
}
