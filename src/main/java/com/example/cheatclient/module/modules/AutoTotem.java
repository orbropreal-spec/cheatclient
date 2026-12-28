package com.example.cheatclient.module.modules;

import com.example.cheatclient.module.Module;
import com.example.cheatclient.setting.NumberSetting;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.item.Items;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Держит тотем бессмертия во второй руке. */
public class AutoTotem extends Module {
    private final NumberSetting delay = add(new NumberSetting("Задержка (тики)", 2, 0, 20, 1));
    private int timer;

    public AutoTotem() {
        super("AutoTotem");
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !inGame() || mc.player.isSpectator()) {
            return;
        }
        // Не вмешиваемся, пока открыт сундук или другой контейнер
        if (mc.player.containerMenu != mc.player.inventoryMenu) {
            return;
        }
        if (mc.player.getOffhandItem().getItem() == Items.TOTEM_OF_UNDYING) {
            timer = delay.get().intValue();
            return;
        }
        if (timer > 0) {
            timer--;
            return;
        }
        for (int i = 0; i < mc.player.inventory.items.size(); i++) {
            if (mc.player.inventory.items.get(i).getItem() == Items.TOTEM_OF_UNDYING) {
                // Хотбар (0-8) в контейнере инвентаря — это слоты 36-44
                int slot = i < 9 ? 36 + i : i;
                // SWAP с кнопкой 40 — обмен со второй рукой
                mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId,
                        slot, 40, ClickType.SWAP, mc.player);
                timer = delay.get().intValue();
                return;
            }
        }
    }
}
