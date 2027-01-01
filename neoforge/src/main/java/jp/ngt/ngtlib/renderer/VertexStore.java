package jp.ngt.ngtlib.renderer;

/** 頂点を取っておいて何度も描く物の共通部分 */
abstract class VertexStore extends GLObject implements IRenderer {
    private final NGTTessellator tessellator = new NGTTessellator();
    private NGTTessellator.TesselatorVertexState content;
    private boolean drawing;

    VertexStore(int id) {
        super(id);
    }

    @Override
    public void startDrawing(int mode) {
        if (this.drawing) {
            throw new IllegalStateException("Already tesselating!");
        }
        this.drawing = true;
        this.tessellator.startDrawing(mode);
    }

    /** 描かずに取っておく */
    @Override
    public int draw() {
        if (!this.drawing) {
            throw new IllegalStateException("Not tesselating!");
        }
        this.drawing = false;
        this.content = this.tessellator.getVertexState(0.0F, 0.0F, 0.0F);
        this.tessellator.abortDrawing();
        return this.content.getVertexCount() * 32;
    }

    public void render() {
        if (this.content != null && !this.delFlag) {
            this.tessellator.setVertexState(this.content);
            this.tessellator.draw();
        }
    }

    final void abort() {
        this.drawing = false;
        this.tessellator.abortDrawing();
    }

    final void ignoreColor() {
        this.tessellator.disableColor();
    }

    public void setTextureUV(float u, float v) {
        this.tessellator.setTextureUV(u, v);
    }

    @Override
    public void setBrightness(int packed) {
        this.tessellator.setBrightness(packed);
    }

    @Override
    public void setColor(int r, int g, int b, int a) {
        this.tessellator.setColor(r, g, b, a);
    }

    @Override
    public void addVertexWithUV(float x, float y, float z, float u, float v) {
        this.tessellator.addVertexWithUV(x, y, z, u, v);
    }

    public void addVertex(float x, float y, float z) {
        this.tessellator.addVertex(x, y, z);
    }

    public void setColorOpaque_I(int color) {
        this.tessellator.setColorOpaque_I(color);
    }

    public void setColorRGBA_I(int color, int alpha) {
        this.tessellator.setColorRGBA_I(color, alpha);
    }

    @Override
    public void setNormal(float x, float y, float z) {
        this.tessellator.setNormal(x, y, z);
    }
}
