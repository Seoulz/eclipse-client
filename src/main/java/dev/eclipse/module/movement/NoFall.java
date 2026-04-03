package dev.eclipse.module.movement;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.MotionEvent;
import dev.eclipse.event.events.PacketEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

public final class NoFall extends Module {

    public enum NoFallMode { PACKET, CANCEL }

    private final EnumSetting<NoFallMode> mode = addSetting(
            new EnumSetting<>("Mode", "No-fall method", NoFallMode.PACKET, NoFallMode.class));

    public NoFall() {
        super("NoFall", "Prevents fall damage", Category.MOVEMENT, -1);
    }

    @EventHandler
    private void onMotion(MotionEvent event) {
        if (event.stage != MotionEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        LocalPlayer player = PlayerUtil.player();
        if (mode.get() == NoFallMode.PACKET && player.fallDistance > 2.0f) {
            event.setOnGround(true);
        }
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (mode.get() != NoFallMode.CANCEL) return;
        if (!PlayerUtil.isInGame()) return;

        LocalPlayer player = PlayerUtil.player();
        if (player.fallDistance > 2.0f && event.packet instanceof ServerboundMovePlayerPacket) {
            event.cancel();
            player.connection.send(new ServerboundMovePlayerPacket.PosRot(
                    player.getX(), player.getY(), player.getZ(),
                    player.getYRot(), player.getXRot(), true
            ));
        }
    }

    @Override
    public String getDisplayInfo() {
        return mode.get().name();
    }
}
