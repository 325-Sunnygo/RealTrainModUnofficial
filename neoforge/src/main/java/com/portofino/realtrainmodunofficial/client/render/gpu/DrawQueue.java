package com.portofino.realtrainmodunofficial.client.render.gpu;

import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

/** 1 フェーズ分の描画をためて、少ない命令にまとめる */
public final class DrawQueue {
    private static final int INSTANCE_FLOATS = 16, PACK_INSTANCE_FLOATS = 20;
    private static final int LAST_LAYER = 15;
    /** ピースごとの表を作る上限 */
    private static final int TABLE_LIMIT = 1 << 16;
    private static int phases;
    private final Engine engine;
    /** 影パックで描く */
    boolean pack;
    int instanceFloats = INSTANCE_FLOATS;
    private float entity, block, item;
    /** カメラ基準 */
    final Matrix4f view = new Matrix4f(), viewProjection = new Matrix4f();
    private final Matrix4f inverse = new Matrix4f(), work = new Matrix4f();
    private final Culler culler = new Culler();
    private final FrustumIntersection frustum = new FrustumIntersection();
    private final Vector3f center = new Vector3f();

    float[] instances = new float[PACK_INSTANCE_FLOATS * 1024];
    int instanceCount;
    int[] table = new int[4096];
    int tableSize;
    /** 並べた結果 */
    final ArrayList<Draw> draws = new ArrayList<>();
    final ArrayList<Stream> streams = new ArrayList<>();
    int streamed;
    private final ArrayList<Batch> solid = new ArrayList<>(), ordered = new ArrayList<>(), streaming = new ArrayList<>(),
        batches = new ArrayList<>();
    private final ArrayList<Draw> pool = new ArrayList<>();
    private final ArrayList<Surface> shared = new ArrayList<>();
    private int batched, phase, layer;
    /** 全部を渡された順に描く */
    private boolean inOrder;
    /** この位置より前には入れない */
    private int cursor;
    /** カメラの行列のままの頂点 */
    private int still;
    private Lamps lamps;
    /** 描いた範囲の記録先。無ければ null */
    private Extent extent;
    int submitted, culled;

    DrawQueue(Engine engine) { this.engine = engine; }

    public void begin(Matrix4fc modelView, Matrix4fc projection, boolean shaderPack, boolean ordered) {
        clear();
        // 前のフレームで外し忘れた物
        ScriptShader.activate(null);
        inOrder = ordered;
        pack = shaderPack;
        instanceFloats = shaderPack ? PACK_INSTANCE_FLOATS : INSTANCE_FLOATS;
        view.set(modelView);
        inverse.set(view).invert();
        viewProjection.set(projection).mul(view);
        frustum.set(viewProjection);
    }

    void clear() {
        phase = ++phases;
        instanceCount = tableSize = streamed = batched = 0;
        submitted = culled = layer = cursor = 0;
        still = -1;
        solid.clear();
        ordered.clear();
        streaming.clear();
        draws.clear();
        shared.clear();
        lamps = null;
        extent = null;
        inOrder = false;
    }

    boolean empty() { return solid.isEmpty() && ordered.isEmpty(); }

    /** ここから別の物。前の物との重なり順は決まっていない (本家も読み込み順) */
    public void next() { cursor = 0; }

    /** 重なる面の順番 (車体 → 灯 → 表示) */
    public int layer(int value) {
        int previous = layer;
        layer = Math.clamp(value, 0, LAST_LAYER);
        return previous;
    }

    public int layer() { return layer; }

    /** 前の値を返す */
    public boolean inOrder(boolean value) {
        boolean previous = inOrder;
        inOrder = value;
        return previous;
    }

    /** 描いた範囲をここに足す。前の値を返す */
    public Extent measure(Extent value) {
        Extent previous = extent;
        extent = value;
        return previous;
    }

    /** エンジンの外で描いた */
    public void unmeasured() {
        if (extent != null) extent.unknown();
    }

