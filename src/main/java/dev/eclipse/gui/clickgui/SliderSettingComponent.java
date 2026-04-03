package dev.eclipse.gui.clickgui;

import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.setting.FloatSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.setting.Setting;
import dev.eclipse.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public class SliderSettingComponent extends SettingComponent {

    private boolean dragging;

    public SliderSettingComponent(Setting<?> setting) {
        super(setting);
    }

    @Override
    protected void draw(GuiGraphics g, int mouseX, int mouseY) {
        int x = (int) renderX;
        int y = (int) renderY;
        int w = (int) renderWidth;
        Font font = Minecraft.getInstance().font;

        if (dragging) {
            updateValueFromMouse(mouseX);
        }

        boolean hovered = isInBounds(mouseX, mouseY);
        if (hovered) {
            g.fill(x, y, x + w, y + 24, 0x18FFFFFF);
        }

        g.drawString(font, setting.getName(), x + 2, y + 2, ClickGuiScreen.TEXT_DIM);

        String valStr = formatValue();
        int valW = font.width(valStr);
        g.drawString(font, valStr, x + w - valW - 2, y + 2, ClickGuiScreen.TEXT_PRIMARY);

        int trackX = x + 2;
        int trackY = y + 15;
        int trackW = w - 4;
        int trackH = 4;
        double ratio = getValueRatio();

        ClickGuiScreen.drawRoundedRect(g, trackX, trackY, trackW, trackH, 2, ClickGuiScreen.TOGGLE_OFF);

        int filledW = Math.max(2, (int) (trackW * ratio));
        ClickGuiScreen.drawRoundedRect(g, trackX, trackY, filledW, trackH, 2, renderAccent);

        int handleSize = 6;
        int handleX = trackX + (int) (trackW * ratio) - handleSize / 2;
        int handleY = trackY - 1;
        ClickGuiScreen.drawRoundedRect(g, handleX, handleY, handleSize, handleSize, 3, ClickGuiScreen.TOGGLE_KNOB);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && isInBounds(mx, my)) {
            dragging = true;
            updateValueFromMouse(mx);
            return true;
        }
        return false;
    }

    @Override
    public void mouseReleased(double mx, double my, int button) {
        dragging = false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button) {
        if (dragging) {
            updateValueFromMouse(mx);
            return true;
        }
        return false;
    }

    @Override
    public double getHeight() {
        return 24;
    }

    private void updateValueFromMouse(double mx) {
        double trackX = renderX + 2;
        double trackW = renderWidth - 4;
        double ratio = Math.max(0, Math.min(1, (mx - trackX) / trackW));
        double min = getMin();
        double max = getMax();
        double val = min + (max - min) * ratio;
        setNumericValue(val);
    }

    private double getValueRatio() {
        double min = getMin();
        double max = getMax();
        if (max <= min) return 0;
        return (getNumericValue() - min) / (max - min);
    }

    private double getMin() {
        if (setting instanceof IntSetting s) return s.getMin();
        if (setting instanceof DoubleSetting s) return s.getMin();
        if (setting instanceof FloatSetting s) return s.getMin();
        return 0;
    }

    private double getMax() {
        if (setting instanceof IntSetting s) return s.getMax();
        if (setting instanceof DoubleSetting s) return s.getMax();
        if (setting instanceof FloatSetting s) return s.getMax();
        return 1;
    }

    private double getNumericValue() {
        if (setting instanceof IntSetting s) return s.get();
        if (setting instanceof DoubleSetting s) return s.get();
        if (setting instanceof FloatSetting s) return s.get();
        return 0;
    }

    private void setNumericValue(double val) {
        if (setting instanceof IntSetting s) s.set((int) Math.round(val));
        else if (setting instanceof DoubleSetting s) s.set(val);
        else if (setting instanceof FloatSetting s) s.set((float) val);
    }

    private String formatValue() {
        if (setting instanceof IntSetting) return String.valueOf((int) getNumericValue());
        return String.format("%.2f", getNumericValue());
    }
}
