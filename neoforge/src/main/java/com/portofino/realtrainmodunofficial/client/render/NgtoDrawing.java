package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import jp.ngt.ngtlib.renderer.NGTRenderer;
import jp.ngt.ngtlib.world.NGTWorld;
import net.minecraft.client.renderer.MultiBufferSource;

/** NGTObject を中の TileEntity ごと描く。原点は角 */
public final class NgtoDrawing {
    private NgtoDrawing() {
    }

    /** mode: 0 ミニチュア, 1 彫刻 */
    public static void draw(NGTWorld world, PoseStack pose, MultiBufferSource buffer, int light, float partialTick, int mode) {
        LegacyOverlay.object(pose, buffer, light, () -> {
            NGTRenderer.renderTileEntities(world, partialTick, 0);
            NGTRenderer.renderEntities(world, partialTick, 0);
            NGTRenderer.renderNGTObject(world, world.blockObject, true, mode, 0);
            NGTRenderer.renderNGTObject(world, world.blockObject, true, mode, 1);
        });
    }
}
