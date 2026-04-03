package dev.eclipse.gui.clickgui;

import dev.eclipse.setting.ColorSetting;
import dev.eclipse.util.Animation;
import dev.eclipse.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.awt.Color;

public class ColorSettingComponent extends SettingComponent {

    private static final int COLLAPSED_H = 16;
    private static final int SB_HEIGHT = 40;
    private static final int BAR_HEIGHT = 8;
    private static final int GAP = 2;
    private static final double EXPANDED_EXTRA = SB_HEIGHT + GAP + BAR_HEIGHT + GAP + BAR_HEIGHT;

    private final ColorSetting colorSetting;
    private boolean expanded;
    private double expandAnimation;
    private final Object expandAnimKey = new Object();
    private int dragMode;

    public ColorSettingComponent(ColorSetting setting) {
        super(setting);
        this.colorSetting = setting;
    }

    @Override
    protected void draw(GuiGraphics g, int mouseX, int mouseY) {
        int x = (int) renderX;
        int y = (int) renderY;
        int w = (int) renderWidth;
        Font font = Minecraft.getInstance().font;

        double target = expanded ? 1.0 : 0.0;
        expandAnimation = Animation.animate(expandAnimKey, expandAnimation, target, 10.0);

        if (dragMode != 0) {
            updateColorFromMouse(mouseX, mouseY, x, y, w);
        }

        boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + COLLAPSED_H;
        if (hovered) {
            g.fill(x, y, x + w, y + COLLAPSED_H, 0x18FFFFFF);
        }

        g.drawString(font, colorSetting.getName(), x + 2, y + 4, ClickGuiScreen.TEXT_DIM);

        Color c = colorSetting.get();
        int preview = ColorUtil.toARGB(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha());
        g.fill(x + w - 14, y + 3, x + w - 2, y + 13, 0xFF2A2A2E);
        g.fill(x + w - 13, y + 4, x + w - 3, y + 12, preview);

        if (expandAnimation > 0.01) {
            float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);

            int pickerY = y + COLLAPSED_H;
            int clipH = (int) (EXPANDED_EXTRA * expandAnimation);
            g.enableScissor(x, pickerY, x + w, pickerY + clipH);

            drawSBArea(g, x, pickerY, w, SB_HEIGHT, hsb[0]);

            int sbMarkerX = x + (int) (hsb[1] * (w - 1));
            int sbMarkerY = pickerY + (int) ((1.0f - hsb[2]) * (SB_HEIGHT - 1));
            g.fill(sbMarkerX - 2, sbMarkerY - 2, sbMarkerX + 2, sbMarkerY + 2, 0xFFFFFFFF);
            g.fill(sbMarkerX - 1, sbMarkerY - 1, sbMarkerX + 1, sbMarkerY + 1, 0xFF000000);

            int hueY = pickerY + SB_HEIGHT + GAP;
            drawHueBar(g, x, hueY, w, BAR_HEIGHT);
            int hueMarkerX = x + (int) (hsb[0] * (w - 1));
            g.fill(hueMarkerX - 1, hueY, hueMarkerX + 1, hueY + BAR_HEIGHT, 0xFFFFFFFF);

            int alphaY = hueY + BAR_HEIGHT + GAP;
            drawAlphaBar(g, x, alphaY, w, BAR_HEIGHT, c);
            float alphaRatio = c.getAlpha() / 255f;
            int alphaMarkerX = x + (int) (alphaRatio * (w - 1));
            g.fill(alphaMarkerX - 1, alphaY, alphaMarkerX + 1, alphaY + BAR_HEIGHT, 0xFFFFFFFF);

            g.disableScissor();
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = (int) renderX;
        int y = (int) renderY;
        int w = (int) renderWidth;

        if (mx >= x && mx <= x + w && my >= y && my <= y + COLLAPSED_H) {
            if (button == 1) {
                expanded = !expanded;
                return true;
            }
        }

        if (expanded && expandAnimation > 0.5) {
            int pickerY = y + COLLAPSED_H;
            int sbBottom = pickerY + SB_HEIGHT;
            int hueY = sbBottom + GAP;
            int hueBottom = hueY + BAR_HEIGHT;
            int alphaY = hueBottom + GAP;
            int alphaBottom = alphaY + BAR_HEIGHT;

            if (mx >= x && mx <= x + w) {
                if (my >= pickerY && my < sbBottom) {
                    dragMode = 1;
                    updateColorFromMouse(mx, my, x, y, w);
                    return true;
                }
                if (my >= hueY && my < hueBottom) {
                    dragMode = 2;
                    updateColorFromMouse(mx, my, x, y, w);
                    return true;
                }
                if (my >= alphaY && my < alphaBottom) {
                    dragMode = 3;
                    updateColorFromMouse(mx, my, x, y, w);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void mouseReleased(double mx, double my, int button) {
        dragMode = 0;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button) {
        if (dragMode != 0) {
            updateColorFromMouse(mx, my, (int) renderX, (int) renderY, (int) renderWidth);
            return true;
        }
        return false;
    }

    @Override
    public double getHeight() {
        return COLLAPSED_H + EXPANDED_EXTRA * expandAnimation;
    }

    private void updateColorFromMouse(double mx, double my, int x, int y, int w) {
        Color c = colorSetting.get();
        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
        int alpha = c.getAlpha();
        float ratio = (float) Math.max(0, Math.min(1, (mx - x) / (double) w));

        int pickerY = y + COLLAPSED_H;

        if (dragMode == 1) {
            hsb[1] = ratio;
            hsb[2] = 1.0f - (float) Math.max(0, Math.min(1, (my - pickerY) / (double) SB_HEIGHT));
        } else if (dragMode == 2) {
            hsb[0] = ratio;
        } else if (dragMode == 3) {
            alpha = (int) (ratio * 255);
        }

        int rgb = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
        colorSetting.set(new Color((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, alpha));
    }

    private void drawSBArea(GuiGraphics g, int x, int y, int w, int h, float hue) {
        int step = 3;
        for (int sx = 0; sx < w; sx += step) {
            for (int sy = 0; sy < h; sy += step) {
                float sat = (float) sx / w;
                float bri = 1.0f - (float) sy / h;
                int rgb = Color.HSBtoRGB(hue, sat, bri);
                int color = 0xFF000000 | (rgb & 0x00FFFFFF);
                g.fill(x + sx, y + sy, Math.min(x + sx + step, x + w), Math.min(y + sy + step, y + h), color);
            }
        }
    }

    private void drawHueBar(GuiGraphics g, int x, int y, int w, int h) {
        int segments = Math.max(1, w / 4);
        float segW = (float) w / segments;
        for (int i = 0; i < segments; i++) {
            float hue = (float) i / segments;
            int rgb = Color.HSBtoRGB(hue, 1.0f, 1.0f);
            int color = 0xFF000000 | (rgb & 0x00FFFFFF);
            g.fill(x + (int) (i * segW), y, x + (int) ((i + 1) * segW), y + h, color);
        }
    }

    private void drawAlphaBar(GuiGraphics g, int x, int y, int w, int h, Color c) {
        int step = 4;
        for (int i = 0; i < w; i += step) {
            float ratio = (float) i / w;
            int alpha = (int) (ratio * 255);
            int color = ColorUtil.toARGB(c.getRed(), c.getGreen(), c.getBlue(), alpha);
            boolean light = ((i / step) % 2 == 0);
            g.fill(x + i, y, Math.min(x + i + step, x + w), y + h, light ? 0xFF3A3A3A : 0xFF2A2A2A);
            g.fill(x + i, y, Math.min(x + i + step, x + w), y + h, color);
        }
    }
}
