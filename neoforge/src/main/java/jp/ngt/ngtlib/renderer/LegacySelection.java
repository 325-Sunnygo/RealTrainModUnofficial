package jp.ngt.ngtlib.renderer;

import jp.ngt.ngtlib.renderer.model.Face;
import jp.ngt.ngtlib.renderer.model.GroupObject;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.ngtlib.renderer.model.Vertex;
import jp.ngt.rtm.render.ActionParts;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** GL_SELECT の代わり。画面の中央に重なる物を探す */
public final class LegacySelection {
    public record Hit(int id, double depth) {}
    private record Context(Matrix4f clip, PolygonModel model, int width, int height) {}

    private static final ThreadLocal<Context> CONTEXT = new ThreadLocal<>();
    private static final ThreadLocal<LegacySelection> SESSION = new ThreadLocal<>();
    private static final ThreadLocal<List<Hit>> RESULTS = ThreadLocal.withInitial(List::of);

    private final Context context;
    private final GLRecorder recorder;
    private final int from;
    private final float range;
    private final Map<Integer, Double> hits = new LinkedHashMap<>();
    private final Matrix4f transform = new Matrix4f(), clip = new Matrix4f();
    private float limitX, limitY;
    private int name;
    /** 切り取り中の多角形 (x y z w) */
    private float[] polygon = new float[4 * 12], clipped = new float[4 * 12];

    private LegacySelection(Context context, GLRecorder recorder, float range) {
        this.context = context;
        this.recorder = recorder;
        this.from = recorder == null ? 0 : recorder.getCommands().size();
        this.range = range;
    }

    /** 描く場所と形を決めておく */
    public static LegacyRenderState.Scope context(Matrix4f modelView, Matrix4f projection, PolygonModel model, int width, int height) {
        Context previous = CONTEXT.get();
        CONTEXT.set(new Context(new Matrix4f(projection).mul(modelView), model, Math.max(1, width), Math.max(1, height)));
        return () -> {
            if (previous == null) CONTEXT.remove();
            else CONTEXT.set(previous);
            SESSION.remove();
        };
    }

    public static void start(float range) {
        if (!(range > 0)) throw new IllegalArgumentException("Picking range must be positive");
        if (SESSION.get() != null) throw new IllegalStateException("Picking already active");
        RESULTS.set(List.of());
        SESSION.set(new LegacySelection(CONTEXT.get(), GLRecorder.active(), range));
    }

    public static int finish() {
        LegacySelection session = SESSION.get();
        SESSION.remove();
        if (session == null) throw new IllegalStateException("Picking has not started");
        if (session.context != null && session.recorder != null) session.run();
        List<Hit> results = new ArrayList<>();
        session.hits.forEach((id, depth) -> results.add(new Hit(id, depth)));
        RESULTS.set(results);
        return results.size();
    }

    public static Hit hit(int index) { return RESULTS.get().get(index); }

    private void run() {
        limitX = range / context.width;
        limitY = range / context.height;
        Deque<Matrix4f> stack = new ArrayDeque<>();
        int index = 0;
        for (var command : recorder.getCommands()) {
            boolean draws = index++ >= from;
            switch (command.op) {
                case PUSH -> stack.push(new Matrix4f(transform));
                case POP -> {
                    if (!stack.isEmpty()) transform.set(stack.pop());
                }
                case TRANSLATE -> transform.translate(command.a, command.b, command.c);
                case SCALE -> transform.scale(command.a, command.b, command.c);
                case ROTATE -> transform.rotate((Quaternionf) command.payload);
                case MULT_MATRIX -> transform.mul(new Matrix4f().set((float[]) command.payload));
                case LOAD_MATRIX -> transform.set((float[]) command.payload);
                case LOAD_NAME -> name = (Integer) command.payload;
                case RENDER_GROUPS -> {
                    if (draws && context.model != null) groups((Set<?>) command.payload, command.partsRef instanceof ActionParts);
                }
                case DRAW_MODEL_GROUP -> {
                    if (draws) group((GroupObject) command.payload, true);
                }
                case DRAW_TESS -> {
                    if (draws) vertices((GLRecorder.TessDraw) command.payload);
                }
                default -> { }
            }
        }
    }

    /** 押せる部品以外は最初の材質だけ (本家) */
    private void groups(Set<?> names, boolean everyMaterial) {
        for (GroupObject group : context.model.getGroupObjects()) {
            if (names == null || names.contains(group.name)) group(group, everyMaterial);
        }
    }

