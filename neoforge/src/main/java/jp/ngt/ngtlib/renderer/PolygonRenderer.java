package jp.ngt.ngtlib.renderer;

/** glBegin で描く口 */
public final class PolygonRenderer implements IRenderer {
    public static final PolygonRenderer INSTANCE = new PolygonRenderer();
    public static final float DIV_15 = 1.0F / 15.0F;

    private PolygonRenderer() {
    }

    @Override public void startDrawing(int mode) { GL11Facade.glBegin(mode); }

    @Override
    public int draw() {
        GL11Facade.glEnd();
        return 0;
    }

    @Override
    public void addVertexWithUV(float x, float y, float z, float u, float v) {
        GL11Facade.glTexCoord2f(u, v);
        GL11Facade.glVertex3f(x, y, z);
    }

    @Override public void setNormal(float x, float y, float z) { GL11Facade.glNormal3f(x, y, z); }
    @Override public void setColor(int r, int g, int b, int a) { GL11Facade.glColor4f(r / 255.0F, g / 255.0F, b / 255.0F, a / 255.0F); }
    @Override public void setBrightness(int packed) { GLHelper.setBrightness(packed); }
}
