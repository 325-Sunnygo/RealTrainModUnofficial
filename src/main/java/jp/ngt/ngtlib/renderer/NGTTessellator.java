package jp.ngt.ngtlib.renderer;

import java.util.Arrays;

/** jp.ngt.ngtlib.renderer.NGTTessellator (Tessell */
@SuppressWarnings("unused")
public final class NGTTessellator implements IRenderer {
    public static final NGTTessellator instance = new NGTTessellator();

    private static final int GL_QUADS = 7;
    private static final int INITIAL_CAPACITY = 256;

    private float[] flatBuf = new float[INITIAL_CAPACITY * 9];
    private float[] normBuf = new float[INITIAL_CAPACITY * 3];
    private int vertexCount = 0;
    private int mode = GL_QUADS;
    private float r = 1.0F, g = 1.0F, b = 1.0F, a = 1.0F;
    /** setTranslation/addTranslation vertex set */
    private float xOffset, yOffset, zOffset;
    /** setTextureUV UV ( addVertex ) */
    private float textureU, textureV;
    private boolean hasTexture;
    /** disableColor color ( ) */
    private boolean colorDisabled;
    private boolean hasColor;
    private float normalX, normalY, normalZ = 1.0F;

    private NGTTessellator() {
    }

    public void startDrawingQuads() {
        this.startDrawing(GL_QUADS);
    }

    public void startDrawing(int mode) {
        this.mode = mode;
        this.vertexCount = 0;
        this.r = this.g = this.b = this.a = 1.0F;
        this.xOffset = this.yOffset = this.zOffset = 0.0F;
        this.textureU = this.textureV = 0.0F;
        this.hasTexture = false;
        this.colorDisabled = false;
        this.hasColor=false;
    }

    public void setColorRGBA(int red, int green, int blue, int alpha) {
        this.hasColor=true;
        this.r = red / 255.0F;
        this.g = green / 255.0F;
        this.b = blue / 255.0F;
        this.a = alpha / 255.0F;
    }

    /** (1.12.2) 0〜255 */
    public void setColor(int red, int green, int blue, int alpha) {
        this.setColorRGBA(Math.max(0, Math.min(255, red)), Math.max(0, Math.min(255, green)),
                Math.max(0, Math.min(255, blue)), Math.max(0, Math.min(255, alpha)));
    }

    /** (1.12.2) */
    public void resetTranslation() {
        this.setTranslation(0.0D, 0.0D, 0.0D);
    }

    public void setColorRGBA_I(int color, int alpha) {
        this.setColorRGBA((color >>> 16) & 0xFF, (color >>> 8) & 0xFF, color & 0xFF, alpha);
    }

    public void setColorRGBA_F(float red, float green, float blue, float alpha) {
        this.hasColor=true;
        this.r = red;
        this.g = green;
        this.b = blue;
        this.a = alpha;
    }

    public void setColorOpaque_F(float red, float green, float blue) {
        this.setColorRGBA_F(red, green, blue, 1.0F);
    }

    /** Tessellator.setColorOpaque_I: RGB opaquecolor */
    public void setColorOpaque_I(int color) {
        this.setColorRGBA((color >>> 16) & 0xFF, (color >>> 8) & 0xFF, color & 0xFF, 255);
    }

    /** setColorOpaque: 0-255 RGB opaquecolor set */
    public void setColorOpaque(int red, int green, int blue) {
        this.setColorRGBA(red, green, blue, 255);
    }

    /** disableColor: vertexcolor disabled ( ) */
    public void disableColor() {
        this.colorDisabled = true;
    }

    /** setTextureUV: addVertex UV */
    public void setTextureUV(double u, double v) {
        this.hasTexture = true;
        this.textureU = (float) u;
        this.textureV = (float) v;
    }

    /** setTranslation: vertex set set */
    public void setTranslation(double x, double y, double z) {
        this.xOffset = (float) x;
        this.yOffset = (float) y;
        this.zOffset = (float) z;
    }

    /** addTranslation: current set */
    public void addTranslation(double x, double y, double z) {
        this.xOffset += (float) x;
        this.yOffset += (float) y;
        this.zOffset += (float) z;
    }

    public void setNormal(float x, float y, float z) {
        this.normalX=x; this.normalY=y; this.normalZ=z;
    }

