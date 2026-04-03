package dev.eclipse.gui.hud.elements;

import com.google.gson.JsonObject;
import dev.eclipse.gui.hud.HUDElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

public class InventoryViewerElement extends HUDElement {

    private static final int SLOT_SIZE = 18;
    private static final int PADDING = 3;
    private static final int GAP = 4;

    private boolean positionInitialized;

    public InventoryViewerElement() {
        super("Inventory", 10000, 10000);
    }

    @Override
    public void render(GuiGraphics graphics, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        this.width = 9 * SLOT_SIZE + 2 * PADDING;
        this.height = 4 * SLOT_SIZE + GAP + 2 * PADDING;

        if (!positionInitialized) {
            int screenWidth = mc.getWindow().getGuiScaledWidth();
            int screenHeight = mc.getWindow().getGuiScaledHeight();
            setX(screenWidth / 2.0 - width / 2.0);
            setY(screenHeight - 100);
            positionInitialized = true;
        }

        int x = (int) getX();
        int y = (int) getY();

        graphics.fill(x, y, x + (int) width, y + (int) height, 0xC0101010);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int slot = 9 + row * 9 + col;
                int slotX = x + PADDING + col * SLOT_SIZE;
                int slotY = y + PADDING + row * SLOT_SIZE;

                graphics.fill(slotX, slotY, slotX + 16, slotY + 16, 0x30FFFFFF);

                ItemStack stack = player.getInventory().items.get(slot);
                if (!stack.isEmpty()) {
                    graphics.renderItem(stack, slotX, slotY);
                }
            }
        }

        int hotbarY = y + PADDING + 3 * SLOT_SIZE + GAP;
        for (int col = 0; col < 9; col++) {
            int slotX = x + PADDING + col * SLOT_SIZE;

            graphics.fill(slotX, hotbarY, slotX + 16, hotbarY + 16, 0x30FFFFFF);

            ItemStack stack = player.getInventory().items.get(col);
            if (!stack.isEmpty()) {
                graphics.renderItem(stack, slotX, hotbarY);
            }
        }
    }

    @Override
    public void fromJson(JsonObject obj) {
        super.fromJson(obj);
        positionInitialized = true;
    }
}
