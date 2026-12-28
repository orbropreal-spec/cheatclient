package com.example.cheatclient.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Числовая настройка с диапазоном и шагом. */
public class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(String name, double defaultValue, double min, double max, double step) {
        super(name, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    /** Значение всегда округляется до шага и остаётся в диапазоне. */
    @Override
    public void set(Double newValue) {
        double rounded = Math.round(newValue / step) * step;
        this.value = Math.max(min, Math.min(max, rounded));
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }

    @Override
    public void fromJson(JsonElement json) {
        set(json.getAsDouble());
    }
}
