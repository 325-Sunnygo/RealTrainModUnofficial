package jp.apple.appleextended.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.client.render.Placed;
import com.portofino.realtrainmodunofficial.client.render.StaticVehicleRenderer;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import jp.apple.appleextended.TrainModelBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 車両の置物 */
public class TrainModelRenderer implements BlockEntityRenderer<TrainModelBlockEntity> {
    public TrainModelRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TrainModelBlockEntity block, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        Placed.met(block.drawn);
        VehicleDefinition vehicle = VehicleRegistry.getById(block.getModel());
        if (vehicle == null) {
            return;
        }
        TrainModelBlockEntity.Placement placement = block.getPlacement();
        pose.pushPose();
        pose.translate(0.5F + placement.x(), placement.y(), 0.5F + placement.z());
        pose.mulPose(Axis.YP.rotationDegrees(-placement.yaw()));
        pose.mulPose(Axis.XP.rotationDegrees(placement.pitch()));
        pose.mulPose(Axis.ZP.rotationDegrees(placement.roll()));
        pose.scale(placement.scale(), placement.scale(), placement.scale());
        StaticVehicleRenderer.render(vehicle, 2, partialTick, pose, buffer, light, overlay);
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(TrainModelBlockEntity block) {
        TrainModelBlockEntity.Placement placement = block.getPlacement();
        double radius = 16.0D * Math.max(1.0F, Math.abs(placement.scale()));
        return new AABB(block.getBlockPos()).move(placement.x(), placement.y(), placement.z()).inflate(radius);
    }

    @Override
    public boolean shouldRenderOffScreen(TrainModelBlockEntity block) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return Minecraft.getInstance().options.getEffectiveRenderDistance() * 16;
    }
}
