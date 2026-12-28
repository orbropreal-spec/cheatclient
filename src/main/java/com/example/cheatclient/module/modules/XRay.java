package com.example.cheatclient.module.modules;

import com.example.cheatclient.module.Module;
import com.example.cheatclient.util.GammaHelper;
import com.example.cheatclient.util.XRayModels;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Рентген: видны только руды. Сама фильтрация находится в XRayModels. */
public class XRay extends Module {
    private boolean previousSmartCull = true;

    public XRay() {
        super("XRay");
    }

    @Override
    protected void onEnable() {
        XRayModels.active = true;
        previousSmartCull = mc.smartCull;
        mc.smartCull = false; // не отсекать «закрытые» секции чанков
        GammaHelper.request(this);
        reload();
    }

    @Override
    protected void onDisable() {
        XRayModels.active = false;
        mc.smartCull = previousSmartCull;
        GammaHelper.release(this);
        reload();
    }

    /** Пересобрать все чанки. */
    private void reload() {
        if (mc.level != null) {
            mc.levelRenderer.allChanged();
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            GammaHelper.apply();
        }
    }
}
