package dev.eclipse.module.misc;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.PacketEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class PacketLogger extends Module {

    private final BoolSetting logSend = addSetting(
            new BoolSetting("Log Send", "Log outgoing packets", true));
    private final BoolSetting logReceive = addSetting(
            new BoolSetting("Log Receive", "Log incoming packets", true));

    public PacketLogger() {
        super("PacketLogger", "Logs packet information", Category.MISC, -1);
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (!logSend.get()) return;
        if (!PlayerUtil.isInGame()) return;

        String name = event.packet.getClass().getSimpleName();
        PlayerUtil.player().displayClientMessage(
                Component.literal("[SEND] ").withStyle(ChatFormatting.GREEN)
                        .append(Component.literal(name).withStyle(ChatFormatting.WHITE)),
                false);
    }

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        if (!logReceive.get()) return;
        if (!PlayerUtil.isInGame()) return;

        String name = event.packet.getClass().getSimpleName();
        PlayerUtil.player().displayClientMessage(
                Component.literal("[RECV] ").withStyle(ChatFormatting.AQUA)
                        .append(Component.literal(name).withStyle(ChatFormatting.WHITE)),
                false);
    }
}
