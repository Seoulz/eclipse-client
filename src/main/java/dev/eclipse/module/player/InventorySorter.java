package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;

public class InventorySorter extends Module {

    public enum SortMode { TYPE, NAME }

    private final EnumSetting<SortMode> sortMode = addSetting(
            new EnumSetting<>("Sort Mode", "How to sort items", SortMode.TYPE, SortMode.class));

    private int currentSlot = -1;

    public InventorySorter() {
        super("InventorySorter", "Sorts inventory items", Category.PLAYER, -1);
    }

    @Override
    protected void onEnable() {
        if (!PlayerUtil.isInGame()) {
            toggle();
            return;
        }
        currentSlot = 9;
    }

    @Override
    protected void onDisable() {
        currentSlot = -1;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        if (currentSlot < 9 || currentSlot > 44) {
            toggle();
            return;
        }

        Minecraft mc = PlayerUtil.mc();
        int bestSlot = currentSlot;

        for (int i = currentSlot + 1; i <= 44; i++) {
            if (shouldSwap(mc, i, bestSlot)) {
                bestSlot = i;
            }
        }

        if (bestSlot != currentSlot) {
            int containerId = mc.player.inventoryMenu.containerId;
            mc.gameMode.handleInventoryMouseClick(containerId, bestSlot, 0, ClickType.PICKUP, mc.player);
            mc.gameMode.handleInventoryMouseClick(containerId, currentSlot, 0, ClickType.PICKUP, mc.player);
            mc.gameMode.handleInventoryMouseClick(containerId, bestSlot, 0, ClickType.PICKUP, mc.player);
        }

        currentSlot++;
    }

    private boolean shouldSwap(Minecraft mc, int slotA, int slotB) {
        ItemStack a = mc.player.inventoryMenu.getSlot(slotA).getItem();
        ItemStack b = mc.player.inventoryMenu.getSlot(slotB).getItem();

        if (a.isEmpty() && b.isEmpty()) return false;
        if (a.isEmpty()) return false;
        if (b.isEmpty()) return true;

        if (sortMode.get() == SortMode.TYPE) {
            String idA = BuiltInRegistries.ITEM.getKey(a.getItem()).toString();
            String idB = BuiltInRegistries.ITEM.getKey(b.getItem()).toString();
            return idA.compareTo(idB) < 0;
        } else {
            return a.getHoverName().getString().compareTo(b.getHoverName().getString()) < 0;
        }
    }

    @Override
    public String getDisplayInfo() {
        return sortMode.get().name();
    }
}
