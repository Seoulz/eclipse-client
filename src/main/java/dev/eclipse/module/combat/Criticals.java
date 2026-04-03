package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.PacketEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

public class Criticals extends Module {

    public enum Mode { PACKET, MINI_JUMP }

    private final EnumSetting<Mode> mode = addSetting(new EnumSetting<>("Mode", "Criticals method", Mode.PACKET, Mode.class));

    public Criticals() {
        super("Criticals", "Ensures attacks are critical hits", Category.COMBAT, -1);
    }

    @Override
    public String getDisplayInfo() {
        return mode.get().name();
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (!PlayerUtil.isInGame()) return;
        if (!(event.packet instanceof ServerboundInteractPacket interactPacket)) return;

        boolean[] isAttack = {false};
        interactPacket.dispatch(new ServerboundInteractPacket.Handler() {
            @Override
            public void onAttack() {
                isAttack[0] = true;
            }

            @Override
            public void onInteraction(InteractionHand hand) {
            }

            @Override
            public void onInteraction(InteractionHand hand, Vec3 location) {
            }
        });
        if (!isAttack[0]) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;

        if (!player.onGround()) return;
        if (player.isInWater() || player.isInLava()) return;
        if (player.onClimbable()) return;
        if (player.isFallFlying()) return;
        if (player.getVehicle() != null) return;

        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();

        switch (mode.get()) {
            case PACKET -> {
                player.connection.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.0625, z, false));
                player.connection.send(new ServerboundMovePlayerPacket.Pos(x, y, z, false));
                player.connection.send(new ServerboundMovePlayerPacket.Pos(x, y + 1.1e-5, z, false));
                player.connection.send(new ServerboundMovePlayerPacket.Pos(x, y, z, false));
            }
            case MINI_JUMP -> {
                player.setDeltaMovement(player.getDeltaMovement().add(0, 0.1, 0));
                player.hurtMarked = true;
            }
        }
    }
}
