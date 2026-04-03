package dev.eclipse.module.misc;

import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.StringSetting;
import dev.eclipse.util.PlayerUtil;

public class NameProtect extends Module {

    private final StringSetting fakeName = addSetting(
            new StringSetting("Fake Name", "Name to display instead of yours", "Player"));

    public NameProtect() {
        super("NameProtect", "Replaces your name in rendering", Category.MISC, -1);
    }

    public String replaceName(String original) {
        if (!isEnabled() || !PlayerUtil.isInGame()) return original;
        String realName = PlayerUtil.player().getGameProfile().getName();
        return original.replace(realName, fakeName.get());
    }

    public String getFakeName() {
        return fakeName.get();
    }
}
