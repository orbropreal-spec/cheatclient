package com.example.cheatclient.module.modules;

import com.example.cheatclient.module.Module;
import com.example.cheatclient.util.GammaHelper;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Максимальная яркость. */
public class Fullbright extends Module {
    public Fullbright() {
        super("Fullbright");
    }

    @Override
    protected void onEnable() {
        GammaHelper.request(this);
    }

    @Override
    protected void onDisable() {
        GammaHelper.release(this);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            GammaHelper.apply();
        }
    }
}
