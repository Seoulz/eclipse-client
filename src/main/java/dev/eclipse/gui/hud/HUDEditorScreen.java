package dev.eclipse.gui.hud;

import dev.eclipse.config.ConfigManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class HUDEditorScreen extends Screen {

    private static final int SNAP_DISTANCE = 5;
    private static final int GRID_SIZE = 4;
    private static final int ACCENT = 0xFF8B5CF6;
    private static final int OUTLINE = 0x80FFFFFF;
    private static final int GUIDE_COLOR = 0x60FF6B6B;

    private HUDElement selected;
    private boolean dragging;
    private double dragOffsetX;
    private double dragOffsetY;

    public HUDEditorScreen() {
        super(Component.literal("HUD Editor"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        graphics.fill(0, 0, width, height, 0x80000000);

        HUDManager manager = HUDManager.getInstance();

        if (selected != null) {
            drawAlignmentGuides(graphics, selected, manager);
        }

        for (HUDElement element : manager.getElements()) {
            int ex = (int) element.getX();
            int ey = (int) element.getY();
            int ew = Math.max((int) element.getWidth(), 20);
            int eh = Math.max((int) element.getHeight(), 12);

            int bg = element == selected ? 0x40FFFFFF : 0x20FFFFFF;
            graphics.fill(ex, ey, ex + ew, ey + eh, bg);

            int outlineColor = element == selected ? ACCENT : OUTLINE;
            drawDottedRect(graphics, ex, ey, ew, eh, outlineColor);

            element.render(graphics, partialTick);

            String name = element.getName();
            int textWidth = font.width(name);
            int labelX = ex + (ew - textWidth) / 2;
            int labelY = ey + eh + 2;
            graphics.drawString(font, name, labelX, labelY,
                    element.isEnabled() ? 0xFFFFFFFF : 0x80808080);
        }

        graphics.drawCenteredString(font,
                "HUD Editor \u2014 Drag to move, Right-click to toggle",
                width / 2, 4, 0xFFAAAAAA);
    }

    private void drawDottedRect(GuiGraphics graphics, int x, int y, int w, int h, int color) {
        int step = 6;
        for (int i = 0; i < w; i += step) {
            int end = Math.min(i + 3, w);
            graphics.fill(x + i, y, x + end, y + 1, color);
            graphics.fill(x + i, y + h - 1, x + end, y + h, color);
        }
        for (int i = 0; i < h; i += step) {
            int end = Math.min(i + 3, h);
            graphics.fill(x, y + i, x + 1, y + end, color);
            graphics.fill(x + w - 1, y + i, x + w, y + end, color);
        }
    }

    private void drawAlignmentGuides(GuiGraphics graphics, HUDElement sel, HUDManager manager) {
        int sx = (int) sel.getX();
        int sy = (int) sel.getY();
        int sw = Math.max((int) sel.getWidth(), 20);
        int sh = Math.max((int) sel.getHeight(), 12);
        int sRight = sx + sw;
        int sBottom = sy + sh;

        for (HUDElement other : manager.getElements()) {
            if (other == sel) continue;

            int ox = (int) other.getX();
            int oy = (int) other.getY();
            int ow = Math.max((int) other.getWidth(), 20);
            int oh = Math.max((int) other.getHeight(), 12);
            int oRight = ox + ow;
            int oBottom = oy + oh;

            if (Math.abs(sx - ox) <= 1) {
                graphics.fill(ox, Math.min(sy, oy), ox + 1,
                        Math.max(sBottom, oBottom), GUIDE_COLOR);
            }
            if (Math.abs(sRight - oRight) <= 1) {
                graphics.fill(oRight - 1, Math.min(sy, oy), oRight,
                        Math.max(sBottom, oBottom), GUIDE_COLOR);
            }
            if (Math.abs(sy - oy) <= 1) {
                graphics.fill(Math.min(sx, ox), oy,
                        Math.max(sRight, oRight), oy + 1, GUIDE_COLOR);
            }
            if (Math.abs(sBottom - oBottom) <= 1) {
                graphics.fill(Math.min(sx, ox), oBottom - 1,
                        Math.max(sRight, oRight), oBottom, GUIDE_COLOR);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = HUDManager.getInstance().getElements().size() - 1; i >= 0; i--) {
                HUDElement element = HUDManager.getInstance().getElements().get(i);
                int ex = (int) element.getX();
                int ey = (int) element.getY();
                int ew = Math.max((int) element.getWidth(), 20);
                int eh = Math.max((int) element.getHeight(), 12);
                if (mouseX >= ex && mouseX <= ex + ew
                        && mouseY >= ey && mouseY <= ey + eh) {
                    selected = element;
                    dragging = true;
                    dragOffsetX = mouseX - element.getX();
                    dragOffsetY = mouseY - element.getY();
                    return true;
                }
            }
            selected = null;
            dragging = false;
        }
        if (button == 1) {
            for (int i = HUDManager.getInstance().getElements().size() - 1; i >= 0; i--) {
                HUDElement element = HUDManager.getInstance().getElements().get(i);
                int ex = (int) element.getX();
                int ey = (int) element.getY();
                int ew = Math.max((int) element.getWidth(), 20);
                int eh = Math.max((int) element.getHeight(), 12);
                if (mouseX >= ex && mouseX <= ex + ew
                        && mouseY >= ey && mouseY <= ey + eh) {
                    element.setEnabled(!element.isEnabled());
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button,
                                double dragX, double dragY) {
        if (button == 0 && dragging && selected != null) {
            double newX = mouseX - dragOffsetX;
            double newY = mouseY - dragOffsetY;

            newX = Math.round(newX / GRID_SIZE) * GRID_SIZE;
            newY = Math.round(newY / GRID_SIZE) * GRID_SIZE;

            double sw = selected.getWidth();
            double sh = selected.getHeight();
            if (newX < SNAP_DISTANCE) newX = 0;
            if (newY < SNAP_DISTANCE) newY = 0;
            if (newX + sw > width - SNAP_DISTANCE) newX = width - sw;
            if (newY + sh > height - SNAP_DISTANCE) newY = height - sh;

            selected.setX(newX);
            selected.setY(newY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            dragging = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        ConfigManager.getInstance().saveGui();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
