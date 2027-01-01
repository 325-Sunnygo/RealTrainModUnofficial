package jp.ngt.ngtlib.renderer;

/** NGTObject を描く */
@SuppressWarnings("unused")
public final class NGTObjectRenderer {
    public static final NGTObjectRenderer INSTANCE = new NGTObjectRenderer();

    public NGTObjectRenderer() {
    }

    public void renderNGTObject(Object world, Object ngto, boolean translucent, double par4, int pass) {
        NGTRenderer.renderNGTObject(world,ngto,translucent,(int)par4,pass);
    }

    public void renderTileEntities(Object world, float partialTicks, int pass) {
        NGTRenderer.renderTileEntities(world, partialTicks, pass);
    }

    public void renderTileEntityByRenderer(Object tile, double x, double y, double z, float partialTicks, int pass) {
        NGTRenderer.renderTileEntityByRenderer(tile, x, y, z, partialTicks, pass);
    }

    public void renderEntityByRenderer(Object entity, float partialTicks, int pass) {
        NGTRenderer.renderEntityByRenderer(entity, partialTicks, pass);
    }

    public void renderEntities(Object world, float partialTicks, int pass) {
        NGTRenderer.renderEntities(world, partialTicks, pass);
    }
}
