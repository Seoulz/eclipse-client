package dev.eclipse.module.render;

import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.ColorSetting;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;

import java.awt.Color;

public final class Chams extends Module {

    private final BoolSetting players = addSetting(
            new BoolSetting("Players", "Apply chams to players", true));
    private final BoolSetting mobs = addSetting(
            new BoolSetting("Mobs", "Apply chams to hostile mobs", false));
    private final ColorSetting color = addSetting(
            new ColorSetting("Color", "Chams overlay color", new Color(0, 255, 255)));
    private final BoolSetting throughWalls = addSetting(
            new BoolSetting("ThroughWalls", "Render entities through walls", true));

    public Chams() {
        super("Chams", "Colored entity rendering through walls", Category.RENDER, -1);
    }

    public boolean shouldApply(Entity entity) {
        if (!isEnabled()) return false;
        if (entity instanceof Player && players.get()) return true;
        return entity instanceof Monster && mobs.get();
    }

    public boolean shouldRenderThroughWalls() {
        return isEnabled() && throughWalls.get();
    }

    public Color getChamsColor() {
        return color.get();
    }

    public float getRed() {
        return color.getRed() / 255f;
    }

    public float getGreen() {
        return color.getGreen() / 255f;
    }

    public float getBlue() {
        return color.getBlue() / 255f;
    }
}
