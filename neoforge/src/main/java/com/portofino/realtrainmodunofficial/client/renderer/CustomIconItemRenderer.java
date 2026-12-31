package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import jp.ngt.ngtlib.io.NGTFileLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** customIconTexture の描画 */
public class CustomIconItemRenderer extends BlockEntityWithoutLevelRenderer {

    public CustomIconItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
            Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ResourceLocation texture = resolve(iconPathOf(stack));
        if (texture == null) {
            return;
        }
        int light = context == ItemDisplayContext.GUI ? 0x00F000F0 : packedLight;
        VertexConsumer vc = com.portofino.realtrainmodunofficial.client.render.RailwayRenderer.streaming()
            ? com.portofino.realtrainmodunofficial.client.render.RailwayRenderer.translucent(buffer, texture)
            : buffer.getBuffer(RenderType.entityTranslucentCull(texture));
        Matrix4f m = poseStack.last().pose();
        var normal = poseStack.last();

        final float z = 0.5F;
        quad(vc, m, normal, z, 0.0F, 0.0F, 1.0F, 1.0F, light, packedOverlay, 1.0F);
        quad(vc, m, normal, z, 1.0F, 0.0F, 0.0F, 1.0F, light, packedOverlay, -1.0F);
    }

    private static void quad(VertexConsumer vc, Matrix4f m, PoseStack.Pose pose, float z,
                             float x0, float v0, float x1, float v1, int light, int overlay,
                             float nz) {
        float u0 = nz > 0 ? 0.0F : 1.0F;
        float u1 = nz > 0 ? 1.0F : 0.0F;
        vc.addVertex(m, x0, 0.0F, z).setColor(0xFFFFFFFF).setUv(u0, 1.0F)
          .setOverlay(overlay == 0 ? OverlayTexture.NO_OVERLAY : overlay)
          .setLight(light).setNormal(pose, 0.0F, 0.0F, nz);
        vc.addVertex(m, x1, 0.0F, z).setColor(0xFFFFFFFF).setUv(u1, 1.0F)
          .setOverlay(overlay == 0 ? OverlayTexture.NO_OVERLAY : overlay)
          .setLight(light).setNormal(pose, 0.0F, 0.0F, nz);
        vc.addVertex(m, x1, 1.0F, z).setColor(0xFFFFFFFF).setUv(u1, 0.0F)
          .setOverlay(overlay == 0 ? OverlayTexture.NO_OVERLAY : overlay)
          .setLight(light).setNormal(pose, 0.0F, 0.0F, nz);
        vc.addVertex(m, x0, 1.0F, z).setColor(0xFFFFFFFF).setUv(u0, 0.0F)
          .setOverlay(overlay == 0 ? OverlayTexture.NO_OVERLAY : overlay)
          .setLight(light).setNormal(pose, 0.0F, 0.0F, nz);
    }

    public static String iconPathOf(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return "";
        }
        String id = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge
            .getSelectedModelId(stack);
        if (id == null || id.isEmpty()) {
            return "";
        }
        InstalledObjectDefinition def = InstalledObjectRegistry.getById(id);
        if (def != null && !def.getCustomIconTexture().isEmpty()) {
            return def.getCustomIconTexture();
        }
        com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition vehicle =
            com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry.getById(id);
        if (vehicle != null && !vehicle.getCustomIconTexture().isEmpty()) {
            return vehicle.getCustomIconTexture();
        }
        return "";
    }

    private static final Map<String, ResourceLocation> CACHE = new HashMap<>();
    private static final ResourceLocation NONE =
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "dynamic/icon/none");

    private static synchronized ResourceLocation resolve(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }
        ResourceLocation cached = CACHE.get(path);
        if (cached != null) {
            return cached == NONE ? null : cached;
        }
        byte[] bytes = null;
        int colon = path.indexOf(':');
        if (colon > 0) {
            String namespace = path.substring(0, colon);
            String rest = path.substring(colon + 1);
            bytes = NGTFileLoader.findAsset("assets/" + namespace + "/" + rest);
            if (bytes == null) {
                bytes = NGTFileLoader.findAsset(rest);
            }
        } else {
            bytes = NGTFileLoader.findAsset(path);
        }
        if (bytes == null) {
            RealTrainModUnofficial.LOGGER.warn(
                "[RTMU] customIconTexture が見つかりません: {}", path);
            CACHE.put(path, NONE);
            return null;
        }
        try {
            NativeImage image = NativeImage.read(new ByteArrayInputStream(bytes));
            ResourceLocation loc = ResourceLocation.fromNamespaceAndPath(
                RealTrainModUnofficial.MODID,
                "dynamic/icon/" + sanitize(path));
            DynamicTexture tex = new DynamicTexture(image);
            Minecraft.getInstance().getTextureManager().register(loc, tex);
            tex.setFilter(false, false);
            CACHE.put(path, loc);
            return loc;
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn(
                "[RTMU] customIconTexture の読み込みに失敗: {}", path, e);
            CACHE.put(path, NONE);
            return null;
        }
    }

    private static String sanitize(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9/._-]", "_");
    }

    public static synchronized void clear() {
        CACHE.clear();
    }
}
