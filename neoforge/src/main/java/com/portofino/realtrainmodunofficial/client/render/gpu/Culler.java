package com.portofino.realtrainmodunofficial.client.render.gpu;

import org.joml.Matrix4f;

/** 1 つの物の塊のうち、画面の外と裏向きを外す。モデルの座標で調べる */
final class Culler {
    /** 画面の端の余裕 (影パックの揺らしなど) */
    private static final float EDGE = 1.005F;
    private final Matrix4f clip = new Matrix4f();
    private final float[] planes = new float[24];
    /** モデルから見た目の位置 */
    private float eyeX, eyeY, eyeZ;
    /** 表の向き。0 なら向きでは外さない */
    private float facing;

    /** rows: モデルの行列 3 行 */
    void place(Matrix4f viewProjection, float[] rows, int at, int cullFace) {
        clip.set(rows[at], rows[at + 4], rows[at + 8], 0, rows[at + 1], rows[at + 5], rows[at + 9], 0,
            rows[at + 2], rows[at + 6], rows[at + 10], 0, rows[at + 3], rows[at + 7], rows[at + 11], 1).mulLocal(viewProjection);
        Matrix4f m = clip;
        for (int side = 0; side < 6; side++) {
            float sign = (side & 1) == 0 ? 1 : -1, edge = side < 4 ? EDGE : 1;
            int p = side * 4;
            planes[p] = m.m03() * edge + sign * row(m.m00(), m.m01(), m.m02(), side);
            planes[p + 1] = m.m13() * edge + sign * row(m.m10(), m.m11(), m.m12(), side);
            planes[p + 2] = m.m23() * edge + sign * row(m.m20(), m.m21(), m.m22(), side);
            planes[p + 3] = m.m33() * edge + sign * row(m.m30(), m.m31(), m.m32(), side);
        }
        facing = 0;
        if (cullFace == Surface.NO_CULL) return;
        // 画面の x y w が全部 0 になる点が目。平行投影には無い
        float ax = m.m00(), ay = m.m10(), az = m.m20(), bx = m.m01(), by = m.m11(), bz = m.m21(), cx = m.m03(), cy = m.m13(), cz = m.m23();
        float ux = by * cz - bz * cy, uy = bz * cx - bx * cz, uz = bx * cy - by * cx;
        float determinant = ax * ux + ay * uy + az * uz;
        float size = (float) Math.sqrt((ax * ax + ay * ay + az * az) * (bx * bx + by * by + bz * bz) * (cx * cx + cy * cy + cz * cz));
        if (!(Math.abs(determinant) > size * 1e-3F)) return;
        float vx = cy * az - cz * ay, vy = cz * ax - cx * az, vz = cx * ay - cy * ax;
        float wx = ay * bz - az * by, wy = az * bx - ax * bz, wz = ax * by - ay * bx;
        float x = -m.m30() / determinant, y = -m.m31() / determinant, w = -m.m33() / determinant;
        eyeX = ux * x + vx * y + wx * w;
        eyeY = uy * x + vy * y + wy * w;
        eyeZ = uz * x + vz * y + wz * w;
        facing = determinant < 0 == (cullFace == Surface.BACK) ? 1 : -1;
    }

    private static float row(float x, float y, float z, int side) { return side < 2 ? x : side < 4 ? y : z; }

    /** 1 画素も出ないと言い切れるか */
    boolean hidden(float[] bounds, int o) {
        float x = bounds[o], y = bounds[o + 1], z = bounds[o + 2], hx = bounds[o + 3], hy = bounds[o + 4], hz = bounds[o + 5];
        float[] p = planes;
        for (int i = 0; i < 24; i += 4) {
            float reach = Math.abs(p[i]) * hx + Math.abs(p[i + 1]) * hy + Math.abs(p[i + 2]) * hz;
            if (p[i] * x + p[i + 1] * y + p[i + 2] * z + p[i + 3] < -reach * 1.001F - .001F) return true;
        }
        // 表が逆の物は、面の反対側の端を覚えていないので外さない
        float cos = bounds[o + 11];
        if (facing <= 0 || cos <= 0) return false;
        float front = bounds[o + 9] - (bounds[o + 6] * eyeX + bounds[o + 7] * eyeY + bounds[o + 8] * eyeZ);
        if (front <= 0) return false;
        float dx = x - eyeX, dy = y - eyeY, dz = z - eyeZ;
        float far = (float) Math.sqrt(dx * dx + dy * dy + dz * dz) + (float) Math.sqrt(hx * hx + hy * hy + hz * hz);
        return front * cos - far * (bounds[o + 10] + 1e-4F) > .01F;
    }
}
