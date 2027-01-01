package jp.ngt.mccompat.client;

import jp.ngt.ngtlib.renderer.NGTTessellator;

/** 旧 Tessellator */
public final class TessellatorCompat {
    /** instance */
    public static final TessellatorCompat field_78398_a = new TessellatorCompat();
    private static final NGTTessellator TARGET = NGTTessellator.instance;

    private TessellatorCompat() {
    }

    /** getInstance */
    public static TessellatorCompat func_178181_a() { return field_78398_a; }

    /** getBuffer */
    public BufferBuilderCompat func_178180_c() { return BufferBuilderCompat.INSTANCE; }

    /** draw */
    public int func_78381_a() { return TARGET.draw(); }

    /** startDrawingQuads */
    public void func_78382_b() { TARGET.startDrawingQuads(); }

    public void func_78371_b(int mode) { TARGET.startDrawing(mode); }

    /** addVertexWithUV */
    public void func_78374_a(double x, double y, double z, double u, double v) { TARGET.addVertexWithUV((float) x, (float) y, (float) z, (float) u, (float) v); }

    public void func_78377_a(double x, double y, double z) { TARGET.addVertex(x, y, z); }

    public void func_78385_a(double u, double v) { TARGET.setTextureUV(u, v); }

    public void func_78380_c(int brightness) { TARGET.setBrightness(brightness); }

    public void func_78375_b(float x, float y, float z) { TARGET.setNormal(x, y, z); }

    /** setColor */
    public void func_78386_a(float r, float g, float b) { TARGET.setColorOpaque_F(r, g, b); }

    public void func_78369_a(float r, float g, float b, float a) { TARGET.setColorRGBA_F(r, g, b, a); }

    public void func_78376_a(int r, int g, int b) { TARGET.setColorOpaque(r, g, b); }

    public void func_78370_a(int r, int g, int b, int a) { TARGET.setColorRGBA(r, g, b, a); }

    public void func_78378_d(int color) { TARGET.setColorOpaque_I(color); }

    public void func_78384_a(int color, int alpha) { TARGET.setColorRGBA_I(color, alpha); }

    public void func_78383_c() { TARGET.disableColor(); }

    /** setTranslation */
    public void func_78373_b(double x, double y, double z) { TARGET.setTranslation(x, y, z); }

    public void func_78372_c(float x, float y, float z) { TARGET.addTranslation(x, y, z); }

    /** getVertexState */
    public Object func_147564_a(float x, float y, float z) { return TARGET.getVertexState(x, y, z); }

    public void func_147565_a(Object state) { TARGET.setVertexState((jp.ngt.ngtlib.renderer.NGTTessellator.TesselatorVertexState) state); }

    /** setColorOpaque: byte */
    public void func_154352_a(byte r, byte g, byte b) { TARGET.setColorOpaque(r & 255, g & 255, b & 255); }
}
