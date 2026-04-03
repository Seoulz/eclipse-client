package dev.eclipse.gui.hud.elements;

import dev.eclipse.gui.hud.HUDElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;

public class SpeedElement extends HUDElement {

    public SpeedElement() {
        super("Speed", 4, 48);
    }

    @Override
    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        double dx = player.getX() - player.xOld;
        double dz = player.getZ() - player.zOld;
        double speed = Math.sqrt(dx * dx + dz * dz) * 20.0;

        String text = String.format("Speed: %.1f b/s", speed);
        int x = (int) getX();
        int y = (int) getY();

        graphics.drawString(mc.font, text, x, y, 0xFFFFFFFF);

        this.width = mc.font.width(text);
        this.height = mc.font.lineHeight;
    }
}
