package dev.eclipse.gui.clickgui;

import dev.eclipse.setting.BoolSetting;
import dev.eclipse.util.Animation;
import dev.eclipse.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public class BoolSettingComponent extends SettingComponent {

    private final BoolSetting boolSetting;
    private double toggleAnimation;
    private final Object animKey = new Object();

    public BoolSettingComponent(BoolSetting setting) {
        super(setting);
        this.boolSetting = setting;
        this.toggleAnimation = setting.get() ? 1.0 : 0.0;
    }

    @Override
    protected void draw(GuiGraphics g, int mouseX, int mouseY) {
        int x = (int) renderX;
        int y = (int) renderY;
        int w = (int) renderWidth;
        Font font = Minecraft.getInstance().font;

        double target = boolSetting.get() ? 1.0 : 0.0;
        toggleAnimation = Animation.animate(animKey, toggleAnimation, target, 12.0);

        boolean hovered = isInBounds(mouseX, mouseY);
        if (hovered) {
            g.fill(x, y, x + w, y + 16, 0x18FFFFFF);
        }

        g.drawString(font, boolSetting.getName(), x + 2, y + 4, ClickGuiScreen.TEXT_DIM);

        int pillW = 20;
        int pillH = 10;
        int pillX = x + w - pillW - 2;
        int pillY = y + 3;
        int pillColor = ColorUtil.interpolate(ClickGuiScreen.TOGGLE_OFF, renderAccent, (float) toggleAnimation);
        ClickGuiScreen.drawRoundedRect(g, pillX, pillY, pillW, pillH, 5, pillColor);

        int knobSize = 8;
        int knobX = (int) (pillX + 1 + (pillW - knobSize - 2) * toggleAnimation);
        int knobY = pillY + 1;
        ClickGuiScreen.drawRoundedRect(g, knobX, knobY, knobSize, knobSize, 4, ClickGuiScreen.TOGGLE_KNOB);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (isInBounds(mx, my) && button == 0) {
            boolSetting.set(!boolSetting.get());
            return true;
        }
        return false;
    }

    @Override
    public double getHeight() {
        return 16;
    }
}
