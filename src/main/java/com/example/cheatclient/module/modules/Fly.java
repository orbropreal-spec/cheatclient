package com.example.cheatclient.module.modules;

import com.example.cheatclient.module.Module;
import com.example.cheatclient.setting.ModeSetting;
import com.example.cheatclient.setting.NumberSetting;
import com.example.cheatclient.util.MoveUtil;
import com.example.cheatclient.util.PacketManager;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Полёт в выживании: vanilla, packet, glide. */
public class Fly extends Module {
    private final ModeSetting mode = add(new ModeSetting("Режим", "Vanilla", "Vanilla", "Packet", "Glide"));
    private final NumberSetting speed = add(new NumberSetting("Скорость", 1.0, 0.1, 3.0, 0.1));
    private final NumberSetting fall = add(new NumberSetting("Падение (Glide)", 0.05, 0.01, 0.5, 0.01));

    // Выдавали ли мы способность летать (чтобы корректно её забрать)
    private boolean gaveFlight;

    public Fly() {
        super("Fly");
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !inGame() || mc.player.isSpectator()) {
            return;
        }
        if (!mode.is("Vanilla")) {
            resetAbilities(); // если режим сменили на лету
        }

        if (mode.is("Vanilla")) {
            mc.player.abilities.mayfly = true;
            mc.player.abilities.flying = true;
            // 0.05 — стандартная скорость полёта
            mc.player.abilities.setFlyingSpeed(0.05F * speed.get().floatValue());
            gaveFlight = true;
        } else if (mode.is("Packet")) {
            double vertical = 0;
            if (mc.options.keyJump.isDown()) {
                vertical += speed.get() * 0.5;
            }
            if (mc.options.keyShift.isDown()) {
                vertical -= speed.get() * 0.5;
            }
            Vector3d horizontal = MoveUtil.direction(mc.player, speed.get() * 0.5);
            mc.player.setDeltaMovement(horizontal.x, vertical, horizontal.z);
            // Дополнительно сообщаем серверу следующую позицию
            PacketManager.sendPosition(mc.player.getX() + horizontal.x,
                    mc.player.getY() + vertical,
                    mc.player.getZ() + horizontal.z, false);
        } else {
            Vector3d motion = mc.player.getDeltaMovement();
            if (!mc.player.isOnGround() && motion.y < -fall.get()) {
                mc.player.setDeltaMovement(motion.x, -fall.get(), motion.z);
            }
        }
    }

    private void resetAbilities() {
        if (!gaveFlight || mc.player == null) {
            return;
        }
        boolean natural = mc.player.isCreative() || mc.player.isSpectator();
        mc.player.abilities.mayfly = natural;
        mc.player.abilities.flying = mc.player.isSpectator();
        mc.player.abilities.setFlyingSpeed(0.05F);
        gaveFlight = false;
    }

    @Override
    protected void onDisable() {
        resetAbilities();
    }
}
