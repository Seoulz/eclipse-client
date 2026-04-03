package dev.eclipse.gui.hud.elements;

import com.google.gson.JsonObject;
import dev.eclipse.gui.hud.HUDElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.Level;

public class CoordinatesElement extends HUDElement {

    private boolean positionInitialized;

    public CoordinatesElement() {
        super("Coordinates", 4, 10000);
    }

    @Override
    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        int screenHeight = mc.getWindow().getGuiScaledHeight();
        if (!positionInitialized) {
            setY(screenHeight - 36);
            positionInitialized = true;
        }

        double px = player.getX();
        double py = player.getY();
        double pz = player.getZ();
        int lineHeight = mc.font.lineHeight + 2;

        String line1 = String.format("X: %.1f  Y: %.1f  Z: %.1f", px, py, pz);
        String line2 = null;

        boolean inOverworld = player.level().dimension() == Level.OVERWORLD;
        boolean inNether = player.level().dimension() == Level.NETHER;

        if (inOverworld) {
            line2 = String.format("Nether: %.1f, %.1f", px / 8.0, pz / 8.0);
        } else if (inNether) {
            line2 = String.format("Overworld: %.1f, %.1f", px * 8.0, pz * 8.0);
        }

        int x = (int) getX();
        int y = (int) getY();

        graphics.drawString(mc.font, line1, x, y, 0xFFFFFFFF);
        this.width = mc.font.width(line1);
        this.height = lineHeight;

        if (line2 != null) {
            graphics.drawString(mc.font, line2, x, y + lineHeight, 0xFFAAAAAA);
            this.width = Math.max(this.width, mc.font.width(line2));
            this.height += lineHeight;
        }
    }

    @Override
    public void fromJson(JsonObject obj) {
        super.fromJson(obj);
        positionInitialized = true;
    }
}
