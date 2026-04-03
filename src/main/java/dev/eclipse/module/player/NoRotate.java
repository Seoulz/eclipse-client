package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.PacketEvent;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;

public class NoRotate extends Module {

    private float savedYaw;
    private float savedPitch;
    private boolean shouldRestore;

    public NoRotate() {
        super("NoRotate", "Prevents server from forcing head rotation", Category.PLAYER, -1);
    }

    @Override
    protected void onDisable() {
        shouldRestore = false;
    }

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        if (!PlayerUtil.isInGame()) return;

        if (event.packet instanceof ClientboundPlayerPositionPacket) {
            savedYaw = PlayerUtil.player().getYRot();
            savedPitch = PlayerUtil.player().getXRot();
            shouldRestore = true;
        }
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.POST) return;
        if (!PlayerUtil.isInGame()) return;

        if (shouldRestore) {
            PlayerUtil.player().setYRot(savedYaw);
            PlayerUtil.player().setXRot(savedPitch);
            PlayerUtil.player().yHeadRot = savedYaw;
            shouldRestore = false;
        }
    }
}
