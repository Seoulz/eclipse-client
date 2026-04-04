package dev.eclipse.gui.hud.elements;

import dev.eclipse.gui.hud.HUDElement;
import dev.eclipse.util.PopCounterTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.Map;

public class PopCounterElement extends HUDElement {

    public PopCounterElement() {
        super("TotemPops", 4, 200);
    }

    @Override
    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        Map<String, Integer> pops = PopCounterTracker.snapshot();
        if (pops.isEmpty()) {
            width = 0;
            height = 0;
            return;
        }

        int x = (int) getX();
        int y = (int) getY();
        int line = 0;
        int maxW = 0;
        graphics.drawString(mc.font, "Totem pops:", x, y, 0xFFFF6666);
        line++;
        maxW = mc.font.width("Totem pops:");

        for (Map.Entry<String, Integer> e : pops.entrySet()) {
            if (e.getValue() <= 0) {
                continue;
            }
            String row = e.getKey() + ": " + e.getValue();
            graphics.drawString(mc.font, row, x, y + line * (mc.font.lineHeight + 1), 0xFFFFFFFF);
            maxW = Math.max(maxW, mc.font.width(row));
            line++;
        }

        width = maxW;
        height = line * (mc.font.lineHeight + 1);
    }
}
