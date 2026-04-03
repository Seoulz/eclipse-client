package dev.eclipse.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.Level;

public final class PlayerUtil {

    private PlayerUtil() {}

    public static Minecraft mc() {
        return Minecraft.getInstance();
    }

    public static LocalPlayer player() {
        return mc().player;
    }

    public static Level world() {
        return mc().level;
    }

    public static boolean isInGame() {
        return player() != null && world() != null;
    }
}
