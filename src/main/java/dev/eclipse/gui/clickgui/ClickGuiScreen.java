package dev.eclipse.gui.clickgui;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.eclipse.config.ConfigManager;
import dev.eclipse.module.Category;
import dev.eclipse.util.Animation;
import dev.eclipse.util.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ClickGuiScreen extends Screen {

    public static final int BG_OVERLAY = 0xC00D0D0F;
    public static final int PANEL_BG = 0xFF151518;
    public static final int PANEL_HEADER = 0xFF1A1A1E;
    public static final int HOVER = 0xFF1E1E22;
    public static final int ACCENT_PURPLE = 0xFF7B2FBE;
    public static final int ACCENT_BLUE = 0xFF2F8CBE;
    public static final int TEXT_PRIMARY = 0xFFE0E0E0;
    public static final int TEXT_DIM = 0xFF808080;
    public static final int SETTING_BG = 0xFF131316;
    public static final int TOGGLE_OFF = 0xFF3A3A40;
    public static final int TOGGLE_KNOB = 0xFFD0D0D0;

    private final List<CategoryPanel> panels = new ArrayList<>();
    private double openProgress;
    private final Object openAnimKey = new Object();
    private String searchString = "";

    public ClickGuiScreen() {
        super(Component.literal("Eclipse ClickGUI"));
    }

    @Override
    protected void init() {
        if (panels.isEmpty()) {
            Category[] categories = Category.values();
            int pw = 120;
            int gap = 8;
            int totalW = categories.length * pw + (categories.length - 1) * gap;
            int sx = (width - totalW) / 2;
            int sy = 40;
            for (int i = 0; i < categories.length; i++) {
                panels.add(new CategoryPanel(categories[i], sx + i * (pw + gap), sy));
            }
            loadPanelPositions();
        }
        openProgress = 0;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        openProgress = Animation.animate(openAnimKey, openProgress, 1.0, 12.0);

        int bgAlpha = (int) (192 * Math.min(1.0, openProgress));
        g.fill(0, 0, width, height, ColorUtil.withAlpha(0x0D0D0F, bgAlpha));

        float scale = (float) (0.92 + 0.08 * Animation.ease(openProgress, Animation.EaseType.EASE_OUT_CUBIC));
        g.pose().pushPose();
        g.pose().translate(width / 2.0, height / 2.0, 0);
        g.pose().scale(scale, scale, 1.0f);
        g.pose().translate(-width / 2.0, -height / 2.0, 0);

        int adjMx = (int) transformX(mouseX);
        int adjMy = (int) transformY(mouseY);

        if (!searchString.isEmpty()) {
            String display = "\u2315 " + searchString + "_";
            int sw = font.width(display) + 16;
            int sx = (width - sw) / 2;
            drawRoundedRect(g, sx, 10, sw, 20, 3, PANEL_HEADER);
            g.fill(sx, 28, sx + sw, 30, ACCENT_PURPLE & 0x60FFFFFF);
            g.drawString(font, display, sx + 8, 16, TEXT_PRIMARY);
        }

        for (CategoryPanel panel : panels) {
            panel.render(g, adjMx, adjMy, delta, searchString);
        }

        g.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        double adjX = transformX(mx);
        double adjY = transformY(my);
        for (int i = panels.size() - 1; i >= 0; i--) {
            if (panels.get(i).mouseClicked(adjX, adjY, button)) {
                CategoryPanel p = panels.remove(i);
                panels.add(p);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        double adjX = transformX(mx);
        double adjY = transformY(my);
        for (CategoryPanel panel : panels) {
            panel.mouseReleased(adjX, adjY, button);
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        double adjX = transformX(mx);
        double adjY = transformY(my);
        for (int i = panels.size() - 1; i >= 0; i--) {
            if (panels.get(i).mouseDragged(adjX, adjY, button, dx, dy)) {
                return true;
            }
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double hScroll, double vScroll) {
        double adjX = transformX(mx);
        double adjY = transformY(my);
        for (int i = panels.size() - 1; i >= 0; i--) {
            if (panels.get(i).mouseScrolled(adjX, adjY, vScroll)) {
                return true;
            }
        }
        return super.mouseScrolled(mx, my, hScroll, vScroll);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        for (CategoryPanel panel : panels) {
            if (panel.keyPressed(keyCode, scanCode, modifiers)) return true;
        }
        if (keyCode == 259 && !searchString.isEmpty()) {
            searchString = searchString.substring(0, searchString.length() - 1);
            return true;
        }
        if (keyCode == 256) {
            if (!searchString.isEmpty()) {
                searchString = "";
                return true;
            }
            onClose();
            return true;
        }
        return false;
    }

    @Override
    public boolean charTyped(char c, int modifiers) {
        for (CategoryPanel panel : panels) {
            if (panel.charTyped(c, modifiers)) return true;
        }
        if (c >= 32) {
            searchString += c;
            return true;
        }
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        savePanelPositions();
        super.onClose();
    }

    private double transformX(double mx) {
        float scale = getCurrentScale();
        return (mx - width / 2.0) / scale + width / 2.0;
    }

    private double transformY(double my) {
        float scale = getCurrentScale();
        return (my - height / 2.0) / scale + height / 2.0;
    }

    private float getCurrentScale() {
        return (float) (0.92 + 0.08 * Animation.ease(openProgress, Animation.EaseType.EASE_OUT_CUBIC));
    }

    private void loadPanelPositions() {
        File guiFile = new File(ConfigManager.getInstance().getConfigDir(), "clickgui.json");
        JsonElement el = ConfigManager.getInstance().readJson(guiFile);
        if (el == null || !el.isJsonObject()) return;
        JsonObject root = el.getAsJsonObject();
        for (CategoryPanel panel : panels) {
            String key = panel.getCategory().name();
            if (root.has(key) && root.get(key).isJsonObject()) {
                JsonObject po = root.getAsJsonObject(key);
                if (po.has("x")) panel.setX(po.get("x").getAsDouble());
                if (po.has("y")) panel.setY(po.get("y").getAsDouble());
                if (po.has("expanded")) panel.setExpanded(po.get("expanded").getAsBoolean());
            }
        }
    }

    private void savePanelPositions() {
        JsonObject root = new JsonObject();
        for (CategoryPanel panel : panels) {
            JsonObject po = new JsonObject();
            po.addProperty("x", panel.getX());
            po.addProperty("y", panel.getY());
            po.addProperty("expanded", panel.isExpanded());
            root.add(panel.getCategory().name(), po);
        }
        try {
            File guiFile = new File(ConfigManager.getInstance().getConfigDir(), "clickgui.json");
            ConfigManager.getInstance().writeJson(guiFile, root);
        } catch (Exception ignored) {}
    }

    public static void drawRoundedRect(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.min(r, Math.min(w / 2, h / 2));
        g.fill(x + r, y, x + w - r, y + h, color);
        g.fill(x, y + r, x + w, y + h - r, color);
        if (r > 0) {
            g.fill(x + 1, y + 1, x + w - 1, y + h - 1, color);
        }
    }

    public static int accentColor(float position) {
        return ColorUtil.interpolate(ACCENT_PURPLE, ACCENT_BLUE, position);
    }
}
