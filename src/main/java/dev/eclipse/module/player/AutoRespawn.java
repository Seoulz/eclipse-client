package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;

public class AutoRespawn extends Module {

    private final IntSetting delay = addSetting(
            new IntSetting("Delay", "Ticks to wait before respawning", 0, 0, 20));

    private int tickCounter;

    public AutoRespawn() {
        super("AutoRespawn", "Automatically respawns after death", Category.PLAYER, -1);
    }

    @Override
    protected void onDisable() {
        tickCounter = 0;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        if (mc.screen instanceof DeathScreen) {
            if (tickCounter >= delay.get()) {
                mc.player.connection.send(new ServerboundClientCommandPacket(
                        ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
                mc.setScreen(null);
                tickCounter = 0;
            } else {
                tickCounter++;
            }
        } else {
            tickCounter = 0;
        }
    }

    @Override
    public String getDisplayInfo() {
        return delay.get() > 0 ? delay.get() + "t" : null;
    }
}
