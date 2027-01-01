package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.client.render.VehicleBody;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import jp.ngt.rtm.entity.vehicle.EntityTrolley;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** トロッコ。線路の傾きに合わせる (本家 RenderTrolley) */
public final class TrolleyRenderer extends EntityRenderer<EntityTrolley> {
    public TrolleyRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityTrolley entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    public void render(EntityTrolley entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        jp.ngt.mccompat.Minecraft.refresh();
        float pitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        double x = Mth.lerp(partialTick, entity.xOld, entity.getX()), y = Mth.lerp(partialTick, entity.yOld, entity.getY()),
            z = Mth.lerp(partialTick, entity.zOld, entity.getZ());
        Vec3 center = entity.getPos(x, y, z);
        if (center != null) {
            Vec3 front = entity.getPosOffs(x, y, z, 0.3D), back = entity.getPosOffs(x, y, z, -0.3D);
            Vec3 line = (back == null ? center : back).subtract(front == null ? center : front);
            if (line.length() != 0.0D) {
                line = line.normalize();
                yaw = (float) Math.toDegrees(Math.atan2(line.z, line.x));
                pitch = (float) (Math.atan(line.y) * 73.0D);
            }
        }
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(90.0F - yaw));
        pose.mulPose(Axis.XP.rotationDegrees(-pitch));
        VehicleDefinition def = VehicleRegistry.getById(entity.getVehicleId());
        if (def == null || !VehicleBody.draw(def, entity, partialTick, pose, buffer, light, OverlayTexture.NO_OVERLAY)) {
            MissingModels.renderVehicle(pose, buffer, light);
        }
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffer, light);
    }
}
