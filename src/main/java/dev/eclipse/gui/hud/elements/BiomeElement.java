package dev.eclipse.gui.hud.elements;

import dev.eclipse.gui.hud.HUDElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class BiomeElement extends HUDElement {

    public BiomeElement() {
        super("Biome", 4, 180);
    }

    @Override
    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            width = height = 0;
            return;
        }
        var holder = mc.level.getBiome(mc.player.blockPosition());
        String name = holder.unwrapKey().map(k -> k.location().toString()).orElse("unknown");
        int x = (int) getX();
        int y = (int) getY();
        graphics.drawString(mc.font, "Biome: " + name, x, y, 0xFF88CCFF);
        width = mc.font.width("Biome: " + name);
        height = mc.font.lineHeight;
    }
}
