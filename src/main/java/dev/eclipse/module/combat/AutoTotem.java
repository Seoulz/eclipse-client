package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;

public class AutoTotem extends Module {

    private final DoubleSetting healthThreshold = addSetting(new DoubleSetting("Health", "Health threshold to equip totem", 10.0, 0.0, 36.0));
    private final BoolSetting softSwitch = addSetting(new BoolSetting("Soft Switch", "Return previous offhand item after swap", false));

    private boolean hadTotem;

    public AutoTotem() {
        super("AutoTotem", "Automatically moves totems to offhand", Category.COMBAT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;

        boolean hasTotemInOffhand = player.getOffhandItem().is(Items.TOTEM_OF_UNDYING);
        float health = player.getHealth() + player.getAbsorptionAmount();
        boolean needsTotem = health <= healthThreshold.get() || player.getOffhandItem().isEmpty();

        if (hasTotemInOffhand) {
            hadTotem = true;
            return;
        }

        if (!needsTotem) return;

        int totemSlot = findTotemSlot(player);
        if (totemSlot == -1) return;

        int containerSlot = inventoryToContainerSlot(totemSlot);
        int containerId = player.containerMenu.containerId;

        if (softSwitch.get() && !player.getOffhandItem().isEmpty()) {
            mc.gameMode.handleInventoryMouseClick(containerId, 45, 0, ClickType.PICKUP, player);
            mc.gameMode.handleInventoryMouseClick(containerId, containerSlot, 0, ClickType.PICKUP, player);
            mc.gameMode.handleInventoryMouseClick(containerId, 45, 0, ClickType.PICKUP, player);
        } else {
            mc.gameMode.handleInventoryMouseClick(containerId, containerSlot, 0, ClickType.PICKUP, player);
            mc.gameMode.handleInventoryMouseClick(containerId, 45, 0, ClickType.PICKUP, player);
            if (!player.containerMenu.getCarried().isEmpty()) {
                mc.gameMode.handleInventoryMouseClick(containerId, containerSlot, 0, ClickType.PICKUP, player);
            }
        }
        hadTotem = true;
    }

    private int findTotemSlot(LocalPlayer player) {
        for (int i = 0; i < 36; i++) {
            if (player.getInventory().getItem(i).is(Items.TOTEM_OF_UNDYING)) return i;
        }
        return -1;
    }

    private int inventoryToContainerSlot(int invSlot) {
        if (invSlot < 9) return 36 + invSlot;
        return invSlot;
    }
}
