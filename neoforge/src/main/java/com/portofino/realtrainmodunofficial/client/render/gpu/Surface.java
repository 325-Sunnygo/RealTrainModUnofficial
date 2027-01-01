package com.portofino.realtrainmodunofficial.client.render.gpu;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** 材質の描き方 */
public record Surface(ResourceLocation texture, boolean textured, int cullFace,
                      int alphaFunction, float alphaReference, int light, boolean lit, boolean fog,
                      boolean blend, int source, int destination, int sourceAlpha, int destinationAlpha,
                      boolean depthTest, int depthFunction, boolean depthWrite,
                      float offsetU, float offsetV, boolean blur, RenderType type) {
    public static final int GREATER = 516, LESS = 513, EQUAL = 514, ALWAYS = 519, LEQUAL = 515;
    public static final int NO_CULL = 0, BACK = 1029;
    /** light: 光を受けない、色を掛けてから 1 で止める (本家)、光を 1 で止めてから色を掛ける (Minecraft) */
    public static final int FLAT = 0, FIXED = 1, MODERN = 2;

    public static Surface cutout(ResourceLocation texture, boolean blur) {
        return new Surface(texture, true, NO_CULL, GREATER, .1F, FIXED, true, true,
            false, 770, 771, 770, 771, true, LEQUAL, true, 0, 0, blur, null);
    }

    public static Surface translucent(ResourceLocation texture, boolean blur) {
        return new Surface(texture, true, NO_CULL, GREATER, .1F, FIXED, true, true,
            true, 770, 771, 770, 771, true, LEQUAL, true, 0, 0, blur, null);
    }

    public static Surface color(boolean additive) {
        return new Surface(null, false, NO_CULL, ALWAYS, 0, FLAT, false, true,
            true, 770, additive ? 1 : 771, 770, additive ? 1 : 771, true, LEQUAL, !additive, 0, 0, false, null);
    }

    public static Surface beam() {
        return new Surface(null, false, BACK, ALWAYS, 0, FLAT, false, false,
            true, 770, 1, 770, 1, true, LEQUAL, false, 0, 0, false, null);
    }

    public static Surface flash(ResourceLocation texture) {
        return new Surface(texture, true, NO_CULL, ALWAYS, 0, FLAT, false, false,
            true, 770, 771, 770, 771, true, LEQUAL, false, 0, 0, false, null);
    }

    /** 影パックでの描き方を付ける */
    public Surface with(RenderType type) {
        return new Surface(texture, textured, cullFace, alphaFunction, alphaReference, light, lit, fog, blend, source, destination,
            sourceAlpha, destinationAlpha, depthTest, depthFunction, depthWrite, offsetU, offsetV, blur, type);
    }

    /** 面を奥から並べて描く */
    boolean sorted() { return type != null && type.sortOnUpload(); }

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
