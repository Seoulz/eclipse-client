package dev.eclipse.event.events;

import dev.eclipse.event.Event;
import net.minecraft.network.protocol.Packet;

public final class PacketEvent {

    private PacketEvent() {}

    public static final class Send extends Event {
        public final Packet<?> packet;

        public Send(Packet<?> packet) {
            this.packet = packet;
        }
    }

    public static final class Receive extends Event {
        public final Packet<?> packet;

        public Receive(Packet<?> packet) {
            this.packet = packet;
        }
    }
}
