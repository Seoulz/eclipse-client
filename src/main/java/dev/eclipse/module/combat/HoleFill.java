package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.DoubleSetting;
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
import java.util.Comparator;
import java.util.List;

public class HoleFill extends Module {

    private static final Direction[] HORIZONTALS = { Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST };

    private final DoubleSetting range = addSetting(new DoubleSetting("Range", "Fill range", 4.0, 1.0, 6.0));
    private final BoolSetting smart = addSetting(new BoolSetting("Smart", "Only fill holes near enemies", true));

    public HoleFill() {
        super("HoleFill", "Fills 1x1 holes near enemies with obsidian", Category.COMBAT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;

        int obsidianSlot = findObsidianSlot(player);
        if (obsidianSlot == -1) return;

        List<BlockPos> holes = findHoles(mc, player);
        if (holes.isEmpty()) return;

        if (smart.get()) {
            holes = filterNearEnemies(mc, player, holes);
            if (holes.isEmpty()) return;
        }

        holes.sort(Comparator.comparingDouble(p -> player.distanceToSqr(Vec3.atCenterOf(p))));

        int prevSlot = player.getInventory().selected;
        player.getInventory().selected = obsidianSlot;

        placeBlock(mc, player, holes.get(0));

        player.getInventory().selected = prevSlot;
    }

    private List<BlockPos> findHoles(Minecraft mc, LocalPlayer player) {
        List<BlockPos> holes = new ArrayList<>();
        double r = range.get();
        BlockPos center = BlockPos.containing(player.getX(), player.getY(), player.getZ());
        int searchRange = (int) Math.ceil(r);

        for (int x = -searchRange; x <= searchRange; x++) {
            for (int y = -searchRange; y <= searchRange; y++) {
                for (int z = -searchRange; z <= searchRange; z++) {
                    BlockPos pos = center.offset(x, y, z);
                    if (player.distanceToSqr(Vec3.atCenterOf(pos)) > r * r) continue;
                    if (isHole(mc, pos)) {
                        holes.add(pos);
                    }
                }
            }
        }
        return holes;
    }

    private boolean isHole(Minecraft mc, BlockPos pos) {
        if (!mc.level.getBlockState(pos).isAir()) return false;
        if (!mc.level.getBlockState(pos.above()).isAir()) return false;

        if (!isResistant(mc, pos.below())) return false;

        for (Direction dir : HORIZONTALS) {
            if (!isResistant(mc, pos.relative(dir))) return false;
        }
        return true;
    }

    private boolean isResistant(Minecraft mc, BlockPos pos) {
        BlockState state = mc.level.getBlockState(pos);
        return state.is(Blocks.OBSIDIAN) || state.is(Blocks.BEDROCK) || state.is(Blocks.CRYING_OBSIDIAN);
    }

    private List<BlockPos> filterNearEnemies(Minecraft mc, LocalPlayer player, List<BlockPos> holes) {
        List<BlockPos> filtered = new ArrayList<>();
        for (BlockPos hole : holes) {
            Vec3 holeVec = Vec3.atCenterOf(hole);
            for (Player target : mc.level.players()) {
                if (target == player || !target.isAlive()) continue;
                if (target.position().distanceTo(holeVec) <= 5.0) {
                    filtered.add(hole);
                    break;
                }
            }
        }
        return filtered;
    }

    private void placeBlock(Minecraft mc, LocalPlayer player, BlockPos pos) {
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
                return;
            }
        }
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
