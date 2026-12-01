package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** texture (NativeImage from DynamicTexture) register 1… */
public final class DynamicTextureRegistry {

    /** register loc register (= TextureManager due to close) prevent */
    private static final Set<ResourceLocation> REGISTERED = ConcurrentHashMap.newKeySet();

    private DynamicTextureRegistry() {
    }

    /** NativeImage from DynamicTexture register */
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
            // ★alreadyregister DynamicTexture initialization queue …
            closeQuietly(image);
            return null;
        }
        SAMPLING.put(loc,sampling);
        DynamicTexture tex = new DynamicTexture(image);
        // ★ from register sync
        // recordRenderCall frame toexecute modelrendering
        // TextureManager missing texture cache vehicle texture
        Runnable doRegister = () -> { sampling.apply(tex); Minecraft.getInstance().getTextureManager().register(loc, tex); };
        if (com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread()) {
            doRegister.run();
        } else {
            java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
            Throwable[] error = new Throwable[1];
            com.mojang.blaze3d.systems.RenderSystem.recordRenderCall(() -> {
                try { doRegister.run(); } catch (Throwable t) { error[0] = t; } finally { latch.countDown(); }
            });
            // ( timeout wait)
            try {
                if (!latch.await(5L, java.util.concurrent.TimeUnit.SECONDS)) {
                    com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                        "[RTMU] dynamic texture register timed out: {}", loc);
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
            if (error[0] != null) {
                com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                    "[RTMU] dynamic texture register failed: {}", error[0].toString());
            }
        }
        return tex;
    }

    /** discard ( register rear for) */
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
