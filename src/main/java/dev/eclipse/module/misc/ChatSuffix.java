package dev.eclipse.module.misc;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.PacketEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.StringSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.network.protocol.game.ServerboundChatPacket;

public class ChatSuffix extends Module {

    private final StringSetting suffix = addSetting(
            new StringSetting("Suffix", "Text to append to messages", " | Eclipse"));

    private boolean sending;

    public ChatSuffix() {
        super("ChatSuffix", "Appends suffix to chat messages", Category.MISC, -1);
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (sending) return;
        if (!PlayerUtil.isInGame()) return;

        if (event.packet instanceof ServerboundChatPacket pkt) {
            String message = pkt.message();
            if (!message.endsWith(suffix.get())) {
                event.cancel();
                sending = true;
                PlayerUtil.mc().getConnection().sendChat(message + suffix.get());
                sending = false;
            }
        }
    }
}
