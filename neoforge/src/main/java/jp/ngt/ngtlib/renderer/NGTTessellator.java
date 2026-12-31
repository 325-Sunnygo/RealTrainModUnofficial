package jp.ngt.ngtlib.renderer;

import java.util.Arrays;

/** 頂点を溜めて描く (本家 NGTTessellator) */
@SuppressWarnings("unused")
public final class NGTTessellator implements IRenderer {
    public static final NGTTessellator instance = new NGTTessellator();

    private static final int QUADS = 7;
    private static final int CAPACITY = 256;

    private float[] vertices = new float[CAPACITY * 9];
    private float[] normals = new float[CAPACITY * 3];
    private int[] lights = new int[CAPACITY];
    private int count, mode = QUADS, brightness;
    private float r = 1.0F, g = 1.0F, b = 1.0F, a = 1.0F;
    /** 描いても消えない */
    private float xOffset, yOffset, zOffset;
    private float textureU, textureV;
    private float normalX, normalY, normalZ;
    private boolean hasTexture, hasColor, hasBrightness, hasNormals, colorDisabled;

    NGTTessellator() {
    }

    public void startDrawingQuads() { this.startDrawing(QUADS); }

    public void startDrawing(int mode) {
        this.mode = mode;
        this.count = 0;
        this.r = this.g = this.b = this.a = 1.0F;
        this.hasTexture = this.hasColor = this.hasBrightness = this.hasNormals = this.colorDisabled = false;
    }

    public void setColorRGBA(int red, int green, int blue, int alpha) {
        if (this.colorDisabled) return;
        this.hasColor = true;
        this.r = Math.clamp(red, 0, 255) / 255.0F;
        this.g = Math.clamp(green, 0, 255) / 255.0F;
        this.b = Math.clamp(blue, 0, 255) / 255.0F;
        this.a = Math.clamp(alpha, 0, 255) / 255.0F;
    }

    public void setColor(int red, int green, int blue, int alpha) { this.setColorRGBA(red, green, blue, alpha); }
    public void setColorOpaque(int red, int green, int blue) { this.setColorRGBA(red, green, blue, 255); }
    public void setColorOpaque_F(float red, float green, float blue) { this.setColorRGBA_F(red, green, blue, 1.0F); }
    public void setColorOpaque_I(int color) { this.setColorRGBA_I(color, 255); }
    public void setColorRGBA_I(int color, int alpha) { this.setColorRGBA(color >> 16 & 255, color >> 8 & 255, color & 255, alpha); }
    public void setColorRGBA_F(float red, float green, float blue, float alpha) {
        this.setColorRGBA((int) (red * 255.0F), (int) (green * 255.0F), (int) (blue * 255.0F), (int) (alpha * 255.0F));
    }

    /** 以後の色の指定を無視する */
    public void disableColor() { this.colorDisabled = true; }

    public void setTextureUV(double u, double v) {
        this.hasTexture = true;
        this.textureU = (float) u;
        this.textureV = (float) v;
    }

    public void setTranslation(double x, double y, double z) {
        this.xOffset = (float) x;
        this.yOffset = (float) y;
        this.zOffset = (float) z;
    }

    public void addTranslation(double x, double y, double z) {
        this.xOffset += (float) x;
        this.yOffset += (float) y;
        this.zOffset += (float) z;
    }

    /** 8 bit に切り捨て */
    public void setNormal(float x, float y, float z) {
        this.hasNormals = true;
        this.normalX = (int) (x * 127.0F) / 127.0F;
        this.normalY = (int) (y * 127.0F) / 127.0F;
        this.normalZ = (int) (z * 127.0F) / 127.0F;
    }

    /** この描画だけの明るさ */
    public void setBrightness(int packed) {
        this.hasBrightness = true;
        this.brightness = packed;
    }

    /** 同名の別版を作ると遅くなる */
    public void addVertexWithUV(float x, float y, float z, float u, float v) {
        this.textureU = u;
        this.textureV = v;
        this.hasTexture = true;
        this.addVertex(x, y, z);
    }