    /** カメラ基準の箱が画面に入るか */
    public boolean sees(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
        return frustum.testAab(minX, minY, minZ, maxX, maxY, maxZ);
    }

    /** 無ければ null */
    public void lamps(Lamps value) { lamps = value; }

    /** カメラ基準の位置 */
    public Vector3f place(Matrix4fc modelView, Matrix4fc pose, float x, float y, float z) {
        return place(modelView, pose).transformPosition(x, y, z, new Vector3f());
    }

    /** 影パックへ伝える ID */
    public void identity(int entity, int block, int item) {
        if (this.entity != entity || this.block != block || this.item != item) still = -1;
        this.entity = entity;
        this.block = block;
        this.item = item;
    }

    private Matrix4f place(Matrix4fc modelView, Matrix4fc pose) {
        // ほとんどはカメラの行列のまま
        if (view.equals(modelView)) return work.set(pose);
        return work.set(inverse).mul(modelView).mul(pose);
    }

    /** 同じ行列で描くピースの組 */
    public void submit(Geometry.Pieces pieces, Surface surface, Matrix4fc modelView, Matrix4fc pose,
                       int light, float red, float green, float blue, float alpha) {
        int a = channel(alpha);
        if (pieces.empty() || hidden(a, surface.test())) return;
        Matrix4f transform = place(modelView, pose);
        submitted++;
        if (extent != null) extent.add(transform, pieces.box);
        Vector4f bounds = pieces.bounds;
        transform.transformPosition(bounds.x, bounds.y, bounds.z, center);
        if (!frustum.testSphere(center, bounds.w * stretch(transform))) {
            culled++;
            return;
        }
        float[] out = room();
        int at = instanceCount * instanceFloats;
        out[at] = transform.m00(); out[at + 1] = transform.m10(); out[at + 2] = transform.m20(); out[at + 3] = transform.m30();
        out[at + 4] = transform.m01(); out[at + 5] = transform.m11(); out[at + 6] = transform.m21(); out[at + 7] = transform.m31();
        out[at + 8] = transform.m02(); out[at + 9] = transform.m12(); out[at + 10] = transform.m22(); out[at + 11] = transform.m32();
        batch(pieces, surface, a == 255).add(instance(at, pack(red, green, blue), a, light));
    }

    /** 並びをまとめて。ambient: 明るさを決めていない物の明るさ。tint: 全体に掛ける色 */
    public void submit(Bundle bundle, Matrix4fc modelView, Matrix4fc pose, int ambient, float[] tint) {
        Matrix4f m = place(modelView, pose);
        submitted += bundle.size;
        if (extent != null) extent.add(m, bundle.box);
        float stretch = stretch(m);
        Vector4f bounds = bundle.bounds;
        m.transformPosition(bounds.x, bounds.y, bounds.z, center);
        int inside = frustum.intersectSphere(center, bounds.w * stretch);
        if (inside != FrustumIntersection.INSIDE && inside != FrustumIntersection.INTERSECT) {
            culled += bundle.size;
            return;
        }
        boolean plain = tint[0] == 1 && tint[1] == 1 && tint[2] == 1 && tint[3] == 1;
        float[] rows = bundle.rows, colors = bundle.colors, spheres = bundle.spheres;
        float xx = m.m00(), xy = m.m10(), xz = m.m20(), xw = m.m30();
        float yx = m.m01(), yy = m.m11(), yz = m.m21(), yw = m.m31();
        float zx = m.m02(), zy = m.m12(), zz = m.m22(), zw = m.m32();
        int previous = -1;
        for (int i = 0; i < bundle.size; i++) {
            int c = i * 4;
            if (!bundle.repeats[i]) previous = -1;
            Surface surface = bundle.surfaces[i];
            int a = channel(plain ? colors[c + 3] : colors[c + 3] * tint[3]);
            if (!plain && hidden(a, surface.test())) continue;
            if (inside == FrustumIntersection.INTERSECT) {
                float x = spheres[c], y = spheres[c + 1], z = spheres[c + 2];
                if (!frustum.testSphere(xx * x + xy * y + xz * z + xw, yx * x + yy * y + yz * z + yw, zx * x + zy * y + zz * z + zw,
                        spheres[c + 3] * stretch)) {
                    culled++;
                    continue;
                }
            }
            if (previous < 0) {
                float[] out = room();
                int at = instanceCount * instanceFloats;
                for (int column = 0; column < 4; column++) {
                    float p = rows[i * Bundle.ROWS + column], q = rows[i * Bundle.ROWS + 4 + column], r = rows[i * Bundle.ROWS + 8 + column];
                    out[at + column] = xx * p + xy * q + xz * r;
                    out[at + 4 + column] = yx * p + yy * q + yz * r;
                    out[at + 8 + column] = zx * p + zy * q + zz * r;
                }
                out[at + 3] += xw;
                out[at + 7] += yw;
                out[at + 11] += zw;
                int light = bundle.lights[i];
                previous = instance(at, plain ? bundle.packed[i] : pack(colors[c] * tint[0], colors[c + 1] * tint[1], colors[c + 2] * tint[2]),
                    a, light < 0 ? ambient : light);
            }
            batch(bundle.pieces[i], surface, a == 255).add(previous);
        }
    }

