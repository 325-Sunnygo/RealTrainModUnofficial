package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.portofino.realtrainmodunofficial.client.render.gpu.Surface;
import com.portofino.realtrainmodunofficial.mixin.CompositeStateAccessor;
import com.portofino.realtrainmodunofficial.mixin.RenderTypeAccessor;
import com.portofino.realtrainmodunofficial.mixin.TextureStateAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

/** Minecraft の描き方 → エンジンの描き方。同じ絵になる物だけ */
final class MinecraftSurfaces extends RenderStateShard {
    /** closer: 重なる面より少し手前に描く。split: 別の画面に描くことがある */
    record Match(Surface surface, boolean closer, boolean split) {}

    private static final Match NONE = new Match(null, false, false);
    private static final Map<RenderType, Match> known = new IdentityHashMap<>();
    private static final Set<ShaderStateShard> CUTOUT = Set.of(RENDERTYPE_ENTITY_CUTOUT_SHADER, RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER,
        RENDERTYPE_ENTITY_CUTOUT_NO_CULL_Z_OFFSET_SHADER, RENDERTYPE_ARMOR_CUTOUT_NO_CULL_SHADER, RENDERTYPE_ENTITY_TRANSLUCENT_SHADER,
        RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER, RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL_SHADER);

    private MinecraftSurfaces() {
        super("unused", () -> {}, () -> {});
    }

    static void clear() { known.clear(); }

    /** 無ければ null */
    static Match of(RenderType type) {
        Match match = known.get(type);
        if (match == null) {
            match = describe(type);
            known.put(type, match);
        }
        return match == NONE || match.split && Minecraft.useShaderTransparency() ? null : match;
    }

    private static Match describe(RenderType type) {
        if (type.mode() != VertexFormat.Mode.QUADS || !(type instanceof RenderTypeAccessor composite)) return NONE;
        var state = (CompositeStateAccessor) (Object) composite.rtmu$state();
        if (!(state.rtmu$texture() instanceof TextureStateAccessor image) || image.rtmu$texture().isEmpty() || image.rtmu$mipmap()
            || state.rtmu$texturing() != DEFAULT_TEXTURING) return NONE;
        var shader = state.rtmu$shader();
        boolean solid = shader == RENDERTYPE_ENTITY_SOLID_SHADER, text = shader == RENDERTYPE_TEXT_SHADER,
            through = shader == RENDERTYPE_TEXT_SEE_THROUGH_SHADER;
        if (!solid && !text && !through && !CUTOUT.contains(shader)) return NONE;
        boolean closer = state.rtmu$layering() == VIEW_OFFSET_Z_LAYERING, always = state.rtmu$depthTest() == NO_DEPTH_TEST;
        if (!closer && state.rtmu$layering() != NO_LAYERING || !always && state.rtmu$depthTest() != LEQUAL_DEPTH_TEST) return NONE;
        boolean write = state.rtmu$writeMask() == COLOR_DEPTH_WRITE, blend = state.rtmu$transparency() == TRANSLUCENT_TRANSPARENCY;
        if (!write && state.rtmu$writeMask() != COLOR_WRITE || !blend && state.rtmu$transparency() != NO_TRANSPARENCY) return NONE;
        var texture = image.rtmu$texture().get();
        return new Match(new Surface(texture, true, state.rtmu$cull() == CULL ? Surface.BACK : Surface.NO_CULL,
            solid ? Surface.ALWAYS : Surface.GREATER, solid ? 0 : .1F, text || through ? Surface.FLAT : Surface.MODERN, !through, !through,
            blend, 770, 771, 1, 771, !always, Surface.LEQUAL, write, 0, 0,
            image.rtmu$blur() || DynamicTextureRegistry.blur(texture), type), closer, state.rtmu$output() != MAIN_TARGET);
    }
}
