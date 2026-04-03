package dev.eclipse.module.player;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class AutoTool extends Module {

    private final BoolSetting switchBack = addSetting(
            new BoolSetting("Switch Back", "Switch back to previous slot when done", true));

    private int previousSlot = -1;
    private boolean switched;

    public AutoTool() {
        super("AutoTool", "Automatically switches to the best tool", Category.PLAYER, -1);
    }

    @Override
    protected void onDisable() {
        if (switched && switchBack.get() && previousSlot != -1 && PlayerUtil.isInGame()) {
            PlayerUtil.player().getInventory().selected = previousSlot;
        }
        switched = false;
        previousSlot = -1;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = PlayerUtil.player();

        if (mc.gameMode != null && mc.gameMode.isDestroying()) {
            if (mc.hitResult instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK) {
                BlockPos pos = bhr.getBlockPos();
                BlockState state = mc.level.getBlockState(pos);
                int bestSlot = findBestTool(player, state);

                if (bestSlot != -1 && bestSlot != player.getInventory().selected) {
                    if (!switched) {
                        previousSlot = player.getInventory().selected;
                    }
                    player.getInventory().selected = bestSlot;
                    switched = true;
                }
            }
        } else if (switched && switchBack.get()) {
            if (previousSlot != -1) {
                player.getInventory().selected = previousSlot;
            }
            switched = false;
            previousSlot = -1;
        }
    }

    private int findBestTool(LocalPlayer player, BlockState state) {
        int bestSlot = -1;
        float bestSpeed = 1.0f;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            float speed = stack.getDestroySpeed(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = i;
            }
        }
        return bestSlot;
    }
}
