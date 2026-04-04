package dev.eclipse.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class BlockPlaceUtil {

    private BlockPlaceUtil() {}

    public static boolean placeAt(Minecraft mc, LocalPlayer player, BlockPos pos, InteractionHand hand) {
        for (Direction dir : Direction.values()) {
            BlockPos neighbor = pos.relative(dir);
            BlockState neighborState = mc.level.getBlockState(neighbor);
            if (!neighborState.isAir()) {
                BlockHitResult hit =
                        new BlockHitResult(
                                Vec3.atCenterOf(neighbor),
                                dir.getOpposite(),
                                neighbor,
                                false);
                mc.gameMode.useItemOn(player, hand, hit);
                player.swing(hand);
                return true;
            }
        }
        return false;
    }

    public static int findHotbarSlot(LocalPlayer player, Block block) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getItem(i).getItem() instanceof BlockItem bi
                    && bi.getBlock() == block) {
                return i;
            }
        }
        return -1;
    }
}
