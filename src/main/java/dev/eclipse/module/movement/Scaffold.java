package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.RotationManager;
import dev.eclipse.util.RotationUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class Scaffold extends Module {

    private final IntSetting expand = addSetting(
            new IntSetting("Expand", "Place blocks ahead of you", 0, 0, 6));
    private final BoolSetting tower = addSetting(
            new BoolSetting("Tower", "Rapidly build upward when jumping", true));
    private final BoolSetting rotate = addSetting(
            new BoolSetting("Rotate", "Rotate toward placement", true));

    public Scaffold() {
        super("Scaffold", "Automatically places blocks under you", Category.MOVEMENT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        LocalPlayer player = PlayerUtil.player();
        Minecraft mc = Minecraft.getInstance();

        int blockSlot = findBlockSlot(player);
        if (blockSlot == -1) return;

        int previousSlot = player.getInventory().selected;
        player.getInventory().selected = blockSlot;

        BlockPos below = new BlockPos(
                player.getBlockX(),
                (int) Math.floor(player.getY()) - 1,
                player.getBlockZ()
        );

        placeBlock(mc, player, below);

        if (expand.get() > 0) {
            Direction facing = player.getDirection();
            for (int i = 1; i <= expand.get(); i++) {
                BlockPos expandPos = below.relative(facing, i);
                placeBlock(mc, player, expandPos);
            }
        }

        if (tower.get() && mc.options.keyJump.isDown() && mc.level.getBlockState(below).isAir()) {
            Vec3 motion = player.getDeltaMovement();
            if (player.onGround() || motion.y <= 0) {
                player.setDeltaMovement(motion.x, 0.42, motion.z);
            }
        }

        player.getInventory().selected = previousSlot;
    }

    private void placeBlock(Minecraft mc, LocalPlayer player, BlockPos target) {
        if (!mc.level.getBlockState(target).isAir()) return;

        for (Direction dir : Direction.values()) {
            BlockPos neighbor = target.relative(dir);
            if (mc.level.getBlockState(neighbor).isAir()) continue;

            Direction placeFace = dir.getOpposite();
            Vec3 hitVec = Vec3.atCenterOf(neighbor).add(
                    placeFace.getStepX() * 0.5,
                    placeFace.getStepY() * 0.5,
                    placeFace.getStepZ() * 0.5
            );

            if (rotate.get()) {
                Vec3 eye = player.getEyePosition(1.0f);
                float[] rot = RotationUtil.getRotationsTo(eye, hitVec);
                float yaw = RotationUtil.applyGCD(rot[0], player.getYRot());
                float pitch = RotationUtil.applyGCD(Mth.clamp(rot[1], -90f, 90f), player.getXRot());
                RotationManager.getInstance().requestRotation(yaw, pitch, 8, 2, false);
                player.setYRot(yaw);
                player.setXRot(pitch);
            }

            BlockHitResult hitResult = new BlockHitResult(hitVec, placeFace, neighbor, false);
            mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hitResult);
            player.swing(InteractionHand.MAIN_HAND);
            return;
        }
    }

    private int findBlockSlot(LocalPlayer player) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getItem(i).getItem() instanceof BlockItem) {
                return i;
            }
        }
        return -1;
    }
}
