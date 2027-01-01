package com.portofino.realtrainmodunofficial.client.render.gpu;

import com.mojang.blaze3d.platform.NativeImage;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.render.DynamicTextureRegistry;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.ResourceLocation;

import java.lang.ref.SoftReference;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;

/** 画像の α を裏で調べる */
public final class Images {
    /** 読み込み後に書き換えられた画像 */
    private static final Set<AbstractTexture> changing = Collections.newSetFromMap(new WeakHashMap<>());
    private final Map<AbstractTexture, SoftReference<CompletableFuture<AlphaImage>>> images = new WeakHashMap<>();
    private final ConcurrentLinkedQueue<View.Result> finished = new ConcurrentLinkedQueue<>();

    Images() {}

    public static void changed(AbstractTexture texture) {
        if (texture != null && changing.add(texture)) Engine.imageChanged(texture);
    }

    void classify(View view, AbstractTexture texture) {
        if (changing.contains(texture) || DynamicTextureRegistry.sampling(view.texture).clamp()) return;
        var known = images.get(texture);
        var image = known == null ? null : known.get();
        if (image == null) {
            image = read(texture, view.texture);
            if (image == null) return;
            images.put(texture, new SoftReference<>(image));
        }
        image.thenAcceptAsync(alpha -> {
            if (alpha != null && !view.geometry.closed) finished.add(view.classify(texture, alpha));
        }, Util.backgroundExecutor()).exceptionally(ex -> {
            RealTrainModUnofficial.LOGGER.warn("Alpha of {} was not analysed", view.texture, ex);
            return null;
        });
    }

    /** 画像を見ずに、塊に並べ替える */
    void arrange(View view, AbstractTexture texture) {
        CompletableFuture.runAsync(() -> {
            if (!view.geometry.closed) finished.add(view.classify(texture, null));
        }, Util.backgroundExecutor()).exceptionally(ex -> {
            RealTrainModUnofficial.LOGGER.warn("Mesh was not arranged", ex);
            return null;
        });
    }

    private static CompletableFuture<AlphaImage> read(AbstractTexture texture, ResourceLocation location) {
        if (texture.getClass() == DynamicTexture.class) {
            var pixels = ((DynamicTexture) texture).getPixels();
            if (pixels == null || !DynamicTextureRegistry.isStatic(location) || pixels.format() != NativeImage.Format.RGBA) return null;
            // いつ閉じられるか分からないので写す
            int width = pixels.getWidth(), height = pixels.getHeight();
            int[] copy = pixels.getPixelsRGBA();
            return CompletableFuture.supplyAsync(() -> new AlphaImage(width, height, copy), Util.backgroundExecutor());
        }
        if (texture.getClass() == SimpleTexture.class) {
            var resource = Minecraft.getInstance().getResourceManager().getResource(location);
            if (resource.isEmpty()) return null;
            return CompletableFuture.supplyAsync(() -> {
                try (var input = resource.get().open(); var image = NativeImage.read(input)) {
                    return new AlphaImage(image.getWidth(), image.getHeight(), image.getPixelsRGBA());
                } catch (java.io.IOException ex) {
                    return null;
                }
            }, Util.backgroundExecutor());
        }
        return null;
    }

    /** 結果の反映は少しずつ */
    void install(Arena indices) {
        long bytes = 0;
        for (View.Result result; bytes < 4L << 20 && (result = finished.poll()) != null; ) {
            if (!result.view().test.classifies() || !changing.contains(result.source())) result.view().apply(result, indices);
            bytes += result.indices().length * 4L;
        }
    }

    void clear() {
        images.clear();
        finished.clear();
    }
}
