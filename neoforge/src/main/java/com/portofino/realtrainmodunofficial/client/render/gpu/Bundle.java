package com.portofino.realtrainmodunofficial.client.render.gpu;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.Arrays;

/** いつも一緒に描くピースの並び。位置は基準の行列から */
public final class Bundle {
    /** 1 つにつき行列 3 行 */
    static final int ROWS = 12;
    Geometry.Pieces[] pieces = new Geometry.Pieces[8];
    Surface[] surfaces = new Surface[8];
    float[] rows = new float[8 * ROWS];
    /** r g b a と、詰めた rgb */
    float[] colors = new float[8 * 4], packed = new float[8];
    /** 負なら周りの明るさ */
    int[] lights = new int[8];
    /** 中心と半径 */
    float[] spheres = new float[8 * 4];
    /** 前と同じ行列・色・明るさ */
    boolean[] repeats = new boolean[8];
    final Vector4f bounds = new Vector4f();
    Box box = Box.EMPTY;
    int size;

    public void clear() {
        if (size > 0) {
            Arrays.fill(pieces, 0, size, null);
            Arrays.fill(surfaces, 0, size, null);
        }
        size = 0;
        box = Box.EMPTY;
    }

    public boolean empty() { return size == 0; }

    public void add(Geometry.Pieces piece, Surface surface, Matrix4f m, int light, float red, float green, float blue, float alpha) {
        if (piece.empty() || DrawQueue.hidden(DrawQueue.channel(alpha), surface.test())) return;
        if (size == pieces.length) grow();
        int i = size++, r = i * ROWS, c = i * 4;
        pieces[i] = piece;
        surfaces[i] = surface;
        rows[r] = m.m00(); rows[r + 1] = m.m10(); rows[r + 2] = m.m20(); rows[r + 3] = m.m30();
        rows[r + 4] = m.m01(); rows[r + 5] = m.m11(); rows[r + 6] = m.m21(); rows[r + 7] = m.m31();
        rows[r + 8] = m.m02(); rows[r + 9] = m.m12(); rows[r + 10] = m.m22(); rows[r + 11] = m.m32();
        colors[c] = red; colors[c + 1] = green; colors[c + 2] = blue; colors[c + 3] = alpha;
        packed[i] = DrawQueue.pack(red, green, blue);
        lights[i] = light;
        repeats[i] = i > 0 && light == lights[i - 1] && Arrays.equals(rows, r - ROWS, r, rows, r, r + ROWS)
            && Arrays.equals(colors, c - 4, c, colors, c, c + 4);
        Vector4f own = piece.bounds;
        var at = m.transformPosition(own.x, own.y, own.z, new Vector3f());
        float radius = own.w * DrawQueue.stretch(m);
        spheres[c] = at.x; spheres[c + 1] = at.y; spheres[c + 2] = at.z; spheres[c + 3] = radius;
        var sphere = new Vector4f(at, radius);
        box = box.join(piece.box.transform(m));
        if (i == 0) bounds.set(sphere);
        else Geometry.join(bounds, sphere);
    }

    private void grow() {
        int next = size * 2;
        pieces = Arrays.copyOf(pieces, next);
        surfaces = Arrays.copyOf(surfaces, next);
        rows = Arrays.copyOf(rows, next * ROWS);
        colors = Arrays.copyOf(colors, next * 4);
        packed = Arrays.copyOf(packed, next);
        lights = Arrays.copyOf(lights, next);
        spheres = Arrays.copyOf(spheres, next * 4);
        repeats = Arrays.copyOf(repeats, next);
    }
}
