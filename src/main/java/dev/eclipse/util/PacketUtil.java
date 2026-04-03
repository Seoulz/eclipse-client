package dev.eclipse.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

public final class PacketUtil {

    private PacketUtil() {}

    public static void sendNoEvent(Packet<?> packet) {
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener listener = mc.getConnection();
        if (listener == null) {
            return;
        }
        Connection connection = listener.getConnection();
        connection.send(packet);
    }

    public static void sendPosition(double x, double y, double z, boolean onGround) {
        if (Minecraft.getInstance().player == null) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        boolean h = player != null && player.horizontalCollision;
        sendNoEvent(new ServerboundMovePlayerPacket.Pos(x, y, z, onGround, h));
    }

    public static void sendPositionRotation(
            double x, double y, double z, float yaw, float pitch, boolean onGround) {
        if (Minecraft.getInstance().player == null) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        boolean h = player != null && player.horizontalCollision;
        sendNoEvent(new ServerboundMovePlayerPacket.PosRot(x, y, z, yaw, pitch, onGround, h));
    }

    public static void sendRotation(float yaw, float pitch, boolean onGround) {
        if (Minecraft.getInstance().player == null) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        boolean h = player != null && player.horizontalCollision;
        sendNoEvent(new ServerboundMovePlayerPacket.Rot(yaw, pitch, onGround, h));
    }
}
