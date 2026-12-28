package com.example.cheatclient.util;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.OreBlock;
import net.minecraft.block.RedstoneOreBlock;
import net.minecraft.client.renderer.model.BakedQuad;
import net.minecraft.client.renderer.model.IBakedModel;
import net.minecraft.client.renderer.model.ModelResourceLocation;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.IModelData;
import net.minecraftforge.common.Tags;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * XRay без Mixin: каждая модель блока заворачивается в обёртку.
 * BlockEvent для этого не подходит — он не влияет на отрисовку.
 */
public final class XRayModels {
    public static volatile boolean active;

    private XRayModels() {
    }

    public static void onModelBake(ModelBakeEvent event) {
        for (Map.Entry<ResourceLocation, IBakedModel> entry : event.getModelRegistry().entrySet()) {
            ResourceLocation id = entry.getKey();
            // Только модели блоков в мире, предметы в инвентаре не трогаем
            if (id instanceof ModelResourceLocation
                    && !"inventory".equals(((ModelResourceLocation) id).getVariant())) {
                entry.setValue(new Wrapper(entry.getValue()));
            }
        }
    }

    private static boolean isOre(BlockState state) {
        return state.getBlock() instanceof OreBlock
                || state.getBlock() instanceof RedstoneOreBlock
                || state.getBlock() == Blocks.ANCIENT_DEBRIS
                || state.getBlock() == Blocks.SPAWNER
                || state.is(Tags.Blocks.ORES); // руды из других модов
    }

    private static final class Wrapper extends BakedModelWrapper<IBakedModel> {
        private Wrapper(IBakedModel original) {
            super(original);
        }

        @Nonnull
        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                        @Nonnull Random rand, @Nonnull IModelData data) {
            if (!active || state == null) {
                return super.getQuads(state, side, rand, data);
            }
            // Обычные блоки не рисуем вовсе
            if (!isOre(state) || side != null) {
                return Collections.emptyList();
            }
            // У руды все грани отдаём как «неотсекаемые», иначе соседний камень их скроет
            List<BakedQuad> quads = new ArrayList<>(super.getQuads(state, null, rand, data));
            for (Direction direction : Direction.values()) {
                quads.addAll(super.getQuads(state, direction, rand, data));
            }
            return quads;
        }

        @Override
        public boolean isAmbientOcclusion(BlockState state) {
            return !active && super.isAmbientOcclusion(state);
        }
    }
}
