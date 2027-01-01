package com.portofino.realtrainmodunofficial.client.render.gpu;

import org.joml.Matrix4f;

/** 中心と半分の幅。幅が負なら空 */
record Box(float x, float y, float z, float halfX, float halfY, float halfZ) {
    static final Box EMPTY = new Box(0, 0, 0, -1, -1, -1);

    static Box between(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
        return new Box((minX + maxX) * .5F, (minY + maxY) * .5F, (minZ + maxZ) * .5F,
            (maxX - minX) * .5F, (maxY - minY) * .5F, (maxZ - minZ) * .5F);
    }

    boolean empty() { return halfX < 0; }

    Box join(Box o) {
        if (empty()) return o;
        if (o.empty()) return this;
        return between(Math.min(x - halfX, o.x - o.halfX), Math.min(y - halfY, o.y - o.halfY), Math.min(z - halfZ, o.z - o.halfZ),
            Math.max(x + halfX, o.x + o.halfX), Math.max(y + halfY, o.y + o.halfY), Math.max(z + halfZ, o.z + o.halfZ));
    }

    /** 変換した物を囲む箱 */
    Box transform(Matrix4f m) {
        if (empty()) return this;
        return new Box(m.m00() * x + m.m10() * y + m.m20() * z + m.m30(), m.m01() * x + m.m11() * y + m.m21() * z + m.m31(),
            m.m02() * x + m.m12() * y + m.m22() * z + m.m32(),
            Math.abs(m.m00()) * halfX + Math.abs(m.m10()) * halfY + Math.abs(m.m20()) * halfZ,
            Math.abs(m.m01()) * halfX + Math.abs(m.m11()) * halfY + Math.abs(m.m21()) * halfZ,
            Math.abs(m.m02()) * halfX + Math.abs(m.m12()) * halfY + Math.abs(m.m22()) * halfZ);
    }
}
