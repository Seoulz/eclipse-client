package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.TimerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Direction;

import java.util.ArrayList;
import java.util.List;

public class AutoCrystal extends Module {

    private final DoubleSetting placeRange = addSetting(new DoubleSetting("Place Range", "Crystal placement range", 4.5, 1.0, 6.0));
    private final DoubleSetting breakRange = addSetting(new DoubleSetting("Break Range", "Crystal break range", 4.5, 1.0, 6.0));
    private final DoubleSetting minDamage = addSetting(new DoubleSetting("Min Damage", "Minimum damage to target", 4.0, 0.0, 20.0));
    private final DoubleSetting maxSelfDamage = addSetting(new DoubleSetting("Max Self Damage", "Maximum damage to self", 8.0, 0.0, 36.0));
    private final DoubleSetting facePlaceHP = addSetting(new DoubleSetting("Face Place HP", "Force place below this HP", 8.0, 0.0, 36.0));
    private final IntSetting breakSpeed = addSetting(new IntSetting("Break Speed", "Break attempts per second", 16, 1, 20));
    private final BoolSetting idPredict = addSetting(new BoolSetting("ID Predict", "Predict crystal entity ID", false));
    private final BoolSetting multiPlace = addSetting(new BoolSetting("Multi Place", "Place multiple crystals", false));
    private final BoolSetting swing = addSetting(new BoolSetting("Swing", "Show hand swing", true));

    private final TimerUtil breakTimer = new TimerUtil();
    private final TimerUtil placeTimer = new TimerUtil();

    public AutoCrystal() {
        super("AutoCrystal", "Automatically places and breaks end crystals", Category.COMBAT, -1);
    }

    @Override
    public String getDisplayInfo() {
        return null;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;

        breakCrystals(mc, player);
        placeCrystals(mc, player);
    }

    private void breakCrystals(Minecraft mc, LocalPlayer player) {
        long delay = 1000L / breakSpeed.get();
        if (!breakTimer.hasElapsed(delay)) return;

        AABB searchBox = player.getBoundingBox().inflate(breakRange.get());
        EndCrystal bestCrystal = null;
        double bestDamage = 0;

        for (EndCrystal crystal : mc.level.getEntitiesOfClass(EndCrystal.class, searchBox)) {
            if (player.distanceTo(crystal) > breakRange.get()) continue;

            float selfDamage = calculateDamage(crystal.position(), player);
            if (selfDamage > maxSelfDamage.get()) continue;

            Player target = findNearestTarget(mc, crystal.position(), 12.0);
            if (target == null) continue;

            float targetDamage = calculateDamage(crystal.position(), target);
            if (targetDamage > bestDamage) {
                bestDamage = targetDamage;
                bestCrystal = crystal;
            }
        }

        if (bestCrystal != null) {
            mc.gameMode.attack(player, bestCrystal);
            if (swing.get()) player.swing(InteractionHand.MAIN_HAND);
            breakTimer.reset();
        }
    }

