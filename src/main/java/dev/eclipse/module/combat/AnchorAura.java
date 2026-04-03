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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AnchorAura extends Module {

    private final DoubleSetting range = addSetting(new DoubleSetting("Range", "Interaction range", 4.5, 1.0, 6.0));
    private final IntSetting chargeDelay = addSetting(new IntSetting("Charge Delay", "Ticks between actions", 1, 0, 10));

    private final TimerUtil actionTimer = new TimerUtil();

    public AnchorAura() {
        super("AnchorAura", "Uses respawn anchors as explosives in the Overworld", Category.COMBAT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;

        if (mc.level.dimension() != Level.OVERWORLD) return;

        if (detonateCharged(mc, player)) return;

        if (!actionTimer.hasElapsed(chargeDelay.get() * 50L)) return;

        if (chargeExistingAnchor(mc, player)) {
            actionTimer.reset();
            return;
        }

        Player target = findNearestTarget(mc, player);
        if (target == null) return;

        placeAnchor(mc, player, target);
        actionTimer.reset();
    }

    private boolean detonateCharged(Minecraft mc, LocalPlayer player) {
        double r = range.get();
        BlockPos center = BlockPos.containing(player.getX(), player.getY(), player.getZ());
        int searchRange = (int) Math.ceil(r);

        for (int x = -searchRange; x <= searchRange; x++) {
            for (int y = -searchRange; y <= searchRange; y++) {
                for (int z = -searchRange; z <= searchRange; z++) {
                    BlockPos pos = center.offset(x, y, z);
                    if (player.distanceToSqr(Vec3.atCenterOf(pos)) > r * r) continue;

                    BlockState state = mc.level.getBlockState(pos);
                    if (state.is(Blocks.RESPAWN_ANCHOR) && state.getValue(RespawnAnchorBlock.CHARGE) > 0) {
                        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
                        mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
                        player.swing(InteractionHand.MAIN_HAND);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean chargeExistingAnchor(Minecraft mc, LocalPlayer player) {
        int glowstoneSlot = findGlowstoneSlot(player);
        if (glowstoneSlot == -1) return false;

        double r = range.get();
        BlockPos center = BlockPos.containing(player.getX(), player.getY(), player.getZ());
        int searchRange = (int) Math.ceil(r);

        for (int x = -searchRange; x <= searchRange; x++) {
            for (int y = -searchRange; y <= searchRange; y++) {
                for (int z = -searchRange; z <= searchRange; z++) {
                    BlockPos pos = center.offset(x, y, z);
                    if (player.distanceToSqr(Vec3.atCenterOf(pos)) > r * r) continue;

                    BlockState state = mc.level.getBlockState(pos);
                    if (state.is(Blocks.RESPAWN_ANCHOR) && state.getValue(RespawnAnchorBlock.CHARGE) == 0) {
                        int prevSlot = player.getInventory().selected;
                        player.getInventory().selected = glowstoneSlot;

                        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
                        mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
                        player.swing(InteractionHand.MAIN_HAND);

                        player.getInventory().selected = prevSlot;
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void placeAnchor(Minecraft mc, LocalPlayer player, Player target) {
        int anchorSlot = findAnchorSlot(player);
        if (anchorSlot == -1) return;

        BlockPos bestPos = findBestPlacement(mc, player, target);
        if (bestPos == null) return;

        int prevSlot = player.getInventory().selected;
        player.getInventory().selected = anchorSlot;
        try {
            Direction supportDir = findSupportDirection(mc, bestPos);
            if (supportDir == null) return;

            BlockPos supportPos = bestPos.relative(supportDir);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(supportPos), supportDir.getOpposite(), supportPos, false);
            mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
            player.swing(InteractionHand.MAIN_HAND);
        } finally {
            player.getInventory().selected = prevSlot;
        }
    }

    private BlockPos findBestPlacement(Minecraft mc, LocalPlayer player, Player target) {
        double r = range.get();
        BlockPos targetPos = BlockPos.containing(target.getX(), target.getY(), target.getZ());
        List<BlockPos> candidates = new ArrayList<>();

        for (int x = -3; x <= 3; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -3; z <= 3; z++) {
                    BlockPos pos = targetPos.offset(x, y, z);
                    if (player.distanceToSqr(Vec3.atCenterOf(pos)) > r * r) continue;
                    if (!mc.level.getBlockState(pos).isAir()) continue;
                    if (findSupportDirection(mc, pos) == null) continue;
                    candidates.add(pos);
                }
            }
        }

        if (candidates.isEmpty()) return null;
        candidates.sort(Comparator.comparingDouble(p -> target.distanceToSqr(Vec3.atCenterOf(p))));
        return candidates.get(0);
    }

    private Direction findSupportDirection(Minecraft mc, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos neighbor = pos.relative(dir);
            BlockState neighborState = mc.level.getBlockState(neighbor);
            if (!neighborState.isAir() && !neighborState.is(Blocks.RESPAWN_ANCHOR)) {
                return dir;
            }
        }
        return null;
    }

    private Player findNearestTarget(Minecraft mc, LocalPlayer player) {
        double r = range.get() + 4.0;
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

    private int findAnchorSlot(LocalPlayer player) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getItem(i).is(Items.RESPAWN_ANCHOR)) return i;
        }
        return -1;
    }

    private int findGlowstoneSlot(LocalPlayer player) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getItem(i).is(Items.GLOWSTONE)) return i;
        }
        return -1;
    }
}
