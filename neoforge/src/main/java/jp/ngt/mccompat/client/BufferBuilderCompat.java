package jp.ngt.mccompat.client;

import jp.ngt.ngtlib.renderer.NGTTessellator;

/** 1.12.2 の BufferBuilder */
public final class BufferBuilderCompat {
    public static final BufferBuilderCompat INSTANCE = new BufferBuilderCompat();
    private double x;
    private double y;
    private double z;
    private double u;
    private double v;
    private Object format;
    /** finishDrawing した中身 */
    private NGTTessellator.TesselatorVertexState finished;

    private BufferBuilderCompat() {
    }

    /** begin */
    public void func_181668_a(int mode, Object format) {
        NGTTessellator.instance.startDrawing(mode);
        this.format = format;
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

    /** lightmap(空, ブロック) */
    public BufferBuilderCompat func_187314_a(int sky, int block) {
        NGTTessellator.instance.setBrightness(sky << 16 | block);
        return this;
    }

    /** endVertex */
    public void func_181675_d() {
        NGTTessellator.instance.addVertexWithUV((float) this.x, (float) this.y, (float) this.z, (float) this.u, (float) this.v);
    }

    /** setTranslation */
    public void func_178969_c(double x, double y, double z) {
        NGTTessellator.instance.setTranslation(x, y, z);
    }

    /** finishDrawing */
    public void func_178977_d() {
        this.finished = NGTTessellator.instance.getVertexState(0.0F, 0.0F, 0.0F);
    }

    /** reset */
    public void func_178965_a() { NGTTessellator.instance.abortDrawing(); }

    /** VertexBuffer へ渡す中身 */
    NGTTessellator.TesselatorVertexState finished() { return this.finished; }

    /** getVertexState, setVertexState */
    public Object func_181672_a() { return NGTTessellator.instance.getVertexState(0.0F, 0.0F, 0.0F); }

    public void func_178993_a(Object state) { NGTTessellator.instance.setVertexState((NGTTessellator.TesselatorVertexState) state); }

    /** sortVertexData */
    public void func_181674_a(float x, float y, float z) { NGTTessellator.instance.sortQuads(x, y, z); }

    /** putBrightness4 */
    public void func_178962_a(int a, int b, int c, int d) {
        int[] lights = {a, b, c, d};
        for (int i = 0; i < 4; i++) {
            NGTTessellator.instance.relight(4 - i, lights[i]);
        }
    }

    /** putColorMultiplier, putColorRGB_F: index は終わりから */
    public void func_178978_a(float r, float g, float b, int index) { NGTTessellator.instance.recolor(index, r, g, b, false); }

    public void func_178994_b(float r, float g, float b, int index) { NGTTessellator.instance.recolor(index, r, g, b, true); }

    /** putColor4, putColorRGB_F4 */
    public void func_178968_d(int rgb) { this.func_178990_f((rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F); }

    public void func_178990_f(float r, float g, float b) {
        for (int i = 1; i <= 4; i++) {
            this.func_178994_b(r, g, b, i);
        }
    }

    /** noColor */
    public void func_78914_f() { NGTTessellator.instance.disableColor(); }

    /** putNormal, putPosition */
    public void func_178975_e(float x, float y, float z) { NGTTessellator.instance.normalQuad(x, y, z); }

    public void func_178987_a(double x, double y, double z) { NGTTessellator.instance.moveQuad((float) x, (float) y, (float) z); }

    /** addVertexData: BakedQuad の 7 個並び */
    public void func_178981_a(int[] data) {
        int size = data.length / 4;
        for (int i = 0; i + 6 < data.length; i += size) {
            int color = data[i + 3];
            NGTTessellator.instance.setColorRGBA(color & 255, color >> 8 & 255, color >> 16 & 255, color >>> 24);
            NGTTessellator.instance.addVertexWithUV(Float.intBitsToFloat(data[i]), Float.intBitsToFloat(data[i + 1]), Float.intBitsToFloat(data[i + 2]),
                Float.intBitsToFloat(data[i + 4]), Float.intBitsToFloat(data[i + 5]));
        }
    }

    /** getByteBuffer。中身は VertexBuffer.bufferData が受け取る */
    public java.nio.ByteBuffer func_178966_f() { return java.nio.ByteBuffer.allocate(0); }

    /** getVertexFormat, getVertexCount, getDrawMode */
    public Object func_178973_g() { return this.format; }

    public int func_178989_h() { return NGTTessellator.instance.vertexCount(); }

    public int func_178979_i() { return NGTTessellator.instance.mode(); }
}
