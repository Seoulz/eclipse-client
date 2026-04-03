package dev.eclipse.module.render;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.PacketEvent;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;

public final class TimeChanger extends Module {

    private final IntSetting time = addSetting(
            new IntSetting("Time", "World time override (0=midnight, 6000=noon, 18000=midnight)", 6000, 0, 24000));

    public TimeChanger() {
        super("TimeChanger", "Overrides the visual world time", Category.RENDER, -1);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.POST || !PlayerUtil.isInGame()) return;
        Minecraft mc = PlayerUtil.mc();
        mc.level.setDayTime(time.get());
    }

    @EventHandler
    public void onPacketReceive(PacketEvent.Receive event) {
        if (event.packet instanceof ClientboundSetTimePacket) {
            event.cancel();
        }
    }

    @Override
    public String getDisplayInfo() {
        return String.valueOf(time.get());
    }
}
