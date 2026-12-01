package jp.ngt.ngtlib.renderer;

/** jp.ngt.ngtlib.renderer.NGTObjectRenderer */
@SuppressWarnings("unused")
public final class NGTObjectRenderer {
    public static final NGTObjectRenderer INSTANCE = new NGTObjectRenderer();

    private NGTObjectRenderer() {
    }

    public void renderNGTObject(Object world, Object ngto, boolean translucent, double par4, int pass) {
        NGTRenderer.renderNGTObject(world,ngto,translucent,(int)par4,pass);
    }
}
