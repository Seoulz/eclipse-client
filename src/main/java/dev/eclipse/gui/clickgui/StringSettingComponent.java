package dev.eclipse.gui.clickgui;

import dev.eclipse.setting.StringSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public class StringSettingComponent extends SettingComponent {

    private final StringSetting stringSetting;
    private boolean focused;
    private int cursorTick;

    public StringSettingComponent(StringSetting setting) {
        super(setting);
        this.stringSetting = setting;
    }

    @Override
    protected void draw(GuiGraphics g, int mouseX, int mouseY) {
        int x = (int) renderX;
        int y = (int) renderY;
        int w = (int) renderWidth;
        Font font = Minecraft.getInstance().font;

        boolean hovered = isInBounds(mouseX, mouseY);
        if (hovered) {
            g.fill(x, y, x + w, y + 16, 0x18FFFFFF);
        }

        g.drawString(font, stringSetting.getName(), x + 2, y + 4, ClickGuiScreen.TEXT_DIM);

        int fieldX = x + w / 2;
        int fieldW = w / 2 - 2;
        g.fill(fieldX, y + 2, fieldX + fieldW, y + 14, focused ? 0xFF1E1E22 : 0xFF131316);

        if (focused) {
            g.fill(fieldX, y + 2, fieldX + fieldW, y + 3, renderAccent);
            g.fill(fieldX, y + 13, fieldX + fieldW, y + 14, renderAccent);
            g.fill(fieldX, y + 2, fieldX + 1, y + 14, renderAccent);
            g.fill(fieldX + fieldW - 1, y + 2, fieldX + fieldW, y + 14, renderAccent);
        }

        String text = stringSetting.get();
        String display = text;
        int maxTextW = fieldW - 4;
        if (font.width(display) > maxTextW) {
            while (font.width(display + "...") > maxTextW && display.length() > 1) {
                display = display.substring(1);
            }
            display = "..." + display;
        }

        g.drawString(font, display, fieldX + 2, y + 4, ClickGuiScreen.TEXT_PRIMARY);

        if (focused) {
            cursorTick++;
            if (cursorTick / 10 % 2 == 0) {
                int cursorX = fieldX + 2 + font.width(display);
                g.fill(cursorX, y + 3, cursorX + 1, y + 13, ClickGuiScreen.TEXT_PRIMARY);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (isInBounds(mx, my) && button == 0) {
            focused = true;
            cursorTick = 0;
            return true;
        }
        focused = false;
        return false;
    }

    @Override
    public void onClickOutside() {
        focused = false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!focused) return false;
        if (keyCode == 259) { // BACKSPACE
            String current = stringSetting.get();
            if (!current.isEmpty()) {
                stringSetting.set(current.substring(0, current.length() - 1));
            }
            return true;
        }
        if (keyCode == 256) { // ESCAPE
            focused = false;
            return true;
        }
        return false;
    }

    @Override
    public boolean charTyped(char c, int modifiers) {
        if (!focused) return false;
        if (c >= 32) {
            stringSetting.set(stringSetting.get() + c);
            return true;
        }
        return false;
    }

    @Override
    public double getHeight() {
        return 16;
    }
}
