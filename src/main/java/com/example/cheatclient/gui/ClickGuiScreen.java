package com.example.cheatclient.gui;

import com.example.cheatclient.config.ConfigManager;
import com.example.cheatclient.module.Module;
import com.example.cheatclient.module.ModuleManager;
import com.example.cheatclient.setting.BooleanSetting;
import com.example.cheatclient.setting.ModeSetting;
import com.example.cheatclient.setting.NumberSetting;
import com.example.cheatclient.setting.Setting;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.StringTextComponent;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** ЛКМ — вкл/выкл, ПКМ — настройки, колесо — прокрутка. */
public class ClickGuiScreen extends Screen {
    private static final int WIDTH = 180;
    private static final int ROW = 16;
    // Какие модули развёрнуты (помним между открытиями)
    private static final Set<Module> EXPANDED = new HashSet<>();

    private int scroll;
    private NumberSetting dragging;

    public ClickGuiScreen() {
        super(new StringTextComponent("CheatClient"));
    }

    /** Строка списка: модуль (setting == null) или его настройка. */
    private static final class Line {
        final Module module;
        final Setting<?> setting;

        Line(Module module, Setting<?> setting) {
            this.module = module;
            this.setting = setting;
        }
    }

    private List<Line> lines() {
        List<Line> lines = new ArrayList<>();
        for (Module module : ModuleManager.all()) {
            lines.add(new Line(module, null));
            if (EXPANDED.contains(module)) {
                for (Setting<?> setting : module.getSettings()) {
                    lines.add(new Line(module, setting));
                }
            }
        }
        return lines;
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return 30 - scroll;
    }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(stack);
        int x = left();
        int y = top();
        drawCenteredString(stack, font, "CheatClient", width / 2, y - 14, 0xFFFFFF);
        for (Line line : lines()) {
            boolean header = line.setting == null;
            fill(stack, x, y, x + WIDTH, y + ROW - 1, header ? 0xE0202028 : 0xC0141418);
            if (header) {
                checkbox(stack, x + 4, y + 3, line.module.isEnabled());
                font.drawShadow(stack, line.module.getName(), x + 18, y + 4, 0xFFFFFF);
                if (!line.module.getSettings().isEmpty()) {
                    font.drawShadow(stack, EXPANDED.contains(line.module) ? "-" : "+", x + WIDTH - 10, y + 4, 0xAAAAAA);
                }
            } else {
                drawSetting(stack, line.setting, x, y);
            }
            y += ROW;
        }
    }

    private void checkbox(MatrixStack stack, int x, int y, boolean checked) {
        fill(stack, x, y, x + 9, y + 9, 0xFF888888);
        fill(stack, x + 1, y + 1, x + 8, y + 8, checked ? 0xFF33CC77 : 0xFF202020);
    }

    private void drawSetting(MatrixStack stack, Setting<?> setting, int x, int y) {
        if (setting instanceof BooleanSetting) {
            checkbox(stack, x + 12, y + 3, ((BooleanSetting) setting).get());
            font.drawShadow(stack, setting.getName(), x + 26, y + 4, 0xCCCCCC);
        } else if (setting instanceof NumberSetting) {
            NumberSetting number = (NumberSetting) setting;
            double part = (number.get() - number.getMin()) / (number.getMax() - number.getMin());
            // Заполненная часть слайдера
            fill(stack, x + 8, y, x + 8 + (int) (part * (WIDTH - 16)), y + ROW - 1, 0xFF2A6F4F);
            String text = String.format(Locale.ROOT, "%s: %.2f", number.getName(), number.get());
            font.drawShadow(stack, text, x + 12, y + 4, 0xFFFFFF);
        } else if (setting instanceof ModeSetting) {
            font.drawShadow(stack, setting.getName() + ": " + ((ModeSetting) setting).get(), x + 12, y + 4, 0x88CCFF);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = left();
        int y = top();
        for (Line line : lines()) {
            if (mouseX >= x && mouseX < x + WIDTH && mouseY >= y && mouseY < y + ROW) {
                if (line.setting == null) {
                    if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                        line.module.toggle();
                    } else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT && !EXPANDED.remove(line.module)) {
                        EXPANDED.add(line.module);
                    }
                } else if (line.setting instanceof BooleanSetting) {
                    BooleanSetting bool = (BooleanSetting) line.setting;
                    bool.set(!bool.get());
                } else if (line.setting instanceof ModeSetting) {
                    ((ModeSetting) line.setting).cycle();
                } else if (line.setting instanceof NumberSetting) {
                    dragging = (NumberSetting) line.setting;
                    slide(mouseX);
                }
                return true;
            }
            y += ROW;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void slide(double mouseX) {
        double part = (mouseX - left() - 8) / (WIDTH - 16);
        dragging.set(dragging.getMin() + part * (dragging.getMax() - dragging.getMin()));
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging != null) {
            slide(mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int max = Math.max(0, lines().size() * ROW + 40 - height);
        scroll = Math.max(0, Math.min(max, scroll - (int) (delta * ROW)));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    /** Сохраняем конфиг при любом закрытии экрана. */
    @Override
    public void removed() {
        ConfigManager.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
