package dev.eclipse.module.world;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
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
 * Finds a solid neighbor to ray target air and places using {@code useItemOn}.
 */
public final class AirPlace extends Module {

    private final BoolSetting sneakOnly =
            addSetting(new BoolSetting("Sneak Only", "Only while sneaking", false));

    public AirPlace() {
        super("AirPlace", "Place blocks against inferred supports when aiming at air", Category.WORLD, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;
        if (!(player.getMainHandItem().getItem() instanceof BlockItem)) {
            return;
        }
        if (sneakOnly.get() && !player.isShiftKeyDown()) {
            return;
        }
        if (!mc.options.keyUse.isDown()) {
            return;
        }

        double reach = player.blockInteractionRange();
        if (ForcePlace.isActive()) {
            reach += 2.0;
        }
        Vec3 eyes = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0f).scale(reach);
        BlockHitResult hit =
                mc.level.clip(
                        new ClipContext(
                                eyes,
                                eyes.add(look),
                                ClipContext.Block.OUTLINE,
                                ClipContext.Fluid.NONE,
                                player));

        if (hit.getType() != HitResult.Type.MISS && hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        BlockPos target =
                hit.getType() == HitResult.Type.BLOCK
                        ? hit.getBlockPos().relative(hit.getDirection())
                        : BlockPos.containing(hit.getLocation());

        if (!mc.level.getBlockState(target).isAir()) {
            return;
        }

        for (Direction dir : Direction.values()) {
            BlockPos n = target.relative(dir);
            BlockState st = mc.level.getBlockState(n);
            if (!st.isAir()) {
                BlockHitResult place =
                        new BlockHitResult(
                                Vec3.atCenterOf(n),
                                dir.getOpposite(),
                                n,
                                false);
                mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, place);
                player.swing(InteractionHand.MAIN_HAND);
                return;
            }
        }
    }
}
