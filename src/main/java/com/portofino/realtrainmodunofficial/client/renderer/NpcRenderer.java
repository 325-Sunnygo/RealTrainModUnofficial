package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.npc.NpcDefinition;
import jp.ngt.rtm.entity.npc.EntityNPC;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** NPC rendering RenderNPC */
public class NpcRenderer extends EntityRenderer<EntityNPC> {

    private final PlayerModel<net.minecraft.world.entity.LivingEntity> playerModel;

    public NpcRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.playerModel = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false);
    }

    @Override
    public void render(EntityNPC entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        NpcDefinition def = entity.getDefinition();
        // (yBodyRot)
        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);

        poseStack.pushPose();
        if (def != null && def.hasModel()) {
            poseStack.mulPose(Axis.YP.rotationDegrees(-bodyYaw));
            MqoModelLoader.MqoModel model = MqoModelLoader.loadModelFromPack(
                def.getPackName(), def.getModelFile(), def.getTextureOverrides(), null, true);
            MqoModelLoader.renderModel(model, poseStack, buffer, packedLight);
        } else {
            // (original texture NPC)
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0F, -1.501F, 0.0F);
            float limbSwing = entity.walkAnimation.position(partialTicks);
            float limbSwingAmount = Math.min(entity.walkAnimation.speed(partialTicks), 1.0F);
            float headYaw = Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot) - bodyYaw;
            float headPitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
            // ★EntityModel.young true
            this.playerModel.young = entity.isBaby();
            this.playerModel.riding = entity.isPassenger();
            this.playerModel.attackTime = entity.getAttackAnim(partialTicks);
            this.playerModel.setupAnim(entity, limbSwing, limbSwingAmount,
                entity.tickCount + partialTicks, headYaw, headPitch);
            this.playerModel.renderToBuffer(poseStack,
                buffer.getBuffer(RenderType.entityCutoutNoCull(this.getTextureLocation(entity))),
                packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        }
        poseStack.popPose();

        MuzzleFlashRenderer.onNpcRendered(entity);
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static final ResourceLocation DEFAULT_SKIN =
        ResourceLocation.withDefaultNamespace("textures/entity/player/wide/steve.png");

    @Override
    public ResourceLocation getTextureLocation(EntityNPC entity) {
        NpcDefinition def = entity.getDefinition();
        if (def == null || def.getSkinTexture().isBlank()) {
            return DEFAULT_SKIN;
        }
        String path = remapLegacyVanillaSkin(def.getSkinTexture());
        ResourceLocation base = DEFAULT_SKIN;
        try {
            ResourceLocation loc = ResourceLocation.fromNamespaceAndPath("minecraft", path);
            if (net.minecraft.client.Minecraft.getInstance().getResourceManager()
                    .getResource(loc).isPresent()) {
                base = loc;
            }
        } catch (Exception ignored) {
            // 1.21 ( only) → inner
        }
        if (base == DEFAULT_SKIN) {
            // set = external texture zip/ from register
            var info = com.portofino.realtrainmodunofficial.client.PackButtonTextureCache
                .get(def.getPackName(), path);
            if (info != null && info.location() != null) {
                base = info.location();
            }
        }
        // ★original 64x32 (leftright same )
        return NpcSkinLoader.getOrConvert(def.getPackName(), path, base);
    }

    /** 1.13 movement */
    private static String remapLegacyVanillaSkin(String path) {
        return switch (path) {
            case "textures/entity/steve.png" -> "textures/entity/player/wide/steve.png";
            case "textures/entity/alex.png" -> "textures/entity/player/slim/alex.png";
            default -> path;
        };
    }
}
