package dev.eclipse.module.misc;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.EnumSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.TimerUtil;
import net.minecraft.client.player.LocalPlayer;

public class AntiAFK extends Module {

    public enum Mode { SPIN, JUMP, WALK }

    private final EnumSetting<Mode> mode = addSetting(
            new EnumSetting<>("Mode", "AFK prevention mode", Mode.SPIN, Mode.class));
    private final IntSetting interval = addSetting(
            new IntSetting("Interval", "Action interval in milliseconds", 2000, 100, 6000));

    private final TimerUtil timer = new TimerUtil();
    private boolean walkToggle;

    public AntiAFK() {
        super("AntiAFK", "Prevents AFK kick", Category.MISC, -1);
    }

    @Override
    protected void onDisable() {
        if (walkToggle && PlayerUtil.isInGame()) {
            PlayerUtil.mc().options.keyUp.setDown(false);
        }
        walkToggle = false;
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE) return;
        if (!PlayerUtil.isInGame()) return;
        if (!timer.hasElapsed(interval.get())) return;

        timer.reset();
        LocalPlayer player = PlayerUtil.player();

        switch (mode.get()) {
            case SPIN -> player.setYRot(player.getYRot() + 180f);
            case JUMP -> {
                if (player.onGround()) player.jumpFromGround();
            }
            case WALK -> {
                walkToggle = !walkToggle;
                PlayerUtil.mc().options.keyUp.setDown(walkToggle);
            }
        }
    }

    @Override
    public String getDisplayInfo() {
        return mode.get().name();
    }
}
