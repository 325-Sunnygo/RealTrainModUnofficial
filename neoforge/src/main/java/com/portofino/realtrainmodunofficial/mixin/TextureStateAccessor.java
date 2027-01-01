package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Optional;

@Mixin(RenderStateShard.TextureStateShard.class)
public interface TextureStateAccessor {
    @Accessor("texture") Optional<ResourceLocation> rtmu$texture();
    @Accessor("blur") boolean rtmu$blur();
    @Accessor("mipmap") boolean rtmu$mipmap();
}
