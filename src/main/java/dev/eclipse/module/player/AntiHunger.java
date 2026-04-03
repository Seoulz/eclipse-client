package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.PacketEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;

public class AntiHunger extends Module {

    public AntiHunger() {
        super("AntiHunger", "Reduces server-side hunger drain", Category.PLAYER, -1);
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (!PlayerUtil.isInGame()) return;

        if (event.packet instanceof ServerboundPlayerCommandPacket pkt) {
            if (pkt.getAction() == ServerboundPlayerCommandPacket.Action.START_SPRINTING) {
                if (!PlayerUtil.player().isSprinting()) {
                    event.cancel();
                }
            }
        }
    }
}
