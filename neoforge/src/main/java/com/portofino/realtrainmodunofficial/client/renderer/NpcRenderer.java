package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.client.PackButtonTextureCache;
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

/** NPC */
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

    /** 動きはスクリプトが決める */
    private void renderCustomModel(EntityNPC entity, NpcDefinition def, float partialTick, PoseStack poseStack,
                                   MultiBufferSource buffer, int packedLight) {
        var model = com.portofino.realtrainmodunofficial.client.render.PackModels.of(def, def.getModel(), def::getModelSet, com.portofino.realtrainmodunofficial.client.render.PackModels.Kind.OBJECT);
        // 通常パスだけ (本家)
        if (model != null) {
            model.draw(entity, 0, com.portofino.realtrainmodunofficial.client.render.MaterialPass.SOLID, def.getModel().culling(), partialTick, 0,
                new com.portofino.realtrainmodunofficial.client.render.Brush(poseStack, buffer, packedLight));
        }
    }

    @Override
    protected Skin skin(EntityNPC entity) {
        NpcDefinition def = entity.getDefinition();
        if (def == null) {
            return STEVE;
        }
        // 1.13 で場所が変わった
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

    /** 発光画像を加算 */
    private static final class LightLayer extends RenderLayer<EntityNPC, HumanoidModel<EntityNPC>> {
        /** 光らせて足す (本家) */
        private static final jp.ngt.ngtlib.renderer.LegacyRenderState.Snapshot ADDITIVE = additive();

        private static jp.ngt.ngtlib.renderer.LegacyRenderState.Snapshot additive() {
            var state = new jp.ngt.ngtlib.renderer.LegacyRenderState();
            state.enable(jp.ngt.ngtlib.renderer.LegacyRenderState.LIGHTING, false);
            state.enable(jp.ngt.ngtlib.renderer.LegacyRenderState.ALPHA_TEST, false);
            state.enable(jp.ngt.ngtlib.renderer.LegacyRenderState.BLEND, true);
            state.blend(1, 1);
            return state.snapshot();
        }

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
                try (var state = jp.ngt.ngtlib.renderer.LegacyRenderState.use(ADDITIVE)) {
                    this.getParentModel().renderToBuffer(poseStack, com.portofino.realtrainmodunofficial.client.render.RailwayRenderer.vertices(buffer, info.location(),
                        com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS), 0xF000F0, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
                }
            }
        }
    }
}
