package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.FloatSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.RotationUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AimAssist extends Module {

    private final FloatSetting speed = addSetting(new FloatSetting("Speed", "Rotation speed (1-100)", 50f, 1f, 100f));
    private final FloatSetting fov = addSetting(new FloatSetting("FOV", "Field of view check", 90f, 30f, 360f));
    private final BoolSetting targetPlayers = addSetting(new BoolSetting("Target Players", "Aim at players", true));
    private final BoolSetting targetMobs = addSetting(new BoolSetting("Target Mobs", "Aim at hostile mobs", false));

    public AimAssist() {
        super("AimAssist", "Smoothly rotates toward the nearest target", Category.COMBAT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;

        LivingEntity target = findTarget(mc, player);
        if (target == null) return;

        Vec3 eyePos = player.getEyePosition();
        Vec3 targetPos = target.getBoundingBox().getCenter();
        float[] desired = RotationUtil.getRotationsTo(eyePos, targetPos);

        float factor = speed.get() / 100f;
        float deltaYaw = Mth.wrapDegrees(desired[0] - player.getYRot()) * factor;
        float deltaPitch = Mth.wrapDegrees(desired[1] - player.getXRot()) * factor;

        float newYaw = player.getYRot() + deltaYaw;
        float newPitch = Mth.clamp(player.getXRot() + deltaPitch, -90f, 90f);

        newYaw = RotationUtil.applyGCD(newYaw, player.getYRot());
        newPitch = RotationUtil.applyGCD(newPitch, player.getXRot());

        player.setYRot(newYaw);
        player.setXRot(newPitch);
    }

    private LivingEntity findTarget(Minecraft mc, LocalPlayer player) {
        double searchRange = 64.0;
        AABB searchBox = player.getBoundingBox().inflate(searchRange);
        Vec3 eyePos = player.getEyePosition();
        float playerYaw = player.getYRot();
        float playerPitch = player.getXRot();
        float halfFov = fov.get() / 2f;

        LivingEntity best = null;
        double bestDist = searchRange;

        for (Entity entity : mc.level.getEntitiesOfClass(LivingEntity.class, searchBox)) {
            if (entity == player) continue;
            if (!(entity instanceof LivingEntity living)) continue;
            if (!living.isAlive()) continue;

            if (living instanceof Player && !targetPlayers.get()) continue;
            if (living instanceof Monster && !targetMobs.get()) continue;
            if (!(living instanceof Player) && !(living instanceof Monster)) continue;

            float[] rotations = RotationUtil.getRotationsTo(eyePos, living.getBoundingBox().getCenter());
            float dYaw = Math.abs(Mth.wrapDegrees(rotations[0] - playerYaw));
            float dPitch = Math.abs(Mth.wrapDegrees(rotations[1] - playerPitch));
            double angleDist = Math.sqrt(dYaw * dYaw + dPitch * dPitch);

            if (angleDist > halfFov) continue;

            double dist = player.distanceTo(living);
            if (dist < bestDist) {
                bestDist = dist;
                best = living;
            }
        }
        return best;
    }
}
