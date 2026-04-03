package dev.eclipse.gui.clickgui;

import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.ColorSetting;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.setting.FloatSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.setting.KeybindSetting;
import dev.eclipse.setting.Setting;
import dev.eclipse.setting.StringSetting;
import dev.eclipse.util.Animation;
import dev.eclipse.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public class ModuleButton {

    private static final int ROW_HEIGHT = 20;

    private final Module module;
    private boolean expanded;
    private double expandAnimation;
    private final Object expandAnimKey = new Object();
    private double toggleAnimation;
    private final Object toggleAnimKey = new Object();
    private final List<SettingComponent> settingComponents = new ArrayList<>();

    public ModuleButton(Module module) {
        this.module = module;
        this.toggleAnimation = module.isEnabled() ? 1.0 : 0.0;
        for (Setting<?> setting : module.getSettings()) {
            SettingComponent comp = createComponent(setting);
            if (comp != null) {
                settingComponents.add(comp);
            }
        }
    }

    public void render(GuiGraphics g, double bx, double by, double bw, int mouseX, int mouseY, int accent) {
        int x = (int) bx;
        int y = (int) by;
        int w = (int) bw;
        Font font = Minecraft.getInstance().font;

        double toggleTarget = module.isEnabled() ? 1.0 : 0.0;
        toggleAnimation = Animation.animate(toggleAnimKey, toggleAnimation, toggleTarget, 12.0);

        double expandTarget = expanded ? 1.0 : 0.0;
        expandAnimation = Animation.animate(expandAnimKey, expandAnimation, expandTarget, 10.0);

        boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY < y + ROW_HEIGHT;
        g.fill(x + 2, y, x + w - 2, y + ROW_HEIGHT, hovered ? ClickGuiScreen.HOVER : 0x00000000);

        int textColor = ColorUtil.interpolate(ClickGuiScreen.TEXT_DIM, ClickGuiScreen.TEXT_PRIMARY, (float) toggleAnimation);
        g.drawString(font, module.getName(), x + 6, y + 6, textColor);

        int pillW = 22;
        int pillH = 10;
        int pillX = x + w - pillW - 4;
        int pillY = y + (ROW_HEIGHT - pillH) / 2;
        int pillColor = ColorUtil.interpolate(ClickGuiScreen.TOGGLE_OFF, accent, (float) toggleAnimation);
        ClickGuiScreen.drawRoundedRect(g, pillX, pillY, pillW, pillH, 5, pillColor);

        int knobSize = 8;
        int knobX = (int) (pillX + 1 + (pillW - knobSize - 2) * toggleAnimation);
        int knobY = pillY + 1;
        ClickGuiScreen.drawRoundedRect(g, knobX, knobY, knobSize, knobSize, 4, ClickGuiScreen.TOGGLE_KNOB);

        if (expandAnimation > 0.01 && !settingComponents.isEmpty()) {
            double settingsH = getTotalSettingsHeight();
            int visibleH = (int) (settingsH * expandAnimation);
            int settingsTop = y + ROW_HEIGHT;

            g.enableScissor(x, settingsTop, x + w, settingsTop + visibleH);

            g.fill(x + 4, settingsTop, x + w - 4, settingsTop + (int) settingsH, ClickGuiScreen.SETTING_BG);

            double sy = by + ROW_HEIGHT;
            for (SettingComponent comp : settingComponents) {
                if (!comp.getSetting().isVisible()) continue;
                comp.render(g, bx + 4, sy, bw - 8, mouseX, mouseY, accent);
                sy += comp.getHeight();
            }

            g.disableScissor();
        }
    }

    public boolean mouseClicked(double mx, double my, int button, double bx, double by, double bw) {
        for (SettingComponent comp : settingComponents) {
            comp.onClickOutside();
        }

        if (expandAnimation > 0.01) {
            double sy = by + ROW_HEIGHT;
            for (SettingComponent comp : settingComponents) {
                if (!comp.getSetting().isVisible()) continue;
                double ch = comp.getHeight();
                if (my >= sy && my < sy + ch) {
                    return comp.mouseClicked(mx, my, button);
                }
                sy += ch;
            }
        }

        if (mx >= bx && mx <= bx + bw && my >= by && my < by + ROW_HEIGHT) {
            if (button == 0) {
                module.toggle();
                return true;
            }
            if (button == 1) {
                expanded = !expanded;
                return true;
            }
        }
        return false;
    }

    public void mouseReleased(double mx, double my, int button) {
        for (SettingComponent comp : settingComponents) {
            comp.mouseReleased(mx, my, button);
        }
    }

    public boolean mouseDragged(double mx, double my, int button, double bx, double by, double bw) {
        if (expandAnimation > 0.01) {
            double sy = by + ROW_HEIGHT;
            for (SettingComponent comp : settingComponents) {
                if (!comp.getSetting().isVisible()) continue;
                double ch = comp.getHeight();
                if (my >= sy && my < sy + ch) {
                    return comp.mouseDragged(mx, my, button);
                }
                sy += ch;
            }
        }
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        for (SettingComponent comp : settingComponents) {
            if (comp.keyPressed(keyCode, scanCode, modifiers)) return true;
        }
        return false;
    }

    public boolean charTyped(char c, int modifiers) {
        for (SettingComponent comp : settingComponents) {
            if (comp.charTyped(c, modifiers)) return true;
        }
        return false;
    }

    public boolean matchesSearch(String search) {
        if (search == null || search.isEmpty()) return true;
        return module.getName().toLowerCase().contains(search.toLowerCase());
    }

    public double getHeight(String search) {
        if (!matchesSearch(search)) return 0;
        return ROW_HEIGHT + getTotalSettingsHeight() * expandAnimation;
    }

    private double getTotalSettingsHeight() {
        double h = 0;
        for (SettingComponent comp : settingComponents) {
            if (comp.getSetting().isVisible()) {
                h += comp.getHeight();
            }
        }
        return h;
    }

    private static SettingComponent createComponent(Setting<?> setting) {
        if (setting instanceof BoolSetting s) return new BoolSettingComponent(s);
        if (setting instanceof IntSetting s) return new SliderSettingComponent(s);
        if (setting instanceof DoubleSetting s) return new SliderSettingComponent(s);
        if (setting instanceof FloatSetting s) return new SliderSettingComponent(s);
        if (setting instanceof EnumSetting<?> s) return new EnumSettingComponent(s);
        if (setting instanceof ColorSetting s) return new ColorSettingComponent(s);
        if (setting instanceof KeybindSetting s) return new KeybindSettingComponent(s);
        if (setting instanceof StringSetting s) return new StringSettingComponent(s);
        return null;
    }
}
