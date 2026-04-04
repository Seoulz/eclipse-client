package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.PacketEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.PopCounterTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Tracks totem pops from {@link ClientboundEntityEventPacket}. Event id 35 = totem used.
 */
public final class PopCounter extends Module {

    private static final int TOTEM_ENTITY_EVENT_ID = 35;

    private final BoolSetting chat =
            addSetting(new BoolSetting("Chat", "Print pop to chat", true));

    public PopCounter() {
        super("PopCounter", "Counts enemy totem pops", Category.COMBAT, -1);
    }

    @EventHandler
    private void onPacket(PacketEvent.Receive event) {
        if (!(event.packet instanceof ClientboundEntityEventPacket p)) {
            return;
        }
        if (p.getEventId() != TOTEM_ENTITY_EVENT_ID) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity e = p.getEntity(mc.level);
        if (!(e instanceof Player player)) {
            return;
        }
        String name = player.getGameProfile().getName();
        PopCounterTracker.recordPop(name);
        if (chat.get()
                && PlayerUtil.isInGame()
                && mc.gui != null
                && mc.gui.getChat() != null) {
            int n = PopCounterTracker.getPops(name);
            mc.gui.getChat().addMessage(
                    net.minecraft.network.chat.Component.literal(
                            "[Eclipse] " + name + " popped (total " + n + ")"));
        }
    }
}
