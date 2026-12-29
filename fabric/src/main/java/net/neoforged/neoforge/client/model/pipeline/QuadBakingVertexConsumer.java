package net.neoforged.neoforge.client.model.pipeline;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;

/** 頂点 4 つを DefaultVertexFormat.BLOCK の並びで BakedQuad にまとめる。 */
public final class QuadBakingVertexConsumer implements VertexConsumer {
    private static final int STRIDE = 8;
    private int[] data = new int[STRIDE * 4];
    private int vertex = -1;
    private TextureAtlasSprite sprite;
    private Direction direction = Direction.DOWN;
    private boolean shade;
    private int tintIndex = -1;

    public void setSprite(TextureAtlasSprite sprite) { this.sprite = sprite; }
    public void setDirection(Direction direction) { this.direction = direction; }
    public void setShade(boolean shade) { this.shade = shade; }
    public void setTintIndex(int tintIndex) { this.tintIndex = tintIndex; }
    /** AO の有無は BakedModel.useAmbientOcclusion で決める。 */
    public void setHasAmbientOcclusion(boolean ambientOcclusion) { }

    private VertexConsumer put(int offset, int value) {
        data[vertex * STRIDE + offset] = value;
        return this;
    }

    @Override public VertexConsumer addVertex(float x, float y, float z) {
        vertex++;
        put(0, Float.floatToRawIntBits(x));
        put(1, Float.floatToRawIntBits(y));
        return put(2, Float.floatToRawIntBits(z));
    }

    @Override public VertexConsumer setColor(int r, int g, int b, int a) {
        return put(3, (a & 255) << 24 | (b & 255) << 16 | (g & 255) << 8 | r & 255);
    }

    @Override public VertexConsumer setUv(float u, float v) {
        put(4, Float.floatToRawIntBits(u));
        return put(5, Float.floatToRawIntBits(v));
    }

    @Override public VertexConsumer setUv1(int u, int v) { return this; }
    @Override public VertexConsumer setUv2(int u, int v) { return put(6, u & 0xFFFF | v << 16); }

    @Override public VertexConsumer setNormal(float x, float y, float z) {
        return put(7, (int) (x * 127) & 255 | ((int) (y * 127) & 255) << 8 | ((int) (z * 127) & 255) << 16);
    }

    public BakedQuad bakeQuad() {
        if (vertex != 3) throw new IllegalStateException("A quad needs 4 vertices");
        BakedQuad quad = new BakedQuad(data, tintIndex, direction, sprite, shade);
        data = new int[STRIDE * 4];
        vertex = -1;
        return quad;
    }
}
