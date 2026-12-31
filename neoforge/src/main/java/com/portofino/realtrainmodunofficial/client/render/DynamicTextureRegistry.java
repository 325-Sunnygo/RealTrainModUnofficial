package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** 実行中に作る画像 */
public final class DynamicTextureRegistry {

    private static final Set<ResourceLocation> REGISTERED = ConcurrentHashMap.newKeySet();

    private DynamicTextureRegistry() {
    }

    /** 後から変わらない画像か */
    public static boolean isStatic(ResourceLocation location) {return location!=null && REGISTERED.contains(location);}

    private static final java.util.Map<ResourceLocation,LegacyTextureSampling> SAMPLING = new ConcurrentHashMap<>();
    public static LegacyTextureSampling sampling(ResourceLocation location) {return SAMPLING.getOrDefault(location,LegacyTextureSampling.DEFAULT);}
    public static boolean blur(ResourceLocation location) { return location!=null && SAMPLING.getOrDefault(location,LegacyTextureSampling.DEFAULT).blur(); }
    public static DynamicTexture register(ResourceLocation loc, NativeImage image) {
        return register(loc,image,LegacyTextureSampling.DEFAULT);
    }
    public static DynamicTexture register(ResourceLocation loc, NativeImage image, LegacyTextureSampling sampling) {
        if (loc == null || image == null) {
            return null;
        }
        if (!REGISTERED.add(loc)) {
            closeQuietly(image);
            return null;
        }
        SAMPLING.put(loc,sampling);
        // DynamicTexture は描画スレッドで作る
        if (com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread()) {
            DynamicTexture tex = new DynamicTexture(image);
            sampling.apply(tex);
            Minecraft.getInstance().getTextureManager().register(loc, tex);
            return tex;
        }
        com.mojang.blaze3d.systems.RenderSystem.recordRenderCall(() -> {
            try {
                DynamicTexture tex = new DynamicTexture(image);
                sampling.apply(tex);
                Minecraft.getInstance().getTextureManager().register(loc, tex);
            } catch (Throwable t) {
                closeQuietly(image);
                com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                    "[RTMU] dynamic texture register failed: {}", t.toString());
            }
        });
        return null;
    }

    public static void forget(ResourceLocation loc) {
        if (loc != null) {
            IrisTexturePasses.forget(loc);
            LegacyRenderTypes.forgetTexture(loc);
            REGISTERED.remove(loc);
            SAMPLING.remove(loc);
        }
    }

    private static void closeQuietly(NativeImage image) {
        try {
            image.close();
        } catch (Throwable t) {
            RealTrainModUnofficial.LOGGER.debug("[RTMU] 重複画像の破棄に失敗: {}", t.toString());
        }
    }
}
