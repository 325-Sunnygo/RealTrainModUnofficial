package jp.ngt.ngtlib.renderer;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/** 固定機能の描画状態 */
public final class LegacyRenderState {
    public static final int CURRENT_BIT = 1, POINT_BIT = 2, LINE_BIT = 4, POLYGON_BIT = 8, LIGHTING_BIT = 64,
        DEPTH_BUFFER_BIT = 256, ENABLE_BIT = 8192, COLOR_BUFFER_BIT = 16384, TEXTURE_BIT = 262144;
    public static final int CULL = 0x0B44, LIGHTING = 0x0B50, FOG = 0x0B60, DEPTH_TEST = 0x0B71,
        ALPHA_TEST = 0x0BC0, BLEND = 0x0BE2, TEXTURE = 0x0DE1;
    public static final int FLAT = 7424, SMOOTH = 7425, ALWAYS = 519;

    /** 1 回の描画に効く値 */
    public record Snapshot(boolean lighting, boolean texture, boolean cull, boolean depthTest, boolean alphaTest,
                           boolean blend, boolean fog, int source, int destination, int sourceAlpha, int destinationAlpha,
                           boolean depthWrite, int depthFunction, int alphaFunction, float alphaReference,
                           int cullFace, int shade, float lineWidth, float pointSize, float textureU, float textureV) {
        /** ワールドを描き始める時の値 */
        public static final Snapshot WORLD = new Snapshot(true, true, true, true, true, false, true,
            770, 771, 770, 771, true, 515, 516, .1F, 1029, FLAT, 1, 1, 0, 0);

        /** 切ってあれば「全部通す」 */
        public int alphaTestFunction() { return alphaTest ? alphaFunction : ALWAYS; }
    }

    private record Saved(int mask, Snapshot state, Map<Integer, Boolean> others, float[] color, float[] normal, float[] uv) {}
    public interface Scope extends AutoCloseable { @Override void close(); }
    /** 状態を変える命令 */
    public interface Change { void apply(LegacyRenderState state); }

    private boolean lighting, texture, cull, depthTest, alphaTest, blend, fog, depthWrite;
    private int source, destination, sourceAlpha, destinationAlpha, depthFunction, alphaFunction, cullFace, shade;
    private float alphaReference, lineWidth, pointSize, textureU, textureV;
    private Snapshot cached;
    /** 描画に効かない物 */
    private final Map<Integer, Boolean> others = new HashMap<>();
    private final Deque<Saved> attributes = new ArrayDeque<>();
    private final Deque<float[]> textureStack = new ArrayDeque<>();
    private static final float[] WHITE = {1, 1, 1, 1}, FRONT = {0, 0, 1}, ORIGIN = {0, 0};
    /** 書き換えず、変わるたびに新しくする */
    private float[] currentColor, currentNormal, currentUV;
    /** ディスプレイリストを作る時の書き出し先 */
    private Consumer<Change> list;

    private static final ThreadLocal<LegacyRenderState> FALLBACK = ThreadLocal.withInitial(LegacyRenderState::new);
    private static final ThreadLocal<Snapshot[]> PLAYBACK = ThreadLocal.withInitial(() -> new Snapshot[]{Snapshot.WORLD});
    /** 同じ状態は同じ物にする */
    private static final Map<Snapshot, Snapshot> INTERNED = new ConcurrentHashMap<>();

    public LegacyRenderState() { begin(Snapshot.WORLD); }

    LegacyRenderState(Consumer<Change> list) {
        this();
        this.list = list;
    }

    private void changed(Change change) {
        cached = null;
        if (list != null) list.accept(change);
    }

    private static Snapshot intern(Snapshot value) {
        if (INTERNED.size() > 4096) INTERNED.clear();
        Snapshot known = INTERNED.putIfAbsent(value, value);
        return known == null ? value : known;
    }

    public static LegacyRenderState current() {
        GLRecorder recorder = GLRecorder.active();
        return recorder == null ? FALLBACK.get() : recorder.state();
    }

    /** 今の描画に使う状態 */
    public static Snapshot playback() { return PLAYBACK.get()[0]; }
    public static void setPlayback(Snapshot snapshot) { PLAYBACK.get()[0] = snapshot; }
    public static Scope use(Snapshot snapshot) {
        Snapshot[] slot = PLAYBACK.get();
        Snapshot previous = slot[0];
        slot[0] = snapshot;
        return () -> slot[0] = previous;
    }

    /** 記録の始まり */
    public void begin(Snapshot initial) {
        attributes.clear();
        textureStack.clear();
        others.clear();
        restore(initial, -1);
        textureU = initial.textureU;
        textureV = initial.textureV;
        currentColor = WHITE;
        currentNormal = FRONT;
        currentUV = ORIGIN;
        cached = null;
    }

    public void enable(int capability, boolean on) {
        switch (capability) {
            case LIGHTING -> lighting = on;
            case TEXTURE -> texture = on;
            case CULL -> cull = on;
            case DEPTH_TEST -> depthTest = on;
            case ALPHA_TEST -> alphaTest = on;
            case BLEND -> blend = on;
            case FOG -> fog = on;
            default -> others.put(capability, on);
        }
        changed(state -> state.enable(capability, on));
    }

    public boolean enabled(int capability) {
        return switch (capability) {
            case LIGHTING -> lighting;
            case TEXTURE -> texture;
            case CULL -> cull;
            case DEPTH_TEST -> depthTest;
            case ALPHA_TEST -> alphaTest;
            case BLEND -> blend;
            case FOG -> fog;
            default -> others.getOrDefault(capability, false);
        };
    }

