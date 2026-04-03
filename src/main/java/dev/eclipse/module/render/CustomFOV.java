package dev.eclipse.module.render;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;

public final class CustomFOV extends Module {

    private final IntSetting fov = addSetting(
            new IntSetting("FOV", "Field of view override", 110, 30, 160));

    private int originalFov = -1;

    public CustomFOV() {
        super("CustomFOV", "Overrides the game field of view", Category.RENDER, -1);
    }

    @Override
    protected void onEnable() {
        Minecraft mc = PlayerUtil.mc();
        originalFov = mc.options.fov().get();
    }

    @Override
    protected void onDisable() {
        if (originalFov > 0) {
            PlayerUtil.mc().options.fov().set(originalFov);
            originalFov = -1;
        }
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) return;
        PlayerUtil.mc().options.fov().set(fov.get());
    }

    @Override
    public String getDisplayInfo() {
        return String.valueOf(fov.get());
    }
}
