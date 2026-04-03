package dev.eclipse.module.render;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.PacketEvent;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.phys.Vec3;

public final class FreeCam extends Module {

    private final DoubleSetting speed = addSetting(
            new DoubleSetting("Speed", "Camera movement speed", 1.0, 0.5, 5.0));

    private Vec3 savedPos;
    private float savedYaw, savedPitch;
    private Vec3 cameraPos;
    private float cameraYaw, cameraPitch;

    public FreeCam() {
        super("FreeCam", "Detach camera from player", Category.RENDER, -1);
    }

    @Override
    protected void onEnable() {
        if (!PlayerUtil.isInGame()) {
            toggle();
            return;
        }
        Minecraft mc = PlayerUtil.mc();
        savedPos = mc.player.position();
        savedYaw = mc.player.getYRot();
        savedPitch = mc.player.getXRot();
        cameraPos = savedPos;
        cameraYaw = savedYaw;
        cameraPitch = savedPitch;
    }

    @Override
    protected void onDisable() {
        if (!PlayerUtil.isInGame() || savedPos == null) return;
        Minecraft mc = PlayerUtil.mc();
        mc.player.setPos(savedPos.x, savedPos.y, savedPos.z);
        mc.player.setYRot(savedYaw);
        mc.player.setXRot(savedPitch);
        savedPos = null;
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) return;
        Minecraft mc = PlayerUtil.mc();

        cameraYaw = mc.player.getYRot();
        cameraPitch = mc.player.getXRot();

        double forward = 0, strafe = 0, vertical = 0;
        if (mc.options.keyUp.isDown()) forward++;
        if (mc.options.keyDown.isDown()) forward--;
        if (mc.options.keyLeft.isDown()) strafe++;
        if (mc.options.keyRight.isDown()) strafe--;
        if (mc.options.keyJump.isDown()) vertical++;
        if (mc.options.keyShift.isDown()) vertical--;

        double s = speed.get();
        double yawRad = Math.toRadians(cameraYaw);

        double dx = (-Math.sin(yawRad) * forward + Math.cos(yawRad) * strafe) * s;
        double dy = vertical * s;
        double dz = (Math.cos(yawRad) * forward + Math.sin(yawRad) * strafe) * s;

        cameraPos = cameraPos.add(dx, dy, dz);

        mc.player.setPos(cameraPos.x, cameraPos.y, cameraPos.z);
        mc.player.setDeltaMovement(Vec3.ZERO);
        mc.player.setOnGround(false);
    }

    @EventHandler
    public void onPacketSend(PacketEvent.Send event) {
        if (event.packet instanceof ServerboundMovePlayerPacket) {
            event.cancel();
        }
    }

    public Vec3 getCameraPos() {
        return cameraPos;
    }

    @Override
    public String getDisplayInfo() {
        return String.format("%.1f", speed.get());
    }
}
