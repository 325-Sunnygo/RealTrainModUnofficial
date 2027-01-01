package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.client.render.RailwayRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

/** 人型 (本家 RenderNPC) */
abstract class BipedRenderer<T extends Mob> extends HumanoidMobRenderer<T, HumanoidModel<T>> {

    /** square: 64x64 の画像 */
    record Skin(ResourceLocation texture, boolean square) {
    }

    private final HumanoidModel<T> legacyModel;
    private final HumanoidModel<T> squareModel;

    BipedRenderer(EntityRendererProvider.Context context) {
        super(context, bake(32), 0.5F);
        this.legacyModel = this.model;
        this.squareModel = bake(64);
    }

    private static <E extends Mob> HumanoidModel<E> bake(int textureHeight) {
        return new HumanoidModel<>(LayerDefinition.create(
            HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, textureHeight).bakeRoot());
    }

    protected abstract Skin skin(T entity);

    protected boolean isAiming(T entity) {
        return false;
    }

    @Override
    public void render(T entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model = this.skin(entity).square() ? this.squareModel : this.legacyModel;
        this.model.rightArmPose = this.isAiming(entity) ? HumanoidModel.ArmPose.BOW_AND_ARROW
            : entity.getMainHandItem().isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
        super.render(entity, yaw, partialTick, poseStack, glints(entity) ? buffer : RailwayRenderer.buffers(buffer), packedLight);
    }

    /** 光沢は下の面と同じ深さに重ねる。下の面ごと Minecraft に任せる */
    private static boolean glints(Mob entity) {
        for (ItemStack stack : entity.getAllSlots()) if (stack.hasFoil()) return true;
        return false;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.skin(entity).texture();
    }
}
