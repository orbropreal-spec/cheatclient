package com.example.cheatclient.config;

import com.example.cheatclient.module.Module;
import com.example.cheatclient.module.ModuleManager;
import com.example.cheatclient.setting.Setting;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraftforge.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Сохранение и загрузка .minecraft/config/cheatclient.json */
public final class ConfigManager {
    private static final Logger LOGGER = LogManager.getLogger("cheatclient");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ConfigManager() {
    }

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("cheatclient.json");
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module module : ModuleManager.all()) {
            JsonObject json = new JsonObject();
            json.addProperty("enabled", module.isEnabled());
            JsonObject settings = new JsonObject();
            for (Setting<?> setting : module.getSettings()) {
                settings.add(setting.getName(), setting.toJson());
            }
            json.add("settings", settings);
            root.add(module.getName(), json);
        }
        try (Writer writer = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
            GSON.toJson(root, writer);
        } catch (Exception e) {
            LOGGER.error("Не удалось сохранить конфиг", e);
        }
    }

    public static void load() {
        if (!Files.exists(file())) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(file(), StandardCharsets.UTF_8)) {
            // В Gson из 1.16.5 нет статического JsonParser.parseReader
            JsonObject root = new JsonParser().parse(reader).getAsJsonObject();
            for (Module module : ModuleManager.all()) {
                if (!root.has(module.getName())) {
                    continue;
                }
                JsonObject json = root.getAsJsonObject(module.getName());
                if (json.has("settings")) {
                    JsonObject settings = json.getAsJsonObject("settings");
                    for (Setting<?> setting : module.getSettings()) {
                        if (settings.has(setting.getName())) {
                            setting.fromJson(settings.get(setting.getName()));
                        }
                    }
                }
                if (json.has("enabled")) {
                    module.setEnabled(json.get("enabled").getAsBoolean());
                }
            }
        } catch (Exception e) {
            // Повреждённый файл не должен ронять игру
            LOGGER.error("Не удалось прочитать конфиг", e);
        }
    }
}
