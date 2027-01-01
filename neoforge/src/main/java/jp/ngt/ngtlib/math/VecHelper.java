package jp.ngt.ngtlib.math;

/** 軸まわりの回転 (度) */
public class VecHelper {
    public static float[] rotateAroundX(float x, float y, float z, float rotation) {
        float cos = cos(rotation), sin = sin(rotation);
        return new float[]{x, y * cos + z * sin, z * cos - y * sin};
    }

    public static float[] rotateAroundY(float x, float y, float z, float rotation) {
        float cos = cos(rotation), sin = sin(rotation);
        return new float[]{x * cos + z * sin, y, z * cos - x * sin};
    }

    public static float[] rotateAroundZ(float x, float y, float z, float rotation) {
        float cos = cos(rotation), sin = sin(rotation);
        return new float[]{x * cos + y * sin, y * cos - x * sin, z};
    }

    private static float cos(float rotation) {
        return net.minecraft.util.Mth.cos(NGTMath.toRadians(rotation));
    }

    private static float sin(float rotation) {
        return net.minecraft.util.Mth.sin(NGTMath.toRadians(rotation));
    }
}
