package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.cargo.CargoDefinition;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import jp.ngt.rtm.entity.train.parts.EntityArtillery;
import jp.ngt.rtm.entity.train.parts.EntityCargoWithModel;
import com.portofino.realtrainmodunofficial.client.RtmViewMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class CargoRenderer<T extends EntityCargoWithModel> extends EntityRenderer<T> {

    public CargoRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        CargoDefinition def = entity.getDefinition();
        if (def == null) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot())));
            MissingModels.renderBox(poseStack, buffer, packedLight);
            poseStack.popPose();
            return;
        }
        if (entity instanceof EntityArtillery && def.isFpvMode() && entity.hasPassenger(Minecraft.getInstance().player)
                && RtmViewMode.get() == RtmViewMode.ARTILLERY) {
            return;
        }
        if (def.getModelFile() == null || def.getModelFile().isBlank()) {
            return;
        }
        MqoModelLoader.MqoModel model = MqoModelLoader.loadModelFromPack(
            def.getPackName(), def.getModelFile(), def.getTextureOverrides(), null, jp.ngt.rtm.RTMConfig.smoothing);
        if (model == null) {
            return;
        }

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(
            Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot())));
        if (entity instanceof EntityArtillery artillery) {
            renderArtillery(artillery, def, model, poseStack, buffer, packedLight);
        } else {
            MqoModelLoader.renderModel(model, poseStack, buffer, packedLight);
        }
        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    /** 台座 → 旋回部 → 俯仰部 → 砲身 の順に、親の動きを引き継いで描く。 */
    private static void renderArtillery(EntityArtillery artillery, CargoDefinition def, MqoModelLoader.MqoModel model,
                                        PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        Vec3 n = def.getPartsPosN();
        Vec3 y = def.getPartsPosY();
        Vec3 x = def.getPartsPosX();
        Vec3 b = def.getPartsPosBarrel();
        poseStack.translate(n.x, n.y, n.z);
        renderParts(def, 0, Vec3.ZERO, model, poseStack, buffer, packedLight);

        poseStack.translate(y.x, y.y, y.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(artillery.getBarrelYaw()));
        renderParts(def, 1, y, model, poseStack, buffer, packedLight);

        poseStack.translate(x.x - y.x, x.y - y.y, x.z - y.z);
        poseStack.mulPose(Axis.XP.rotationDegrees(artillery.getBarrelPitch()));
        renderParts(def, 2, x, model, poseStack, buffer, packedLight);

        double recoil = def.getRecoil() * artillery.recoilCount / (double) EntityArtillery.MaxRecoilCount;
        poseStack.translate(b.x - x.x, b.y - x.y, b.z - x.z - recoil);
        renderParts(def, 3, b, model, poseStack, buffer, packedLight);
    }

    private static void renderParts(CargoDefinition def, int part, Vec3 origin, MqoModelLoader.MqoModel model,
                                    PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(-origin.x, -origin.y, -origin.z);
        model.renderNamedGroups(poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY, false, def.getPartsObjects(part));
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return ResourceLocation.withDefaultNamespace("missingno");
    }
}
