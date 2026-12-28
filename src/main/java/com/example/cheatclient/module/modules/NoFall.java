package com.example.cheatclient.module.modules;

import com.example.cheatclient.module.Module;
import com.example.cheatclient.util.PacketManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Отмена урона от падения. */
public class NoFall extends Module {
    public NoFall() {
        super("NoFall");
    }

    /** Одиночная игра и LAN-хост: урон считает встроенный сервер. */
    @SubscribeEvent
    public void onFall(LivingFallEvent event) {
        if (mc.player != null && event.getEntityLiving() instanceof PlayerEntity
                && event.getEntityLiving().getUUID().equals(mc.player.getUUID())) {
            event.setCanceled(true);
        }
    }

    /** Удалённый сервер: событие туда не доходит, поэтому шлём пакет «я на земле». */
    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !inGame()) {
            return;
        }
        if (mc.player.fallDistance > 2.0F && !mc.player.isFallFlying()) {
            PacketManager.sendOnGround(true);
        }
    }
}
