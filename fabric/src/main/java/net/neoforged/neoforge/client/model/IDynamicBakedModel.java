package net.neoforged.neoforge.client.model;

import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;

/** ブロックごとの値で形が変わるモデル */
public interface IDynamicBakedModel extends BakedModel {
    List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType renderType);

    default ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        return data;
    }

    default ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
        return ChunkRenderTypeSet.of(ItemBlockRenderTypes.getChunkRenderType(state));
    }

    @Override
    default List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
        return this.getQuads(state, side, random, ModelData.EMPTY, null);
    }

    @Override
    default net.minecraft.client.renderer.block.model.ItemTransforms getTransforms() {
        return net.minecraft.client.renderer.block.model.ItemTransforms.NO_TRANSFORMS;
    }

    @Override
    default boolean isVanillaAdapter() {
        return false;
    }

    @Override
    default void emitBlockQuads(BlockAndTintGetter view, BlockState state, BlockPos pos,
                                Supplier<RandomSource> random, RenderContext context) {
        if (!(view.getBlockEntityRenderData(pos) instanceof ModelData data)) {
            return;
        }
        data = this.getModelData(view, pos, state, data);
        var emitter = context.getEmitter();
        for (RenderType layer : this.getRenderTypes(state, random.get(), data)) {
            var material = RendererAccess.INSTANCE.getRenderer().materialFinder().blendMode(BlendMode.fromRenderLayer(layer))
                    .ambientOcclusion(this.useAmbientOcclusion() ? TriState.DEFAULT : TriState.FALSE).find();
            for (int i = 0; i <= Direction.values().length; i++) {
                Direction side = i == 0 ? null : Direction.values()[i - 1];
                for (BakedQuad quad : this.getQuads(state, side, random.get(), data, layer)) {
                    emitter.fromVanilla(quad, material, side);
                    emitter.emit();
                }
            }
        }
    }
}
