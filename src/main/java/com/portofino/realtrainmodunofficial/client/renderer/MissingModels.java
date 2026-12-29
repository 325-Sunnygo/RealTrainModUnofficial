package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** パックが無い車両の見た目。本家のダミー ModelSet (ModelTrain_kiha600) と renderMissingModel の移植。 */
public final class MissingModels {
    /** 本家は存在しない textures/train/hoge.png を指定し、ピンクと黒の欠落テクスチャを出している。
     *  1.21 の欠落テクスチャは市松が左右逆なので、UV を半分ずらして同じ色の並びにする。 */
    private static final RenderType BODY_TYPE = RenderType.entityCutoutNoCull(MissingTextureAtlasSprite.getLocation());
    private static final RenderType BOX_TYPE = RenderType.entityCutoutNoCull(
            ResourceLocation.fromNamespaceAndPath("rtm", "textures/missing.png"));

    private static final ModelPart BODY = bake(1024, 1024, CubeListBuilder.create().mirror()
            .texOffs(512, 208).addBox(-158F, 0F, -21F, 316F, 16F, 42F)
            .texOffs(512, 351).addBox(-157F, 0F, -20F, 314F, 10F, 40F)
            .texOffs(512, 266).addBox(-159F, -41F, -22F, 318F, 41F, 44F)
            .texOffs(512, 0).addBox(-160F, -41F, -23F, 320F, 41F, 46F)
            .texOffs(512, 87).addBox(-160F, -42F, -22F, 320F, 1F, 44F)
            .texOffs(512, 132).addBox(-160F, -43F, -20F, 320F, 1F, 40F)
            .texOffs(512, 173).addBox(-160F, -44F, -17F, 320F, 1F, 34F));
    private static final ModelPart BOX = bake(64, 32, CubeListBuilder.create().mirror()
            .texOffs(0, 0).addBox(-8F, -8F, -8F, 16F, 16F, 16F));

    private MissingModels() {
    }

    private static ModelPart bake(int width, int height, CubeListBuilder cubes) {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("main", cubes, PartPose.ZERO);
        return LayerDefinition.create(mesh, width, height).bakeRoot();
    }

    /** 車体。呼び出し側で車両の向きを適用しておく。 */
    static void renderVehicle(PoseStack pose, MultiBufferSource buffer, int light) {
        pose.pushPose();
        pose.scale(1.0F, -1.0F, -1.0F);
        pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        BODY.render(pose, buffer.getBuffer(BODY_TYPE), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    /** 台車・コンテナなど (本家 ClientProxy.renderMissingModel)。 */
    static void renderBox(PoseStack pose, MultiBufferSource buffer, int light) {
        BOX.render(pose, buffer.getBuffer(BOX_TYPE), light, OverlayTexture.NO_OVERLAY);
    }
}
