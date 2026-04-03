package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class AutoTrap extends Module {

    private static final int[][] TRAP_OFFSETS = {
            { 1, 0, 0 }, { -1, 0, 0 }, { 0, 0, 1 }, { 0, 0, -1 },
            { 1, 1, 0 }, { -1, 1, 0 }, { 0, 1, 1 }, { 0, 1, -1 },
            { 0, 2, 0 }
    };

    private final DoubleSetting range = addSetting(new DoubleSetting("Range", "Target detection range", 3.5, 1.0, 6.0));
    private final IntSetting blocksPerTick = addSetting(new IntSetting("Blocks/Tick", "Maximum placements per tick", 4, 1, 8));

    public AutoTrap() {
        super("AutoTrap", "Traps nearby enemies with obsidian", Category.COMBAT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;

        int obsidianSlot = findObsidianSlot(player);
        if (obsidianSlot == -1) return;

        Player target = findNearestTarget(mc, player);
        if (target == null) return;

        BlockPos targetFeet = BlockPos.containing(target.getX(), target.getY(), target.getZ());
        List<BlockPos> toPlace = getTrapPositions(mc, targetFeet);

        if (toPlace.isEmpty()) return;

        int prevSlot = player.getInventory().selected;
        player.getInventory().selected = obsidianSlot;

        int placed = 0;
        for (BlockPos pos : toPlace) {
            if (placed >= blocksPerTick.get()) break;
            if (player.distanceToSqr(Vec3.atCenterOf(pos)) > 36.0) continue;

            if (placeBlock(mc, player, pos)) {
                placed++;
            }
        }

        player.getInventory().selected = prevSlot;
    }

    private List<BlockPos> getTrapPositions(Minecraft mc, BlockPos targetFeet) {
        List<BlockPos> positions = new ArrayList<>();

        for (int[] offset : TRAP_OFFSETS) {
            BlockPos pos = targetFeet.offset(offset[0], offset[1], offset[2]);
            if (mc.level.getBlockState(pos).isAir()) {
                positions.add(pos);
            }
        }

        return positions;
    }

    private boolean placeBlock(Minecraft mc, LocalPlayer player, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos neighbor = pos.relative(dir);
            BlockState neighborState = mc.level.getBlockState(neighbor);
            if (!neighborState.isAir()) {
                BlockHitResult hit = new BlockHitResult(
                        Vec3.atCenterOf(neighbor),
                        dir.getOpposite(),
                        neighbor,
                        false
                );
                mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
                player.swing(InteractionHand.MAIN_HAND);
                return true;
            }
        }
        return false;
    }

    private Player findNearestTarget(Minecraft mc, LocalPlayer player) {
        double r = range.get();
        Player nearest = null;
        double nearestDist = r;
        for (Player target : mc.level.players()) {
            if (target == player || !target.isAlive()) continue;
            double dist = player.distanceTo(target);
            if (dist < nearestDist) {
                nearestDist = dist;
                nearest = target;
            }
        }
        return nearest;
    }

    private int findObsidianSlot(LocalPlayer player) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getItem(i).getItem() instanceof BlockItem blockItem
                    && blockItem.getBlock() == Blocks.OBSIDIAN) {
                return i;
            }
        }
        return -1;
    }
}
