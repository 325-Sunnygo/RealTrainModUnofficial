package jp.ngt.mccompat.lwjgl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** GLUtessellator: 穴のある面を三角形に分ける。重なりの内外は交互 (ODD) */
@SuppressWarnings("unused")
public final class GluTess {
    private static final int BEGIN = 100100, VERTEX = 100101, END = 100102, ERROR = 100103, EDGE_FLAG = 100104, WITH_DATA = 6;
    private static final int BOUNDARY_ONLY = 100141, MISSING_BEGIN = 100151;

    /** GLUtessellatorCallback, GLUtessellatorCallbackAdapter */
    public static class Callback {
        public void begin(int type) { }
        public void beginData(int type, Object polygon) { }
        public void edgeFlag(boolean edge) { }
        public void edgeFlagData(boolean edge, Object polygon) { }
        public void vertex(Object data) { }
        public void vertexData(Object data, Object polygon) { }
        public void end() { }
        public void endData(Object polygon) { }
        public void combine(double[] at, Object[] data, float[] weight, Object[] out) { }
        public void combineData(double[] at, Object[] data, float[] weight, Object[] out, Object polygon) { }
        public void error(int code) { }
        public void errorData(int code, Object polygon) { }
    }

    /** space: 元の座標。x, y: 面の上 */
    private static final class Point {
        final double[] space;
        final Object data;
        double x, y;

        Point(double[] space, Object data) {
            this.space = space;
            this.data = data;
        }
    }

    private static final Callback NONE = new Callback();

    private final Map<Integer, Callback> callbacks = new HashMap<>();
    private final Map<Integer, Double> properties = new HashMap<>();
    private final double[] normal = new double[3];
    private final List<List<Point>> contours = new ArrayList<>();
    private List<Point> contour;
    private Object polygon;

    public void gluTessCallback(int which, Callback callback) { this.callbacks.put(which, callback == null ? NONE : callback); }
    public void gluTessProperty(int which, double value) { this.properties.put(which, value); }
    public void gluGetTessProperty(int which, double[] out, int at) { out[at] = this.properties.getOrDefault(which, 0.0D); }
    public void gluTessNormal(double x, double y, double z) {
        this.normal[0] = x;
        this.normal[1] = y;
        this.normal[2] = z;
    }
    public void gluDeleteTess() { this.callbacks.clear(); }

    public void gluTessBeginPolygon(Object data) {
        this.polygon = data;
        this.contours.clear();
        this.contour = null;
    }
    public void gluTessBeginContour() { this.contours.add(this.contour = new ArrayList<>()); }
    public void gluTessVertex(double[] at, int offset, Object data) {
        if (this.contour == null) this.error(MISSING_BEGIN);
        else this.contour.add(new Point(new double[]{at[offset], at[offset + 1], at[offset + 2]}, data));
    }
    public void gluTessEndContour() { this.contour = null; }

    /** 1.1 の書き方 */
    public void gluBeginPolygon() {
        this.gluTessBeginPolygon(null);
        this.gluTessBeginContour();
    }
    public void gluNextContour(int type) { this.gluTessBeginContour(); }
    public void gluEndPolygon() {
        this.gluTessEndContour();
        this.gluTessEndPolygon();
    }

    public void gluTessEndPolygon() {
        this.contours.removeIf(points -> points.size() < 3);
        this.project();
        if (this.properties.getOrDefault(BOUNDARY_ONLY, 0.0D) != 0.0D) {
            this.contours.forEach(points -> this.emit(org.lwjgl.opengl.GL11.GL_LINE_LOOP, points));
        } else {
            List<Point> triangles = new ArrayList<>();
            for (List<Point> outer : this.contours) {
                int depth = this.depth(outer);
                if ((depth & 1) == 0) {
                    List<List<Point>> holes = new ArrayList<>();
                    for (List<Point> hole : this.contours) {
                        if (hole != outer && this.depth(hole) == depth + 1 && inside(outer, hole.getFirst())) holes.add(turned(hole, false));
                    }
                    clip(bridge(turned(outer, true), holes), triangles);
                }
            }
            if (!triangles.isEmpty()) this.emit(org.lwjgl.opengl.GL11.GL_TRIANGLES, triangles);
        }
        this.contours.clear();
    }

    private void emit(int type, List<Point> points) {
        this.of(BEGIN).begin(type);
        this.of(BEGIN + WITH_DATA).beginData(type, this.polygon);
        this.of(EDGE_FLAG).edgeFlag(true);
        for (Point point : points) {
            this.of(VERTEX).vertex(point.data);
            this.of(VERTEX + WITH_DATA).vertexData(point.data, this.polygon);
        }
        this.of(END).end();
        this.of(END + WITH_DATA).endData(this.polygon);
    }

    private void error(int code) {
        this.of(ERROR).error(code);
        this.of(ERROR + WITH_DATA).errorData(code, this.polygon);
    }

    private Callback of(int which) { return this.callbacks.getOrDefault(which, NONE); }

