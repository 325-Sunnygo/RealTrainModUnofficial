package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** 実体 (エンティティ) の無い車両を描く。選択画面のプレビューと置物ブロックで使う。 */
public final class StaticVehicleRenderer {
    private StaticVehicleRenderer() {
    }

    /** @param bogies 描く台車の数 (前から) */
    public static void render(VehicleDefinition vehicle, int bogies, float partialTick, PoseStack pose,
                              MultiBufferSource buffer, int light, int overlay) {
        MqoModelLoader.MqoModel model = MqoModelLoader.loadModelForVehicle(vehicle);
        if (model != null) {
            pose.pushPose();
            Vec3 offset = vehicle.getModelOffset();
            pose.translate(offset.x, offset.y, offset.z);
            if (!model.isVoxelModel()) {
                pose.scale(vehicle.getModelScale(), vehicle.getModelScale(), vehicle.getModelScale());
            }
            draw(VehicleScriptRenderers.get(vehicle), model, partialTick, pose, buffer, light, overlay);
            pose.popPose();
        }
        List<VehicleDefinition.BogieDefinition> definitions = vehicle.getBogies();
        if (vehicle.isCarType() || definitions == null) {
            return;
        }
        for (int i = 0; i < Math.min(bogies, definitions.size()); i++) {
            VehicleDefinition.BogieDefinition bogie = definitions.get(i);
            MqoModelLoader.MqoModel bogieModel = MqoModelLoader.loadModelForVehiclePart(vehicle, bogie.modelFile(),
                bogie.textureOverrides(), bogie.scriptPath());
            if (bogieModel == null) {
                continue;
            }
            Vec3 position = bogie.position();
            pose.pushPose();
            pose.translate(position.x, position.y, position.z);
            pose.mulPose(Axis.YP.rotationDegrees(180.0F * i));
            draw(VehicleScriptRenderers.getBogie(vehicle, i, bogie), bogieModel, partialTick, pose, buffer, light, overlay);
            pose.popPose();
        }
    }

    private static void draw(VehicleScriptRenderers.Scripted scripted, MqoModelLoader.MqoModel model, float partialTick,
                             PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        if (scripted == null || !scripted.render(null, partialTick, pose, buffer, light, overlay, model)) {
            plain(model, pose, buffer, light, overlay);
        }
    }

    public static void plain(MqoModelLoader.MqoModel model, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        if (model == null) {
            return;
        }
        MqoModelLoader.renderModelWithoutScript(model, pose, buffer, light, overlay, false, null, null, null);
        if (model.hasTranslucentBatches()) {
            MqoModelLoader.renderModelWithoutScript(model, pose, buffer, light, overlay, true, null, null, null);
        }
    }
}
