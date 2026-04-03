package dev.eclipse.util;

public final class TimerUtil {

    private long lastMs;

    public TimerUtil() {
        reset();
    }

    public void reset() {
        lastMs = System.currentTimeMillis();
    }

    public boolean hasElapsed(long ms) {
        return getElapsed() >= ms;
    }

    public long getElapsed() {
        return System.currentTimeMillis() - lastMs;
    }
}
