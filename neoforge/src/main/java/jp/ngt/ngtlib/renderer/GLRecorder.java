package jp.ngt.ngtlib.renderer;

import com.portofino.realtrainmodunofficial.client.render.gpu.ScriptShader;
import jp.ngt.ngtlib.renderer.model.GroupObject;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** スクリプトの GL 命令の記録 */
public final class GLRecorder {
    public enum Op {
        PUSH, POP, TRANSLATE, ROTATE, SCALE, MULT_MATRIX, LOAD_MATRIX, PROJECTION, COLOR_MASK, COLOR, BRIGHTNESS, BIND_TEXTURE, LOAD_NAME,
        /** ディスプレイリストの中だけ */
        STATE,
        RENDER_GROUPS, DRAW_TESS, DRAW_MODEL_GROUP, DRAW_TEXT, RENDER_BLOCK, RENDER_ITEM, RENDER_GUI_ITEM, RENDER_TILE, RENDER_ENTITY, NATIVE;

        /** 形を出すか */
        public boolean draws() { return ordinal() >= RENDER_GROUPS.ordinal(); }
    }

    public record TextDraw(Object text, float x, float y, int color, boolean shadow) {}
    public record GuiItemDraw(ItemStack stack, int x, int y, boolean decorations, String text, Object font, float depth) {}
    public record ItemDraw(ItemStack stack, int seed) {}
    public record TileDraw(BlockEntity tile, float partialTick) {}
    public record EntityDraw(Entity entity, float yaw, float partialTick) {}
    /** Minecraft の描画をそのまま呼ぶ */
    public interface NativeDraw {
        void draw(com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffer, int light, int overlay);
    }

    /** 頂点は x y z u v r g b a */
    public static final class TessDraw {
        public final int mode;
        public final float[] verts, normals;
        /** 頂点ごとの明るさ。無ければ今の明るさ */
        public final int[] lights;
        /** 頂点に色が無い */
        public final boolean useCurrentColor;

        public TessDraw(int mode, float[] verts) { this(mode, verts, null, null, false); }

        public TessDraw(int mode, float[] verts, float[] normals, int[] lights, boolean useCurrentColor) {
            this.mode = mode;
            this.verts = verts;
            this.normals = normals;
            this.lights = lights;
            this.useCurrentColor = useCurrentColor;
        }
    }

    public static final class Cmd {
        public Op op;
        public float a, b, c, d;
        public Object payload, partsRef;
        /** RENDER_GROUPS だけ */
        public PolygonModel model;
        /** 形を出す命令だけ */
        public LegacyRenderState.Snapshot state;
        /** スクリプトが使ったシェーダー。無ければ null */
        public ScriptShader.Use shader;
    }

    public interface BrightnessSampler {
        int sample(double x, double y, double z);
    }

    private static final ThreadLocal<GLRecorder> ACTIVE = new ThreadLocal<>();
    /** ANY: 全部の材質を今の画像で描く。PASS: パスに合う材質だけ */
    public static final int ANY = -1, PASS = -2;
    private static final Map<Set<String>, Set<String>> SHARED_NAMES = new ConcurrentHashMap<>();

    public final LegacyMatrixState matrices = new LegacyMatrixState(this);
    /** 再生側の下ごしらえ */
    public Object plan;
    private final LegacyRenderState state;
    private final boolean list;
    private LegacyRenderState.Snapshot startState;
    private float[] startColor;
    private int startBrightness;
    private final Matrix4f startMatrix = new Matrix4f();
    private final List<Cmd> cmds = new ArrayList<>();
    private Object partsRef;
    private int size, brightness;
    private long content;
    private boolean geometry, viewDependent, scriptBrightness, ambientBrightness, screen;

    public GLRecorder() { this(false); }

    /** list: ディスプレイリスト。状態は呼んだ時に決まる */
    GLRecorder(boolean list) {
        this.list = list;
        state = list ? new LegacyRenderState(change -> add(Op.STATE, change)) : new LegacyRenderState();
        clear();
    }

