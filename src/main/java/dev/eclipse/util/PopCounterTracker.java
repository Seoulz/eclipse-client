package dev.eclipse.util;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Shared totem-pop counts for PopCounter module + HUD. */
public final class PopCounterTracker {

    private static final Map<String, Integer> POPS = new ConcurrentHashMap<>();

    private PopCounterTracker() {}

    public static void recordPop(String playerName) {
        if (playerName == null || playerName.isEmpty()) {
            return;
        }
        POPS.merge(playerName, 1, Integer::sum);
    }

    public static int getPops(String playerName) {
        return POPS.getOrDefault(playerName, 0);
    }

    public static Map<String, Integer> snapshot() {
        return Collections.unmodifiableMap(new ConcurrentHashMap<>(POPS));
    }

    public static void clear() {
        POPS.clear();
    }
}
