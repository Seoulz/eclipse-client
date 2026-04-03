package dev.eclipse.setting;

import com.google.gson.JsonElement;
import java.util.function.BooleanSupplier;

public abstract class Setting<T> {
    private final String name;
    private final String description;
    protected T value;
    private final T defaultValue;
    private BooleanSupplier visible = () -> true;

    protected Setting(String name, String description, T defaultValue) {
        this.name = name;
        this.description = description;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public T get() {
        return value;
    }

    public void set(T value) {
        if (value == null) {
            return;
        }
        this.value = value;
    }

    public void reset() {
        this.value = defaultValue;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isVisible() {
        return visible.getAsBoolean();
    }

    public Setting<T> visibleWhen(BooleanSupplier supplier) {
        this.visible = supplier;
        return this;
    }

    public abstract JsonElement toJson();

    public abstract void fromJson(JsonElement element);
}
