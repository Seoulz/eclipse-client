package dev.eclipse.module.combat;

import dev.eclipse.EclipseClient;
import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.RotationUtil;
import dev.eclipse.util.TimerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class KillAura extends Module {

    public enum Mode { SINGLE, SWITCH, MULTI }
    public enum RotMode { SILENT, SMOOTH, NONE }
    public enum Priority { DISTANCE, HEALTH, ANGLE }

    private final DoubleSetting range = addSetting(new DoubleSetting("Range", "Attack range", 4.0, 3.0, 6.0));
    private final IntSetting cps = addSetting(new IntSetting("CPS", "Clicks per second", 12, 1, 20));
    private final EnumSetting<Mode> mode = addSetting(new EnumSetting<>("Mode", "Targeting mode", Mode.SINGLE, Mode.class));
    private final EnumSetting<RotMode> rotationMode = addSetting(new EnumSetting<>("Rotation Mode", "Rotation style", RotMode.SILENT, RotMode.class));
    private final EnumSetting<Priority> targetPriority = addSetting(new EnumSetting<>("Target Priority", "How to sort targets", Priority.DISTANCE, Priority.class));
    private final BoolSetting players = addSetting(new BoolSetting("Players", "Target players", true));
    private final BoolSetting mobs = addSetting(new BoolSetting("Mobs", "Target hostile mobs", true));
    private final BoolSetting animals = addSetting(new BoolSetting("Animals", "Target animals", false));
    private final BoolSetting weaponOnly = addSetting(new BoolSetting("Weapon Only", "Only attack while holding a weapon", false));

    private final TimerUtil attackTimer = new TimerUtil();
    private int switchIndex;

    public KillAura() {
        super("KillAura", "Automatically attacks nearby entities", Category.COMBAT, -1);
    }

    @Override
    public String getDisplayInfo() {
        return mode.get().name();
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;

        if (weaponOnly.get()
                && !(player.getMainHandItem().getItem() instanceof SwordItem)
                && !(player.getMainHandItem().getItem() instanceof AxeItem)) {
            return;
        }

        List<LivingEntity> targets = findTargets(mc, player);
        if (targets.isEmpty()) return;

        long delay = 1000L / cps.get();
        if (!attackTimer.hasElapsed(delay)) return;

        switch (mode.get()) {
            case SINGLE -> {
                attack(mc, player, targets.get(0));
            }
            case SWITCH -> {
                if (switchIndex >= targets.size()) switchIndex = 0;
                attack(mc, player, targets.get(switchIndex++));
            }
            case MULTI -> {
                if (switchIndex >= targets.size()) switchIndex = 0;
                attack(mc, player, targets.get(switchIndex++));
            }
        }
        attackTimer.reset();
    }

    private List<LivingEntity> findTargets(Minecraft mc, LocalPlayer player) {
        double r = range.get();
        AABB searchBox = player.getBoundingBox().inflate(r);
        List<LivingEntity> result = new ArrayList<>();

        for (Entity entity : mc.level.getEntitiesOfClass(LivingEntity.class, searchBox)) {
            if (entity == player) continue;
            if (!(entity instanceof LivingEntity living)) continue;
            if (!living.isAlive() || living.isDeadOrDying()) continue;
            if (player.distanceTo(living) > r) continue;

            if (living instanceof Player && !players.get()) continue;
            if (living instanceof Monster && !mobs.get()) continue;
            if (living instanceof Animal && !animals.get()) continue;
            if (!(living instanceof Player) && !(living instanceof Monster) && !(living instanceof Animal)) {
                if (!mobs.get()) continue;
            }

            result.add(living);
        }

        Vec3 eyePos = player.getEyePosition();
        float playerYaw = player.getYRot();
        float playerPitch = player.getXRot();

        result.sort(getComparator(player, eyePos, playerYaw, playerPitch));
        return result;
    }

    private Comparator<LivingEntity> getComparator(LocalPlayer player, Vec3 eyePos, float yaw, float pitch) {
        return switch (targetPriority.get()) {
            case DISTANCE -> Comparator.comparingDouble(player::distanceTo);
            case HEALTH -> Comparator.comparingDouble(LivingEntity::getHealth);
            case ANGLE -> Comparator.comparingDouble(e -> {
                float[] rotations = RotationUtil.getRotationsTo(eyePos, e.getEyePosition());
                float dYaw = Mth.wrapDegrees(rotations[0] - yaw);
                float dPitch = Mth.wrapDegrees(rotations[1] - pitch);
                return Math.sqrt(dYaw * dYaw + dPitch * dPitch);
            });
        };
    }

    private void attack(Minecraft mc, LocalPlayer player, LivingEntity target) {
        if (rotationMode.get() != RotMode.NONE) {
            float[] rotations = RotationUtil.getRotationsTo(player.getEyePosition(), target.getBoundingBox().getCenter());

            if (rotationMode.get() == RotMode.SMOOTH) {
                float speed = 0.5f;
                float yaw = player.getYRot() + Mth.wrapDegrees(rotations[0] - player.getYRot()) * speed;
                float pitch = player.getXRot() + Mth.wrapDegrees(rotations[1] - player.getXRot()) * speed;
                player.setYRot(RotationUtil.applyGCD(yaw, player.getYRot()));
                player.setXRot(RotationUtil.applyGCD(pitch, player.getXRot()));
            } else if (rotationMode.get() == RotMode.SILENT) {
                float yaw = RotationUtil.applyGCD(rotations[0], player.getYRot());
                float pitch = RotationUtil.applyGCD(rotations[1], player.getXRot());
                EclipseClient.getInstance().getRotationManager().requestRotation(yaw, pitch, 5, 1, true);
            }
        }

        mc.gameMode.attack(player, target);
        player.swing(InteractionHand.MAIN_HAND);
    }
}
