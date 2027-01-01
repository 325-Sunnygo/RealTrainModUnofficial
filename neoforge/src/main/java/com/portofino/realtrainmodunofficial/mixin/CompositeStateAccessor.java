package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderType.CompositeState.class)
public interface CompositeStateAccessor {
    @Accessor("textureState") RenderStateShard.EmptyTextureStateShard rtmu$texture();
    @Accessor("shaderState") RenderStateShard.ShaderStateShard rtmu$shader();
    @Accessor("transparencyState") RenderStateShard.TransparencyStateShard rtmu$transparency();
    @Accessor("depthTestState") RenderStateShard.DepthTestStateShard rtmu$depthTest();
    @Accessor("cullState") RenderStateShard.CullStateShard rtmu$cull();
    @Accessor("layeringState") RenderStateShard.LayeringStateShard rtmu$layering();
    @Accessor("outputState") RenderStateShard.OutputStateShard rtmu$output();
    @Accessor("texturingState") RenderStateShard.TexturingStateShard rtmu$texturing();
    @Accessor("writeMaskState") RenderStateShard.WriteMaskStateShard rtmu$writeMask();
}
