package jp.ngt.rtm.rail;

import jp.ngt.mccompat.client.TileRendererCompat;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.NGTTessellator;

/** マーカーの描画 */
public final class RenderMarkerBlock extends TileRendererCompat {
    public static final RenderMarkerBlock INSTANCE = new RenderMarkerBlock();

    /** 終わりの側に点が付く線 */
    public static void renderLine(float startX, float startY, float startZ, float endX, float endY, float endZ, int color) {
        NGTTessellator tessellator = NGTTessellator.instance;
        tessellator.startDrawing(GL11Facade.GL_LINES);
        tessellator.setColorOpaque_I(color);
        tessellator.addVertex(startX, startY, startZ);
        tessellator.addVertex(endX, endY, endZ);
        tessellator.draw();
        tessellator.startDrawing(GL11Facade.GL_POINTS);
        tessellator.setColorOpaque_I(color);
        tessellator.addVertex(endX, endY, endZ);
        tessellator.draw();
    }
}