    public void blend(int source, int destination) { blendSeparate(source, destination, source, destination); }
    public void blendSeparate(int source, int destination, int sourceAlpha, int destinationAlpha) {
        this.source = source;
        this.destination = destination;
        this.sourceAlpha = sourceAlpha;
        this.destinationAlpha = destinationAlpha;
        changed(state -> state.blendSeparate(source, destination, sourceAlpha, destinationAlpha));
    }

    public void depthFunction(int function) {
        if (function < 512 || function > 519) throw new IllegalArgumentException("Invalid depth function");
        depthFunction = function;
        changed(state -> state.depthFunction(function));
    }

    public void cullFace(int mode) {
        if (mode != 1028 && mode != 1029 && mode != 1032) throw new IllegalArgumentException("Invalid cull face");
        cullFace = mode;
        changed(state -> state.cullFace(mode));
    }

    public void depthWrite(boolean value) {
        depthWrite = value;
        changed(state -> state.depthWrite(value));
    }

    public void alpha(int function, float reference) {
        alphaFunction = function;
        alphaReference = Math.clamp(reference, 0F, 1F);
        changed(state -> state.alpha(function, reference));
    }

    public void shade(int mode) {
        shade = mode;
        changed(state -> state.shade(mode));
    }

    public void pointSize(float size) {
        if (!(size > 0) || !Float.isFinite(size)) throw new IllegalArgumentException("Point size must be finite and positive");
        pointSize = size;
        changed(state -> state.pointSize(size));
    }

    public void lineWidth(float width) {
        if (!(width > 0)) throw new IllegalArgumentException("Line width must be positive");
        lineWidth = width;
        changed(state -> state.lineWidth(width));
    }

    public Snapshot snapshot() {
        if (cached == null) {
            cached = intern(new Snapshot(lighting, texture, cull, depthTest, alphaTest, blend, fog,
                source, destination, sourceAlpha, destinationAlpha, depthWrite, depthFunction, alphaFunction, alphaReference,
                cullFace, shade, lineWidth, pointSize, textureU, textureV));
        }
        return cached;
    }

    public void pushTexture(float u, float v) {
        textureStack.push(new float[]{textureU, textureV});
        textureU += u;
        textureV += v;
        changed(state -> state.pushTexture(u, v));
    }

    public void popTexture() {
        if (textureStack.isEmpty()) throw new IllegalStateException("postMoveTexUV without preMoveTexUV");
        float[] old = textureStack.pop();
        textureU = old[0];
        textureV = old[1];
        changed(LegacyRenderState::popTexture);
    }

    public float[] currentColor() { return currentColor.clone(); }
    public float[] currentNormal() { return currentNormal.clone(); }
    public float[] currentUV() { return currentUV.clone(); }
    public void texCoord(float u, float v) { currentUV = new float[]{u, v}; }
    public void color(float r, float g, float b, float a) { currentColor = new float[]{r, g, b, a}; }
    public void normal(float x, float y, float z) { currentNormal = new float[]{x, y, z}; }
    public int attributeDepth() { return attributes.size(); }

    public void push(int mask) {
        changed(state -> state.push(mask));
        attributes.push(new Saved(mask, snapshot(), Map.copyOf(others), currentColor, currentNormal, currentUV));
    }

    public void pop() {
        if (attributes.isEmpty()) throw new IllegalStateException("glPopAttrib without glPushAttrib");
        Saved saved = attributes.pop();
        if ((saved.mask & CURRENT_BIT) != 0) {
            currentColor = saved.color;
            currentNormal = saved.normal;
            currentUV = saved.uv;
            GLRecorder recorder = GLRecorder.active();
            if (recorder != null) recorder.color(currentColor[0], currentColor[1], currentColor[2], currentColor[3]);
        }
        if ((saved.mask & ENABLE_BIT) != 0) {
            others.clear();
            others.putAll(saved.others);
        }
        restore(saved.state, saved.mask);
        changed(LegacyRenderState::pop);
    }

    /** mask の分だけ戻す */
    private void restore(Snapshot old, int mask) {
        boolean enables = (mask & ENABLE_BIT) != 0;
        if (enables || (mask & LIGHTING_BIT) != 0) lighting = old.lighting;
        if (enables || (mask & TEXTURE_BIT) != 0) texture = old.texture;
        if (enables || (mask & POLYGON_BIT) != 0) cull = old.cull;
        if (enables || (mask & DEPTH_BUFFER_BIT) != 0) depthTest = old.depthTest;
        if (enables || (mask & COLOR_BUFFER_BIT) != 0) {
            alphaTest = old.alphaTest;
            blend = old.blend;
        }
        if (enables) fog = old.fog;
        if ((mask & COLOR_BUFFER_BIT) != 0) {
            source = old.source;
            destination = old.destination;
            sourceAlpha = old.sourceAlpha;
            destinationAlpha = old.destinationAlpha;
            alphaFunction = old.alphaFunction;
            alphaReference = old.alphaReference;
        }
        if ((mask & DEPTH_BUFFER_BIT) != 0) {
            depthWrite = old.depthWrite;
            depthFunction = old.depthFunction;
        }
        if ((mask & POLYGON_BIT) != 0) cullFace = old.cullFace;
        if ((mask & LIGHTING_BIT) != 0) shade = old.shade;
        if ((mask & LINE_BIT) != 0) lineWidth = old.lineWidth;
        if ((mask & POINT_BIT) != 0) pointSize = old.pointSize;
        cached = null;
    }
}
