package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class Offhand extends Module {

    public enum OffhandItem {
        TOTEM(Items.TOTEM_OF_UNDYING),
        CRYSTAL(Items.END_CRYSTAL),
        GAPPLE(Items.ENCHANTED_GOLDEN_APPLE);

        public final Item item;

        OffhandItem(Item item) {
            this.item = item;
        }
    }

    private final EnumSetting<OffhandItem> item = addSetting(new EnumSetting<>("Item", "Item to hold in offhand", OffhandItem.TOTEM, OffhandItem.class));
    private final DoubleSetting healthSwitch = addSetting(new DoubleSetting("Health Switch", "Switch to totem below this HP", 14.0, 0.0, 36.0));

    public Offhand() {
        super("Offhand", "Smart offhand item management", Category.COMBAT, -1);
    }

    @Override
    public String getDisplayInfo() {
        return item.get().name();
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = mc.player;

        Item desiredItem = getDesiredItem(mc, player);
        if (player.getOffhandItem().is(desiredItem)) return;

        int slot = findItemSlot(player, desiredItem);
        if (slot == -1) {
            if (desiredItem != Items.TOTEM_OF_UNDYING) {
                slot = findItemSlot(player, Items.TOTEM_OF_UNDYING);
            }
            if (slot == -1) return;
        }

        int containerSlot = inventoryToContainerSlot(slot);
        int containerId = player.containerMenu.containerId;

        mc.gameMode.handleInventoryMouseClick(containerId, containerSlot, 0, ClickType.PICKUP, player);
        mc.gameMode.handleInventoryMouseClick(containerId, 45, 0, ClickType.PICKUP, player);
        if (!player.containerMenu.getCarried().isEmpty()) {
            mc.gameMode.handleInventoryMouseClick(containerId, containerSlot, 0, ClickType.PICKUP, player);
        }
    }

    private Item getDesiredItem(Minecraft mc, LocalPlayer player) {
        float health = player.getHealth() + player.getAbsorptionAmount();

        if (health <= healthSwitch.get()) {
            return Items.TOTEM_OF_UNDYING;
        }

        boolean enemyNearby = false;
        for (Player other : mc.level.players()) {
            if (other == player || !other.isAlive()) continue;
            if (player.distanceTo(other) <= 8.0) {
                enemyNearby = true;
                break;
            }
        }

        if (enemyNearby && item.get() == OffhandItem.TOTEM && health <= healthSwitch.get() + 4) {
            return Items.TOTEM_OF_UNDYING;
        }

        return item.get().item;
    }

    private int findItemSlot(LocalPlayer player, Item target) {
        for (int i = 0; i < 36; i++) {
            if (player.getInventory().getItem(i).is(target)) return i;
        }
        return -1;
    }

    private int inventoryToContainerSlot(int invSlot) {
        if (invSlot < 9) return 36 + invSlot;
        return invSlot;
    }
}
