package dev.eclipse.gui.hud.elements;

import com.google.gson.JsonObject;
import dev.eclipse.gui.hud.HUDElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

public class ArmorElement extends HUDElement {

    private boolean positionInitialized;

    public ArmorElement() {
        super("Armor", 10000, 10000);
    }

    @Override
    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        this.width = 4 * 18;
        this.height = 20;

        if (!positionInitialized) {
            int screenWidth = mc.getWindow().getGuiScaledWidth();
            int screenHeight = mc.getWindow().getGuiScaledHeight();
            setX(screenWidth / 2.0 - width / 2.0);
            setY(screenHeight - 58);
            positionInitialized = true;
        }

        int x = (int) getX();
        int y = (int) getY();

        for (int i = 3; i >= 0; i--) {
            ItemStack stack = player.getInventory().armor.get(i);
            int slotX = x + (3 - i) * 18;

            if (!stack.isEmpty()) {
                graphics.renderItem(stack, slotX, y);

                if (stack.isDamageableItem()) {
                    int maxDmg = stack.getMaxDamage();
                    int curDmg = stack.getDamageValue();
                    float ratio = (float) (maxDmg - curDmg) / maxDmg;

                    int barColor;
                    if (ratio > 0.6f) barColor = 0xFF55FF55;
                    else if (ratio > 0.3f) barColor = 0xFFFFFF55;
                    else barColor = 0xFFFF5555;

                    int barWidth = Math.max(1, (int) (16 * ratio));
                    graphics.fill(slotX, y + 17, slotX + barWidth, y + 19, barColor);
                    graphics.fill(slotX + barWidth, y + 17, slotX + 16, y + 19, 0xFF333333);
                }
            }
        }
    }

    @Override
    public void fromJson(JsonObject obj) {
        super.fromJson(obj);
        positionInitialized = true;
    }
}
