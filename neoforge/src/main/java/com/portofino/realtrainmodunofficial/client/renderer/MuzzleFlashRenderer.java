package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.client.render.LatePass;
import com.portofino.realtrainmodunofficial.client.render.RailwayRenderer;
import jp.ngt.rtm.entity.npc.EntityNPC;
import jp.ngt.rtm.item.ItemGun;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** 発砲炎 */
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

    /** 半透明の地形の後に描く分を渡す */
    public static void submit(MultiBufferSource buffer, Camera camera) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            NPCS.clear();
            return;
        }
        float partialTick = mc.getTimer().getGameTimeDeltaPartialTick(false);
        for (Player player : mc.level.players()) {
            if (player.isUsingItem() && player.getMainHandItem().getItem() instanceof ItemGun gun
                    && shows(gun, player.getUseItemRemainingTicks())) {
                draw(player, gun, player.getUseItemRemainingTicks(), partialTick, buffer, camera);
            }
        }
        for (EntityNPC npc : NPCS) {
            if (npc.getMainHandItem().getItem() instanceof ItemGun gun) {
                draw(npc, gun, npc.getItemUseCount(), partialTick, buffer, camera);
            }
        }
        NPCS.clear();
    }

    private static boolean shows(ItemGun gun, int useCount) {
        return gun.gunType == ItemGun.GunType.razer_gun ? useCount > 0 : gun.flashesAt(useCount);
    }

    private static void draw(LivingEntity entity, ItemGun gun, int useCount, float partialTick, MultiBufferSource buffer, Camera camera) {
        if (gun.gunType == ItemGun.GunType.razer_gun) {
            RazerRenderer.draw(entity, useCount / (float) gun.gunType.useDuration, partialTick, buffer, camera);
        } else {
            drawFlash(entity, partialTick, buffer, camera.getPosition());
        }
    }

    private static void drawFlash(LivingEntity entity, float partialTick, MultiBufferSource buffer, Vec3 camera) {
        Vec3 pos = entity.getPosition(partialTick).subtract(camera);
        PoseStack poseStack = new PoseStack();
        poseStack.translate(pos.x, pos.y + HEIGHT, pos.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
        poseStack.mulPose(Axis.XP.rotationDegrees(entity.getXRot()));
        poseStack.translate(-0.3115F, 0.0F, 0.9F);
        LatePass.submit(poseStack, buffer, (pose, out) -> {
            var last = pose.last();
            var vertices = RailwayRenderer.flash(out, TEXTURE);
            vertices.addVertex(last, -SIZE, SIZE, 0.0F).setUv(1.0F, 0.0F);
            vertices.addVertex(last, -SIZE, -SIZE, 0.0F).setUv(1.0F, 1.0F);
            vertices.addVertex(last, SIZE, -SIZE, 0.0F).setUv(0.0F, 1.0F);
            vertices.addVertex(last, SIZE, SIZE, 0.0F).setUv(0.0F, 0.0F);
        });
    }
}
