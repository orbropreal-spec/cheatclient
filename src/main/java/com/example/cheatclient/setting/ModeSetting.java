package com.example.cheatclient.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Arrays;
import java.util.List;

/** Выбор одного режима из списка. */
public class ModeSetting extends Setting<String> {
    private final List<String> modes;

    public ModeSetting(String name, String defaultValue, String... modes) {
        super(name, defaultValue);
        this.modes = Arrays.asList(modes);
    }

    public boolean is(String mode) {
        return value.equals(mode);
    }

    /** Следующий режим по кругу. */
    public void cycle() {
        value = modes.get((modes.indexOf(value) + 1) % modes.size());
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }

    @Override
    public void fromJson(JsonElement json) {
        if (modes.contains(json.getAsString())) {
            value = json.getAsString();
        }
    }
}
