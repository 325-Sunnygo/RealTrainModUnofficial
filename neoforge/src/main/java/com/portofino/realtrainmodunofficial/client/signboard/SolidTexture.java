package com.portofino.realtrainmodunofficial.client.signboard;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

/** 白一色の画像 */
public final class SolidTexture {
    private static ResourceLocation white;

    private SolidTexture() {
    }

    public static ResourceLocation white() {
        if (white == null) {
            NativeImage img = new NativeImage(NativeImage.Format.RGBA, 1, 1, false);
            img.setPixelRGBA(0, 0, 0xFFFFFFFF);
            white = Minecraft.getInstance().getTextureManager()
                    .register("rtmu_signboard_white", new DynamicTexture(img));
        }
        return white;
    }

    public static net.minecraft.client.renderer.texture.AbstractTexture texture() {
        return Minecraft.getInstance().getTextureManager().getTexture(white());
    }
}
