package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class Surround extends Module {

    private static final Direction[] HORIZONTALS = { Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST };

    private final BoolSetting dynamic = addSetting(new BoolSetting("Dynamic", "Update on movement", true));
    private final BoolSetting center = addSetting(new BoolSetting("Center", "Center player on block", true));
    private final IntSetting blocksPerTick = addSetting(new IntSetting("Blocks/Tick", "Maximum placements per tick", 4, 1, 8));

    private BlockPos lastPos;

    public Surround() {
        super("Surround", "Places obsidian around your feet", Category.COMBAT, -1);
    }

    @Override
    protected void onEnable() {
        if (!PlayerUtil.isInGame()) return;
        LocalPlayer player = PlayerUtil.player();

        if (center.get()) {
            double cx = Math.floor(player.getX()) + 0.5;
            double cz = Math.floor(player.getZ()) + 0.5;
            player.setPos(cx, player.getY(), cz);
        }

        lastPos = BlockPos.containing(player.getX(), player.getY(), player.getZ());
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;
        BlockPos currentPos = BlockPos.containing(player.getX(), player.getY(), player.getZ());

        if (!dynamic.get() && lastPos != null && !currentPos.equals(lastPos)) return;
        lastPos = currentPos;

        int obsidianSlot = findObsidianSlot(player);
        if (obsidianSlot == -1) return;

        List<BlockPos> toPlace = getSurroundPositions(mc, currentPos);
        int placed = 0;
        int prevSlot = player.getInventory().selected;

        for (BlockPos pos : toPlace) {
            if (placed >= blocksPerTick.get()) break;
            if (!mc.level.getBlockState(pos).isAir()) continue;

            player.getInventory().selected = obsidianSlot;
            if (placeBlock(mc, player, pos)) {
                placed++;
            }
        }

        player.getInventory().selected = prevSlot;
    }

    private List<BlockPos> getSurroundPositions(Minecraft mc, BlockPos feetPos) {
        List<BlockPos> positions = new ArrayList<>();
        BlockPos below = feetPos.below();

        for (Direction dir : HORIZONTALS) {
            BlockPos side = feetPos.relative(dir);
            if (mc.level.getBlockState(side).isAir()) {
                BlockPos sideBelow = side.below();
                if (mc.level.getBlockState(sideBelow).isAir()) {
                    positions.add(sideBelow);
                }
                positions.add(side);
            }
        }

        if (mc.level.getBlockState(below).isAir()) {
            positions.add(0, below);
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
