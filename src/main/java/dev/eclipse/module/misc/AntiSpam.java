package dev.eclipse.module.misc;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.PacketEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.IntSetting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;

public final class AntiSpam extends Module {

    private final IntSetting windowMs =
            addSetting(new IntSetting("Window MS", "Duplicate window", 3000, 500, 15000));

    private String lastText = "";
    private long lastTime;

    public AntiSpam() {
        super("AntiSpam", "Blocks duplicate chat messages", Category.MISC, -1);
    }

    @EventHandler
    private void onPacket(PacketEvent.Receive event) {
        if (!(event.packet instanceof ClientboundSystemChatPacket p)) {
            return;
        }
        Component c = p.content();
        String text = c.getString();
        long now = System.currentTimeMillis();
        if (text.equals(lastText) && now - lastTime < windowMs.get()) {
            event.cancel();
            return;
        }
        lastText = text;
        lastTime = now;
    }
}