    public void addVertex(double x, double y, double z) {
        float u = 0.0F, v = 0.0F;
        if (this.hasTexture) {
            u = this.textureU;
            v = this.textureV;
            var recorder = GLRecorder.active();
            if (recorder != null) {
                float[] uv = recorder.matrices.uv(u, v);
                u = uv[0];
                v = uv[1];
            }
        }
        this.write((float) x + this.xOffset, (float) y + this.yOffset, (float) z + this.zOffset, u, v);
    }

    /** glVertex: 今の色・法線・UV で書く */
    void vertex(LegacyRenderState state, float x, float y, float z) {
        float[] color = state.currentColor(), normal = state.currentNormal(), uv = state.currentUV();
        this.r = color[0];
        this.g = color[1];
        this.b = color[2];
        this.a = color[3];
        this.normalX = normal[0];
        this.normalY = normal[1];
        this.normalZ = normal[2];
        this.hasColor = this.hasNormals = this.hasTexture = true;
        this.textureU = uv[0];
        this.textureV = uv[1];
        this.addVertex(x, y, z);
    }

    private void write(float x, float y, float z, float u, float v) {
        this.reserve(this.count + 1);
        int i = this.count * 9, n = this.count * 3;
        float[] out = this.vertices;
        out[i] = x;
        out[i + 1] = y;
        out[i + 2] = z;
        out[i + 3] = u;
        out[i + 4] = v;
        out[i + 5] = this.r;
        out[i + 6] = this.g;
        out[i + 7] = this.b;
        out[i + 8] = this.a;
        this.normals[n] = this.normalX;
        this.normals[n + 1] = this.normalY;
        this.normals[n + 2] = this.normalZ;
        this.lights[this.count++] = this.brightness;
    }

    private void reserve(int size) {
        if (size <= this.lights.length) return;
        int capacity = Math.max(size, this.lights.length * 2);
        this.vertices = Arrays.copyOf(this.vertices, capacity * 9);
        this.normals = Arrays.copyOf(this.normals, capacity * 3);
        this.lights = Arrays.copyOf(this.lights, capacity);
    }

    public static final class TesselatorVertexState {
        private final GLRecorder.TessDraw draw;

        private TesselatorVertexState(GLRecorder.TessDraw draw) { this.draw = draw; }

        public int getVertexCount() { return this.draw.verts.length / 9; }
        public int getDrawMode() { return this.draw.mode; }
    }

    private GLRecorder.TessDraw content() {
        // 指定が無ければ今の法線
        if (!this.hasNormals) {
            float[] normal = LegacyRenderState.current().currentNormal();
            for (int i = 0; i < this.count * 3; i++) this.normals[i] = normal[i % 3];
        }
        return new GLRecorder.TessDraw(this.mode, Arrays.copyOf(this.vertices, this.count * 9), Arrays.copyOf(this.normals, this.count * 3),
            this.hasBrightness ? Arrays.copyOf(this.lights, this.count) : null, !this.hasColor);
    }

    public TesselatorVertexState getVertexState(float x, float y, float z) { return new TesselatorVertexState(this.content()); }

    public void setVertexState(TesselatorVertexState state) {
        var draw = state.draw;
        this.count = draw.verts.length / 9;
        this.reserve(this.count);
        System.arraycopy(draw.verts, 0, this.vertices, 0, draw.verts.length);
        System.arraycopy(draw.normals, 0, this.normals, 0, draw.normals.length);
        this.hasNormals = true;
        this.hasBrightness = draw.lights != null;
        if (this.hasBrightness) System.arraycopy(draw.lights, 0, this.lights, 0, this.count);
        this.mode = draw.mode;
        this.hasColor = !draw.useCurrentColor;
    }

    public void abortDrawing() { this.count = 0; }

    public int draw() {
        int size = this.count;
        GLRecorder recorder = GLRecorder.active();
        if (recorder != null && size > 0) recorder.drawTess(this.content());
        this.count = 0;
        return size * 32;
    }
}