    /** カメラの行列のままか */
    public boolean upright(Matrix4fc modelView) { return view.equals(modelView); }

    /** カメラ基準の頂点 */
    public Stream stream(Surface surface, Matrix4fc modelView) {
        int instance;
        if (view.equals(modelView)) {
            if (still < 0) still = instance(work.identity());
            instance = still;
        } else {
            instance = instance(work.set(inverse).mul(modelView));
        }
        Lamps lamps = lamps(surface);
        ScriptShader.Use shader = ScriptShader.current();
        boolean keep = inOrder || surface.ordered();
        for (Batch known : streaming) {
            if (known.instances[0] != instance || keep != known.position >= 0 || !known.matches(surface, layer, lamps, shader)) continue;
            if (keep) {
                if (known.position < cursor) continue;
                cursor = known.position;
            }
            return known.stream;
        }
        Batch batch = open(surface, lamps, shader, keep);
        batch.add(instance);
        streaming.add(batch);
        if (streamed == streams.size()) streams.add(new Stream());
        batch.stream = streams.get(streamed++);
        batch.stream.begin(surface.sorted());
        batch.key = (long) layer << 56 | 3L << 54 | streamed;
        return batch.stream;
    }

    /** 同じ設定の組。順番を守る物は、前の物より後ろにある時だけ足す */
    private Batch batch(Geometry.Pieces pieces, Surface surface, boolean full) {
        boolean keep = inOrder || surface.ordered(), image = full || !surface.test().classifies();
        Lamps lamps = lamps(surface);
        ScriptShader.Use shader = ScriptShader.current();
        if (pieces.phase != phase) {
            pieces.phase = phase;
            pieces.batch = null;
        }
        Batch found = null;
        for (Batch known = pieces.batch; known != null; known = known.next) {
            if (known.image != image || !known.matches(surface, layer, lamps, shader)) continue;
            if (!keep) {
                if (known.position < 0) return known;
            } else if (known.position >= cursor && (found == null || known.position < found.position)) {
                found = known;
            }
        }
        if (found == null) {
            found = open(surface, lamps, shader, keep);
            found.pieces = pieces;
            found.image = image;
            found.next = pieces.batch;
            pieces.batch = found;
            if (!keep) found.key = key(pieces, surface);
        } else {
            cursor = found.position;
        }
        return found;
    }

