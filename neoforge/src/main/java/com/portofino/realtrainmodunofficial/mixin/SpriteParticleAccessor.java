package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** 粒子の絵 */
@Mixin(TextureSheetParticle.class)
public interface SpriteParticleAccessor {
    @Invoker("setSprite")
    void rtmu$sprite(TextureAtlasSprite sprite);
}
