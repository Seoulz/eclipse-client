package dev.eclipse.gui.hud;

import com.google.gson.JsonObject;
import net.minecraft.client.gui.GuiGraphics;

public abstract class HUDElement {

    private final String name;
    private double x;
    private double y;
    protected double width;
    protected double height;
    private boolean enabled = true;

    protected HUDElement(String name, double defaultX, double defaultY) {
        this.name = name;
        this.x = defaultX;
        this.y = defaultY;
    }

    public abstract void render(GuiGraphics graphics, float tickDelta);

    public String getName() {
        return name;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isHovered(double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + height;
    }

    public JsonObject toJson() {
        JsonObject obj = new JsonObject();
        obj.addProperty("name", name);
        obj.addProperty("x", x);
        obj.addProperty("y", y);
        obj.addProperty("enabled", enabled);
        return obj;
    }

    public void fromJson(JsonObject obj) {
        if (obj.has("x")) x = obj.get("x").getAsDouble();
        if (obj.has("y")) y = obj.get("y").getAsDouble();
        if (obj.has("enabled")) enabled = obj.get("enabled").getAsBoolean();
    }
}
