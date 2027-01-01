package jp.apple.appleextended.script.api.gif;

import com.portofino.realtrainmodunofficial.client.model.GifTextures;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import jp.ngt.ngtlib.util.NGTUtilClient;
import net.minecraft.resources.ResourceLocation;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

/** 動く GIF。コマは方向幕の GIF と同じ所で進む */
public class GifAnimation {
    private final ResourceLocation texture;

    public GifAnimation(InputStream stream) throws IOException {
        byte[] bytes = stream.readAllBytes();
        this.texture = GifTextures.resolve("script:" + bytes.length + ":" + Arrays.hashCode(bytes), () -> new ByteArrayInputStream(bytes));
        if (this.texture == null) {
            throw new IOException("No GIF");
        }
    }

    /** 左上・右上・右下・左下の 4 点 */
    public void render(float[][] vertices) {
        if (vertices == null || vertices.length < 4) {
            return;
        }
        GL11Facade.glPushMatrix();
        GL11Facade.glDisable(GL11Facade.GL_LIGHTING);
        GL11Facade.glDisable(GL11Facade.GL_CULL_FACE);
        GL11Facade.glEnable(GL11Facade.GL_ALPHA_TEST);
        GL11Facade.glAlphaFunc(GL11Facade.GL_GREATER, 0.1F);
        GL11Facade.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        NGTUtilClient.bindTexture(this.texture);
        NGTTessellator tessellator = NGTTessellator.instance;
        tessellator.startDrawingQuads();
        for (int i = 0; i < 4; i++) {
            tessellator.addVertexWithUV(vertices[i][0], vertices[i][1], vertices[i][2], i == 1 || i == 2 ? 1.0F : 0.0F, i < 2 ? 0.0F : 1.0F);
        }
        tessellator.draw();
        GL11Facade.glEnable(GL11Facade.GL_CULL_FACE);
        GL11Facade.glEnable(GL11Facade.GL_LIGHTING);
        GL11Facade.glPopMatrix();
    }
}
