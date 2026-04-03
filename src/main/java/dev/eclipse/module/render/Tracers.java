package dev.eclipse.module.render;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.Render3DEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.awt.Color;

public final class Tracers extends Module {

    private final BoolSetting players = addSetting(
            new BoolSetting("Players", "Draw tracers to players", true));
    private final BoolSetting mobs = addSetting(
            new BoolSetting("Mobs", "Draw tracers to hostile mobs", false));
    private final DoubleSetting range = addSetting(
            new DoubleSetting("Range", "Maximum tracer distance", 256.0, 16.0, 512.0));

    public Tracers() {
        super("Tracers", "Draws lines to entities from crosshair", Category.RENDER, -1);
    }

    @EventHandler
    public void onRender3D(Render3DEvent event) {
        if (!PlayerUtil.isInGame()) return;
        Minecraft mc = PlayerUtil.mc();
        Vec3 cam = event.camera.getPosition();
        double maxRange = range.get() * range.get();

        event.matrices.pushPose();

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity == mc.player) continue;
            if (!shouldTrace(entity)) continue;

            Vec3 entityPos = RenderUtil.getInterpolatedPos(entity, event.tickDelta)
                    .add(0, entity.getBbHeight() / 2.0, 0);

            if (cam.distanceToSqr(entityPos) > maxRange) continue;

            int color = getColorForEntity(entity);
            RenderUtil.drawLine(event.matrices, cam, entityPos, color, 1.0f);
        }

        event.matrices.popPose();
    }

    private boolean shouldTrace(Entity entity) {
        if (entity instanceof Player && players.get()) return true;
        return entity instanceof Monster && mobs.get();
    }

    private int getColorForEntity(Entity entity) {
        if (entity instanceof Player) return new Color(255, 50, 50).getRGB();
        if (entity instanceof Monster) return new Color(255, 165, 0).getRGB();
        if (entity instanceof Animal) return new Color(0, 255, 0).getRGB();
        return Color.WHITE.getRGB();
    }
}
