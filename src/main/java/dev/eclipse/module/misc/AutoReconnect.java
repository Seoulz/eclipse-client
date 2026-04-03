package dev.eclipse.module.misc;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.TimerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.multiplayer.ServerAddress;
import net.minecraft.client.multiplayer.ServerData;

public class AutoReconnect extends Module {

    private final IntSetting delay = addSetting(
            new IntSetting("Delay", "Reconnect delay in ms", 5000, 1000, 30000));

    private final TimerUtil timer = new TimerUtil();
    private ServerData lastServer;

    public AutoReconnect() {
        super("AutoReconnect", "Automatically reconnects after disconnect", Category.MISC, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;

        Minecraft mc = PlayerUtil.mc();

        if (mc.getCurrentServer() != null) {
            lastServer = mc.getCurrentServer();
        }

        if (!(mc.screen instanceof DisconnectedScreen)) {
            timer.reset();
            return;
        }

        if (lastServer == null) return;

        if (timer.hasElapsed(delay.get())) {
            ConnectScreen.startConnecting(
                    mc.screen, mc, ServerAddress.parseString(lastServer.ip), lastServer, false);
            timer.reset();
        }
    }

    @Override
    public String getDisplayInfo() {
        return (delay.get() / 1000) + "s";
    }
}
