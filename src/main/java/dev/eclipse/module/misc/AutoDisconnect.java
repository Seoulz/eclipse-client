package dev.eclipse.module.misc;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class AutoDisconnect extends Module {

    private final DoubleSetting health = addSetting(
            new DoubleSetting("Health", "Health threshold to disconnect", 4.0, 0.0, 20.0));

    public AutoDisconnect() {
        super("AutoDisconnect", "Disconnects when health is low", Category.MISC, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        if (PlayerUtil.player().getHealth() <= health.get()) {
            Minecraft mc = PlayerUtil.mc();
            if (mc.getConnection() != null) {
                mc.getConnection().getConnection().disconnect(
                        Component.literal("AutoDisconnect: Health dropped below " + health.get()));
            }
            toggle();
        }
    }

    @Override
    public String getDisplayInfo() {
        return String.format("%.1f HP", health.get());
    }
}
