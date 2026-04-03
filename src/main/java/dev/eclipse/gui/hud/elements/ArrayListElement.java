package dev.eclipse.gui.hud.elements;

import dev.eclipse.gui.hud.HUDElement;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.module.ModuleManager;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.util.Animation;
import dev.eclipse.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ArrayListElement extends HUDElement {

    public enum ColorMode {
        RAINBOW,
        CATEGORY,
        STATIC
    }

    private static final int ACCENT = 0xFF8B5CF6;
    private static final int LINE_HEIGHT = 12;

    private final EnumSetting<ColorMode> colorMode = new EnumSetting<>(
            "Color Mode", "ArrayList color mode", ColorMode.RAINBOW, ColorMode.class
    );

    private final Map<String, Double> slideAnimations = new HashMap<>();

    public ArrayListElement() {
        super("ArrayList", 10000, 2);
    }

    @Override
    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        int screenWidth = mc.getWindow().getGuiScaledWidth();

        List<Module> modules = new ArrayList<>(ModuleManager.getInstance().getModules());

        for (Module module : modules) {
            String key = module.getName();
            double current = slideAnimations.getOrDefault(key, 0.0);
            double target = module.isEnabled() ? 1.0 : 0.0;
            double animated = Animation.animate(key, current, target, 8.0);
            slideAnimations.put(key, animated);
        }

        modules.sort((a, b) -> {
            String at = formatEntry(a);
            String bt = formatEntry(b);
            return Integer.compare(mc.font.width(bt), mc.font.width(at));
        });

        int maxWidth = 0;
        int visibleCount = 0;
        for (Module module : modules) {
            double slide = slideAnimations.getOrDefault(module.getName(), 0.0);
            if (slide < 0.01) continue;
            int textWidth = mc.font.width(formatEntry(module));
            maxWidth = Math.max(maxWidth, textWidth + 4);
            visibleCount++;
        }

        this.width = Math.max(maxWidth, 1);
        this.height = visibleCount * LINE_HEIGHT;

        if (getX() + width > screenWidth) {
            setX(screenWidth - width);
        }

        double rightEdge = getX() + width;
        int index = 0;
        int drawIndex = 0;

        for (Module module : modules) {
            double slide = slideAnimations.getOrDefault(module.getName(), 0.0);
            if (slide < 0.01) continue;

            String text = formatEntry(module);
            int textWidth = mc.font.width(text);
            int entryWidth = textWidth + 4;

            int drawX = (int) (rightEdge - entryWidth * slide);
            int drawY = (int) getY() + drawIndex * LINE_HEIGHT;

            graphics.fill(drawX, drawY, (int) rightEdge, drawY + LINE_HEIGHT, 0x90000000);

            int color = getColor(index, module.getCategory());
            graphics.drawString(mc.font, text, drawX + 2, drawY + 2, color);

            drawIndex++;
            index++;
        }
    }

    private String formatEntry(Module module) {
        String info = module.getDisplayInfo();
        if (info != null && !info.isEmpty()) {
            return module.getName() + " \u00A77" + info;
        }
        return module.getName();
    }

    private int getColor(int index, Category category) {
        return switch (colorMode.get()) {
            case RAINBOW -> ColorUtil.rainbow(index * 30, 0.7f, 1.0f);
            case CATEGORY -> getCategoryColor(category);
            case STATIC -> ACCENT;
        };
    }

    private int getCategoryColor(Category category) {
        return switch (category) {
            case COMBAT -> 0xFFFF4444;
            case MOVEMENT -> 0xFF4488FF;
            case RENDER -> 0xFF44FF44;
            case PLAYER -> 0xFFFFFF44;
            case WORLD -> 0xFF44FFFF;
            case MISC -> 0xFFAAAAAA;
        };
    }

    public EnumSetting<ColorMode> getColorModeSetting() {
        return colorMode;
    }
}
