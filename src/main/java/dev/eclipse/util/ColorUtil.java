package dev.eclipse.util;

import java.awt.Color;

public final class ColorUtil {

    private ColorUtil() {}

    public static int rainbow(int offset, float saturation, float brightness) {
        float hue = ((System.currentTimeMillis() / 10L + offset) % 360L) / 360f;
        int rgb = Color.HSBtoRGB(hue, saturation, brightness);
        return 0xFF000000 | (rgb & 0x00FFFFFF);
    }

    public static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    public static int interpolate(int color1, int color2, float factor) {
        factor = Math.max(0f, Math.min(1f, factor));
        int a1 = getAlpha(color1);
        int r1 = getRed(color1);
        int g1 = getGreen(color1);
        int b1 = getBlue(color1);
        int a2 = getAlpha(color2);
        int r2 = getRed(color2);
        int g2 = getGreen(color2);
        int b2 = getBlue(color2);
        int a = Math.round(a1 + (a2 - a1) * factor);
        int r = Math.round(r1 + (r2 - r1) * factor);
        int g = Math.round(g1 + (g2 - g1) * factor);
        int b = Math.round(b1 + (b2 - b1) * factor);
        return toARGB(r, g, b, a);
    }

    public static int toARGB(int r, int g, int b, int a) {
        return ((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    public static int getRed(int color) {
        return (color >> 16) & 0xFF;
    }

    public static int getGreen(int color) {
        return (color >> 8) & 0xFF;
    }

    public static int getBlue(int color) {
        return color & 0xFF;
    }

    public static int getAlpha(int color) {
        return (color >> 24) & 0xFF;
    }
}
