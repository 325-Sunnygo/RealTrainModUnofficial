package jp.ngt.ngtlib.renderer;

/** 溜めた頂点配列 (1.12.2) */
public final class VertexArray2 extends VertexStore {
    public VertexArray2(int id) {
        super(id);
    }

    public void cancel() {
        this.abort();
    }
}
