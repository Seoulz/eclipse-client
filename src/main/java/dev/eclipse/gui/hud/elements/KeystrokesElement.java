package dev.eclipse.gui.hud.elements;

import dev.eclipse.gui.hud.HUDElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

public class KeystrokesElement extends HUDElement {

    public KeystrokesElement() {
        super("Keystrokes", 4, 140);
    }

    @Override
    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        long win = mc.getWindow().getWindow();
        int x = (int) getX();
        int y = (int) getY();
        int h = mc.font.lineHeight + 4;
        int w = 0;

        String wk = keyLine("W", mc.options.keyUp);
        String ak = keyLine("A", mc.options.keyLeft);
        String sk = keyLine("S", mc.options.keyDown);
        String dk = keyLine("D", mc.options.keyRight);
        String sp = keyLine("SPACE", mc.options.keyJump);
        String lmb =
                "LMB "
                        + (GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS
                                ? "[x]"
                                : "[ ]");
        String rmb =
                "RMB "
                        + (GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS
                                ? "[x]"
                                : "[ ]");

        int yy = y;
        for (String s : new String[] {wk, ak + " " + sk + " " + dk, sp, lmb, rmb}) {
            graphics.drawString(mc.font, s, x, yy, 0xFFCCCCCC);
            w = Math.max(w, mc.font.width(s));
            yy += h - 2;
        }
        width = w;
        height = yy - y;
    }

    /** Uses KeyMapping so mouse-bound keys and modifiers resolve correctly. */
    private static String keyLine(String label, net.minecraft.client.KeyMapping map) {
        return label + (map.isDown() ? " [x]" : " [ ]");
    }
}
