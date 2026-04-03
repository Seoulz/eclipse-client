package dev.eclipse.gui.hud.elements;

import dev.eclipse.gui.hud.HUDElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;

public class ServerInfoElement extends HUDElement {

    public ServerInfoElement() {
        super("ServerInfo", 4, 72);
    }

    @Override
    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        ServerData serverData = mc.getCurrentServer();
        if (serverData == null) {
            this.width = 0;
            this.height = 0;
            return;
        }

        int x = (int) getX();
        int y = (int) getY();
        int lineHeight = mc.font.lineHeight + 2;
        int maxWidth = 0;

        String ipText = "IP: " + serverData.ip;
        graphics.drawString(mc.font, ipText, x, y, 0xFFFFFFFF);
        maxWidth = Math.max(maxWidth, mc.font.width(ipText));

        int ping = 0;
        ClientPacketListener connection = mc.getConnection();
        if (connection != null && mc.player != null) {
            PlayerInfo info = connection.getPlayerInfo(mc.player.getUUID());
            if (info != null) {
                ping = info.getLatency();
            }
        }

        int pingColor;
        if (ping < 50) pingColor = 0xFF55FF55;
        else if (ping <= 150) pingColor = 0xFFFFFF55;
        else pingColor = 0xFFFF5555;

        String pingText = "Ping: " + ping + "ms";
        graphics.drawString(mc.font, pingText, x, y + lineHeight, pingColor);
        maxWidth = Math.max(maxWidth, mc.font.width(pingText));

        int playerCount = 0;
        if (connection != null) {
            playerCount = connection.getOnlinePlayers().size();
        }
        String playersText = "Players: " + playerCount;
        graphics.drawString(mc.font, playersText, x, y + lineHeight * 2, 0xFFFFFFFF);
        maxWidth = Math.max(maxWidth, mc.font.width(playersText));

        this.width = maxWidth;
        this.height = lineHeight * 3;
    }
}
