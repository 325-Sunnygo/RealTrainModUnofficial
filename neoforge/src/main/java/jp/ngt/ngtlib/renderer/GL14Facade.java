package jp.ngt.ngtlib.renderer;

/** スクリプトから見た GL14 */
public final class GL14Facade {
    public static final int GL_BLEND_SRC_RGB=32969,GL_BLEND_DST_RGB=32968,GL_BLEND_SRC_ALPHA=32971,GL_BLEND_DST_ALPHA=32970;
    public static void glBlendFuncSeparate(int sr,int dr,int sa,int da) {LegacyRenderState.current().blendSeparate(sr,dr,sa,da);}
    public static final int GL_GENERATE_MIPMAP = 33169, GL_GENERATE_MIPMAP_HINT = 33170, GL_DEPTH_COMPONENT16 = 33189, GL_DEPTH_COMPONENT24 = 33190;
    public static final int GL_DEPTH_COMPONENT32 = 33191, GL_TEXTURE_DEPTH_SIZE = 34890, GL_DEPTH_TEXTURE_MODE = 34891, GL_TEXTURE_COMPARE_MODE = 34892;
    public static final int GL_TEXTURE_COMPARE_FUNC = 34893, GL_COMPARE_R_TO_TEXTURE = 34894, GL_FOG_COORDINATE_SOURCE = 33872, GL_FOG_COORDINATE = 33873;
    public static final int GL_FRAGMENT_DEPTH = 33874, GL_CURRENT_FOG_COORDINATE = 33875, GL_FOG_COORDINATE_ARRAY_TYPE = 33876, GL_FOG_COORDINATE_ARRAY_STRIDE = 33877;
    public static final int GL_FOG_COORDINATE_ARRAY_POINTER = 33878, GL_FOG_COORDINATE_ARRAY = 33879, GL_POINT_SIZE_MIN = 33062, GL_POINT_SIZE_MAX = 33063;
    public static final int GL_POINT_FADE_THRESHOLD_SIZE = 33064, GL_POINT_DISTANCE_ATTENUATION = 33065, GL_COLOR_SUM = 33880, GL_CURRENT_SECONDARY_COLOR = 33881;
    public static final int GL_SECONDARY_COLOR_ARRAY_SIZE = 33882, GL_SECONDARY_COLOR_ARRAY_TYPE = 33883, GL_SECONDARY_COLOR_ARRAY_STRIDE = 33884, GL_SECONDARY_COLOR_ARRAY_POINTER = 33885;
    public static final int GL_SECONDARY_COLOR_ARRAY = 33886, GL_INCR_WRAP = 34055, GL_DECR_WRAP = 34056, GL_TEXTURE_FILTER_CONTROL = 34048;
    public static final int GL_TEXTURE_LOD_BIAS = 34049, GL_MAX_TEXTURE_LOD_BIAS = 34045, GL_MIRRORED_REPEAT = 33648, GL_BLEND_COLOR = 32773;
    public static final int GL_BLEND_EQUATION = 32777, GL_FUNC_ADD = 32774, GL_FUNC_SUBTRACT = 32778, GL_FUNC_REVERSE_SUBTRACT = 32779;
    public static final int GL_MIN = 32775, GL_MAX = 32776;
    public static void glBlendEquation(int mode) { }
    public static void glBlendColor(float r, float g, float b, float a) { }
    public static void glFogCoordf(float value) { }
    public static void glFogCoordd(double value) { }
    public static void glPointParameteri(int name, int value) { }
    public static void glPointParameterf(int name, float value) { }
    public static void glWindowPos2i(int x, int y) { }
    public static void glWindowPos2f(float x, float y) { }
}
