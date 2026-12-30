package jp.ngt.mccompat.client;

import jp.ngt.ngtlib.renderer.NGTTessellator;

/** 1.12.2 の Tessellator.getBuffer()。1 頂点の値を貯めて endVertex で NGTTessellator へ渡す。 */
public final class BufferBuilderCompat {
    public static final BufferBuilderCompat INSTANCE = new BufferBuilderCompat();
    private double x;
    private double y;
    private double z;
    private double u;
    private double v;

    private BufferBuilderCompat() {
    }

    /** begin */
    public void func_181668_a(int mode, Object format) {
        NGTTessellator.instance.startDrawing(mode);
    }

    /** pos */
    public BufferBuilderCompat func_181662_b(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    /** tex */
    public BufferBuilderCompat func_187315_a(double u, double v) {
        this.u = u;
        this.v = v;
        return this;
    }

    /** color */
    public BufferBuilderCompat func_181666_a(float r, float g, float b, float a) {
        NGTTessellator.instance.setColorRGBA_F(r, g, b, a);
        return this;
    }

    public BufferBuilderCompat func_181669_b(int r, int g, int b, int a) {
        NGTTessellator.instance.setColorRGBA(r, g, b, a);
        return this;
    }

    /** normal */
    public BufferBuilderCompat func_181663_c(float x, float y, float z) {
        NGTTessellator.instance.setNormal(x, y, z);
        return this;
    }

    /** lightmap (空, ブロック) */
    public BufferBuilderCompat func_187314_a(int sky, int block) {
        NGTTessellator.instance.setBrightness(sky << 16 | block);
        return this;
    }

    /** endVertex */
    public void func_181675_d() {
        NGTTessellator.instance.addVertexWithUV(this.x, this.y, this.z, this.u, this.v);
    }

    /** setTranslation */
    public void func_178969_c(double x, double y, double z) {
        NGTTessellator.instance.setTranslation(x, y, z);
    }

    /** finishDrawing */
    public void func_178977_d() {
    }
}
