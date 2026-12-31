package jp.ngt.ngtlib.renderer;

/** スクリプトから見た GL13 */
public final class GL13Facade {
    public static final int GL_TEXTURE0=33984,GL_TEXTURE1=33985,GL_ACTIVE_TEXTURE=34016;
    public static void glActiveTexture(int unit) {GLRecorder r=GLRecorder.active();if(r!=null)r.matrices.activeTexture=unit;}
    public static void glMultiTexCoord2f(int unit,float u,float v) {glMultiTexCoord4f(unit,u,v,0,1);}
    public static void glMultiTexCoord4f(int unit,float u,float v,float r,float q) {GLRecorder recorder=GLRecorder.active();if(recorder!=null)recorder.matrices.textureCoords.put(unit,new float[]{u,v,r,q});if(unit==GL_TEXTURE0)GL11Facade.glTexCoord4f(u,v,r,q);}
    public static final int GL_TEXTURE2 = 33986, GL_TEXTURE3 = 33987, GL_TEXTURE4 = 33988, GL_TEXTURE5 = 33989;
    public static final int GL_TEXTURE6 = 33990, GL_TEXTURE7 = 33991, GL_TEXTURE8 = 33992, GL_TEXTURE9 = 33993;
    public static final int GL_TEXTURE10 = 33994, GL_TEXTURE11 = 33995, GL_TEXTURE12 = 33996, GL_TEXTURE13 = 33997;
    public static final int GL_TEXTURE14 = 33998, GL_TEXTURE15 = 33999, GL_TEXTURE16 = 34000, GL_TEXTURE17 = 34001;
    public static final int GL_TEXTURE18 = 34002, GL_TEXTURE19 = 34003, GL_TEXTURE20 = 34004, GL_TEXTURE21 = 34005;
    public static final int GL_TEXTURE22 = 34006, GL_TEXTURE23 = 34007, GL_TEXTURE24 = 34008, GL_TEXTURE25 = 34009;
    public static final int GL_TEXTURE26 = 34010, GL_TEXTURE27 = 34011, GL_TEXTURE28 = 34012, GL_TEXTURE29 = 34013;
    public static final int GL_TEXTURE30 = 34014, GL_TEXTURE31 = 34015, GL_CLIENT_ACTIVE_TEXTURE = 34017, GL_MAX_TEXTURE_UNITS = 34018;
    public static final int GL_NORMAL_MAP = 34065, GL_REFLECTION_MAP = 34066, GL_TEXTURE_CUBE_MAP = 34067, GL_TEXTURE_BINDING_CUBE_MAP = 34068;
    public static final int GL_TEXTURE_CUBE_MAP_POSITIVE_X = 34069, GL_TEXTURE_CUBE_MAP_NEGATIVE_X = 34070, GL_TEXTURE_CUBE_MAP_POSITIVE_Y = 34071, GL_TEXTURE_CUBE_MAP_NEGATIVE_Y = 34072;
    public static final int GL_TEXTURE_CUBE_MAP_POSITIVE_Z = 34073, GL_TEXTURE_CUBE_MAP_NEGATIVE_Z = 34074, GL_PROXY_TEXTURE_CUBE_MAP = 34075, GL_MAX_CUBE_MAP_TEXTURE_SIZE = 34076;
    public static final int GL_COMPRESSED_ALPHA = 34025, GL_COMPRESSED_LUMINANCE = 34026, GL_COMPRESSED_LUMINANCE_ALPHA = 34027, GL_COMPRESSED_INTENSITY = 34028;
    public static final int GL_COMPRESSED_RGB = 34029, GL_COMPRESSED_RGBA = 34030, GL_TEXTURE_COMPRESSION_HINT = 34031, GL_TEXTURE_COMPRESSED_IMAGE_SIZE = 34464;
    public static final int GL_TEXTURE_COMPRESSED = 34465, GL_NUM_COMPRESSED_TEXTURE_FORMATS = 34466, GL_COMPRESSED_TEXTURE_FORMATS = 34467, GL_MULTISAMPLE = 32925;
    public static final int GL_SAMPLE_ALPHA_TO_COVERAGE = 32926, GL_SAMPLE_ALPHA_TO_ONE = 32927, GL_SAMPLE_COVERAGE = 32928, GL_SAMPLE_BUFFERS = 32936;
    public static final int GL_SAMPLES = 32937, GL_SAMPLE_COVERAGE_VALUE = 32938, GL_SAMPLE_COVERAGE_INVERT = 32939, GL_MULTISAMPLE_BIT = 536870912;
    public static final int GL_TRANSPOSE_MODELVIEW_MATRIX = 34019, GL_TRANSPOSE_PROJECTION_MATRIX = 34020, GL_TRANSPOSE_TEXTURE_MATRIX = 34021, GL_TRANSPOSE_COLOR_MATRIX = 34022;
    public static final int GL_COMBINE = 34160, GL_COMBINE_RGB = 34161, GL_COMBINE_ALPHA = 34162, GL_SOURCE0_RGB = 34176;
    public static final int GL_SOURCE1_RGB = 34177, GL_SOURCE2_RGB = 34178, GL_SOURCE0_ALPHA = 34184, GL_SOURCE1_ALPHA = 34185;
    public static final int GL_SOURCE2_ALPHA = 34186, GL_OPERAND0_RGB = 34192, GL_OPERAND1_RGB = 34193, GL_OPERAND2_RGB = 34194;
    public static final int GL_OPERAND0_ALPHA = 34200, GL_OPERAND1_ALPHA = 34201, GL_OPERAND2_ALPHA = 34202, GL_RGB_SCALE = 34163;
    public static final int GL_ADD_SIGNED = 34164, GL_INTERPOLATE = 34165, GL_SUBTRACT = 34023, GL_CONSTANT = 34166;
    public static final int GL_PRIMARY_COLOR = 34167, GL_PREVIOUS = 34168, GL_DOT3_RGB = 34478, GL_DOT3_RGBA = 34479;
    public static final int GL_CLAMP_TO_BORDER = 33069;
    public static void glClientActiveTexture(int unit) { }
    public static void glMultiTexCoord1f(int unit, float u) { glMultiTexCoord4f(unit, u, 0, 0, 1); }
    public static void glMultiTexCoord1d(int unit, double u) { glMultiTexCoord4f(unit, (float) u, 0, 0, 1); }
    public static void glMultiTexCoord2d(int unit, double u, double v) { glMultiTexCoord4f(unit, (float) u, (float) v, 0, 1); }
    public static void glMultiTexCoord3f(int unit, float u, float v, float r) { glMultiTexCoord4f(unit, u, v, r, 1); }
    public static void glMultiTexCoord3d(int unit, double u, double v, double r) { glMultiTexCoord4f(unit, (float) u, (float) v, (float) r, 1); }
    public static void glMultiTexCoord4d(int unit, double u, double v, double r, double q) { glMultiTexCoord4f(unit, (float) u, (float) v, (float) r, (float) q); }
    public static void glSampleCoverage(float value, boolean invert) { }
}
