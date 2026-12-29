package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.client.PackButtonTextureCache;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.client.render.MachineScriptRenderers;
import com.portofino.realtrainmodunofficial.npc.NpcDefinition;
import jp.ngt.rtm.entity.npc.EntityNPC;
import jp.ngt.rtm.item.ItemGun;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** 本家 RenderNPC */
public class NpcRenderer extends BipedRenderer<EntityNPC> {

    private static final Skin STEVE = new Skin(
        ResourceLocation.withDefaultNamespace("textures/entity/player/wide/steve.png"), true);
    private static final Skin ALEX = new Skin(
        ResourceLocation.withDefaultNamespace("textures/entity/player/wide/alex.png"), true);

    public NpcRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.addLayer(new LightLayer(this));
    }

    @Override
    protected boolean isAiming(EntityNPC entity) {
        return entity.isAimingGun() && entity.getMainHandItem().getItem() instanceof ItemGun;
    }

    @Override
    public void render(EntityNPC entity, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        NpcDefinition def = entity.getDefinition();
        if (def != null && def.hasModel()) {
            this.renderCustomModel(entity, def, partialTick, poseStack, buffer, packedLight);
        } else {
            super.render(entity, yaw, partialTick, poseStack, buffer, packedLight);
        }
        MuzzleFlashRenderer.onNpcRendered(entity);
    }

    /** 向きも手足もスクリプト (NPCPartsRenderer.setRotationAngles) が決める。 */
    private void renderCustomModel(EntityNPC entity, NpcDefinition def, float partialTick, PoseStack poseStack,
                                   MultiBufferSource buffer, int packedLight) {
        MqoModelLoader.MqoModel model = MqoModelLoader.loadModelFromPack(
            def.getPackName(), def.getModelFile(), def.getTextureOverrides(), null, def.isSmoothing());
        if (model == null) {
            return;
        }
        MachineScriptRenderers.Scripted scripted = MachineScriptRenderers.get(def);
        poseStack.pushPose();
        if (scripted == null || !scripted.renderNpc(entity, partialTick, poseStack, buffer, packedLight,
                OverlayTexture.NO_OVERLAY, model)) {
            MqoModelLoader.renderModelWithoutScript(model, poseStack, buffer, packedLight,
                OverlayTexture.NO_OVERLAY, false, null, null, null);
        }
        poseStack.popPose();
    }

    @Override
    protected Skin skin(EntityNPC entity) {
        NpcDefinition def = entity.getDefinition();
        if (def == null) {
            return STEVE;
        }
        // 1.13 で場所が変わったバニラのスキン
        return switch (def.getSkinTexture()) {
            case "", "textures/entity/steve.png" -> STEVE;
            case "textures/entity/alex.png" -> ALEX;
            default -> {
                var info = PackButtonTextureCache.get(def.getPackName(), def.getSkinTexture());
                yield info == null || info.location() == null ? STEVE
                    : new Skin(info.location(), info.height() == info.width());
            }
        };
    }

    /** 本家 shouldRenderPass: 発光テクスチャの加算描画 */
    private static final class LightLayer extends RenderLayer<EntityNPC, HumanoidModel<EntityNPC>> {
        LightLayer(RenderLayerParent<EntityNPC, HumanoidModel<EntityNPC>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, EntityNPC entity,
                           float limbSwing, float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
            NpcDefinition def = entity.getDefinition();
            if (def == null || def.getLightTexture().isBlank()) {
                return;
            }
            var info = PackButtonTextureCache.get(def.getPackName(), def.getLightTexture());
            if (info != null && info.location() != null) {
                this.getParentModel().renderToBuffer(poseStack, buffer.getBuffer(RenderType.eyes(info.location())),
                    0xF000F0, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            }
        }
    }
}
