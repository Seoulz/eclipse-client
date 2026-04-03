package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

public class AutoArmor extends Module {

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
    };
    private static final int[] ARMOR_CONTAINER_SLOTS = { 8, 7, 6, 5 };

    public AutoArmor() {
        super("AutoArmor", "Automatically equips the best armor", Category.COMBAT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;

        if (mc.screen != null) return;

        for (int slotIdx = 0; slotIdx < ARMOR_SLOTS.length; slotIdx++) {
            EquipmentSlot slot = ARMOR_SLOTS[slotIdx];
            ItemStack currentArmor = player.getItemBySlot(slot);
            int currentValue = getArmorScore(currentArmor, slot);

            int bestSlot = -1;
            int bestValue = currentValue;

            for (int i = 0; i < 36; i++) {
                ItemStack stack = player.getInventory().getItem(i);
                if (stack.isEmpty()) continue;
                if (!(stack.getItem() instanceof ArmorItem armorItem)) continue;
                if (armorItem.getEquipmentSlot() != slot) continue;

                int value = getArmorScore(stack, slot);
                if (value > bestValue) {
                    bestValue = value;
                    bestSlot = i;
                }
            }

            if (bestSlot != -1) {
                int containerSlot = inventoryToContainerSlot(bestSlot);
                int armorContainerSlot = ARMOR_CONTAINER_SLOTS[slotIdx];
                int containerId = player.containerMenu.containerId;

                if (!currentArmor.isEmpty()) {
                    mc.gameMode.handleInventoryMouseClick(containerId, armorContainerSlot, 0, ClickType.PICKUP, player);
                    mc.gameMode.handleInventoryMouseClick(containerId, containerSlot, 0, ClickType.PICKUP, player);
                    mc.gameMode.handleInventoryMouseClick(containerId, armorContainerSlot, 0, ClickType.PICKUP, player);
                } else {
                    mc.gameMode.handleInventoryMouseClick(containerId, containerSlot, 0, ClickType.QUICK_MOVE, player);
                }
                return;
            }
        }
    }

    private int getArmorScore(ItemStack stack, EquipmentSlot slot) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ArmorItem armorItem)) return -1;
        if (armorItem.getEquipmentSlot() != slot) return -1;

        int defense = armorItem.getDefense();
        float toughness = armorItem.getToughness();
        return (int) (defense * 10 + toughness * 5);
    }

    private int inventoryToContainerSlot(int invSlot) {
        if (invSlot < 9) return 36 + invSlot;
        return invSlot;
    }
}
