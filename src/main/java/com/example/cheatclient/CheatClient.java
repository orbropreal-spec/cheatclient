package com.example.cheatclient;

import com.example.cheatclient.config.ConfigManager;
import com.example.cheatclient.gui.ClickGuiScreen;
import com.example.cheatclient.gui.Hud;
import com.example.cheatclient.module.ModuleManager;
import com.example.cheatclient.util.XRayModels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.network.FMLNetworkConstants;
import org.apache.commons.lang3.tuple.Pair;
import org.lwjgl.glfw.GLFW;

/** Точка входа мода. */
@Mod(CheatClient.MOD_ID)
public class CheatClient {
    public static final String MOD_ID = "cheatclient";

    private KeyBinding guiKey;

    public CheatClient() {
        // Мод только клиентский: сервер не обязан его иметь
        ModLoadingContext.get().registerExtensionPoint(ExtensionPoint.DISPLAYTEST,
                () -> Pair.of(() -> FMLNetworkConstants.IGNORESERVERONLY, (version, isServer) -> true));

        // На выделенном сервере ничего не делаем
        if (FMLEnvironment.dist != Dist.CLIENT) {
            return;
        }

        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::onClientSetup);
        // Подмена моделей блоков для XRay (событие шины мода)
        FMLJavaModLoadingContext.get().getModEventBus().addListener(XRayModels::onModelBake);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        // Всё, что трогает игру, выполняем в главном потоке
        event.enqueueWork(() -> {
            guiKey = new KeyBinding("key.cheatclient.gui", GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.cheatclient");
            ClientRegistry.registerKeyBinding(guiKey);

            ModuleManager.init();
            ConfigManager.load();

            MinecraftForge.EVENT_BUS.register(this);
            MinecraftForge.EVENT_BUS.register(new Hud());
        });
    }

    /** Открытие ClickGUI по Right Shift. */
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        while (guiKey.consumeClick()) {
            if (mc.screen == null) {
                mc.setScreen(new ClickGuiScreen());
            }
        }
    }
}
