package dev.eclipse.gui.clickgui;

import dev.eclipse.setting.Setting;
import net.minecraft.client.gui.GuiGraphics;

public abstract class SettingComponent {

    protected final Setting<?> setting;
    protected double renderX, renderY, renderWidth;
    protected int renderAccent;

    protected SettingComponent(Setting<?> setting) {
        this.setting = setting;
    }

    public Setting<?> getSetting() {
        return setting;
    }

    public void render(GuiGraphics g, double x, double y, double width, int mouseX, int mouseY, int accentColor) {
        this.renderX = x;
        this.renderY = y;
        this.renderWidth = width;
        this.renderAccent = accentColor;
        draw(g, mouseX, mouseY);
    }

    protected abstract void draw(GuiGraphics g, int mouseX, int mouseY);

    public abstract boolean mouseClicked(double mouseX, double mouseY, int button);

    public void mouseReleased(double mouseX, double mouseY, int button) {}

    public boolean mouseDragged(double mouseX, double mouseY, int button) {
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    public boolean charTyped(char c, int modifiers) {
        return false;
    }

    public void onClickOutside() {}

    public abstract double getHeight();

    protected boolean isInBounds(double mx, double my) {
        return mx >= renderX && mx <= renderX + renderWidth
                && my >= renderY && my <= renderY + getHeight();
    }
}