    public static GLRecorder active() { return ACTIVE.get(); }
    public static void activate(GLRecorder recorder) { ACTIVE.set(recorder); }
    public static void deactivate() {
        GL11Facade.resetImmediate();
        ACTIVE.remove();
    }

    public void clear() {
        state.begin(LegacyRenderState.Snapshot.WORLD);
        matrices.clear();
        partsRef = null;
        size = 0;
        content = 1;
        brightness = -1;
        geometry = viewDependent = scriptBrightness = ambientBrightness = screen = false;
        started();
    }

    /** ここからの変化を見る */
    public void started() {
        startState = state.snapshot();
        startColor = state.currentColor();
        startBrightness = brightness;
        startMatrix.set(matrices.modelView());
    }

    /** 終わりの状態が始まりと違うか */
    public boolean leaks() {
        return startState != state.snapshot() || !Arrays.equals(startColor, state.currentColor())
            || startBrightness != brightness || !startMatrix.equals(matrices.modelView());
    }

    /** 前の材質の終わりから続ける。本家は状態を戻さない */
    public void follow(GLRecorder previous) {
        state.begin(previous.state.snapshot());
        float[] color = previous.state.currentColor();
        color(color[0], color[1], color[2], color[3]);
        if (previous.brightness >= 0) add(Op.BRIGHTNESS, previous.brightness, 0, 0, 0, null);
        matrices.load(previous.matrices.modelView());
        started();
    }

    public LegacyRenderState state() { return state; }
    /** 中身が同じなら同じ値 */
    public long contentKey() { return content; }
    public boolean hasGeometry() { return geometry; }
    /** 投影か色マスクを変えたか。描く順を変えられない */
    public boolean usesScreen() { return screen; }
    public List<Cmd> getCommands() { return size == cmds.size() ? cmds : cmds.subList(0, size); }

    /** 視点で形が変わる */
    public void markViewDependent() { viewDependent = true; }
    public boolean isViewDependent() { return viewDependent; }

    /** 最後の明るさ。負なら周りの明るさ */
    public int lastBrightness() { return brightness; }
    public boolean hasScriptBrightness() { return scriptBrightness; }
    /** 明るさを決める前に描いた物があるか */
    public boolean usesAmbientBrightness() { return ambientBrightness; }

    private void add(Op op) { add(op, 0, 0, 0, 0, null); }
    private void add(Op op, Object payload) { add(op, 0, 0, 0, 0, payload); }
    private void add(Op op, float a, float b, float c, float d, Object payload) {
        if (size == cmds.size()) cmds.add(new Cmd());
        Cmd cmd = cmds.get(size++);
        cmd.op = op;
        cmd.a = a;
        cmd.b = b;
        cmd.c = c;
        cmd.d = d;
        cmd.payload = payload;
        cmd.partsRef = partsRef;
        cmd.model = null;
        cmd.state = op.draws() ? state.snapshot() : null;
        cmd.shader = op.draws() ? ScriptShader.current() : null;
        // 値は毎回変わる物
        viewDependent |= cmd.shader != null;
        partsRef = null;
        if (op.draws()) {
            geometry = true;
            ambientBrightness |= brightness < 0 && !(payload instanceof TessDraw draw && draw.lights != null);
        } else if (op == Op.BRIGHTNESS) {
            brightness = (int) a;
        } else if (op == Op.PROJECTION || op == Op.COLOR_MASK) {
            screen = true;
        }
        mix(key(cmd));
    }

