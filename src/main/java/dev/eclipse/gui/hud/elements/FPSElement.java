package dev.eclipse.gui.hud.elements;

import dev.eclipse.gui.hud.HUDElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class FPSElement extends HUDElement {

    public FPSElement() {
        super("FPS", 4, 24);
    }

    @Override
    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        int fps = mc.getFps();

        int color;
        if (fps > 60) color = 0xFF55FF55;
        else if (fps >= 30) color = 0xFFFFFF55;
        else color = 0xFFFF5555;

        String text = "FPS: " + fps;
        int x = (int) getX();
        int y = (int) getY();

        graphics.drawString(mc.font, text, x, y, color);

        this.width = mc.font.width(text);
        this.height = mc.font.lineHeight;
    }
}
