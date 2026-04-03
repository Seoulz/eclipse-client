package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.TimerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BedItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BedAura extends Module {

    private final DoubleSetting range = addSetting(new DoubleSetting("Range", "Place and break range", 4.5, 1.0, 6.0));
    private final IntSetting placeDelay = addSetting(new IntSetting("Place Delay", "Ticks between placements", 2, 0, 10));

    private final TimerUtil placeTimer = new TimerUtil();

    public BedAura() {
        super("BedAura", "Places and detonates beds for damage", Category.COMBAT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;

        if (mc.level.dimension() == Level.OVERWORLD) return;

        detonateBeds(mc, player);

        if (!placeTimer.hasElapsed(placeDelay.get() * 50L)) return;

        Player target = findNearestTarget(mc, player);
        if (target == null) return;

        int bedSlot = findBedSlot(player);
        if (bedSlot == -1) return;

        BlockPos bestPos = findBestPlacement(mc, player, target);
        if (bestPos == null) return;

        int prevSlot = player.getInventory().selected;
        player.getInventory().selected = bedSlot;

        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(bestPos), Direction.UP, bestPos, false);
        mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
        player.swing(InteractionHand.MAIN_HAND);

        player.getInventory().selected = prevSlot;
        placeTimer.reset();
    }

    private void detonateBeds(Minecraft mc, LocalPlayer player) {
        double r = range.get();
        BlockPos center = BlockPos.containing(player.getX(), player.getY(), player.getZ());
        int searchRange = (int) Math.ceil(r);

        for (int x = -searchRange; x <= searchRange; x++) {
            for (int y = -searchRange; y <= searchRange; y++) {
                for (int z = -searchRange; z <= searchRange; z++) {
                    BlockPos pos = center.offset(x, y, z);
                    if (player.distanceToSqr(Vec3.atCenterOf(pos)) > r * r) continue;

                    BlockState state = mc.level.getBlockState(pos);
                    if (state.getBlock() instanceof BedBlock) {
                        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
                        mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
                        player.swing(InteractionHand.MAIN_HAND);
                        return;
                    }
                }
            }
        }
    }

    private BlockPos findBestPlacement(Minecraft mc, LocalPlayer player, Player target) {
        double r = range.get();
        BlockPos targetPos = BlockPos.containing(target.getX(), target.getY(), target.getZ());
        List<BlockPos> candidates = new ArrayList<>();

        for (int x = -4; x <= 4; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -4; z <= 4; z++) {
                    BlockPos pos = targetPos.offset(x, y, z);
                    if (player.distanceToSqr(Vec3.atCenterOf(pos)) > r * r) continue;
                    if (!canPlaceBed(mc, pos)) continue;
                    candidates.add(pos);
                }
            }
        }

        if (candidates.isEmpty()) return null;

        candidates.sort(Comparator.comparingDouble(p -> target.distanceToSqr(Vec3.atCenterOf(p))));
        return candidates.get(0);
    }

    private boolean canPlaceBed(Minecraft mc, BlockPos pos) {
        if (!mc.level.getBlockState(pos).isAir()) return false;
        BlockState below = mc.level.getBlockState(pos.below());
        if (below.isAir()) return false;

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos headPos = pos.relative(dir);
            if (mc.level.getBlockState(headPos).isAir()) return true;
        }
        return false;
    }

    private Player findNearestTarget(Minecraft mc, LocalPlayer player) {
        double r = range.get() + 4.0;
        Player nearest = null;
        double nearestDist = r;

        for (Player target : mc.level.players()) {
            if (target == player) continue;
            if (!target.isAlive()) continue;
            double dist = player.distanceTo(target);
            if (dist < nearestDist) {
                nearestDist = dist;
                nearest = target;
            }
        }
        return nearest;
    }

    private int findBedSlot(LocalPlayer player) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getItem(i).getItem() instanceof BedItem) return i;
        }
        return -1;
    }
}
