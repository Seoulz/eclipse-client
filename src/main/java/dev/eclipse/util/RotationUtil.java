package dev.eclipse.util;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class RotationUtil {

    private RotationUtil() {}

    public static float[] getRotationsTo(Vec3 from, Vec3 to) {
        Vec3 diff = to.subtract(from);
        double dx = diff.x;
        double dy = diff.y;
        double dz = diff.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Mth.atan2(-dx, dz) * (180.0 / Math.PI));
        float pitch = (float) (-(Mth.atan2(dy, horizontal) * (180.0 / Math.PI)));
        return new float[] { yaw, pitch };
    }

    public static float getGCD() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options == null) {
            return 0.0f;
        }
        double sens = mc.options.sensitivity().get();
        double f = sens * 0.6 + 0.2;
        return (float) (f * f * f * 8.0);
    }

    public static float applyGCD(float rotation, float previous) {
        float gcd = getGCD();
        if (gcd <= 0.0f) {
            return rotation;
        }
        float delta = rotation - previous;
        float stepped = Math.round(delta / gcd) * gcd;
        return previous + stepped;
    }
}
