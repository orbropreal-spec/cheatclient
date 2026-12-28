package com.example.cheatclient.module.modules;

import com.example.cheatclient.module.Module;
import com.example.cheatclient.setting.BooleanSetting;
import com.example.cheatclient.util.RenderUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Рамки вокруг сущностей, видимые сквозь стены. */
public class ESP extends Module {
    private final BooleanSetting players = add(new BooleanSetting("Игроки", true));
    private final BooleanSetting mobs = add(new BooleanSetting("Враждебные мобы", true));
    private final BooleanSetting others = add(new BooleanSetting("Остальные живые", false));

    public ESP() {
        super("ESP");
    }

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        if (!inGame()) {
            return;
        }
        float partial = event.getPartialTicks();
        RenderUtil.begin(event.getMatrixStack());
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity == mc.player || !(entity instanceof LivingEntity) || !entity.isAlive()) {
                continue;
            }
            int color;
            if (entity instanceof PlayerEntity && players.get()) {
                color = 0xFF33AAFF;
            } else if (entity instanceof IMob && mobs.get()) {
                color = 0xFFFF4444;
            } else if (!(entity instanceof PlayerEntity) && !(entity instanceof IMob) && others.get()) {
                color = 0xFF55FF55;
            } else {
                continue;
            }
            // Интерполяция, чтобы рамка не дёргалась между тиками
            double dx = MathHelper.lerp(partial, entity.xOld, entity.getX()) - entity.getX();
            double dy = MathHelper.lerp(partial, entity.yOld, entity.getY()) - entity.getY();
            double dz = MathHelper.lerp(partial, entity.zOld, entity.getZ()) - entity.getZ();
            AxisAlignedBB box = entity.getBoundingBox().move(dx, dy, dz);
            RenderUtil.box(event.getMatrixStack(), box, color);
        }
        RenderUtil.end(event.getMatrixStack());
    }
}
