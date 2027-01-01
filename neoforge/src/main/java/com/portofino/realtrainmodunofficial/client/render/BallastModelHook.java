package com.portofino.realtrainmodunofficial.client.render;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import jp.ngt.rtm.rail.BlockLargeRailBase;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

/** レールのモデルを道床に差し替え */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT,
    bus = EventBusSubscriber.Bus.MOD)
public final class BallastModelHook {

    private BallastModelHook() {
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        int replaced = 0;
        for (var target : BuiltInRegistries.BLOCK) {
            if (!(target instanceof BlockLargeRailBase)) {
                continue;
            }
            for (BlockState state : target.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation key = net.minecraft.client.renderer.block.BlockModelShaper
                    .stateToModelLocation(state);
                BakedModel original = event.getModels().get(key);
                if (original == null || original instanceof BallastModel) {
                    continue;
                }
                event.getModels().put(key, new BallastModel(original));
                replaced++;
            }
        }
        if (replaced == 0) {
            RealTrainModUnofficial.LOGGER.warn(
                "道床のモデルを差し替えられませんでした (道床が出ません)");
        }
    }
}
