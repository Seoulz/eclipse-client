package dev.eclipse.gui.clickgui;

import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.module.ModuleManager;
import dev.eclipse.util.Animation;
import dev.eclipse.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public class CategoryPanel {

    private static final int HEADER_HEIGHT = 22;
    private static final int WIDTH = 120;
    private static final int MAX_VISIBLE_HEIGHT = 300;

    private final Category category;
    private final int accentColor;
    private final List<ModuleButton> buttons = new ArrayList<>();
    private double x, y;
    private boolean expanded = true;
    private double scrollOffset;
    private double scrollTarget;
    private final Object scrollAnimKey = new Object();
    private String currentSearch = "";

    private boolean headerPressed;
    private boolean dragging;
    private double dragStartX, dragStartY;
    private double dragOffsetX, dragOffsetY;

    public CategoryPanel(Category category, double x, double y) {
        this.category = category;
        this.x = x;
        this.y = y;
        float factor = Category.values().length > 1
                ? (float) category.ordinal() / (Category.values().length - 1)
                : 0;
        this.accentColor = ColorUtil.interpolate(ClickGuiScreen.ACCENT_PURPLE, ClickGuiScreen.ACCENT_BLUE, factor);

        for (Module module : ModuleManager.getInstance().getModulesByCategory(category)) {
            buttons.add(new ModuleButton(module));
        }
    }

    public void render(GuiGraphics g, int mouseX, int mouseY, float delta, String search) {
        this.currentSearch = search;
        int ix = (int) x;
        int iy = (int) y;
        Font font = Minecraft.getInstance().font;

        scrollOffset = Animation.animate(scrollAnimKey, scrollOffset, scrollTarget, 15.0);

        double contentH = getContentHeight();
        double visibleH = expanded ? Math.min(contentH, MAX_VISIBLE_HEIGHT) : 0;
        int totalH = HEADER_HEIGHT + (int) visibleH;

        ClickGuiScreen.drawRoundedRect(g, ix, iy, WIDTH, totalH, 3, ClickGuiScreen.PANEL_BG);

        g.fill(ix + 1, iy + 1, ix + WIDTH - 1, iy + HEADER_HEIGHT, ClickGuiScreen.PANEL_HEADER);

        g.fill(ix, iy + 3, ix + 3, iy + HEADER_HEIGHT - 3, accentColor);

        g.drawString(font, category.getDisplayName(), ix + 8, iy + (HEADER_HEIGHT - 8) / 2, ClickGuiScreen.TEXT_PRIMARY);

        String indicator = expanded ? "\u25BE" : "\u25B8";
        int indW = font.width(indicator);
        g.drawString(font, indicator, ix + WIDTH - indW - 6, iy + (HEADER_HEIGHT - 8) / 2, ClickGuiScreen.TEXT_DIM);

        if (!expanded || visibleH <= 0) return;

        double maxScroll = Math.max(0, contentH - MAX_VISIBLE_HEIGHT);
        scrollTarget = Math.max(0, Math.min(scrollTarget, maxScroll));

        int contentTop = iy + HEADER_HEIGHT;
        int contentBottom = contentTop + (int) visibleH;
        g.enableScissor(ix, contentTop, ix + WIDTH, contentBottom);

        double drawY = contentTop - scrollOffset;
        for (ModuleButton btn : buttons) {
            double btnH = btn.getHeight(currentSearch);
            if (btnH <= 0) continue;
            if (drawY + btnH > contentTop - 20 && drawY < contentBottom + 20) {
                btn.render(g, ix, drawY, WIDTH, mouseX, mouseY, accentColor);
            }
            drawY += btnH;
        }

        g.disableScissor();

        if (contentH > MAX_VISIBLE_HEIGHT && maxScroll > 0) {
            double barH = Math.max(10, (MAX_VISIBLE_HEIGHT / contentH) * visibleH);
            double barY = contentTop + (scrollOffset / maxScroll) * (visibleH - barH);
            g.fill(ix + WIDTH - 2, (int) barY, ix + WIDTH, (int) (barY + barH), 0x40FFFFFF);
        }
    }

    public boolean mouseClicked(double mx, double my, int button) {
        int ix = (int) x;
        int iy = (int) y;

        if (mx >= ix && mx <= ix + WIDTH && my >= iy && my <= iy + HEADER_HEIGHT) {
            headerPressed = true;
            dragging = false;
            dragStartX = mx;
            dragStartY = my;
            dragOffsetX = mx - x;
            dragOffsetY = my - y;
            return true;
        }

        if (expanded) {
            double visibleH = Math.min(getContentHeight(), MAX_VISIBLE_HEIGHT);
            int contentTop = iy + HEADER_HEIGHT;
            if (mx >= ix && mx <= ix + WIDTH && my >= contentTop && my <= contentTop + visibleH) {
                double drawY = contentTop - scrollOffset;
                for (ModuleButton btn : buttons) {
                    double btnH = btn.getHeight(currentSearch);
                    if (btnH <= 0) continue;
                    if (my >= drawY && my < drawY + btnH) {
                        return btn.mouseClicked(mx, my, button, ix, drawY, WIDTH);
                    }
                    drawY += btnH;
                }
                return true;
            }
        }
        return false;
    }

    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (headerPressed) {
            double dist = Math.abs(mx - dragStartX) + Math.abs(my - dragStartY);
            if (dist > 3 || dragging) {
                dragging = true;
                x = mx - dragOffsetX;
                y = my - dragOffsetY;
            }
            return true;
        }
        if (expanded) {
            int contentTop = (int) y + HEADER_HEIGHT;
            double drawY = contentTop - scrollOffset;
            for (ModuleButton btn : buttons) {
                double btnH = btn.getHeight(currentSearch);
                if (btnH <= 0) continue;
                if (btn.mouseDragged(mx, my, button, x, drawY, WIDTH)) {
                    return true;
                }
                drawY += btnH;
            }
        }
        return false;
    }

    public void mouseReleased(double mx, double my, int button) {
        if (headerPressed && !dragging) {
            expanded = !expanded;
            if (!expanded) {
                scrollTarget = 0;
                scrollOffset = 0;
            }
        }
        headerPressed = false;
        dragging = false;

        if (expanded) {
            for (ModuleButton btn : buttons) {
                btn.mouseReleased(mx, my, button);
            }
        }
    }

    public boolean mouseScrolled(double mx, double my, double amount) {
        int ix = (int) x;
        int iy = (int) y;
        double totalH = HEADER_HEIGHT + (expanded ? Math.min(getContentHeight(), MAX_VISIBLE_HEIGHT) : 0);
        if (mx >= ix && mx <= ix + WIDTH && my >= iy && my <= iy + totalH) {
            scrollTarget -= amount * 16;
            double maxScroll = Math.max(0, getContentHeight() - MAX_VISIBLE_HEIGHT);
            scrollTarget = Math.max(0, Math.min(scrollTarget, maxScroll));
            return true;
        }
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        for (ModuleButton btn : buttons) {
            if (btn.keyPressed(keyCode, scanCode, modifiers)) return true;
        }
        return false;
    }

    public boolean charTyped(char c, int modifiers) {
        for (ModuleButton btn : buttons) {
            if (btn.charTyped(c, modifiers)) return true;
        }
        return false;
    }

    private double getContentHeight() {
        double h = 0;
        for (ModuleButton btn : buttons) {
            h += btn.getHeight(currentSearch);
        }
        return h;
    }

    public Category getCategory() {
        return category;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public boolean isExpanded() {
        return expanded;
    }

    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
    }
}
