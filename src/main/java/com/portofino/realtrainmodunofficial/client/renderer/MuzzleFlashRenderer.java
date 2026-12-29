package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import jp.ngt.rtm.entity.npc.EntityNPC;
import jp.ngt.rtm.item.ItemGun;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.ArrayList;
import java.util.List;

/** 銃の発砲炎 (本家 RenderBullet.renderMuzzleFlash)。 */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class MuzzleFlashRenderer {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath("rtm", "textures/effect/muzzleflash.png");
    private static final float SIZE = 0.75F;
    /** 1.7.10 での足元から銃口までの高さ */
    private static final double HEIGHT = 1.624D;

    /** このフレームで描く NPC。NPC を描いた時に積まれる */
    private static final List<EntityNPC> NPCS = new ArrayList<>();

    private MuzzleFlashRenderer() {
    }

    static void onNpcRendered(EntityNPC npc) {
        if (npc.getMainHandItem().getItem() instanceof ItemGun gun && gun.flashesAt(npc.getItemUseCount())) {
            NPCS.add(npc);
        }
    }

    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            NPCS.clear();
            return;
        }
        float partialTick = mc.getTimer().getGameTimeDeltaPartialTick(false);
        Vec3 camera = event.getCamera().getPosition();
        for (Player player : mc.level.players()) {
            if (player.isUsingItem() && player.getMainHandItem().getItem() instanceof ItemGun gun
                    && gun.flashesAt(player.getUseItemRemainingTicks())) {
                draw(player, partialTick, camera);
            }
        }
        for (EntityNPC npc : NPCS) {
            draw(npc, partialTick, camera);
        }
        NPCS.clear();
    }

    private static void draw(LivingEntity entity, float partialTick, Vec3 camera) {
        Vec3 pos = entity.getPosition(partialTick).subtract(camera);
        PoseStack poseStack = new PoseStack();
        poseStack.translate(pos.x, pos.y + HEIGHT, pos.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
        poseStack.mulPose(Axis.XP.rotationDegrees(entity.getXRot()));
        poseStack.translate(-0.3115F, 0.0F, 0.9F);
        PoseStack.Pose pose = poseStack.last();

        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, TEXTURE);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.addVertex(pose, -SIZE, SIZE, 0.0F).setUv(1.0F, 0.0F);
        builder.addVertex(pose, -SIZE, -SIZE, 0.0F).setUv(1.0F, 1.0F);
        builder.addVertex(pose, SIZE, -SIZE, 0.0F).setUv(0.0F, 1.0F);
        builder.addVertex(pose, SIZE, SIZE, 0.0F).setUv(0.0F, 0.0F);
        BufferUploader.drawWithShader(builder.buildOrThrow());
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
    }
}
