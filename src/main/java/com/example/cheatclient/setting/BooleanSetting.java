package com.example.cheatclient.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Настройка да/нет. */
public class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, boolean defaultValue) {
        super(name, defaultValue);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }

    @Override
    public void fromJson(JsonElement json) {
        set(json.getAsBoolean());
    }
}
