package jp.ngt.mccompat.client;

import jp.ngt.ngtlib.renderer.NGTTessellator;

/** VertexBuffer。形を覚えて何度でも描く */
public final class VertexBufferCompat {
    private NGTTessellator.TesselatorVertexState content;

    public VertexBufferCompat(Object format) {
    }

    /** bufferData: 直前に finishDrawing した形 */
    public void func_181722_a(Object bytes) { this.content = BufferBuilderCompat.INSTANCE.finished(); }

    /** drawArrays */
    public void func_177358_a(int mode) {
        if (this.content != null) {
            NGTTessellator.instance.setVertexState(this.content);
            NGTTessellator.instance.draw();
        }
    }

    /** bindBuffer, unbindBuffer */
    public void func_177359_a() { }

    public void func_177361_b() { }

    /** deleteGlBuffers */
    public void func_177362_c() { this.content = null; }

    /** VertexBufferUploader, WorldVertexBufferUploader */
    public static final class Uploader {
        private VertexBufferCompat target;

        /** setVertexBuffer */
        public void func_178178_a(VertexBufferCompat buffer) { this.target = buffer; }

        /** draw */
        public void func_181679_a(Object buffer) {
            if (this.target != null) {
                BufferBuilderCompat.INSTANCE.func_178965_a();
                this.target.func_181722_a(null);
            } else {
                NGTTessellator.instance.draw();
            }
        }
    }
}