    public void push() { add(Op.PUSH); }
    public void pop() { add(Op.POP); }
    public void translate(float x, float y, float z) { add(Op.TRANSLATE, finite(x, 0), finite(y, 0), finite(z, 0), 0, null); }
    public void scale(float x, float y, float z) { add(Op.SCALE, finite(x, 1), finite(y, 1), finite(z, 1), 0, null); }
    public void rotate(float degrees, float x, float y, float z) {
        var axis = new Vector3f(finite(x, 0), finite(y, 0), finite(z, 0));
        if (axis.lengthSquared() <= 1.0E-6F) return;
        add(Op.ROTATE, new Quaternionf().rotationAxis((float) Math.toRadians(finite(degrees, 0)), axis.normalize()));
    }

    public void multMatrix(float[] matrix) {
        if (matrix == null || matrix.length < 16) return;
        for (float value : matrix) if (!Float.isFinite(value)) return;
        add(Op.MULT_MATRIX, matrix.clone());
    }

    public void loadMatrix(float[] matrix) { add(Op.LOAD_MATRIX, matrix.clone()); }
    public void projection(float[] matrix) { add(Op.PROJECTION, matrix.clone()); }
    public void colorMask(boolean r, boolean g, boolean b, boolean a) {
        add(Op.COLOR_MASK, r ? 1 : 0, g ? 1 : 0, b ? 1 : 0, a ? 1 : 0, null);
    }

    public void color(float r, float g, float b, float a) {
        state.color(r, g, b, a);
        add(Op.COLOR, r, g, b, a, null);
    }

    /** 負なら周りの明るさに戻す */
    public void brightness(int packed) {
        scriptBrightness = true;
        add(Op.BRIGHTNESS, packed, 0, 0, 0, null);
    }

    /** 場所の明るさ。後で引き直せる */
    public void sampledBrightness(int packed, double x, double y, double z) {
        add(Op.BRIGHTNESS, packed, 0, 0, 0, new double[]{x, y, z});
    }

    /** 変わったら true */
    public boolean resampleBrightness(BrightnessSampler sampler) {
        boolean changed = false;
        for (Cmd cmd : getCommands()) {
            if (cmd.op != Op.BRIGHTNESS || !(cmd.payload instanceof double[] at)) continue;
            int light = sampler.sample(at[0], at[1], at[2]);
            if (light == (int) cmd.a) continue;
            cmd.a = light;
            mix(light);
            changed = true;
        }
        return changed;
    }

    public void bindTexture(ResourceLocation texture) { add(Op.BIND_TEXTURE, texture); }
    public void loadName(int name) { add(Op.LOAD_NAME, name); }

    /** 次の描画がどの部品か */
    public void partsRef(Object parts) { partsRef = parts; }

    /**
     * モデルの部品を描く。リストの中では材質が決まる (本家)
     * @param names 使い回す物を渡す。null なら全部
     */
    public void renderGroups(Set<String> names, PolygonModel model, int material) {
        add(Op.RENDER_GROUPS, material, list ? 1 : 0, 0, 0, names);
        cmds.get(size - 1).model = model;
        mix(System.identityHashCode(model));
    }

    /** 中身が同じ集合を 1 つにする */
    public static Set<String> sharedNames(Set<String> names) {
        Set<String> shared = SHARED_NAMES.get(names);
        if (shared != null) return shared;
        Set<String> copy = Collections.unmodifiableSet(new LinkedHashSet<>(names));
        shared = SHARED_NAMES.putIfAbsent(copy, copy);
        return shared == null ? copy : shared;
    }

    public void drawTess(TessDraw draw) { add(Op.DRAW_TESS, draw); }
    public void drawModelGroup(GroupObject group, boolean smoothing) { add(Op.DRAW_MODEL_GROUP, smoothing ? 1 : 0, 0, 0, 0, group); }
    /** text: 文字か Component */
    public void drawText(Object text, float x, float y, int color, boolean shadow) {
        add(Op.DRAW_TEXT, new TextDraw(text, x, y, color, shadow));
    }
    public void renderBlock(Object block, float x, float y, float z) { add(Op.RENDER_BLOCK, x, y, z, 0, block); }
    public void renderItem(ItemStack stack, int seed) { add(Op.RENDER_ITEM, new ItemDraw(stack.copy(), seed)); }
    public void renderGuiItem(ItemStack stack, int x, int y, boolean decorations, String text, Object font, float depth) {
        add(Op.RENDER_GUI_ITEM, new GuiItemDraw(stack.copy(), x, y, decorations, text, font, depth));
    }

