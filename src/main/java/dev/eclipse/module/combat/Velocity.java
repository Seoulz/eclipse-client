package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.PacketEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.setting.FloatSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public class Velocity extends Module {

    public enum Mode { CANCEL, REDUCE }

    private final FloatSetting horizontal = addSetting(new FloatSetting("Horizontal", "Horizontal velocity multiplier (%)", 0f, 0f, 100f));
    private final FloatSetting vertical = addSetting(new FloatSetting("Vertical", "Vertical velocity multiplier (%)", 0f, 0f, 100f));
    private final EnumSetting<Mode> mode = addSetting(new EnumSetting<>("Mode", "Anti-knockback mode", Mode.CANCEL, Mode.class));

    public Velocity() {
        super("Velocity", "Reduces or cancels knockback", Category.COMBAT, -1);
    }

    @Override
    public String getDisplayInfo() {
        return mode.get().name();
    }

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        if (!PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;

        if (event.packet instanceof ClientboundSetEntityMotionPacket packet) {
            if (packet.getId() != player.getId()) return;

            if (mode.get() == Mode.CANCEL) {
                event.cancel();
            } else {
                event.cancel();

                double hMul = horizontal.get() / 100.0;
                double vMul = vertical.get() / 100.0;

                double vx = (packet.getXa() / 8000.0) * hMul;
                double vy = (packet.getYa() / 8000.0) * vMul;
                double vz = (packet.getZa() / 8000.0) * hMul;

                player.setDeltaMovement(vx, vy, vz);
            }
        }

        if (event.packet instanceof ClientboundExplodePacket packet) {
            if (mode.get() == Mode.CANCEL) {
                event.cancel();
            } else {
                event.cancel();

                double hMul = horizontal.get() / 100.0;
                double vMul = vertical.get() / 100.0;

                packet.getPlayerKnockback().ifPresent(knockback ->
                    player.setDeltaMovement(player.getDeltaMovement().add(
                            knockback.x * hMul,
                            knockback.y * vMul,
                            knockback.z * hMul
                    ))
                );
            }
        }
    }
}
