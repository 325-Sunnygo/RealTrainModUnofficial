package com.portofino.realtrainmodunofficial.client.render.gpu;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** 材質の描き方 */
public record Surface(ResourceLocation texture, boolean textured, int cullFace,
                      int alphaFunction, float alphaReference, boolean diffuse, boolean lit, boolean fog,
                      boolean blend, int source, int destination, int sourceAlpha, int destinationAlpha,
                      boolean depthTest, int depthFunction, boolean depthWrite,
                      float offsetU, float offsetV, boolean blur, RenderType type) {
    public static final int GREATER = 516, LESS = 513, EQUAL = 514, ALWAYS = 519, LEQUAL = 515;
    public static final int NO_CULL = 0, BACK = 1029;

    public static Surface cutout(ResourceLocation texture, boolean blur) {
        return new Surface(texture, true, NO_CULL, GREATER, .1F, true, true, true,
            false, 770, 771, 770, 771, true, LEQUAL, true, 0, 0, blur, null);
    }

    public static Surface translucent(ResourceLocation texture, boolean blur) {
        return new Surface(texture, true, NO_CULL, GREATER, .1F, true, true, true,
            true, 770, 771, 770, 771, true, LEQUAL, true, 0, 0, blur, null);
    }

    public static Surface color(boolean additive) {
        return new Surface(null, false, NO_CULL, ALWAYS, 0, false, false, true,
            true, 770, additive ? 1 : 771, 770, additive ? 1 : 771, true, LEQUAL, !additive, 0, 0, false, null);
    }

    /** 描く順番が見た目に出る */
    boolean ordered() { return blend || !depthWrite || !depthTest; }

    /** 画像だけで答えられる範囲のアルファテスト */
    AlphaTest test() {
        if (alphaFunction == ALWAYS) return AlphaTest.NONE;
        if (alphaFunction == EQUAL && alphaReference == 1F) return AlphaTest.OPAQUE;
        if (alphaFunction == LESS && alphaReference == 1F) return AlphaTest.GLASS;
        if (alphaFunction == GREATER && alphaReference == .1F) return AlphaTest.CUTOUT;
        return AlphaTest.OTHER;
    }
}
