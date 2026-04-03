package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.RotationUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BowAimbot extends Module {

    private static final double GRAVITY = 0.05;
    private static final double ARROW_SPEED = 3.0;
    private static final double DRAG = 0.99;

    private final BoolSetting targetPlayers = addSetting(new BoolSetting("Target Players", "Aim at players", true));
    private final BoolSetting targetMobs = addSetting(new BoolSetting("Target Mobs", "Aim at hostile mobs", false));

    public BowAimbot() {
        super("BowAimbot", "Predicts arrow trajectory and aims bow", Category.COMBAT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;

        if (!isHoldingBow(player)) return;
        if (!player.isUsingItem()) return;

        LivingEntity target = findTarget(mc, player);
        if (target == null) return;

        int charge = player.getTicksUsingItem();
        float power = getBowPower(charge);
        if (power < 0.1f) return;

        Vec3 eyePos = player.getEyePosition();
        Vec3 targetPos = predictTargetPosition(target, eyePos, power);

        float[] rotations = calculateBowRotations(eyePos, targetPos, power);

        player.setYRot(RotationUtil.applyGCD(rotations[0], player.getYRot()));
        player.setXRot(RotationUtil.applyGCD(Mth.clamp(rotations[1], -90f, 90f), player.getXRot()));
    }

    private boolean isHoldingBow(LocalPlayer player) {
        return player.getMainHandItem().getItem() instanceof BowItem
                || player.getMainHandItem().getItem() instanceof CrossbowItem;
    }

    private float getBowPower(int charge) {
        float power = charge / 20.0f;
        power = (power * power + power * 2.0f) / 3.0f;
        return Math.min(power, 1.0f);
    }

    private Vec3 predictTargetPosition(LivingEntity target, Vec3 source, float power) {
        double velocity = power * ARROW_SPEED;
        double distance = source.distanceTo(target.position().add(0, target.getBbHeight() / 2.0, 0));
        double flightTime = distance / velocity;

        Vec3 motion = target.getDeltaMovement();
        double predX = target.getX() + motion.x * flightTime;
        double predY = target.getY() + target.getBbHeight() / 2.0 + motion.y * flightTime;
        double predZ = target.getZ() + motion.z * flightTime;

        return new Vec3(predX, predY, predZ);
    }

    private float[] calculateBowRotations(Vec3 source, Vec3 target, float power) {
        double dx = target.x - source.x;
        double dy = target.y - source.y;
        double dz = target.z - source.z;

        double horizontalDist = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.atan2(-dx, dz) * (180.0 / Math.PI));

        double velocity = power * ARROW_SPEED;

        double pitchRad = calculatePitch(horizontalDist, dy, velocity);
        float pitch = (float) -(pitchRad * (180.0 / Math.PI));

        return new float[] { yaw, pitch };
    }

    private double calculatePitch(double horizontal, double vertical, double velocity) {
        double v2 = velocity * velocity;
        double v4 = v2 * v2;
        double g = GRAVITY;

        double discriminant = v4 - g * (g * horizontal * horizontal + 2.0 * vertical * v2);
        if (discriminant < 0) {
            return Math.atan2(vertical, horizontal);
        }

        double angle1 = Math.atan((v2 - Math.sqrt(discriminant)) / (g * horizontal));
        return angle1;
    }

    private LivingEntity findTarget(Minecraft mc, LocalPlayer player) {
        double searchRange = 64.0;
        AABB searchBox = player.getBoundingBox().inflate(searchRange);

        LivingEntity best = null;
        double bestDist = searchRange;

        for (Entity entity : mc.level.getEntitiesOfClass(LivingEntity.class, searchBox)) {
            if (entity == player) continue;
            if (!(entity instanceof LivingEntity living)) continue;
            if (!living.isAlive()) continue;

            if (living instanceof Player && !targetPlayers.get()) continue;
            if (living instanceof Monster && !targetMobs.get()) continue;
            if (!(living instanceof Player) && !(living instanceof Monster)) continue;

            double dist = player.distanceTo(living);
            if (dist < bestDist) {
                bestDist = dist;
                best = living;
            }
        }
        return best;
    }
}