    private void group(GroupObject group, boolean everyMaterial) {
        clip.set(context.clip).mul(transform);
        for (Face face : group.faces) {
            if (!everyMaterial && face.materialId != 0) continue;
            Vertex[] v = face.vertices;
            if (v.length % 3 == 0) {
                for (int i = 0; i + 2 < v.length; i += 3) triangle(v[i], v[i + 1], v[i + 2]);
            } else {
                for (int i = 1; i + 1 < v.length; i++) triangle(v[0], v[i], v[i + 1]);
            }
        }
    }

    private void triangle(Vertex a, Vertex b, Vertex c) {
        if (a == null || b == null || c == null) return;
        corner(0, a.x, a.y, a.z);
        corner(1, b.x, b.y, b.z);
        corner(2, c.x, c.y, c.z);
        test();
    }

    private void vertices(GLRecorder.TessDraw draw) {
        clip.set(context.clip).mul(transform);
        int count = draw.verts.length / 9;
        switch (draw.mode) {
            case 4 -> {
                for (int i = 0; i + 2 < count; i += 3) triangle(draw.verts, i, i + 1, i + 2);
            }
            case 5, 8 -> {
                for (int i = 0; i + 2 < count; i++) triangle(draw.verts, i, i + 1, i + 2);
            }
            case 6, 9 -> {
                for (int i = 1; i + 1 < count; i++) triangle(draw.verts, 0, i, i + 1);
            }
            case 7 -> {
                for (int i = 0; i + 3 < count; i += 4) {
                    triangle(draw.verts, i, i + 1, i + 2);
                    triangle(draw.verts, i, i + 2, i + 3);
                }
            }
            default -> { }
        }
    }

    private void triangle(float[] v, int a, int b, int c) {
        corner(0, v[a * 9], v[a * 9 + 1], v[a * 9 + 2]);
        corner(1, v[b * 9], v[b * 9 + 1], v[b * 9 + 2]);
        corner(2, v[c * 9], v[c * 9 + 1], v[c * 9 + 2]);
        test();
    }

    private void corner(int index, float x, float y, float z) {
        int i = index * 4;
        polygon[i] = clip.m00() * x + clip.m10() * y + clip.m20() * z + clip.m30();
        polygon[i + 1] = clip.m01() * x + clip.m11() * y + clip.m21() * z + clip.m31();
        polygon[i + 2] = clip.m02() * x + clip.m12() * y + clip.m22() * z + clip.m32();
        polygon[i + 3] = clip.m03() * x + clip.m13() * y + clip.m23() * z + clip.m33();
    }

    /** 中央の範囲と前後の面で切り、残れば当たり */
    private void test() {
        int count = 3;
        for (int plane = 0; plane < 6 && count > 0; plane++) count = cut(plane, count);
        double depth = Double.POSITIVE_INFINITY;
        for (int i = 0; i < count; i++) {
            float w = polygon[i * 4 + 3];
            if (w > 0) depth = Math.min(depth, (polygon[i * 4 + 2] / w + 1) * .5);
        }
        if (depth < Double.POSITIVE_INFINITY) hits.merge(name, Math.clamp(depth, 0D, 1D), Math::min);
    }

    private float distance(int plane, int offset) {
        float w = polygon[offset + 3];
        return switch (plane) {
            case 0 -> w * limitX + polygon[offset];
            case 1 -> w * limitX - polygon[offset];
            case 2 -> w * limitY + polygon[offset + 1];
            case 3 -> w * limitY - polygon[offset + 1];
            case 4 -> w + polygon[offset + 2];
            default -> w - polygon[offset + 2];
        };
    }

    private int cut(int plane, int count) {
        int out = 0, previous = (count - 1) * 4;
        float before = distance(plane, previous);
        for (int i = 0; i < count; i++) {
            int current = i * 4;
            float after = distance(plane, current);
            if (after >= 0 != before >= 0) {
                float t = before / (before - after);
                for (int k = 0; k < 4; k++) clipped[out + k] = polygon[previous + k] + (polygon[current + k] - polygon[previous + k]) * t;
                out += 4;
            }
            if (after >= 0) {
                System.arraycopy(polygon, current, clipped, out, 4);
                out += 4;
            }
            previous = current;
            before = after;
        }
        float[] swap = polygon;
        polygon = clipped;
        clipped = swap;
        return out / 4;
    }
}
