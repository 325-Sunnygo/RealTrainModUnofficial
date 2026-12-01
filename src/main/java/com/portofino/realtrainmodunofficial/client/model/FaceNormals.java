package com.portofino.realtrainmodunofficial.client.model;

import org.joml.Vector3f;

/** normal model */
public final class FaceNormals {

    private FaceNormals() {
    }

    /** outer 0 (0, 1, 0) */
    public static boolean normalize(Vector3f n) {
        float max = Math.max(Math.abs(n.x), Math.max(Math.abs(n.y), Math.abs(n.z)));
        if (!(max > 0.0F) || !Float.isFinite(max)) {
            n.set(0.0F, 1.0F, 0.0F);
            return false;
        }
        // 1 return
        float x = n.x / max;
        float y = n.y / max;
        float z = n.z / max;
        float length = (float) Math.sqrt((double) x * x + (double) y * y + (double) z * z);
        if (!(length > 0.0F) || !Float.isFinite(length)) {
            n.set(0.0F, 1.0F, 0.0F);
            return false;
        }
        n.set(x / length, y / length, z / length);
        return true;
    }

    /** 3 from normal (right : (p1-p0) × (p2-p0)) */
    public static Vector3f of(float x0, float y0, float z0,
                              float x1, float y1, float z1,
                              float x2, float y2, float z2) {
        float ax = x1 - x0, ay = y1 - y0, az = z1 - z0;
        float bx = x2 - x0, by = y2 - y0, bz = z2 - z0;
        Vector3f n = new Vector3f(ay * bz - az * by, az * bx - ax * bz, ax * by - ay * bx);
        normalize(n);
        return n;
    }
}
