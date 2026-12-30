package jp.ngt.ngtlib.renderer;
public final class PolygonRenderer implements IRenderer {
    public static final PolygonRenderer INSTANCE=new PolygonRenderer();
    public static final float DIV_15=1.0F/15.0F;
    private PolygonRenderer() {}
    public void startDrawing(int mode) { NGTTessellator.instance.startDrawing(mode); }
    public int draw() { NGTTessellator.instance.draw(); return 0; }
    public void addVertexWithUV(float x,float y,float z,float u,float v) { NGTTessellator.instance.addVertexWithUV(x,y,z,u,v); }
    public void setNormal(float x,float y,float z) { GL11Facade.glNormal3f(x,y,z); }
    public void setColor(int r,int g,int b,int a) { GL11Facade.glColor4f(r/255.0F,g/255.0F,b/255.0F,a/255.0F); }
    public void setBrightness(int value) { GLHelper.setBrightness(value); }
}
