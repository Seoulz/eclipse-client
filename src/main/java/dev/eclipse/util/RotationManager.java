package dev.eclipse.util;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public final class RotationManager {

    private static final RotationManager INSTANCE = new RotationManager();

    private static final float SMOOTH_SPEED = 45.0f;
    private static final float REACH_EPSILON = 0.01f;

    private float targetYaw;
    private float targetPitch;
    private float serverYaw;
    private float serverPitch;
    private boolean rotating;
    private int priority;
    private int ticksLeft;
    private Runnable callback;
    private boolean silent;

    private RotationManager() {}

    public static RotationManager getInstance() {
        return INSTANCE;
    }

    public void requestRotation(float yaw, float pitch, int priority, int holdTicks, boolean silent) {
        requestRotation(yaw, pitch, priority, holdTicks, silent, null);
    }

    public void requestRotation(
            float yaw, float pitch, int requestPriority, int holdTicks, boolean silent, Runnable callback) {
        if (requestPriority < this.priority) {
            return;
        }
        this.targetYaw = yaw;
        this.targetPitch = pitch;
        this.priority = requestPriority;
        this.ticksLeft = holdTicks;
        this.silent = silent;
        this.callback = callback;
        this.rotating = true;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player != null) {
            this.serverYaw = player.getYRot();
            this.serverPitch = player.getXRot();
        }
    }

    public void releaseRotation(int releasePriority) {
        if (!rotating || releasePriority != priority) {
            return;
        }
        clearActiveRotation();
    }

    public void update() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }

        if (!rotating) {
            serverYaw = player.getYRot();
            serverPitch = player.getXRot();
            return;
        }

        serverYaw = applyGCD(serverYaw, smoothRotationYaw(serverYaw, targetYaw, SMOOTH_SPEED));
        serverPitch = applyGCDPitch(serverPitch, smoothRotationPitch(serverPitch, targetPitch, SMOOTH_SPEED));

        if (!silent) {
            player.setYRot(serverYaw);
            player.setXRot(serverPitch);
        }

        boolean reached =
                Math.abs(Mth.wrapDegrees(serverYaw - targetYaw)) < REACH_EPSILON
                        && Math.abs(serverPitch - targetPitch) < REACH_EPSILON;
        if (reached && callback != null) {
            Runnable run = callback;
            callback = null;
            run.run();
        }

        if (ticksLeft > 0) {
            ticksLeft--;
            if (ticksLeft == 0) {
                clearActiveRotation();
            }
        }
    }

    public float getServerYaw() {
        return serverYaw;
    }

    public float getServerPitch() {
        return serverPitch;
    }

    public boolean isRotating() {
        return rotating;
    }

    public void reset() {
        clearActiveRotation();
        callback = null;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            serverYaw = mc.player.getYRot();
            serverPitch = mc.player.getXRot();
        } else {
            serverYaw = 0.0f;
            serverPitch = 0.0f;
        }
        targetYaw = serverYaw;
        targetPitch = serverPitch;
    }

    private void clearActiveRotation() {
        rotating = false;
        priority = 0;
        ticksLeft = 0;
        callback = null;
    }

    public static float smoothRotation(float current, float target, float speed) {
        return smoothRotationYaw(current, target, speed);
    }

    private static float smoothRotationYaw(float current, float target, float speed) {
        float delta = Mth.wrapDegrees(target - current);
        if (delta > speed) {
            delta = speed;
        } else if (delta < -speed) {
            delta = -speed;
        }
        return current + delta;
    }

    private static float smoothRotationPitch(float current, float target, float speed) {
        float delta = target - current;
        if (delta > speed) {
            delta = speed;
        } else if (delta < -speed) {
            delta = -speed;
        }
        return current + delta;
    }

    private static float gcdStep() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options == null) {
            return 0.0f;
        }
        float sensitivity = mc.options.sensitivity().get().floatValue();
        float f = sensitivity * 0.6f + 0.2f;
        return f * f * f * 8.0f;
    }

    public static float applyGCD(float current, float target) {
        float gcd = gcdStep();
        if (gcd <= 0.0f) {
            return target;
        }
        float delta = Mth.wrapDegrees(target - current);
        float stepped = Math.round(delta / gcd) * gcd;
        return current + stepped;
    }

    public static float applyGCDPitch(float current, float target) {
        float gcd = gcdStep();
        if (gcd <= 0.0f) {
            return target;
        }
        float delta = target - current;
        float stepped = Math.round(delta / gcd) * gcd;
        return current + stepped;
    }

    public static float[] correctMovement(float forward, float strafe, float clientYaw) {
        RotationManager rm = getInstance();
        float serverYaw = rm.getServerYaw();
        double clientRad = Math.toRadians(clientYaw);
        double serverRad = Math.toRadians(serverYaw);
        double diff = serverRad - clientRad;
        float cos = (float) Math.cos(diff);
        float sin = (float) Math.sin(diff);
        float correctedForward = forward * cos + strafe * sin;
        float correctedStrafe = strafe * cos - forward * sin;
        return new float[] { correctedForward, correctedStrafe };
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) {
            return;
        }
        update();
    }
}
