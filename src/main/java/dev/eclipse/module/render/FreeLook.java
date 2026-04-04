package dev.eclipse.module.render;

import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.KeybindSetting;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class FreeLook extends Module {

    private static FreeLook INSTANCE;

    private final KeybindSetting holdKey =
            addSetting(new KeybindSetting("Hold Key", "Hold for freelook (default: left alt)"));
    private static float yawExtra;
    private static float pitchExtra;

    public FreeLook() {
        super("FreeLook", "Look around without turning your player (hold key)", Category.RENDER, -1);
        INSTANCE = this;
        holdKey.set(GLFW.GLFW_KEY_LEFT_ALT);
    }

    public static boolean shouldConsumeMouse() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.isHoldKeyDown();
    }

    public static void addMouseDelta(float yaw, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        float sens = mc.options.sensitivity().get().floatValue();
        float scale = (sens * 0.6f + 0.2f) * 0.15f;
        yawExtra += yaw * scale;
        pitchExtra += pitch * scale;
        pitchExtra = net.minecraft.util.Mth.clamp(pitchExtra, -90f, 90f);
    }

    public static float getYawExtra() {
        return yawExtra;
    }

    public static float getPitchExtra() {
        return pitchExtra;
    }

    public static void resetOffsets() {
        yawExtra = 0;
        pitchExtra = 0;
    }

    private boolean isHoldKeyDown() {
        if (holdKey.isUnbound()) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.getWindow() == null) {
            return false;
        }
        return GLFW.glfwGetKey(mc.getWindow().getWindow(), holdKey.get()) == GLFW.GLFW_PRESS;
    }

    @Override
    protected void onDisable() {
        resetOffsets();
    }
}
