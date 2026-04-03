package dev.eclipse.module.render;

import dev.eclipse.gui.hud.HUDEditorScreen;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class HUDEditorModule extends Module {

    public HUDEditorModule() {
        super("HUDEditor", "Opens the HUD element editor", Category.RENDER, GLFW.GLFW_KEY_GRAVE_ACCENT);
    }

    @Override
    protected void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            mc.setScreen(new HUDEditorScreen());
        }
    }

    @Override
    protected void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof HUDEditorScreen) {
            mc.setScreen(null);
        }
    }
}
