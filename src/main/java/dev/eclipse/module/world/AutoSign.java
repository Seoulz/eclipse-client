package dev.eclipse.module.world;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.PacketEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.StringSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;

public class AutoSign extends Module {

    private final StringSetting line1 = addSetting(new StringSetting("Line 1", "First line", ""));
    private final StringSetting line2 = addSetting(new StringSetting("Line 2", "Second line", ""));
    private final StringSetting line3 = addSetting(new StringSetting("Line 3", "Third line", ""));
    private final StringSetting line4 = addSetting(new StringSetting("Line 4", "Fourth line", ""));

    public AutoSign() {
        super("AutoSign", "Automatically fills in signs", Category.WORLD, -1);
    }

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        if (!PlayerUtil.isInGame()) return;

        if (event.packet instanceof ClientboundOpenSignEditorPacket pkt) {
            BlockPos pos = pkt.getPos();
            boolean front = pkt.isFrontText();
            PlayerUtil.mc().getConnection().send(new ServerboundSignUpdatePacket(
                    pos, front, line1.get(), line2.get(), line3.get(), line4.get()));
            event.cancel();
        }
    }
}