    /** 法線の一番大きい向きを落とす */
    private void project() {
        double[] n = this.normal.clone();
        if (n[0] == 0.0D && n[1] == 0.0D && n[2] == 0.0D) {
            for (List<Point> points : this.contours) {
                for (int i = 0; i < points.size(); i++) {
                    double[] a = points.get(i).space, b = points.get((i + 1) % points.size()).space;
                    n[0] += (a[1] - b[1]) * (a[2] + b[2]);
                    n[1] += (a[2] - b[2]) * (a[0] + b[0]);
                    n[2] += (a[0] - b[0]) * (a[1] + b[1]);
                }
            }
        }
        double x = Math.abs(n[0]), y = Math.abs(n[1]), z = Math.abs(n[2]);
        int drop = z >= x && z >= y ? 2 : y >= x ? 1 : 0;
        int first = (drop + 1) % 3, second = (drop + 2) % 3;
        double sign = n[drop] < 0.0D ? -1.0D : 1.0D;
        for (List<Point> points : this.contours) {
            for (Point point : points) {
                point.x = point.space[first] * sign;
                point.y = point.space[second];
            }
        }
    }

    private int depth(List<Point> contour) {
        int depth = 0;
        for (List<Point> other : this.contours) if (other != contour && inside(other, contour.getFirst())) depth++;
        return depth;
    }

    private static boolean inside(List<Point> contour, Point p) {
        boolean inside = false;
        for (int i = 0, j = contour.size() - 1; i < contour.size(); j = i++) {
            Point a = contour.get(i), b = contour.get(j);
            if (a.y > p.y != b.y > p.y && p.x < (b.x - a.x) * (p.y - a.y) / (b.y - a.y) + a.x) inside = !inside;
        }
        return inside;
    }

    private static double cross(Point a, Point b, Point c) { return (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x); }

    /** 外は左回り、穴は右回り */
    private static List<Point> turned(List<Point> contour, boolean left) {
        double area = 0.0D;
        for (int i = 0; i < contour.size(); i++) {
            Point a = contour.get(i), b = contour.get((i + 1) % contour.size());
            area += a.x * b.y - b.x * a.y;
        }
        return new ArrayList<>(area > 0.0D == left ? contour : contour.reversed());
    }

    /** 穴を切れ目でつないで 1 周にする */
    private static List<Point> bridge(List<Point> ring, List<List<Point>> holes) {
        holes.sort(Comparator.comparingDouble(hole -> -hole.stream().mapToDouble(p -> p.x).max().orElse(0.0D)));
        for (int h = 0; h < holes.size(); h++) {
            List<Point> hole = holes.get(h);
            int from = 0, to = 0;
            double best = Double.MAX_VALUE;
            for (int i = 0; i < hole.size(); i++) {
                for (int k = 0; k < ring.size(); k++) {
                    Point a = hole.get(i), b = ring.get(k);
                    double far = (a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y);
                    if (far < best && !crosses(ring, a, b) && holes.subList(h, holes.size()).stream().noneMatch(other -> crosses(other, a, b))) {
                        best = far;
                        from = i;
                        to = k;
                    }
                }
            }
            List<Point> cut = new ArrayList<>(ring.subList(0, to + 1));
            for (int i = 0; i <= hole.size(); i++) cut.add(hole.get((from + i) % hole.size()));
            cut.addAll(ring.subList(to, ring.size()));
            ring = cut;
        }
        return ring;
    }

    private static boolean crosses(List<Point> ring, Point a, Point b) {
        for (int i = 0; i < ring.size(); i++) {
            Point c = ring.get(i), d = ring.get((i + 1) % ring.size());
            if (c != a && c != b && d != a && d != b && cross(a, b, c) * cross(a, b, d) < 0.0D && cross(c, d, a) * cross(c, d, b) < 0.0D) return true;
        }
        return false;
    }

    /** 耳を 1 つずつ切る */
    private static void clip(List<Point> ring, List<Point> out) {
        while (ring.size() >= 3) {
            int ear = -1;
            for (int i = 0; i < ring.size() && ear < 0; i++) {
                Point a = ring.get((i + ring.size() - 1) % ring.size()), b = ring.get(i), c = ring.get((i + 1) % ring.size());
                if (cross(a, b, c) > 0.0D && ring.stream().noneMatch(p -> p != a && p != b && p != c && within(a, b, c, p))) ear = i;
            }
            int at = Math.max(ear, 0);
            if (ear >= 0) {
                out.add(ring.get((at + ring.size() - 1) % ring.size()));
                out.add(ring.get(at));
                out.add(ring.get((at + 1) % ring.size()));
            }
            ring.remove(at);
        }
    }

    private static boolean within(Point a, Point b, Point c, Point p) {
        boolean corner = p.x == a.x && p.y == a.y || p.x == b.x && p.y == b.y || p.x == c.x && p.y == c.y;
        return !corner && cross(a, b, p) >= 0.0D && cross(b, c, p) >= 0.0D && cross(c, a, p) >= 0.0D;
    }
}