    private Batch open(Surface surface, Lamps lamps, ScriptShader.Use shader, boolean keep) {
        if (batched == batches.size()) batches.add(new Batch());
        Batch batch = batches.get(batched++);
        batch.surface = surface;
        batch.lamps = lamps;
        batch.shader = shader;
        batch.layer = layer;
        batch.pieces = null;
        batch.stream = null;
        batch.next = null;
        batch.count = 0;
        batch.position = keep ? cursor = ordered.size() : -1;
        (keep ? ordered : solid).add(batch);
        return batch;
    }

    /** 影パックでは材質の切り替えを減らす */
    private long key(Geometry.Pieces pieces, Surface surface) {
        Geometry geometry = pieces.geometry;
        long front = (long) layer << 56;
        if (geometry.firstPiece != 0) {
            int order = 0;
            while (order < shared.size() && shared.get(order) != surface) order++;
            if (order == shared.size()) shared.add(surface);
            return front | 1L << 54 | order;
        }
        if (!pack) return front | (long) (geometry.id & 0xFFFFFF) << 16 | pieces.from & 0xFFFF;
        long type = System.identityHashCode(surface.type()) & 0x7FFFFF;
        return front | (long) (pieces.from & 0x7FFF) << 39 | type << 16 | geometry.id & 0xFFFF;
    }

    /** 光が当たる物だけ */
    private Lamps lamps(Surface surface) { return lamps != null && lamps.affects(surface) ? lamps : null; }

    /** 頂点の α だけで全部消える */
    static boolean hidden(int alpha, AlphaTest test) {
        return test == AlphaTest.OPAQUE ? alpha < 255 : test == AlphaTest.CUTOUT && alpha <= 25;
    }

    static int channel(float value) { return Math.clamp(Math.round(value * 255F), 0, 255); }
    static float pack(float red, float green, float blue) { return channel(red) + channel(green) * 256F + channel(blue) * 65536F; }

    /** 拡大や歪みで半径が伸びる割合 */
    static float stretch(Matrix4f m) {
        float x = Math.abs(m.m00()) + Math.abs(m.m10()) + Math.abs(m.m20());
        float y = Math.abs(m.m01()) + Math.abs(m.m11()) + Math.abs(m.m21());
        float z = Math.abs(m.m02()) + Math.abs(m.m12()) + Math.abs(m.m22());
        float column = Math.max(Math.abs(m.m00()) + Math.abs(m.m01()) + Math.abs(m.m02()),
            Math.max(Math.abs(m.m10()) + Math.abs(m.m11()) + Math.abs(m.m12()), Math.abs(m.m20()) + Math.abs(m.m21()) + Math.abs(m.m22())));
        return (float) Math.sqrt(Math.max(x, Math.max(y, z)) * column);
    }

    private float[] room() {
        if ((instanceCount + 1) * instanceFloats > instances.length) instances = Arrays.copyOf(instances, instances.length * 2);
        return instances;
    }

    private int instance(Matrix4f m) {
        float[] out = room();
        int at = instanceCount * instanceFloats;
        out[at] = m.m00(); out[at + 1] = m.m10(); out[at + 2] = m.m20(); out[at + 3] = m.m30();
        out[at + 4] = m.m01(); out[at + 5] = m.m11(); out[at + 6] = m.m21(); out[at + 7] = m.m31();
        out[at + 8] = m.m02(); out[at + 9] = m.m12(); out[at + 10] = m.m22(); out[at + 11] = m.m32();
        return instance(at, pack(1, 1, 1), 255, 0);
    }

    /** 行列の後ろを書く。続けて同じ物なら前の番号 */
    private int instance(int at, float color, int alpha, int light) {
        float[] out = instances;
        out[at + 12] = color;
        out[at + 13] = alpha;
        out[at + 14] = light & 0xFFFF;
        out[at + 15] = light >>> 16;
        if (pack) {
            out[at + 16] = entity;
            out[at + 17] = block;
            out[at + 18] = item;
            out[at + 19] = 0;
        }
        return instanceCount > 0 && repeats(out, at, instanceFloats) ? instanceCount - 1 : instanceCount++;
    }

