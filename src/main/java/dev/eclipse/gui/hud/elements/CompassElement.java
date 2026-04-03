package dev.eclipse.gui.hud.elements;

import dev.eclipse.gui.hud.HUDElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;

public class CompassElement extends HUDElement {

    private static final String[] DIRECTIONS = {
            "S", "SW", "W", "NW", "N", "NE", "E", "SE"
    };

    public CompassElement() {
        super("Compass", 4, 60);
    }

    @Override
    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        float yaw = player.getYRot() % 360;
        if (yaw < 0) yaw += 360;

        int dirIndex = (int) ((yaw + 22.5) / 45.0) % 8;
        String direction = DIRECTIONS[dirIndex];
        String text = String.format("%s (%.0f\u00B0)", direction, yaw);

        int x = (int) getX();
        int y = (int) getY();

        graphics.drawString(mc.font, text, x, y, 0xFFFFFFFF);

        this.width = mc.font.width(text);
        this.height = mc.font.lineHeight;
    }
}