    private void placeCrystals(Minecraft mc, LocalPlayer player) {
        if (!placeTimer.hasElapsed(50)) return;

        int crystalSlot = findCrystalSlot(player);
        if (crystalSlot == -1) return;

        List<BlockPos> candidates = findPlacementPositions(mc, player);
        BlockPos bestPos = null;
        double bestScore = 0;

        for (BlockPos pos : candidates) {
            Player target = findNearestTarget(mc, Vec3.atCenterOf(pos).add(0, 1, 0), 12.0);
            if (target == null) continue;

            Vec3 crystalPos = Vec3.atCenterOf(pos).add(0, 1, 0);
            float targetDamage = calculateDamage(crystalPos, target);
            float selfDamage = calculateDamage(crystalPos, player);

            if (selfDamage > maxSelfDamage.get()) continue;

            boolean facePlacing = target.getHealth() + target.getAbsorptionAmount() <= facePlaceHP.get();
            if (targetDamage < minDamage.get() && !facePlacing) continue;

            double score = targetDamage - selfDamage;
            if (score > bestScore) {
                bestScore = score;
                bestPos = pos;
            }
        }

        if (bestPos != null) {
            int prevSlot = player.getInventory().selected;
            if (crystalSlot != prevSlot) {
                player.getInventory().selected = crystalSlot;
            }

            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(bestPos), Direction.UP, bestPos, false);
            mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
            if (swing.get()) player.swing(InteractionHand.MAIN_HAND);

            if (crystalSlot != prevSlot) {
                player.getInventory().selected = prevSlot;
            }
            placeTimer.reset();
        }
    }

    private List<BlockPos> findPlacementPositions(Minecraft mc, LocalPlayer player) {
        List<BlockPos> positions = new ArrayList<>();
        double r = placeRange.get();
        BlockPos center = BlockPos.containing(player.getX(), player.getY(), player.getZ());

        int range = (int) Math.ceil(r);
        for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
                for (int z = -range; z <= range; z++) {
                    BlockPos pos = center.offset(x, y, z);
                    if (player.distanceToSqr(Vec3.atCenterOf(pos)) > r * r) continue;
                    if (!canPlaceCrystal(mc, pos)) continue;
                    positions.add(pos);
                }
            }
        }
        return positions;
    }

    private boolean canPlaceCrystal(Minecraft mc, BlockPos pos) {
        BlockState state = mc.level.getBlockState(pos);
        if (!state.is(Blocks.OBSIDIAN) && !state.is(Blocks.BEDROCK)) return false;

        BlockPos above = pos.above();
        if (!mc.level.getBlockState(above).isAir()) return false;

        BlockPos above2 = pos.above(2);
        if (!mc.level.getBlockState(above2).isAir()) return false;

        AABB crystalBox = new AABB(above);
        return mc.level.getEntitiesOfClass(Entity.class, crystalBox).isEmpty();
    }

    private Player findNearestTarget(Minecraft mc, Vec3 pos, double maxRange) {
        Player nearest = null;
        double nearestDist = maxRange;

        for (Player target : mc.level.players()) {
            if (target == mc.player) continue;
            if (!target.isAlive()) continue;
            double dist = target.position().distanceTo(pos);
            if (dist < nearestDist) {
                nearestDist = dist;
                nearest = target;
            }
        }
        return nearest;
    }

    private float calculateDamage(Vec3 explosionPos, LivingEntity target) {
        double dist = target.position().distanceTo(explosionPos);
        if (dist > 12.0) return 0;

        double exposure = getExposure(explosionPos, target);
        double impact = (1.0 - dist / 12.0) * exposure;
        float damage = (float) ((impact * impact + impact) / 2.0 * 7.0 * 12.0 + 1.0);

        damage = applyArmorReduction(damage, target);
        return Math.max(0, damage);
    }

    private double getExposure(Vec3 source, Entity entity) {
        AABB box = entity.getBoundingBox();
        double xStep = 1.0 / ((box.maxX - box.minX) * 2.0 + 1.0);
        double yStep = 1.0 / ((box.maxY - box.minY) * 2.0 + 1.0);
        double zStep = 1.0 / ((box.maxZ - box.minZ) * 2.0 + 1.0);

        if (xStep <= 0 || yStep <= 0 || zStep <= 0) return 0.0;

        int total = 0;
        int hit = 0;

        for (double x = 0.0; x <= 1.0; x += xStep) {
            for (double y = 0.0; y <= 1.0; y += yStep) {
                for (double z = 0.0; z <= 1.0; z += zStep) {
                    double px = box.minX + (box.maxX - box.minX) * x;
                    double py = box.minY + (box.maxY - box.minY) * y;
                    double pz = box.minZ + (box.maxZ - box.minZ) * z;
                    total++;

                    Vec3 point = new Vec3(px, py, pz);
                    if (entity.level().clip(new net.minecraft.world.level.ClipContext(
                            source, point,
                            net.minecraft.world.level.ClipContext.Block.COLLIDER,
                            net.minecraft.world.level.ClipContext.Fluid.NONE,
                            entity)).getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
                        hit++;
                    }
                }
            }
        }
        return total == 0 ? 0.0 : (double) hit / total;
    }

    private float applyArmorReduction(float damage, LivingEntity entity) {
        int armor = entity.getArmorValue();
        float toughness = (float) entity.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS);
        float afterArmor = damage * (1.0f - Math.max(armor / 5.0f, armor - damage / (2.0f + toughness / 4.0f)) / 25.0f);
        return Math.max(afterArmor, 0);
    }

    private int findCrystalSlot(LocalPlayer player) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getItem(i).is(Items.END_CRYSTAL)) return i;
        }
        return -1;
    }
}