    /** 1 つ前と同じか。違いやすい位置から見る */
    private static boolean repeats(float[] rows, int at, int size) {
        int before = at - size;
        if (rows[at + 3] != rows[before + 3] || rows[at + 7] != rows[before + 7] || rows[at + 11] != rows[before + 11]) return false;
        for (int i = 0; i < size; i++) if (rows[at + i] != rows[before + i]) return false;
        return true;
    }

    /** 溜めた物を描く単位にまとめ、表を作る */
    void layout() {
        solid.sort(Comparator.comparingLong(batch -> batch.key));
        layout(solid);
        layout(ordered);
    }

    private void layout(ArrayList<Batch> list) {
        for (Batch batch : list) engine.prepare(batch);
        int slots = engine.slots();
        for (int i = 0; i < list.size(); ) {
            Batch head = list.get(i++);
            Batch second = i < list.size() ? list.get(i) : null;
            if (head.stream != null) {
                whole(head, Draw.STREAM);
                continue;
            }
            boolean shared = head.pieces.geometry.firstPiece != 0;
            int first = shared ? 0 : head.pieces.from, width = shared ? slots : head.pieces.to - first;
            if (head.count > 1 && culls(head)) {
                // 大きい物は 1 つずつ、写る所だけ
                for (int copy = 0; copy < head.count; copy++) {
                    int table = tables(1);
                    this.table[table] = head.instances[copy] + 1;
                    add(draw(head, Draw.WHOLE, table, 1, 1), head, copy);
                }
                continue;
            }
            if (second == null || !head.joins(second) || head.count > 1 && (shared || (long) head.count * width > TABLE_LIMIT)) {
                add(whole(head, Draw.WHOLE), head, 0);
                continue;
            }
            int table = tables(head.count * width);
            Draw draw = draw(head, Draw.PIECES, table - first, width, head.count);
            place(head, draw);
            add(draw, head, 0);
            for (; i < list.size() && head.joins(list.get(i)) && place(list.get(i), draw); i++) add(draw, list.get(i), 0);
        }
    }

    private static boolean culls(Batch batch) {
        return batch.ranges.clusters != null && (batch.image || batch.surface.test() == AlphaTest.CUTOUT);
    }

    private void add(Draw draw, Batch batch, int copy) {
        if (draw.copies > 1 || !culls(batch)) {
            draw.add(batch);
            return;
        }
        culler.place(viewProjection, instances, batch.instances[copy] * instanceFloats, batch.surface.cullFace());
        draw.add(batch, culler);
    }

    /** どのピースも同じ行を見る */
    private Draw whole(Batch batch, int mode) {
        int table = tables(batch.count);
        for (int i = 0; i < batch.count; i++) this.table[table + i] = batch.instances[i] + 1;
        return draw(batch, mode, table, 1, batch.count);
    }

    /** 表に書く。同じピースがもうあれば false */
    private boolean place(Batch batch, Draw draw) {
        int first = draw.table + batch.pieces.geometry.firstPiece;
        for (int id : batch.pieces.ids) if (table[first + id] != 0) return false;
        for (int c = 0; c < batch.count; c++)
            for (int id : batch.pieces.ids) table[first + c * draw.stride + id] = batch.instances[c] + 1;
        return true;
    }

    private Draw draw(Batch head, int mode, int table, int stride, int copies) {
        if (draws.size() == pool.size()) pool.add(new Draw());
        Draw draw = pool.get(draws.size()).begin(head, mode, table, stride, copies);
        draws.add(draw);
        return draw;
    }

    private int tables(int count) {
        int start = tableSize;
        tableSize += count;
        if (tableSize > table.length) table = Arrays.copyOf(table, Math.max(tableSize, table.length * 2));
        Arrays.fill(table, start, tableSize, 0);
        return start;
    }
}
