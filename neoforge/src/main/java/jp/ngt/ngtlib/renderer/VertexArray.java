package jp.ngt.ngtlib.renderer;

/** 書いたらすぐ描く頂点配列 (1.12.2) */
public final class VertexArray extends VertexStore {
    public VertexArray(int id, int size) {
        super(id);
    }

    @Override
    public int draw() {
        int size = super.draw();
        this.render();
        return size;
    }

    public void render(boolean compile) {
        this.render();
    }

    public void disableColor() {
        this.ignoreColor();
    }
}
