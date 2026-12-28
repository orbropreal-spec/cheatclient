package com.example.cheatclient.module;

import com.example.cheatclient.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.List;

/**
 * Базовый модуль. Пока модуль включён, он подписан на шину Forge,
 * поэтому каждый наследник обязан иметь хотя бы один @SubscribeEvent.
 */
public abstract class Module {
    protected final Minecraft mc = Minecraft.getInstance();

    private final String name;
    private final List<Setting<?>> settings = new ArrayList<>();
    // volatile: читается из потоков сервера и сборки чанков
    private volatile boolean enabled;

    protected Module(String name) {
        this.name = name;
    }

    protected <S extends Setting<?>> S add(S setting) {
        settings.add(setting);
        return setting;
    }

    public void setEnabled(boolean state) {
        if (state == enabled) {
            return;
        }
        enabled = state;
        if (state) {
            MinecraftForge.EVENT_BUS.register(this);
            onEnable();
        } else {
            MinecraftForge.EVENT_BUS.unregister(this);
            onDisable();
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    /** Вызывается при включении. Игрока и мира может ещё не быть. */
    protected void onEnable() {
    }

    protected void onDisable() {
    }

    /** Есть ли игрок, мир и управление. */
    protected boolean inGame() {
        return mc.player != null && mc.level != null && mc.gameMode != null;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getName() {
        return name;
    }

    public List<Setting<?>> getSettings() {
        return settings;
    }
}
