package com.example.cheatclient.util;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;
import org.lwjgl.opengl.GL11;

import java.util.OptionalDouble;

/** Рисование линий в мире поверх блоков через IRenderTypeBuffer. */
public final class RenderUtil {
    private RenderUtil() {
    }

    /** Наследуемся от RenderType, чтобы получить доступ к protected-состояниям. */
    private static final class EspType extends RenderType {
        private EspType(String name, VertexFormat format, int mode, int size, boolean crumbling,
                        boolean sort, Runnable setup, Runnable clear) {
            super(name, format, mode, size, crumbling, sort, setup, clear);
        }

        /** Линии без проверки глубины: видны сквозь стены. */
        private static final RenderType LINES = RenderType.create("cheatclient_esp_lines",
                DefaultVertexFormats.POSITION_COLOR, GL11.GL_LINES, 256,
                RenderType.State.builder()
                        .setLineState(new RenderState.LineState(OptionalDouble.of(2.0)))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setTextureState(NO_TEXTURE)
                        .setDepthTestState(NO_DEPTH_TEST)
                        .setWriteMaskState(COLOR_WRITE)
                        .createCompositeState(false));
    }

    private static IRenderTypeBuffer.Impl buffers() {
        return Minecraft.getInstance().renderBuffers().bufferSource();
    }

    /** Сдвиг в координаты мира. */
    public static void begin(MatrixStack stack) {
        ActiveRenderInfo camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vector3d pos = camera.getPosition();
        stack.pushPose();
        stack.translate(-pos.x, -pos.y, -pos.z);
    }

    /** Отрисовать накопленные линии. */
    public static void end(MatrixStack stack) {
        buffers().endBatch(EspType.LINES);
        stack.popPose();
    }

    /** Каркас параллелепипеда, цвет в формате ARGB. */
    public static void box(MatrixStack stack, AxisAlignedBB box, int argb) {
        IVertexBuilder builder = buffers().getBuffer(EspType.LINES);
        WorldRenderer.renderLineBox(stack, builder, box,
                (argb >> 16 & 255) / 255.0F, (argb >> 8 & 255) / 255.0F,
                (argb & 255) / 255.0F, (argb >>> 24) / 255.0F);
    }
}
