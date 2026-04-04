package dev.eclipse.module.render;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.Render2DEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.ColorSetting;
import dev.eclipse.util.ColorUtil;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.awt.Color;

public final class Hitmarkers extends Module {

    private static Hitmarkers INSTANCE;
    private static volatile long showUntilMs;

    private final ColorSetting color =
            addSetting(new ColorSetting("Color", "Marker color", new Color(255, 255, 255)));

    public Hitmarkers() {
        super("Hitmarkers", "Brief crosshair flash when you attack", Category.RENDER, -1);
        INSTANCE = this;
    }

    public static void trigger() {
        if (INSTANCE != null && INSTANCE.isEnabled()) {
            showUntilMs = System.currentTimeMillis() + 220;
        }
    }

    @EventHandler
    private void onRender2D(Render2DEvent event) {
        if (!PlayerUtil.isInGame()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now > showUntilMs) {
            return;
        }

        GuiGraphics g = event.drawContext;
        Minecraft mc = Minecraft.getInstance();
        int cx = mc.getWindow().getGuiScaledWidth() / 2;
        int cy = mc.getWindow().getGuiScaledHeight() / 2;
        int c = color.get().getRGB();
        int r = ColorUtil.getRed(c);
        int gg = ColorUtil.getGreen(c);
        int b = ColorUtil.getBlue(c);
        int argb = 0xC0_000000 | (r << 16) | (gg << 8) | b;

        int s = 5;
        g.fill(cx - s, cy, cx + s, cy + 1, argb);
        g.fill(cx, cy - s, cx + 1, cy + s, argb);
    }
}
