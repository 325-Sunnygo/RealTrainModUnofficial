package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.model.GifTextures;
import jp.ngt.ngtlib.io.NGTFileLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** パックの画像 */
public final class PackTextures {
    public static final ResourceLocation MISSING = MissingTextureAtlasSprite.getLocation();
    private static final Map<String, ResourceLocation> known = new ConcurrentHashMap<>();

    /** スクリプトを動かしているモデルのパック */
    private static String current;

    private PackTextures() {}

    /** 前の値を返す */
    public static String enter(String pack) {
        String previous = current;
        current = pack;
        return previous;
    }

    /** スクリプトが貼る画像 */
    public static ResourceLocation bound(Object texture) {
        return switch (texture) {
            case ResourceLocation id -> id;
            case jp.ngt.mccompat.ResourceLocation id -> find(id, current);
            case CharSequence path -> find(path.toString(), current);
            case null, default -> null;
        };
    }

    public static ResourceLocation find(jp.ngt.mccompat.ResourceLocation id, String pack) {
        String domain = id.getResourceDomain();
        return find(domain.equals("minecraft") ? id.getResourcePath() : domain + ":" + id.getResourcePath(), pack);
    }

    public static void clear() {
        known.values().forEach(DynamicTextureRegistry::forget);
        known.clear();
    }

    /** どのパックからでも */
    public static ResourceLocation find(String path) {
        if (path == null) return MISSING;
        ResourceLocation found = known.get(path);
        if (found == null) known.put(path, found = find(path, null));
        return found;
    }

    /** 重なる物は pack の画像。無ければ紫と黒 */
    public static ResourceLocation find(String path, String pack) {
        if (path == null || path.isBlank()) return MISSING;
        String key = NGTFileLoader.assetKey(path, pack);
        ResourceLocation found = known.get(key);
        if (found == null) known.put(key, found = load(path, pack, key));
        return found;
    }

    private static ResourceLocation load(String path, String pack, String key) {
        byte[] bytes = NGTFileLoader.findAsset(path, pack);
        if (bytes == null) return outside(path);
        try {
            if (bytes.length > 3 && bytes[0] == 'G' && bytes[1] == 'I' && bytes[2] == 'F') {
                ResourceLocation gif = GifTextures.resolve(key, () -> new ByteArrayInputStream(bytes));
                return gif == null ? MISSING : gif;
            }
            var id = ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID,
                "dynamic/pack/" + UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)));
            DynamicTextureRegistry.register(id, read(bytes), sampling(path, pack));
            return id;
        } catch (IOException | RuntimeException broken) {
            RealTrainModUnofficial.LOGGER.warn("[RTMU] 画像を読めません: {} ({})", path, broken.toString());
            return MISSING;
        }
    }

    /** 拡張子が png でも中身は違うことがある */
    private static NativeImage read(byte[] bytes) throws IOException {
        if (bytes.length > 1 && bytes[0] == (byte) 0x89 && bytes[1] == 'P') return NativeImage.read(new ByteArrayInputStream(bytes));
        var image = ImageIO.read(new ByteArrayInputStream(bytes));
        if (image == null) throw new IOException("Unknown image format");
        return GifTextures.toNativeImage(image);
    }

    private static LegacyTextureSampling sampling(String path, String pack) {
        byte[] bytes = NGTFileLoader.findAsset(path + ".mcmeta", pack);
        if (bytes == null) return LegacyTextureSampling.DEFAULT;
        try {
            return LegacyTextureSampling.read(new ByteArrayInputStream(bytes));
        } catch (IOException | RuntimeException broken) {
            return LegacyTextureSampling.DEFAULT;
        }
    }

    /** Minecraft や他の mod の画像 */
    private static ResourceLocation outside(String path) {
        ResourceLocation id = ResourceLocation.tryParse(path);
        if (id != null && Minecraft.getInstance().getResourceManager().getResource(id).isPresent()) return id;
        ResourceLocation legacy = LegacyGuiTextures.find(path);
        if (legacy != null) return legacy;
        RealTrainModUnofficial.LOGGER.warn("[RTMU] 画像がありません: {}", path);
        return MISSING;
    }
}
