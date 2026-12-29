package com.portofino.realtrainmodunofficial.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.render.DynamicTextureRegistry;
import jp.ngt.ngtlib.io.NGTFileLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * パック内の画像 (選択ボタン・標識・旗など)。本家と同じく 1 つの名前空間として索引から引く。
 * 選択画面は {@link #request} で裏読みし、読めた物から表示する。
 */
public final class PackButtonTextureCache {
    public record ButtonTextureInfo(ResourceLocation location, int width, int height) {
    }

    /** 画像が無い・読めない */
    private static final ButtonTextureInfo MISSING = new ButtonTextureInfo(null, 0, 0);
    /** 読み込み中 */
    private static final ButtonTextureInfo PENDING = new ButtonTextureInfo(null, 0, 0);

    private static final Map<String, ButtonTextureInfo> CACHE = new ConcurrentHashMap<>();

    private static final ExecutorService LOADER = Executors.newFixedThreadPool(2, task -> {
        Thread thread = new Thread(task, "RTMU-Button-Texture");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        return thread;
    });

    private PackButtonTextureCache() {
    }

    /** パックを読み直した時に呼ぶ。 */
    public static void invalidateAll() {
        CACHE.values().forEach(info -> {
            if (info.location() != null) {
                Minecraft.getInstance().getTextureManager().release(info.location());
                DynamicTextureRegistry.forget(info.location());
            }
        });
        CACHE.clear();
    }

    /** その場で読む。 */
    public static ButtonTextureInfo get(String packName, String texturePath) {
        if (texturePath == null || texturePath.isBlank()) {
            return null;
        }
        ButtonTextureInfo info = CACHE.get(texturePath);
        if (info == null || info == PENDING) {
            info = upload(texturePath, read(texturePath));
        }
        return info == MISSING ? null : info;
    }

    /** 裏で読む。まだ・無い時は null。 */
    public static ButtonTextureInfo request(String texturePath) {
        if (texturePath == null || texturePath.isBlank()) {
            return null;
        }
        ButtonTextureInfo info = CACHE.putIfAbsent(texturePath, PENDING);
        if (info == null) {
            LOADER.execute(() -> {
                NativeImage image = read(texturePath);
                Minecraft.getInstance().execute(() -> {
                    if (CACHE.get(texturePath) == PENDING) {
                        upload(texturePath, image);
                    } else if (image != null) {
                        image.close();
                    }
                });
            });
            return null;
        }
        return info == PENDING || info == MISSING ? null : info;
    }

    /** 読み込みが終わり、画像が無いと分かっているか */
    public static boolean isMissing(String texturePath) {
        return texturePath == null || texturePath.isBlank() || CACHE.get(texturePath) == MISSING;
    }

    private static ButtonTextureInfo upload(String texturePath, NativeImage image) {
        ButtonTextureInfo info = MISSING;
        if (image != null) {
            int width = image.getWidth();
            int height = image.getHeight();
            ResourceLocation location = ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID,
                "dynamic/button/" + Integer.toHexString(texturePath.hashCode()) + "/" + sanitize(texturePath));
            DynamicTexture texture = DynamicTextureRegistry.register(location, image);
            if (texture != null) {
                texture.setFilter(false, false);
            }
            info = new ButtonTextureInfo(location, width, height);
        }
        CACHE.put(texturePath, info);
        return info;
    }

    private static NativeImage read(String texturePath) {
        try {
            return readImage(null, texturePath);
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    /** リソースパック → パックの索引の順に探す。無ければ null。 */
    public static NativeImage readImage(String packName, String texturePath) throws IOException {
        String path = texturePath.replace('\\', '/').replaceFirst("^/+", "");
        ResourceLocation direct = ResourceLocation.tryBuild("minecraft", path.toLowerCase(Locale.ROOT));
        if (direct != null) {
            var resource = Minecraft.getInstance().getResourceManager().getResource(direct);
            if (resource.isPresent()) {
                try (InputStream in = resource.get().open()) {
                    return NativeImage.read(in);
                }
            }
        }
        byte[] bytes = NGTFileLoader.findAsset(path);
        if (bytes == null) {
            bytes = NGTFileLoader.findAsset("textures/" + path);
        }
        return bytes == null ? null : NativeImage.read(new ByteArrayInputStream(bytes));
    }

    private static String sanitize(String raw) {
        return raw.replace('\\', '/').toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9/._-]", "_").replaceFirst("^[/_]+", "");
    }
}
