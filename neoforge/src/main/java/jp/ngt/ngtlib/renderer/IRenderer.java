package jp.ngt.ngtlib.renderer;

/** 頂点を書く口 */
public interface IRenderer {
    void startDrawing(int mode);
    int draw();
    void addVertexWithUV(float x,float y,float z,float u,float v);
    void setNormal(float x,float y,float z);
    void setBrightness(int packed);
    void setColor(int r,int g,int b,int a);
}
