package com.example.cheatclient.module.modules;

import com.example.cheatclient.module.Module;
import com.example.cheatclient.setting.BooleanSetting;
import com.example.cheatclient.setting.NumberSetting;
import com.example.cheatclient.util.MoveUtil;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Ускорение передвижения по земле (и по желанию в прыжке). */
public class Speed extends Module {
    private final NumberSetting speed = add(new NumberSetting("Скорость", 0.4, 0.2, 1.5, 0.05));
    private final BooleanSetting inAir = add(new BooleanSetting("В воздухе", true));

    public Speed() {
        super("Speed");
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !inGame()) {
            return;
        }
        if (mc.player.isInWater() || mc.player.isInLava() || mc.player.onClimbable()
                || mc.player.isPassenger() || mc.player.isFallFlying() || mc.player.abilities.flying) {
            return;
        }
        if (!inAir.get() && !mc.player.isOnGround()) {
            return;
        }
        Vector3d horizontal = MoveUtil.direction(mc.player, speed.get());
        if (horizontal.x != 0 || horizontal.z != 0) {
            mc.player.setDeltaMovement(horizontal.x, mc.player.getDeltaMovement().y, horizontal.z);
        }
    }
}
