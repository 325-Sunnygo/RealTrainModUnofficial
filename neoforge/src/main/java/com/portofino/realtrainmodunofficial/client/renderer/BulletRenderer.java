package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import jp.ngt.rtm.entity.EntityBullet;
import jp.ngt.rtm.item.ItemAmmunition.BulletType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** 弾 */
public class BulletRenderer extends EntityRenderer<EntityBullet> {

    private static final String MODEL_CANNON = "models/entity/cannonball.obj";
    private static final String TEX_CANNON = "textures/entity/cannonball.png";
    private static final String MODEL_ROCKET = "models/entity/200mm_rocket.mqo";
    private static final String TEX_ROCKET = "textures/entity/200mm_rocket.png";

    private static final jp.ngt.ngtlib.renderer.LegacyRenderState.Snapshot TRACER = tracer();
    private static final java.util.Map<String, com.portofino.realtrainmodunofficial.client.model.ModelMesh> MESHES = new java.util.HashMap<>();

    private static jp.ngt.ngtlib.renderer.LegacyRenderState.Snapshot tracer() {
        var state = new jp.ngt.ngtlib.renderer.LegacyRenderState();
        state.enable(jp.ngt.ngtlib.renderer.LegacyRenderState.LIGHTING, false);
        state.enable(jp.ngt.ngtlib.renderer.LegacyRenderState.TEXTURE, false);
        return state.snapshot();
    }

    /** mod に入っているモデル */
    private static com.portofino.realtrainmodunofficial.client.model.ModelMesh mesh(String path) {
        return MESHES.computeIfAbsent(path, key -> {
            try (var in = com.portofino.realtrainmodunofficial.util.BundledResourceStreams.open(BulletRenderer.class,
                    "/assets/" + com.portofino.realtrainmodunofficial.RealTrainModUnofficial.MODID + "/" + key)) {
                var model = jp.ngt.ngtlib.renderer.model.ModelLoader.read(in.readAllBytes(), null, key,
                    jp.ngt.ngtlib.renderer.model.VecAccuracy.MEDIUM, 4);
                return new com.portofino.realtrainmodunofficial.client.model.ModelMesh(() -> model, false);
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    public BulletRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(EntityBullet entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(
            Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(
            Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-90.0F));

        BulletType type = entity.getBulletType();
        boolean brightBullet = (type == BulletType.rifle_5_56mm || type == BulletType.rifle_7_62mm
            || type == BulletType.rifle_12_7mm) && entity.getCanBreakBlock();

        var brush = new com.portofino.realtrainmodunofficial.client.render.Brush(poseStack, buffer, packedLight);
        if (brightBullet) {
            if (type == BulletType.rifle_12_7mm) {
                poseStack.scale(0.1F, 1.5F, 0.1F);
            } else {
                poseStack.scale(0.05F, 0.75F, 0.05F);
            }
            // 画像なしで光る黄色 (本家)
            brush.light = net.minecraft.client.renderer.LightTexture.FULL_BRIGHT;
            brush.color(1.0F, 1.0F, 0.25F, 1.0F);
            try (var state = jp.ngt.ngtlib.renderer.LegacyRenderState.use(TRACER)) {
                com.portofino.realtrainmodunofficial.client.render.MeshDraw.draw(mesh(MODEL_CANNON), null, null, 0, brush);
            }
        } else {
            String modelPath = MODEL_CANNON;
            String texPath = TEX_CANNON;
            if (type == BulletType.handgun_9mm || type == BulletType.rifle_5_56mm
                || type == BulletType.rifle_7_62mm) {
                poseStack.scale(0.05F, 0.05F, 0.05F);
            } else if (type == BulletType.rifle_12_7mm) {
                poseStack.scale(0.1F, 0.1F, 0.1F);
            } else if (type == BulletType.rocket) {
                modelPath = MODEL_ROCKET;
                texPath = TEX_ROCKET;
            }
            try (var state = jp.ngt.ngtlib.renderer.LegacyRenderState.use(com.portofino.realtrainmodunofficial.client.render.MaterialPass.SOLID.state(true, false))) {
                com.portofino.realtrainmodunofficial.client.render.MeshDraw.draw(mesh(modelPath), null, ResourceLocation.fromNamespaceAndPath(
                    com.portofino.realtrainmodunofficial.RealTrainModUnofficial.MODID, texPath), 0, brush);
            }
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityBullet entity) {
        return ResourceLocation.withDefaultNamespace("missingno");
    }
}
