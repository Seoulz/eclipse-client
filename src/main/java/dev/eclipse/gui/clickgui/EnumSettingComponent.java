package dev.eclipse.gui.clickgui;

import dev.eclipse.setting.EnumSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public class EnumSettingComponent extends SettingComponent {

    private final EnumSetting<?> enumSetting;

    public EnumSettingComponent(EnumSetting<?> setting) {
        super(setting);
        this.enumSetting = setting;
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

        g.drawString(font, enumSetting.getName(), x + 2, y + 4, ClickGuiScreen.TEXT_DIM);

        String val = enumSetting.get().name();
        int valW = font.width(val);
        g.drawString(font, val, x + w - valW - 2, y + 4, renderAccent);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (!isInBounds(mx, my)) return false;
        if (button == 0) {
            cycle(1);
            return true;
        }
        if (button == 1) {
            cycle(-1);
            return true;
        }
        return false;
    }

    @Override
    public double getHeight() {
        return 16;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void cycle(int direction) {
        EnumSetting es = enumSetting;
        Enum<?>[] values = es.getValues();
        int current = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i] == es.get()) {
                current = i;
                break;
            }
        }
        int next = (current + direction + values.length) % values.length;
        es.set(values[next]);
    }
}
