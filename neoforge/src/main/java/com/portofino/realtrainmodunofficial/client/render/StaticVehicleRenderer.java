package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import net.minecraft.client.renderer.MultiBufferSource;

/** 実体の無い車両を描く (プレビュー・置物) */
public final class StaticVehicleRenderer {
    private StaticVehicleRenderer() {
    }

    /** bogies: 描く台車の数 (前から) */
    public static void render(VehicleDefinition vehicle, int bogies, float partialTick, PoseStack pose,
                              MultiBufferSource buffer, int light, int overlay) {
        PackModel model = PackModels.of(vehicle, vehicle.getModel(), vehicle::getModelSet, PackModels.Kind.VEHICLE);
        var config = vehicle.getModelSet().getConfig() instanceof jp.ngt.rtm.modelpack.cfg.ModelConfig c ? c : null;
        if (model != null && config != null) {
            pose.pushPose();
            pose.translate(config.offset[0], config.offset[1], config.offset[2]);
            model.drawObject(null, config.doCulling, partialTick, new Brush(pose, buffer, light, overlay), false);
            pose.popPose();
        }
        var train = vehicle.getTrainConfig();
        if (train == null) return;
        float[][] positions = train.getBogiePos();
        for (int i = 0; i < Math.min(bogies, 2); i++) {
            pose.pushPose();
            pose.translate(positions[i][0], positions[i][1], positions[i][2]);
            pose.mulPose(Axis.YP.rotationDegrees(180.0F * i));
            VehicleBody.drawBogie(vehicle, i, null, partialTick, new Brush(pose, buffer, light, overlay));
            pose.popPose();
        }
    }
}
