package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.PacketEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;

import java.util.ArrayList;
import java.util.List;

public class Blink extends Module {

    private final List<Packet<?>> packetQueue = new ArrayList<>();

    public Blink() {
        super("Blink", "Queues outgoing packets then sends all at once", Category.PLAYER, -1);
    }

    @Override
    protected void onDisable() {
        if (PlayerUtil.isInGame() && PlayerUtil.mc().getConnection() != null) {
            Connection connection = PlayerUtil.mc().getConnection().getConnection();
            for (Packet<?> packet : packetQueue) {
                connection.send(packet);
            }
        }
        packetQueue.clear();
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (!PlayerUtil.isInGame()) return;

        packetQueue.add(event.packet);
        event.cancel();
    }

    @Override
    public String getDisplayInfo() {
        return String.valueOf(packetQueue.size());
    }
}
