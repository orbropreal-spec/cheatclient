package com.example.cheatclient.module.modules;

import com.example.cheatclient.module.Module;
import com.example.cheatclient.setting.BooleanSetting;
import com.example.cheatclient.setting.ModeSetting;
import com.example.cheatclient.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Автоатака ближайшей подходящей цели. */
public class KillAura extends Module {
    private final NumberSetting range = add(new NumberSetting("Радиус", 4.0, 2.0, 6.0, 0.1));
    private final NumberSetting cps = add(new NumberSetting("CPS", 8, 1, 20, 1));
    private final ModeSetting targets = add(new ModeSetting("Цели", "Мобы", "Мобы", "Игроки", "Все"));
    private final BooleanSetting cooldown = add(new BooleanSetting("Ждать перезарядку", true));
    private final BooleanSetting walls = add(new BooleanSetting("Сквозь стены", false));

    private long lastAttack;

    public KillAura() {
        super("KillAura");
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !inGame() || mc.screen != null || mc.player.isSpectator()) {
            return;
        }
        // Ограничение частоты (в тике 50 мс, поэтому выше 20 CPS не бывает)
        long now = System.currentTimeMillis();
        if (now - lastAttack < (long) (1000.0 / cps.get())) {
            return;
        }
        if (cooldown.get() && mc.player.getAttackStrengthScale(0.5F) < 1.0F) {
            return;
        }

        LivingEntity target = null;
        float best = range.get().floatValue();
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!isValid(entity)) {
                continue;
            }
            float distance = mc.player.distanceTo(entity);
            if (distance <= best) {
                best = distance;
                target = (LivingEntity) entity;
            }
        }

        if (target != null) {
            mc.gameMode.attack(mc.player, target);
            mc.player.swing(Hand.MAIN_HAND);
            lastAttack = now;
        }
    }

    private boolean isValid(Entity entity) {
        if (entity == mc.player || !(entity instanceof LivingEntity) || !entity.isAlive()) {
            return false;
        }
        boolean player = entity instanceof PlayerEntity;
        boolean hostile = entity instanceof IMob;
        if (player && (entity.isSpectator() || mc.player.isAlliedTo(entity) || targets.is("Мобы"))) {
            return false;
        }
        if (!player && (!hostile || targets.is("Игроки"))) {
            return false;
        }
        return walls.get() || mc.player.canSee(entity);
    }
}
