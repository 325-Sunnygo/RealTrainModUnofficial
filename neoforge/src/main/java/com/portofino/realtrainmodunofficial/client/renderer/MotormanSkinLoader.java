package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.loading.FMLPaths;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** 運転士のスキン画像 */
@OnlyIn(Dist.CLIENT)
public final class MotormanSkinLoader {

    private static final Map<String, Optional<BipedRenderer.Skin>> CACHE = new ConcurrentHashMap<>();

    private MotormanSkinLoader() {
    }

    public static Path skinFolder() {
        return FMLPaths.GAMEDIR.get().resolve("config").resolve("realtrainmodunofficial").resolve("npc_skins");
    }

    /** 読めなければ null */
    static BipedRenderer.Skin get(String fileName) {
        return CACHE.computeIfAbsent(fileName, name -> Optional.ofNullable(load(name))).orElse(null);
    }

    private static BipedRenderer.Skin load(String fileName) {
        try {
            Path file = skinFolder().resolve(fileName).normalize();
            if (!file.startsWith(skinFolder()) || !Files.isRegularFile(file)) {
                return null;
            }
            NativeImage image;
            try (InputStream in = Files.newInputStream(file)) {
                image = NativeImage.read(in);
            }
            ResourceLocation location = ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID,
                "motorman_skin/" + fileName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_"));
            boolean square = image.getHeight() == image.getWidth();
            Minecraft.getInstance().getTextureManager().register(location, new DynamicTexture(image));
            return new BipedRenderer.Skin(location, square);
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("[Motorman] skin load failed {}: {}", fileName, e.toString());
            return null;
        }
    }
}
