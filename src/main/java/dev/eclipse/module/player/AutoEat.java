package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AutoEat extends Module {

    private final IntSetting hungerThreshold = addSetting(
            new IntSetting("Hunger Threshold", "Food level to start eating at", 14, 1, 18));
    private final BoolSetting preferGapples = addSetting(
            new BoolSetting("Prefer Gapples", "Prefer golden apples over other food", false));

    private int previousSlot = -1;
    private boolean eating;

    public AutoEat() {
        super("AutoEat", "Automatically eats food when hungry", Category.PLAYER, -1);
    }

    @Override
    protected void onDisable() {
        if (eating && PlayerUtil.isInGame()) {
            PlayerUtil.mc().options.keyUse.setDown(false);
            if (previousSlot != -1) {
                PlayerUtil.player().getInventory().selected = previousSlot;
            }
        }
        eating = false;
        previousSlot = -1;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = PlayerUtil.player();

        if (player.getFoodData().getFoodLevel() <= hungerThreshold.get()) {
            int foodSlot = findBestFood(player);
            if (foodSlot == -1) return;

            if (!eating) {
                previousSlot = player.getInventory().selected;
            }
            player.getInventory().selected = foodSlot;
            mc.options.keyUse.setDown(true);
            eating = true;
        } else if (eating) {
            mc.options.keyUse.setDown(false);
            if (previousSlot != -1) {
                player.getInventory().selected = previousSlot;
                previousSlot = -1;
            }
            eating = false;
        }
    }

    private int findBestFood(LocalPlayer player) {
        int bestSlot = -1;
        int bestNutrition = -1;
        boolean foundGapple = false;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.isEmpty()) continue;

            var food = stack.getItem().getFoodProperties();
            if (food == null) continue;

            boolean isGapple = stack.getItem() == Items.GOLDEN_APPLE
                    || stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE;

            if (preferGapples.get() && isGapple && !foundGapple) {
                bestSlot = i;
                bestNutrition = food.getNutrition();
                foundGapple = true;
            } else if (!foundGapple && food.getNutrition() > bestNutrition) {
                bestSlot = i;
                bestNutrition = food.getNutrition();
            }
        }
        return bestSlot;
    }
}
