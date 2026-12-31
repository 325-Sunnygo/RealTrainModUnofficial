package com.portofino.realtrainmodunofficial.client.render;

import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;

/**
 * 1 パスで描く材質と画像。描く順
 * @param orders 材質の番号 → 順番。描かないなら -1
 */
public record MaterialLayer(int[] materials, ResourceLocation[] textures, int[] orders) {
    /** スクリプトが画像を貼る時 */
    public static final MaterialLayer NONE = of(new int[]{0}, new ResourceLocation[]{null});

    public static MaterialLayer of(int[] materials, ResourceLocation[] textures) {
        int[] orders = new int[256];
        Arrays.fill(orders, -1);
        for (int i = 0; i < materials.length; i++) orders[materials[i]] = i;
        return new MaterialLayer(materials, textures, orders);
    }

    public int count() { return this.materials.length; }
}
