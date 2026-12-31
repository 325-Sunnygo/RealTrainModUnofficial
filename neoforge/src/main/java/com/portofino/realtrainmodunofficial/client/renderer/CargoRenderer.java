package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.cargo.CargoDefinition;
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

/** コンテナ・火砲 */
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
        var model = com.portofino.realtrainmodunofficial.client.render.PackModels.of(def, def.getModel(), def::getModelSet, com.portofino.realtrainmodunofficial.client.render.PackModels.Kind.OBJECT);
        if (model == null) {
            return;
        }
        var brush = new com.portofino.realtrainmodunofficial.client.render.Brush(poseStack, buffer, packedLight);
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot())));
        try (var state = jp.ngt.ngtlib.renderer.LegacyRenderState.use(
                com.portofino.realtrainmodunofficial.client.render.MaterialPass.SOLID.state(true, def.getModel().smoothing()))) {
            if (entity instanceof EntityArtillery artillery) {
                renderArtillery(artillery, def, model, brush);
            } else {
                com.portofino.realtrainmodunofficial.client.render.MeshDraw.draw(model.mesh, null, model.texture(), 0, brush);
            }
        }
        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    /** 台座 → 旋回 → 俯仰 → 砲身 */
    private static void renderArtillery(EntityArtillery artillery, CargoDefinition def, com.portofino.realtrainmodunofficial.client.render.PackModel model, com.portofino.realtrainmodunofficial.client.render.Brush brush) {
        var config = def.firearm();
        PoseStack poseStack = brush.pose;
        Vec3 n = def.getPartsPosN();
        Vec3 y = def.getPartsPosY();
        Vec3 x = def.getPartsPosX();
        Vec3 b = def.getPartsPosBarrel();
        poseStack.translate(n.x, n.y, n.z);
        renderParts(config.modelPartsN.objects, Vec3.ZERO, model, brush);

        poseStack.translate(y.x, y.y, y.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(artillery.getBarrelYaw()));
        renderParts(config.modelPartsY.objects, y, model, brush);

        poseStack.translate(x.x - y.x, x.y - y.y, x.z - y.z);
        poseStack.mulPose(Axis.XP.rotationDegrees(artillery.getBarrelPitch()));
        renderParts(config.modelPartsX.objects, x, model, brush);

        double recoil = def.getRecoil() * artillery.recoilCount / (double) EntityArtillery.MaxRecoilCount;
        poseStack.translate(b.x - x.x, b.y - x.y, b.z - x.z - recoil);
        renderParts(config.modelPartsBarrel.objects, b, model, brush);
    }

    private static void renderParts(String[] names, Vec3 origin, com.portofino.realtrainmodunofficial.client.render.PackModel model, com.portofino.realtrainmodunofficial.client.render.Brush brush) {
        brush.pose.pushPose();
        brush.pose.translate(-origin.x, -origin.y, -origin.z);
        com.portofino.realtrainmodunofficial.client.render.MeshDraw.draw(model.mesh, jp.ngt.ngtlib.renderer.GLRecorder.sharedNames(new java.util.LinkedHashSet<>(java.util.Arrays.asList(names))),
            model.texture(), 0, brush);
        brush.pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return ResourceLocation.withDefaultNamespace("missingno");
    }
}
