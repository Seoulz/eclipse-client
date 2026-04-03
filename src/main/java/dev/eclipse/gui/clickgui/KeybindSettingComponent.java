package dev.eclipse.gui.clickgui;

import dev.eclipse.setting.KeybindSetting;
import dev.eclipse.util.Animation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

public class KeybindSettingComponent extends SettingComponent {

    private final KeybindSetting keybindSetting;
    private boolean listening;
    private double pulseAnimation;
    private final Object pulseAnimKey = new Object();

    public KeybindSettingComponent(KeybindSetting setting) {
        super(setting);
        this.keybindSetting = setting;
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

        if (listening) {
            double pulseTarget = (System.currentTimeMillis() / 500 % 2 == 0) ? 1.0 : 0.4;
            pulseAnimation = Animation.animate(pulseAnimKey, pulseAnimation, pulseTarget, 8.0);
            int borderAlpha = (int) (pulseAnimation * 180);
            int borderColor = (renderAccent & 0x00FFFFFF) | ((borderAlpha & 0xFF) << 24);
            g.fill(x, y, x + w, y + 1, borderColor);
            g.fill(x, y + 15, x + w, y + 16, borderColor);
            g.fill(x, y, x + 1, y + 16, borderColor);
            g.fill(x + w - 1, y, x + w, y + 16, borderColor);
        }

        g.drawString(font, keybindSetting.getName(), x + 2, y + 4, ClickGuiScreen.TEXT_DIM);

        String keyName = listening ? "..." : getKeyDisplayName();
        int nameW = font.width(keyName);
        int nameColor = listening ? renderAccent : ClickGuiScreen.TEXT_PRIMARY;
        g.drawString(font, keyName, x + w - nameW - 2, y + 4, nameColor);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (isInBounds(mx, my) && button == 0) {
            listening = true;
            return true;
        }
        listening = false;
        return false;
    }

    @Override
    public void onClickOutside() {
        listening = false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!listening) return false;
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            listening = false;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            keybindSetting.set(-1);
            listening = false;
            return true;
        }
        keybindSetting.set(keyCode);
        listening = false;
        return true;
    }

    @Override
    public double getHeight() {
        return 16;
    }

    private String getKeyDisplayName() {
        int key = keybindSetting.get();
        if (key == -1) return "None";
        String name = GLFW.glfwGetKeyName(key, 0);
        if (name != null) return name.toUpperCase();
        return switch (key) {
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "LSHIFT";
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RSHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "LCTRL";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "RCTRL";
            case GLFW.GLFW_KEY_LEFT_ALT -> "LALT";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "RALT";
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            case GLFW.GLFW_KEY_ENTER -> "ENTER";
            case GLFW.GLFW_KEY_TAB -> "TAB";
            case GLFW.GLFW_KEY_CAPS_LOCK -> "CAPS";
            case GLFW.GLFW_KEY_INSERT -> "INS";
            case GLFW.GLFW_KEY_HOME -> "HOME";
            case GLFW.GLFW_KEY_END -> "END";
            case GLFW.GLFW_KEY_PAGE_UP -> "PGUP";
            case GLFW.GLFW_KEY_PAGE_DOWN -> "PGDN";
            case GLFW.GLFW_KEY_UP -> "UP";
            case GLFW.GLFW_KEY_DOWN -> "DOWN";
            case GLFW.GLFW_KEY_LEFT -> "LEFT";
            case GLFW.GLFW_KEY_RIGHT -> "RIGHT";
            default -> "KEY" + key;
        };
    }
}