    public void setBrightness(int packed) {
        GLRecorder rec = GLRecorder.active();
        if (rec != null) {
            rec.brightness(packed);
        }
    }

    /** Java callers may pass doubles; */
    public void addVertexWithUV(double... values) {
        if(values.length!=5)throw new IllegalArgumentException("Expected x,y,z,u,v");
        addVertexWithUV((float)values[0],(float)values[1],(float)values[2],(float)values[3],(float)values[4]);
    }

    private void ensureCapacity(int required) {
        if (required * 9 > this.flatBuf.length) {
            int newCap = Math.max(required, (this.flatBuf.length / 9) * 2);
            this.flatBuf = Arrays.copyOf(this.flatBuf, newCap * 9);
            this.normBuf = Arrays.copyOf(this.normBuf, newCap * 3);
        }
    }

    public void addVertex(double x, double y, double z) {
        float cr = this.colorDisabled ? 1.0F : this.r;
        float cg = this.colorDisabled ? 1.0F : this.g;
        float cb = this.colorDisabled ? 1.0F : this.b;
        float ca = this.colorDisabled ? 1.0F : this.a;
        float u = 0.0F;
        float v = 0.0F;
        if (this.hasTexture) {
            var recorder = GLRecorder.active();
            if (recorder == null) {
                u = this.textureU;
                v = this.textureV;
            } else {
                float[] uv = recorder.matrices.uv(this.textureU, this.textureV);
                u = uv[0];
                v = uv[1];
            }
        }
        int idx = this.vertexCount;
        this.ensureCapacity(idx + 1);
        int f = idx * 9;
        float[] fb = this.flatBuf;
        fb[f] = (float) x + this.xOffset;
        fb[f + 1] = (float) y + this.yOffset;
        fb[f + 2] = (float) z + this.zOffset;
        fb[f + 3] = u;
        fb[f + 4] = v;
        fb[f + 5] = cr;
        fb[f + 6] = cg;
        fb[f + 7] = cb;
        fb[f + 8] = ca;
        int n = idx * 3;
        float[] nb = this.normBuf;
        nb[n] = this.normalX;
        nb[n + 1] = this.normalY;
        nb[n + 2] = this.normalZ;
        this.vertexCount = idx + 1;
    }

    /** getVertexState vertex */
    public static final class TesselatorVertexState {
        private final float[] flat;
        private final float[] normals;
        private final int count;
        private final int mode;
        private final boolean hasColor;

        TesselatorVertexState(float[] flat, float[] normals, int count, int mode, boolean hasColor) {
            this.flat = flat;
            this.normals = normals;
            this.count = count;
            this.mode = mode;
            this.hasColor = hasColor;
        }

        public int getVertexCount() {
            return this.count;
        }

        public int getDrawMode() {
            return this.mode;
        }
    }

    public TesselatorVertexState getVertexState(float x, float y, float z) {
        int c = this.vertexCount;
        return new TesselatorVertexState(
                Arrays.copyOf(this.flatBuf, c * 9),
                Arrays.copyOf(this.normBuf, c * 3),
                c, this.mode, this.hasColor);
    }

    public void setVertexState(Object state) {
        if (!(state instanceof TesselatorVertexState s)) {
            return;
        }
        this.ensureCapacity(s.count);
        System.arraycopy(s.flat, 0, this.flatBuf, 0, s.count * 9);
        System.arraycopy(s.normals, 0, this.normBuf, 0, s.count * 3);
        this.vertexCount = s.count;
        this.mode = s.mode;
        this.hasColor = s.hasColor;
    }

    /** draw count return value script */
    public void addVertexWithUV(float x,float y,float z,float u,float v) {
        this.textureU=u;this.textureV=v;this.hasTexture=true;this.addVertex(x,y,z);
    }

    public void abortDrawing() { this.vertexCount = 0; }

    public int draw() {
        int count = this.vertexCount;
        GLRecorder rec = GLRecorder.active();
        if (rec != null && count > 0) {
            float[] flat = Arrays.copyOf(this.flatBuf, count * 9);
            float[] normals = Arrays.copyOf(this.normBuf, count * 3);
            rec.drawTess(new GLRecorder.TessDraw(this.mode, flat, false, false, normals, !this.hasColor));
        }
        this.vertexCount = 0;
        this.xOffset = this.yOffset = this.zOffset = 0.0F;
        return count * 32;
    }
}
