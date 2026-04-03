package dev.eclipse.module.render;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.Render3DEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.ColorSetting;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.awt.Color;

public final class ESP extends Module {

    public enum Mode { BOX, OUTLINE_2D }

    private final EnumSetting<Mode> mode = addSetting(
            new EnumSetting<>("Mode", "Rendering style", Mode.BOX, Mode.class));
    private final BoolSetting players = addSetting(
            new BoolSetting("Players", "Highlight players", true));
    private final BoolSetting mobs = addSetting(
            new BoolSetting("Mobs", "Highlight hostile mobs", true));
    private final BoolSetting animals = addSetting(
            new BoolSetting("Animals", "Highlight passive animals", false));
    private final ColorSetting color = addSetting(
            new ColorSetting("Color", "ESP color", new Color(255, 0, 0)));

    public ESP() {
        super("ESP", "Highlights entities through walls", Category.RENDER, -1);
    }

    @EventHandler
    public void onRender3D(Render3DEvent event) {
        if (!PlayerUtil.isInGame()) return;
        Minecraft mc = PlayerUtil.mc();

        event.matrices.pushPose();

        int rgb = color.get().getRGB();

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity == mc.player) continue;
            if (!shouldRender(entity)) continue;

            Vec3 pos = RenderUtil.getInterpolatedPos(entity, event.tickDelta);
            Vec3 cur = entity.position();
            AABB box = entity.getBoundingBox().move(
                    pos.x - cur.x, pos.y - cur.y, pos.z - cur.z);

            switch (mode.get()) {
                case BOX -> RenderUtil.drawBox(event.matrices, box, rgb, 0.8f);
                case OUTLINE_2D -> {
                    RenderUtil.drawBox(event.matrices, box, rgb, 1.0f);
                    RenderUtil.drawFilledBox(event.matrices, box, rgb, 0.15f);
                }
            }
        }

        event.matrices.popPose();
    }

    private boolean shouldRender(Entity entity) {
        if (entity instanceof Player && players.get()) return true;
        if (entity instanceof Monster && mobs.get()) return true;
        return entity instanceof Animal && animals.get();
    }

    @Override
    public String getDisplayInfo() {
        return mode.get().name();
    }
}
