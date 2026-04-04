package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Pulls totems, crystals, and golden apples from inventory into hotbar when stacks run low.
 */
public final class HotbarReplenish extends Module {

    private final IntSetting threshold =
            addSetting(new IntSetting("Threshold", "Target total count in hotbar for this item", 16, 1, 64));

    public HotbarReplenish() {
        super("HotbarReplenish", "Refills hotbar from inventory", Category.PLAYER, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        LocalPlayer player = PlayerUtil.player();

        tryRefill(player, Items.TOTEM_OF_UNDYING);
        tryRefill(player, Items.END_CRYSTAL);
        tryRefill(player, Items.GOLDEN_APPLE);
        tryRefill(player, Items.ENCHANTED_GOLDEN_APPLE);
    }

    private void tryRefill(LocalPlayer player, Item item) {
        int hotbarSlot = firstHotbarWith(player, item);
        if (hotbarSlot < 0) {
            hotbarSlot = firstEmptyHotbar(player);
            if (hotbarSlot < 0) {
                return;
            }
        }

        ItemStack dest = player.getInventory().getItem(hotbarSlot);
        if (dest.isEmpty()) {
            player.getInventory().setItem(hotbarSlot, new ItemStack(item));
            dest = player.getInventory().getItem(hotbarSlot);
        } else if (!dest.is(item)) {
            return;
        }

        int totalHotbar = 0;
        for (int i = 0; i < 9; i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(item)) {
                totalHotbar += s.getCount();
            }
        }
        if (totalHotbar >= threshold.get()) {
            return;
        }

        int need = threshold.get() - totalHotbar;
        for (int i = 9; i < 36 && need > 0; i++) {
            ItemStack src = player.getInventory().getItem(i);
            if (!src.is(item)) {
                continue;
            }
            int move = Math.min(need, src.getCount());
            dest.grow(move);
            src.shrink(move);
            need -= move;
        }
    }

    private static int firstHotbarWith(LocalPlayer player, Item item) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getItem(i).is(item)) {
                return i;
            }
        }
        return -1;
    }

    private static int firstEmptyHotbar(LocalPlayer player) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getItem(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }
}
