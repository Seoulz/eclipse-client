package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.PacketEvent;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;

import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;

public class FakeLag extends Module {

    private final IntSetting delay = addSetting(
            new IntSetting("Delay", "Packet delay in milliseconds", 500, 100, 2000));

    private final CopyOnWriteArrayList<TimestampedPacket> packetQueue = new CopyOnWriteArrayList<>();

    public FakeLag() {
        super("FakeLag", "Delays outgoing packets", Category.PLAYER, -1);
    }

    @Override
    protected void onDisable() {
        flush();
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (!PlayerUtil.isInGame()) return;

        packetQueue.add(new TimestampedPacket(event.packet, System.currentTimeMillis()));
        event.cancel();
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;
        if (PlayerUtil.mc().getConnection() == null) return;

        long now = System.currentTimeMillis();
        Connection connection = PlayerUtil.mc().getConnection().getConnection();

        Iterator<TimestampedPacket> it = packetQueue.iterator();
        while (it.hasNext()) {
            TimestampedPacket entry = it.next();
            if (now - entry.timestamp >= delay.get()) {
                connection.send(entry.packet);
                it.remove();
            }
        }
    }

    private void flush() {
        if (PlayerUtil.isInGame() && PlayerUtil.mc().getConnection() != null) {
            Connection connection = PlayerUtil.mc().getConnection().getConnection();
            for (TimestampedPacket entry : packetQueue) {
                connection.send(entry.packet);
            }
        }
        packetQueue.clear();
    }

    @Override
    public String getDisplayInfo() {
        return delay.get() + "ms";
    }

    private record TimestampedPacket(Packet<?> packet, long timestamp) {}
}
