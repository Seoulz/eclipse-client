package dev.eclipse.module.render;

import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;

public final class NoRender extends Module {

    private final BoolSetting fire = addSetting(
            new BoolSetting("Fire", "Hide fire overlay", true));
    private final BoolSetting hurtCam = addSetting(
            new BoolSetting("HurtCam", "Disable hurt camera shake", true));
    private final BoolSetting bossBar = addSetting(
            new BoolSetting("BossBar", "Hide boss bar", true));
    private final BoolSetting fog = addSetting(
            new BoolSetting("Fog", "Disable fog rendering", true));
    private final BoolSetting totemAnimation = addSetting(
            new BoolSetting("TotemAnimation", "Hide totem pop animation", true));
    private final BoolSetting scoreboard = addSetting(
            new BoolSetting("Scoreboard", "Hide scoreboard sidebar", true));

    public NoRender() {
        super("NoRender", "Prevents rendering of various overlays", Category.RENDER, -1);
    }

    public boolean shouldHideFire() {
        return isEnabled() && fire.get();
    }

    public boolean shouldDisableHurtCam() {
        return isEnabled() && hurtCam.get();
    }

    public boolean shouldHideBossBar() {
        return isEnabled() && bossBar.get();
    }

    public boolean shouldDisableFog() {
        return isEnabled() && fog.get();
    }

    public boolean shouldHideTotem() {
        return isEnabled() && totemAnimation.get();
    }

    public boolean shouldHideScoreboard() {
        return isEnabled() && scoreboard.get();
    }
}
