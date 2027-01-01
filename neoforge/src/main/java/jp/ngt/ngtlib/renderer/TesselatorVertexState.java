package jp.ngt.ngtlib.renderer;

/** 書きかけの頂点の控え (1.12.2) */
public class TesselatorVertexState {
    private final int[] rawBuffer;
    private final int rawBufferIndex, vertexCount;
    private final boolean hasTexture, hasBrightness, hasNormals, hasColor;

    public TesselatorVertexState(int[] buf, int bufI, int count, boolean hasTex, boolean hasBri, boolean hasNor, boolean hasCol) {
        this.rawBuffer = buf;
        this.rawBufferIndex = bufI;
        this.vertexCount = count;
        this.hasTexture = hasTex;
        this.hasBrightness = hasBri;
        this.hasNormals = hasNor;
        this.hasColor = hasCol;
    }

    public int[] getRawBuffer() {
        return this.rawBuffer;
    }

    public int getRawBufferIndex() {
        return this.rawBufferIndex;
    }

    public int getVertexCount() {
        return this.vertexCount;
    }

    public boolean getHasTexture() {
        return this.hasTexture;
    }

    public boolean getHasBrightness() {
        return this.hasBrightness;
    }

    public boolean getHasNormals() {
        return this.hasNormals;
    }

    public boolean getHasColor() {
        return this.hasColor;
    }
}
