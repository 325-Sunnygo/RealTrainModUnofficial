package com.portofino.realtrainmodunofficial.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.fabric.RtmuFabricClientInit;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.extensions.IBlockEntityRendererExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** getRenderBoundingBox が視錐台の外なら描かない。 */
@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
    @Shadow
    public abstract <E extends BlockEntity> BlockEntityRenderer<E> getRenderer(E blockEntity);

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private <E extends BlockEntity> void rtmu$cull(E blockEntity, float partialTick, PoseStack pose,
                                                   MultiBufferSource buffers, CallbackInfo ci) {
        Frustum frustum = RtmuFabricClientInit.frustum;
        BlockEntityRenderer<E> renderer = frustum == null ? null : this.getRenderer(blockEntity);
        if (renderer == null) {
            return;
        }
        AABB box = renderer.getRenderBoundingBox(blockEntity);
        if (box != IBlockEntityRendererExtension.INFINITE && !frustum.isVisible(box)) {
            ci.cancel();
        }
    }
}