    public void renderTile(BlockEntity tile, float x, float y, float z, float partialTick) {
        add(Op.RENDER_TILE, x, y, z, 0, new TileDraw(tile, partialTick));
    }
    public void renderEntity(Entity entity, float x, float y, float z, float yaw, float partialTick) {
        add(Op.RENDER_ENTITY, x, y, z, 0, new EntityDraw(entity, yaw, partialTick));
    }

    public void nativeDraw(NativeDraw draw) { add(Op.NATIVE, draw); }

    /** ディスプレイリストを今の状態で実行する */
    public void call(GLRecorder list) {
        if (list == this) return;
        for (Cmd cmd : list.getCommands()) {
            switch (cmd.op) {
                case STATE -> ((LegacyRenderState.Change) cmd.payload).apply(state);
                case COLOR -> color(cmd.a, cmd.b, cmd.c, cmd.d);
                default -> {
                    partsRef = cmd.partsRef;
                    scriptBrightness |= cmd.op == Op.BRIGHTNESS;
                    add(cmd.op, cmd.a, cmd.b, cmd.c, cmd.d, cmd.payload);
                    Cmd added = cmds.get(size - 1);
                    added.model = cmd.model;
                    if (added.shader == null) added.shader = cmd.shader;
                }
            }
        }
    }

    private static float finite(float value, float fallback) { return Float.isFinite(value) ? value : fallback; }

    private void mix(long value) {
        content = (content ^ value) * 0x9E3779B97F4A7C15L;
        content ^= content >>> 32;
    }

    private static long key(Cmd cmd) {
        long key = cmd.op.ordinal() + 31L * System.identityHashCode(cmd.state);
        key = key * 0x100000001B3L ^ Float.floatToRawIntBits(cmd.a);
        key = key * 0x100000001B3L ^ Float.floatToRawIntBits(cmd.b);
        key = key * 0x100000001B3L ^ Float.floatToRawIntBits(cmd.c);
        key = key * 0x100000001B3L ^ Float.floatToRawIntBits(cmd.d);
        return cmd.payload == null ? key : key * 0x100000001B3L ^ payloadKey(cmd.payload);
    }

    private static int payloadKey(Object payload) {
        return switch (payload) {
            case null -> 0;
            case float[] values -> Arrays.hashCode(values);
            case double[] values -> Arrays.hashCode(values);
            case TessDraw draw -> 31 * (31 * (31 * (31 * draw.mode + Arrays.hashCode(draw.verts)) + Arrays.hashCode(draw.normals))
                + Arrays.hashCode(draw.lights)) + Boolean.hashCode(draw.useCurrentColor);
            case ItemDraw item -> 31 * itemKey(item.stack) + item.seed;
            case GuiItemDraw item -> Objects.hash(itemKey(item.stack), item.x, item.y, item.decorations, item.text,
                System.identityHashCode(item.font), item.depth);
            case TileDraw draw -> Objects.hash(System.identityHashCode(draw.tile), draw.partialTick);
            case EntityDraw draw -> Objects.hash(System.identityHashCode(draw.entity), draw.yaw, draw.partialTick);
            case Integer name -> name;
            case ResourceLocation texture -> texture.hashCode();
            case TextDraw text -> text.hashCode();
            case Quaternionf turn -> turn.hashCode();
            case BlockState block -> block.hashCode();
            // 名前とモデルは使い回す物
            default -> System.identityHashCode(payload);
        };
    }

    private static int itemKey(ItemStack stack) { return 31 * ItemStack.hashItemAndComponents(stack) + stack.getCount(); }
}
