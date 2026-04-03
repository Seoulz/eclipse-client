package dev.eclipse.util;

import com.google.gson.JsonObject;

public final class Waypoint {

    private final String name;
    private final int x;
    private final int y;
    private final int z;
    private final String dimension;
    private final int color;
    private final boolean enabled;

    public Waypoint(String name, int x, int y, int z, String dimension, int color, boolean enabled) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;
        this.dimension = dimension;
        this.color = color;
        this.enabled = enabled;
    }

    public String getName() {
        return name;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    public String getDimension() {
        return dimension;
    }

    public int getColor() {
        return color;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public JsonObject toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("name", name);
        o.addProperty("x", x);
        o.addProperty("y", y);
        o.addProperty("z", z);
        o.addProperty("dimension", dimension);
        o.addProperty("color", color);
        o.addProperty("enabled", enabled);
        return o;
    }

    public static Waypoint fromJson(JsonObject o) {
        String name = o.has("name") ? o.get("name").getAsString() : "";
        int x = o.has("x") ? o.get("x").getAsInt() : 0;
        int y = o.has("y") ? o.get("y").getAsInt() : 0;
        int z = o.has("z") ? o.get("z").getAsInt() : 0;
        String dimension = o.has("dimension") ? o.get("dimension").getAsString() : "overworld";
        int color = o.has("color") ? o.get("color").getAsInt() : 0xFFFFFFFF;
        boolean enabled = !o.has("enabled") || o.get("enabled").getAsBoolean();
        return new Waypoint(name, x, y, z, dimension, color, enabled);
    }

    public double distanceTo(double px, double py, double pz) {
        double dx = x + 0.5 - px;
        double dy = y + 0.5 - py;
        double dz = z + 0.5 - pz;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}
