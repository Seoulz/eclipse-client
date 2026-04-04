package dev.eclipse.gui.hud.elements;

import dev.eclipse.gui.hud.HUDElement;
import dev.eclipse.module.misc.PingSpoof;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;

public class PingElement extends HUDElement {

    public PingElement() {
        super("Ping", 4, 160);
    }

    @Override
    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            width = height = 0;
            return;
        }
        ClientPacketListener c = mc.getConnection();
        int ping = 0;
        if (c != null) {
            PlayerInfo info = c.getPlayerInfo(mc.player.getUUID());
            if (info != null) {
                ping = info.getLatency();
            }
        }
        ping = Math.max(0, ping + PingSpoof.displayOffsetMs());

        int color;
        if (ping < 50) {
            color = 0xFF55FF55;
        } else if (ping <= 150) {
            color = 0xFFFFFF55;
        } else {
            color = 0xFFFF5555;
        }

        String text = "Ping: " + ping + "ms";
        int x = (int) getX();
        int y = (int) getY();
        graphics.drawString(mc.font, text, x, y, color);
        width = mc.font.width(text);
        height = mc.font.lineHeight;
    }
}
