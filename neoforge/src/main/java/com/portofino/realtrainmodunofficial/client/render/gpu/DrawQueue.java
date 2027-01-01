package com.portofino.realtrainmodunofficial.client.render.gpu;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

/** 1 フェーズ分の描画をためて並べる */
public final class DrawQueue {
    private static final int INSTANCE_FLOATS = 16, PACK_INSTANCE_FLOATS = 20;
    /** 影パックで描く */
    boolean pack;
    int instanceFloats = INSTANCE_FLOATS;
    private float entity, block, item;
    private static final int LAST_LAYER = 15;
    private static int scopes;
    private final Engine engine;
    /** カメラ基準 */
    final Matrix4f view = new Matrix4f(), viewProjection = new Matrix4f();
    private final Matrix4f inverse = new Matrix4f();
    private final FrustumIntersection frustum = new FrustumIntersection();
    private final Vector3f center = new Vector3f();
    private final Matrix4f work = new Matrix4f();

    float[] instances = new float[PACK_INSTANCE_FLOATS * 1024];
    int instanceCount;
    int[] table = new int[4096];
    int tableSize;
    final ArrayList<Draw> solid = new ArrayList<>(), ordered = new ArrayList<>();
    private final ArrayList<Draw> pool = new ArrayList<>();
    private int pooled;
    private final ArrayList<Stream> streams = new ArrayList<>();
    private int streamed;
    private Draw[] itemDraws = new Draw[0];
    private int itemDrawCount;
    private int layer;
    /** 全部を渡された順に描く */
    private boolean inOrder;
    private Lamps lamps;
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
        fresh();
        instanceCount = tableSize = pooled = streamed = itemDrawCount = 0;
        submitted = culled = layer = 0;
        solid.clear();
        ordered.clear();
        lamps = null;
        inOrder = false;
    }

    boolean empty() { return solid.isEmpty() && ordered.isEmpty(); }

    /** 重なる面の順番 (車体 → 灯 → 表示) */
    public int layer(int value) {
        int previous = layer;
        layer = Math.clamp(value, 0, LAST_LAYER);
        return previous;
    }

    /** 前の値を返す */
    public boolean inOrder(boolean value) {
        boolean previous = inOrder;
        inOrder = value;
        return previous;
    }

    /** 無ければ null */
    public void lamps(Lamps value) { lamps = value; }

    /** カメラ基準の位置 */
    public Vector3f place(Matrix4fc modelView, Matrix4fc pose, float x, float y, float z) {
        return place(modelView, pose).transformPosition(x, y, z, new Vector3f());
    }

    /** 影パックへ伝える ID */
    public void identity(int entity, int block, int item) {
        this.entity = entity;
        this.block = block;
        this.item = item;
    }

    /** 影パックでは材質の切り替えを減らす */
    private long key(Surface surface, int geometry, int from) {
        long type = System.identityHashCode(surface.type()) & 0x7FFFFF;
        return (long) layer << 56 | (long) (from & 0xFFFF) << 39 | type << 16 | geometry & 0xFFFF;
    }

    private Matrix4f place(Matrix4fc modelView, Matrix4fc pose) {
        // ほとんどはカメラの行列のまま
        if (view.equals(modelView)) return work.set(pose);
        return work.set(inverse).mul(modelView).mul(pose);
    }

    /** 同じ行列で描くピースの組 */
    public void submit(Geometry.Pieces pieces, int from, int to, Surface surface, Matrix4fc modelView, Matrix4fc pose,
                       int light, float red, float green, float blue, float alpha) {
        int a = channel(alpha);
        if (hidden(a, surface.test())) return;
        Geometry geometry = pieces.geometry;
        if (geometry.empty() || pieces.ids.length == 0) return;
        Matrix4f transform = place(modelView, pose);
        submitted++;
        if (!visible(pieces.bounds, transform)) {
            culled++;
            return;
        }
        engine.upload(geometry);
        int instance = instance(transform, light, red, green, blue, a) + 1;
        if (geometry.scope < scopeFloor) open(geometry);
        assign:
        while (true) {
            int base = geometry.scopeTable;
            for (int id : pieces.ids) {
                int old = table[base + id];
                if (old == instance) continue;
                if (old != 0) {
                    // 同じピースがもう一度
                    open(geometry);
                    continue assign;
                }
                table[base + id] = instance;
            }
            break;
        }
        View view = pieces.view(surface, from, to);
        ScriptShader.Use shader = ScriptShader.current();
        Draw draw;
        if (inOrder || surface.ordered()) {
            draw = ordered.isEmpty() ? null : ordered.getLast();
            if (draw == null || draw.view != view || draw.table != geometry.scopeTable || draw.surface != surface || draw.lamps != lamps(surface) || draw.shader != shader)
                ordered.add(draw = next(surface, view, geometry.scopeTable));
        } else {
            draw = view.draw;
            if (view.drawScope != geometry.scope || draw.surface != surface || draw.layer != layer || draw.lamps != lamps(surface) || draw.shader != shader) {
                draw = next(surface, view, geometry.scopeTable);
                view.draw = draw;
                view.drawScope = geometry.scope;
                draw.key = pack ? key(surface, geometry.id, from)
                    : (long) layer << 56 | (long) (geometry.id & 0xFFFFFF) << 16 | from;
                solid.add(draw);
            }
        }
        if (pack) draw.part(pieces, instance - 1);
        if (a < 255 && surface.test() == AlphaTest.CUTOUT) {
            // 薄くなっても通る画素は増えない
            draw.addTested(pieces.sure);
            draw.addTested(pieces.tested);
        } else if (a < 255 && surface.test().classifies()) {
            draw.addTested(pieces.everything);
        } else {
            draw.addSure(pieces.sure);
            draw.addTested(pieces.tested);
        }
    }

    /** 光が当たる物だけ */
    private Lamps lamps(Surface surface) { return lamps != null && lamps.affects(surface) ? lamps : null; }

    private int scopeFloor;

    private void open(Geometry geometry) {
        geometry.scope = ++scopes;
        geometry.scopeTable = tables(geometry.pieces());
    }

    int tables(int count) {
        int start = tableSize;
        tableSize += count;
        if (tableSize > table.length) table = Arrays.copyOf(table, Math.max(tableSize, table.length * 2));
        Arrays.fill(table, start, tableSize, 0);
        return start;
    }

    /** ピース 1 つのメッシュ */
    public void submit(Geometry geometry, Surface surface, Matrix4fc modelView, Matrix4fc pose,
                       int light, float red, float green, float blue, float alpha) {
        int a = channel(alpha);
        if (geometry.empty() || hidden(a, surface.test())) return;
        Matrix4f transform = place(modelView, pose);
        submitted++;
        if (!visible(geometry.pieces.bounds, transform)) {
            culled++;
            return;
        }
        engine.upload(geometry);
        int instance = instance(transform, light, red, green, blue, a);
        boolean image = a == 255;
        ScriptShader.Use shader = ScriptShader.current();
        Draw draw = null;
        if (inOrder || surface.ordered()) {
            if (!ordered.isEmpty()) {
                Draw last = ordered.getLast();
                if (last.itemCount > 0 && last.surface.equals(surface) && last.items[0] == geometry && last.image == image
                        && last.lamps == lamps(surface) && last.shader == shader) draw = last;
            }
            if (draw == null) {
                ordered.add(draw = item(surface, image));
                draw.ordered = true;
            }
        } else {
            for (int i = itemDrawCount - 1; i >= 0; i--) {
                Draw known = itemDraws[i];
                if (known.layer == layer && known.image == image && known.lamps == lamps(surface) && known.shader == shader
                        && (known.surface == surface || known.surface.equals(surface))) {
                    draw = known;
                    break;
                }
            }
            if (draw == null) {
                draw = item(surface, image);
                draw.key = (long) layer << 56 | 1L << 55 | itemDrawCount;
                if (itemDrawCount == itemDraws.length) itemDraws = Arrays.copyOf(itemDraws, Math.max(16, itemDrawCount * 2));
                itemDraws[itemDrawCount++] = draw;
                solid.add(draw);
            }
        }
        draw.item(geometry, instance);
    }

    private Draw item(Surface surface, boolean image) {
        Draw draw = next(surface, null, 0);
        draw.image = image;
        return draw;
    }

    /** カメラ基準の頂点 */
    public VertexConsumer stream(Surface surface, Matrix4fc modelView) {
        Draw draw = null;
        work.identity();
        if (!view.equals(modelView)) work.set(inverse).mul(modelView);
        int instance = instance(work, 0, 1, 1, 1, 255);
        ScriptShader.Use shader = ScriptShader.current();
        boolean last = inOrder || surface.ordered();
        if (last) {
            if (!ordered.isEmpty()) draw = ordered.getLast();
            if (draw != null && (draw.stream == null || draw.stream.instance != instance || draw.lamps != lamps(surface) || draw.shader != shader
                    || !draw.surface.equals(surface))) draw = null;
        } else {
            for (int i = solid.size() - 1; i >= 0; i--) {
                Draw known = solid.get(i);
                if (known.stream != null && known.layer == layer && known.stream.instance == instance && known.lamps == lamps(surface) && known.shader == shader
                        && known.surface.equals(surface)) {
                    draw = known;
                    break;
                }
            }
        }
        if (draw == null) {
            draw = next(surface, null, 0);
            if (streamed == streams.size()) streams.add(new Stream());
            draw.stream = streams.get(streamed++);
            draw.stream.clear();
            draw.stream.instance = instance;
            draw.key = (long) layer << 56 | 3L << 54 | streamed;
            (last ? ordered : solid).add(draw);
        }
        return draw.stream;
    }

    private Draw next(Surface surface, View view, int table) {
        if (pooled == pool.size()) pool.add(new Draw());
        Draw draw = pool.get(pooled++).begin(surface, view, layer, table);
        draw.lamps = lamps(surface);
        draw.shader = ScriptShader.current();
        return draw;
    }

    /** 頂点の α だけで全部消える */
    private static boolean hidden(int alpha, AlphaTest test) {
        return test == AlphaTest.OPAQUE ? alpha < 255 : test == AlphaTest.CUTOUT && alpha <= 25;
    }

    private static int channel(float value) { return Math.clamp(Math.round(value * 255F), 0, 255); }

    private int instance(Matrix4f m, int light, float red, float green, float blue, int alpha) {
        float color = channel(red) + channel(green) * 256F + channel(blue) * 65536F;
        float block = light & 0xFFFF, sky = light >>> 16;
        int size = instanceFloats, at = instanceCount * size;
        if (at + size > instances.length) instances = Arrays.copyOf(instances, instances.length * 2);
        float[] out = instances;
        out[at] = m.m00(); out[at + 1] = m.m10(); out[at + 2] = m.m20(); out[at + 3] = m.m30();
        out[at + 4] = m.m01(); out[at + 5] = m.m11(); out[at + 6] = m.m21(); out[at + 7] = m.m31();
        out[at + 8] = m.m02(); out[at + 9] = m.m12(); out[at + 10] = m.m22(); out[at + 11] = m.m32();
        out[at + 12] = color; out[at + 13] = alpha; out[at + 14] = block; out[at + 15] = sky;
        if (pack) {
            out[at + 16] = entity; out[at + 17] = block; out[at + 18] = item; out[at + 19] = 0;
        }
        // 複数材質の部品は同じ行列が続く
        if (instanceCount > 0 && Arrays.equals(out, at - size, at, out, at, at + size)) return instanceCount - 1;
        return instanceCount++;
    }

    private boolean visible(Vector4f bounds, Matrix4f pose) {
        pose.transformPosition(bounds.x, bounds.y, bounds.z, center);
        // 拡大や歪みも含めた半径
        float x = Math.abs(pose.m00()) + Math.abs(pose.m10()) + Math.abs(pose.m20());
        float y = Math.abs(pose.m01()) + Math.abs(pose.m11()) + Math.abs(pose.m21());
        float z = Math.abs(pose.m02()) + Math.abs(pose.m12()) + Math.abs(pose.m22());
        float scale = Math.max(x, Math.max(y, z));
        float column = Math.max(Math.abs(pose.m00()) + Math.abs(pose.m01()) + Math.abs(pose.m02()),
            Math.max(Math.abs(pose.m10()) + Math.abs(pose.m11()) + Math.abs(pose.m12()),
                Math.abs(pose.m20()) + Math.abs(pose.m21()) + Math.abs(pose.m22())));
        return frustum.testSphere(center, bounds.w * (float) Math.sqrt(scale * column));
    }

    void sort() { solid.sort(Comparator.comparingLong(draw -> draw.key)); }

    /** 前のフェーズの表を使わない */
    void fresh() { scopeFloor = scopes + 1; }
}
