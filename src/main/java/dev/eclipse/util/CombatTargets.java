package dev.eclipse.util;

import dev.eclipse.config.ConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class CombatTargets {

    private CombatTargets() {}

    public static boolean isFriend(Player p) {
        if (p == null) {
            return false;
        }
        return ConfigManager.getInstance().isFriend(p.getGameProfile().getName());
    }

    /** Nearest hostile player within range, excluding friends and self. */
    public static Player nearestEnemyPlayer(Minecraft mc, LocalPlayer self, double range) {
        if (mc.level == null || self == null) {
            return null;
        }
        Player best = null;
        double bestD = range * range;
        for (Player p : mc.level.players()) {
            if (p == self || !p.isAlive()) {
                continue;
            }
            if (isFriend(p)) {
                continue;
            }
            double d = self.distanceToSqr(p);
            if (d < bestD) {
                bestD = d;
                best = p;
            }
        }
        return best;
    }

    public static boolean validPvpTarget(LivingEntity e, LocalPlayer self, boolean players, boolean friendsOk) {
        if (e == self || !e.isAlive()) {
            return false;
        }
        if (e instanceof Player p) {
            if (!players) {
                return false;
            }
            return friendsOk || !isFriend(p);
        }
        return false;
    }
}
