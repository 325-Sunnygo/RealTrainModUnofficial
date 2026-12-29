package com.portofino.realtrainmodunofficial.mixin;

import com.portofino.realtrainmodunofficial.client.RtmViewMode;
import com.portofino.realtrainmodunofficial.client.render.LegacyColorBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** 暗視装置を着けている間、自分以外の生き物を最大の明るさの橙色で描く。 */
@Mixin(EntityRenderDispatcher.class)
public class NightVisionEntityMixin {
    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
    private int rtmu$nvdLight(int light, Entity entity) {
        return rtmu$glows(entity) ? LightTexture.FULL_BRIGHT : light;
    }

    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
    private MultiBufferSource rtmu$nvdColor(MultiBufferSource buffer, Entity entity) {
        return rtmu$glows(entity) ? LegacyColorBuffer.tint(buffer, 1.0F, 0.5F, 0.4F, 1.0F) : buffer;
    }

    @Unique
    private static boolean rtmu$glows(Entity entity) {
        return entity instanceof LivingEntity && entity != Minecraft.getInstance().player
            && RtmViewMode.get() == RtmViewMode.NVD;
    }
}
