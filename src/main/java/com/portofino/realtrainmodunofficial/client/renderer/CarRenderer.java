package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.entity.CarEntity;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import static com.portofino.realtrainmodunofficial.RealTrainModUnofficial.MODID;

/** rendering entity vehicleId vehicle model/texture/ … */
@OnlyIn(Dist.CLIENT)
public final class CarRenderer extends EntityRenderer<CarEntity> {
    private static final ResourceLocation FALLBACK_TEXTURE =
        ResourceLocation.fromNamespaceAndPath(MODID, "textures/car/toyota_prius-phv.png");

    public CarRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    @NotNull
    public ResourceLocation getTextureLocation(@NotNull CarEntity entity) {
        return FALLBACK_TEXTURE;
    }

    @Override
    public void render(@NotNull CarEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       @NotNull MultiBufferSource bufferSource, int packedLight) {
        // SRB rendering (MCWrapper.getPosX → renderPosX) Po…
        com.portofino.realtrainmodunofficial.client.ScriptClientCompat.currentRenderPartialTick = partialTick;
        // script Minecraft/Player (field_71462_r )…
        jp.ngt.mccompat.Minecraft.refresh();
        VehicleDefinition def = VehicleRegistry.getById(entity.getVehicleId());
        if (def == null) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot())));
            poseStack.mulPose(Axis.ZP.rotationDegrees(
                Mth.lerp(partialTick, entity.prevRotationRoll, entity.rotationRoll)));
            MissingModels.renderVehicle(poseStack, bufferSource, packedLight);
            poseStack.popPose();
            super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
            return;
        }

        // Legacy behavior.
        var scripted = com.portofino.realtrainmodunofficial.client.render.VehicleScriptRenderers.get(def);
        if (scripted != null) {
            poseStack.pushPose();
            try {
                poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
                // model script ( script )
                MqoModelLoader.MqoModel bodyModel = MqoModelLoader.loadModelForVehicleNoScript(def);
                scripted.render(entity, partialTick, poseStack, bufferSource,
                        packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, bodyModel);
            } catch (Throwable ignored) {
            } finally {
                poseStack.popPose();
            }
        }
        // ★script vehicle model (original rendering )
        if (scripted == null) {
            MqoModelLoader.MqoModel model = MqoModelLoader.loadModelForVehicle(def);
            if (model != null) {
                poseStack.pushPose();
                try {
                    // Legacy behavior.
                    poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
                    poseStack.mulPose(Axis.XP.rotationDegrees(
                        Mth.lerp(partialTick, entity.xRotO, entity.getXRot())));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(
                        Mth.lerp(partialTick, entity.prevRotationRoll, entity.rotationRoll)));
                    poseStack.translate(def.getModelOffset().x, def.getModelOffset().y, def.getModelOffset().z);
                    poseStack.scale(def.getModelScale(), def.getModelScale(), def.getModelScale());
                    MqoModelLoader.renderModel(model, poseStack, bufferSource, packedLight, null, null, entity);
                } catch (Throwable ignored) {
                    // vehicle renderingfailure
                } finally {
                    poseStack.popPose();
                }
            }
        }
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
