package jp.ngt.rtm.block.tileentity;

import com.portofino.realtrainmodunofficial.client.renderer.DecorationRenderer;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.client.TileRendererCompat;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.GLHelper;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import jp.ngt.ngtlib.util.NGTUtilClient;
import jp.ngt.rtm.block.decoration.DecorationModel;
import jp.ngt.rtm.block.decoration.DecorationStore;
import jp.ngt.rtm.block.decoration.Element;
import jp.ngt.rtm.block.decoration.Face;
import jp.ngt.rtm.item.ItemDecoration;

/** 装飾ブロックの描画 */
public class RenderDecoration extends TileRendererCompat {
    /** 影は付かない */
    public void renderModel(DecorationModel model, boolean onWorld) {
        GLHelper.disableLighting();
        NGTTessellator tessellator = NGTTessellator.instance;
        for (Element element : model.elements) {
            for (Face face : element.faces) {
                NGTUtilClient.bindTexture(DecorationRenderer.toTexture(face.texture));
                tessellator.startDrawingQuads();
                tessellator.setColorOpaque_F(face.shadow, face.shadow, face.shadow);
                for (float[] at : face.vertex) {
                    tessellator.addVertexWithUV(at[0], at[1], at[2], at[3], at[4]);
                }
                tessellator.draw();
            }
        }
        GLHelper.enableLighting();
    }

    public void renderItem(Object stack) {
        GL11Facade.glPushMatrix();
        GL11Facade.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
        GL11Facade.glTranslatef(-1.0F, 0.0F, -1.0F);
        this.renderModel(DecorationStore.INSTANCE.getModel(ItemDecoration.getModelName(ItemStackCompat.unwrap(stack))), false);
        GL11Facade.glPopMatrix();
    }
}
