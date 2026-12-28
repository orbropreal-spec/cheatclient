package com.example.cheatclient.gui;

import com.example.cheatclient.module.Module;
import com.example.cheatclient.module.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Список включённых модулей в правом верхнем углу. */
public class Hud {
    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || mc.options.renderDebug) {
            return;
        }
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int y = 4;
        for (Module module : ModuleManager.all()) {
            if (!module.isEnabled()) {
                continue;
            }
            int x = screenWidth - mc.font.width(module.getName()) - 4;
            mc.font.drawShadow(event.getMatrixStack(), module.getName(), x, y, 0xFF55FFAA);
            y += mc.font.lineHeight + 1;
        }
    }
}
