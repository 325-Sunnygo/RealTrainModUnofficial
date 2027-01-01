package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.client.render.LegacyOverlay;
import jp.ngt.mccompat.ResourceLocation;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.model.ModelLoader;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.ngtlib.renderer.model.VecAccuracy;
import jp.ngt.ngtlib.util.NGTUtilClient;
import jp.ngt.rtm.RTMConfig;
import jp.ngt.rtm.block.tileentity.TileEntityConverterCore;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** 転炉 */
public class ConverterRenderer implements BlockEntityRenderer<TileEntityConverterCore> {
    private static final ResourceLocation[] TEXTURES = {new ResourceLocation("rtm", "textures/tileentity/converter_empty.png"),
        new ResourceLocation("rtm", "textures/tileentity/converter.png"), new ResourceLocation("rtm", "textures/tileentity/converter_burning.png"),
        new ResourceLocation("rtm", "textures/tileentity/converter_finish.png")};
    private PolygonModel model;

    public ConverterRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TileEntityConverterCore tile, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        if (this.model == null) {
            this.model = ModelLoader.loadModel(new ResourceLocation("realtrainmodunofficial", "models/converter.obj"), VecAccuracy.MEDIUM);
        }
        LegacyOverlay.object(pose, buffer, light, () -> {
            GL11Facade.glTranslatef(0.5D, 0.0D, 0.5D);
            NGTUtilClient.bindTexture(TEXTURES[Mth.clamp(tile.getMode(), 0, 3)]);
            GL11Facade.glRotatef(tile.getDirection() * -90.0D, 0.0D, 1.0D, 0.0D);
            this.model.renderPart(RTMConfig.smoothing, "dai");
            GL11Facade.glRotatef(Mth.lerp(partialTick, tile.prevPitch, tile.getPitch()), 1.0D, 0.0D, 0.0D);
            this.model.renderOnly(RTMConfig.smoothing, "jiku", "body1", "body2");
        });
    }

    @Override
    public AABB getRenderBoundingBox(TileEntityConverterCore tile) {
        return new AABB(tile.getBlockPos()).inflate(3.0D);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
