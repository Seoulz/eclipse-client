package dev.eclipse.module.render;

import dev.eclipse.gui.clickgui.ClickGuiScreen;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.ColorSetting;
import dev.eclipse.setting.EnumSetting;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;

public class ClickGuiModule extends Module {

    public enum Theme { DARK, MIDNIGHT }

    private final EnumSetting<Theme> theme = addSetting(
            new EnumSetting<>("Theme", "GUI color theme", Theme.DARK, Theme.class));
    private final ColorSetting accentColor = addSetting(
            new ColorSetting("Accent", "Primary accent color", new Color(123, 47, 190)));

    public ClickGuiModule() {
        super("ClickGUI", "Opens the module configuration GUI", Category.RENDER, GLFW.GLFW_KEY_RIGHT_SHIFT);
    }

    @Override
    protected void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            mc.setScreen(new ClickGuiScreen());
        }
    }

    @Override
    protected void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof ClickGuiScreen) {
            mc.setScreen(null);
        }
    }

    public Theme getTheme() {
        return theme.get();
    }

    public Color getAccentColor() {
        return accentColor.get();
    }
}
