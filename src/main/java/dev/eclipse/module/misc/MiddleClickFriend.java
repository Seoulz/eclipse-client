package dev.eclipse.module.misc;

import dev.eclipse.config.ConfigManager;
import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class MiddleClickFriend extends Module {

    private boolean wasPressed;

    public MiddleClickFriend() {
        super("MiddleClickFriend", "Middle click players to add/remove friends", Category.MISC, -1);
    }

    @Override
    protected void onDisable() {
        wasPressed = false;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;

        Minecraft mc = PlayerUtil.mc();
        long window = mc.getWindow().getWindow();
        boolean pressed = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;

        if (pressed && !wasPressed) {
            if (mc.hitResult instanceof EntityHitResult ehr && ehr.getEntity() instanceof Player target) {
                String name = target.getGameProfile().getName();
                ConfigManager cfg = ConfigManager.getInstance();

                if (cfg.isFriend(name)) {
                    cfg.removeFriend(name);
                    mc.player.displayClientMessage(
                            Component.literal("Removed ")
                                    .append(Component.literal(name).withStyle(ChatFormatting.RED))
                                    .append(" from friends"),
                            false);
                } else {
                    cfg.addFriend(name);
                    mc.player.displayClientMessage(
                            Component.literal("Added ")
                                    .append(Component.literal(name).withStyle(ChatFormatting.GREEN))
                                    .append(" as friend"),
                            false);
                }
                cfg.saveFriends();
            }
        }
        wasPressed = pressed;
    }
}
