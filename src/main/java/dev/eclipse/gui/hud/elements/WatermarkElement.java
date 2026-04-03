package dev.eclipse.gui.hud.elements;

import dev.eclipse.gui.hud.HUDElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class WatermarkElement extends HUDElement {

    private static final String TEXT = "Eclipse v1.0";
    private static final int ACCENT = 0xFF8B5CF6;

    public WatermarkElement() {
        super("Watermark", 4, 4);
    }

    @Override
    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        int textWidth = mc.font.width(TEXT);
        this.width = textWidth + 4;
        this.height = mc.font.lineHeight + 4;

        int x = (int) getX();
        int y = (int) getY();

        graphics.fill(x, y, x + (int) width, y + (int) height, 0x80000000);
        graphics.drawString(mc.font, TEXT, x + 2, y + 2, 0xFFFFFFFF);
        graphics.fill(x, y + (int) height - 1, x + (int) width, y + (int) height, ACCENT);
    }
}
