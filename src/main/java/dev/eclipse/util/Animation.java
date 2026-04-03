package dev.eclipse.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class Animation {

    private static final Object DEFAULT_KEY = new Object();
    private static final Map<Object, Long> LAST_NANOS = new ConcurrentHashMap<>();

    private Animation() {}

    public static double animate(double current, double target, double speed) {
        return animate(DEFAULT_KEY, current, target, speed);
    }

    public static double animate(Object key, double current, double target, double speed) {
        long now = System.nanoTime();
        Long last = LAST_NANOS.put(key, now);
        double dt = last == null ? 16.0 / 1000.0 : (now - last) / 1_000_000_000.0;
        double factor = Math.min(1.0, speed * dt);
        return current + (target - current) * factor;
    }

    public static double ease(double t, EaseType type) {
        t = Math.max(0.0, Math.min(1.0, t));
        return switch (type) {
            case LINEAR -> t;
            case EASE_IN_OUT -> t * t * (3.0 - 2.0 * t);
            case EASE_OUT_CUBIC -> 1.0 - Math.pow(1.0 - t, 3.0);
            case EASE_OUT_BACK -> {
                double c1 = 1.70158;
                double c3 = c1 + 1.0;
                yield 1.0 + c3 * Math.pow(t - 1.0, 3.0) + c1 * Math.pow(t - 1.0, 2.0);
            }
            case EASE_OUT_ELASTIC -> {
                if (t <= 0.0) {
                    yield 0.0;
                }
                if (t >= 1.0) {
                    yield 1.0;
                }
                yield Math.pow(2.0, -10.0 * t) * Math.sin((t * 10.0 - 0.75) * (2.0 * Math.PI / 3.0)) + 1.0;
            }
        };
    }

    public enum EaseType {
        LINEAR,
        EASE_IN_OUT,
        EASE_OUT_CUBIC,
        EASE_OUT_BACK,
        EASE_OUT_ELASTIC
    }
}
