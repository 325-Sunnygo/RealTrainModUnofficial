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
import net.minecraft.client.Camera;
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

/** 発砲炎 */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class MuzzleFlashRenderer {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath("rtm", "textures/effect/muzzleflash.png");
    private static final float SIZE = 0.75F;
    /** 足元から銃口まで */
    private static final double HEIGHT = 1.624D;

    /** このフレームで描く NPC */
    private static final List<EntityNPC> NPCS = new ArrayList<>();

    private MuzzleFlashRenderer() {
    }

    static void onNpcRendered(EntityNPC npc) {
        if (npc.getMainHandItem().getItem() instanceof ItemGun gun && shows(gun, npc.getItemUseCount())) {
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
        for (Player player : mc.level.players()) {
            if (player.isUsingItem() && player.getMainHandItem().getItem() instanceof ItemGun gun
                    && shows(gun, player.getUseItemRemainingTicks())) {
                draw(player, gun, player.getUseItemRemainingTicks(), partialTick, event.getCamera());
            }
        }
        for (EntityNPC npc : NPCS) {
            if (npc.getMainHandItem().getItem() instanceof ItemGun gun) {
                draw(npc, gun, npc.getItemUseCount(), partialTick, event.getCamera());
            }
        }
        NPCS.clear();
    }

    private static boolean shows(ItemGun gun, int useCount) {
        return gun.gunType == ItemGun.GunType.razer_gun ? useCount > 0 : gun.flashesAt(useCount);
    }

    private static void draw(LivingEntity entity, ItemGun gun, int useCount, float partialTick, Camera camera) {
        if (gun.gunType == ItemGun.GunType.razer_gun) {
            RazerRenderer.draw(entity, useCount / (float) gun.gunType.useDuration, partialTick, camera);
        } else {
            drawFlash(entity, partialTick, camera.getPosition());
        }
    }

    private static void drawFlash(LivingEntity entity, float partialTick, Vec3 camera) {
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
