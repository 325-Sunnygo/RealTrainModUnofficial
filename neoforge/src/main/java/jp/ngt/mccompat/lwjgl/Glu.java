package jp.ngt.mccompat.lwjgl;

import jp.ngt.ngtlib.renderer.BufferUtilsCompat;
import jp.ngt.ngtlib.renderer.GL11Facade;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

/** LWJGL 2 の GLU と Project */
@SuppressWarnings("unused")
public final class Glu {
    public static final int GLU_TESS_BEGIN = 100100, GLU_TESS_VERTEX = 100101, GLU_TESS_END = 100102, GLU_TESS_ERROR = 100103, GLU_TESS_EDGE_FLAG = 100104,
        GLU_TESS_COMBINE = 100105, GLU_TESS_BEGIN_DATA = 100106, GLU_TESS_VERTEX_DATA = 100107, GLU_TESS_END_DATA = 100108, GLU_TESS_ERROR_DATA = 100109,
        GLU_TESS_EDGE_FLAG_DATA = 100110, GLU_TESS_COMBINE_DATA = 100111, GLU_TESS_WINDING_ODD = 100130, GLU_TESS_WINDING_NONZERO = 100131,
        GLU_TESS_WINDING_POSITIVE = 100132, GLU_TESS_WINDING_NEGATIVE = 100133, GLU_TESS_WINDING_ABS_GEQ_TWO = 100134, GLU_TESS_WINDING_RULE = 100140,
        GLU_TESS_BOUNDARY_ONLY = 100141, GLU_TESS_TOLERANCE = 100142;

    private Glu() {
    }

    public static GluTess gluNewTess() { return new GluTess(); }

    private static void multiply(Matrix4f matrix) { GL11Facade.glMultMatrix(matrix.get(BufferUtilsCompat.createFloatBuffer(16))); }

    public static void gluPerspective(float fov, float aspect, float near, float far) {
        multiply(new Matrix4f().setPerspective((float) Math.toRadians(fov), aspect, near, far));
    }

    public static void gluLookAt(float x, float y, float z, float toX, float toY, float toZ, float upX, float upY, float upZ) {
        multiply(new Matrix4f().setLookAt(x, y, z, toX, toY, toZ, upX, upY, upZ));
    }

    public static void gluOrtho2D(float left, float right, float bottom, float top) { GL11Facade.glOrtho(left, right, bottom, top, -1.0D, 1.0D); }

    public static void gluPickMatrix(float x, float y, float width, float height, IntBuffer viewport) {
        if (width <= 0.0F || height <= 0.0F) return;
        int at = viewport.position();
        multiply(new Matrix4f().translate((viewport.get(at + 2) - 2.0F * (x - viewport.get(at))) / width, (viewport.get(at + 3) - 2.0F * (y - viewport.get(at + 1))) / height, 0.0F)
            .scale(viewport.get(at + 2) / width, viewport.get(at + 3) / height, 1.0F));
    }

    public static boolean gluProject(float x, float y, float z, FloatBuffer model, FloatBuffer projection, IntBuffer viewport, FloatBuffer out) {
        return store(matrix(model, projection).project(x, y, z, viewport(viewport), new Vector3f()), out);
    }

    public static boolean gluUnProject(float x, float y, float z, FloatBuffer model, FloatBuffer projection, IntBuffer viewport, FloatBuffer out) {
        Matrix4f matrix = matrix(model, projection);
        return matrix.determinant() != 0.0F && store(matrix.unproject(x, y, z, viewport(viewport), new Vector3f()), out);
    }

    private static Matrix4f matrix(FloatBuffer model, FloatBuffer projection) { return new Matrix4f(projection.duplicate()).mul(new Matrix4f(model.duplicate())); }

    private static int[] viewport(IntBuffer buffer) {
        int[] out = new int[4];
        buffer.duplicate().get(out);
        return out;
    }

    private static boolean store(Vector3f value, FloatBuffer out) {
        int at = out.position();
        out.put(at, value.x).put(at + 1, value.y).put(at + 2, value.z);
        return value.isFinite();
    }

    /** GLU_VERSION か GLU_EXTENSIONS */
    public static String gluGetString(int name) { return name == 100800 ? "1.3" : name == 100801 ? "" : null; }

    public static boolean gluCheckExtension(String name, String extensions) { return java.util.List.of(extensions.split(" ")).contains(name); }

    /** 縮小画像は使わない */
    public static int gluBuild2DMipmaps(int target, int components, int width, int height, int format, int type, java.nio.ByteBuffer data) {
        GL11Facade.glTexImage2D(target, 0, components, width, height, 0, format, type, data);
        return 0;
    }

    public static String gluErrorString(int code) {
        return switch (code) {
            case 0 -> "No error";
            case 1280 -> "Invalid enum";
            case 1281 -> "Invalid value";
            case 1282 -> "Invalid operation";
            case 1283 -> "Stack overflow";
            case 1284 -> "Stack underflow";
            case 1285 -> "Out of memory";
            default -> "Unknown error " + code;
        };
    }
}
