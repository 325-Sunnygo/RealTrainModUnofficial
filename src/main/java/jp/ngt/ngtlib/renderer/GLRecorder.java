package jp.ngt.ngtlib.renderer;

import java.util.ArrayList;
import java.util.List;

/** script GL11 call PoseStack play buffer */
public final class GLRecorder {

    public enum Op {
        PUSH, POP, TRANSLATE, ROTATE, SCALE, MULT_MATRIX, LOAD_MATRIX, PROJECTION, COLOR_MASK, DRAW_TEXT, COLOR, BRIGHTNESS, RENDER_PARTS, RENDER_GROUPS,
        /** texture (payload: ResourceLocation, null=default … */
        BIND_TEXTURE,
        /** NGTTessellator rendering (payload: TessDraw) */
        DRAW_TESS,
        /** ModelLoader PolygonModel grouprendering (payload: O… */
        DRAW_MODEL_GROUP,
        /** BlockState rendering (payload: BlockState a/b/c… */
        RENDER_BLOCK, RENDER_ITEM, RENDER_GUI_ITEM, LOAD_NAME
    }

    public record TextDraw(String text,float x,float y,int color,boolean shadow) {}
    public void colorMask(boolean r,boolean g,boolean b,boolean a) {addCmd(Op.COLOR_MASK,r?1:0,g?1:0,b?1:0,a?1:0,null);}
    public void drawText(String text,float x,float y,int color,boolean shadow) {addCmd(Op.DRAW_TEXT,0,0,0,0,null,new TextDraw(text,x,y,color,shadow));}
    public void loadMatrix(float[] matrix) {addCmd(Op.LOAD_MATRIX,0,0,0,0,null,matrix.clone());}
    public void projection(float[] matrix) {addCmd(Op.PROJECTION,0,0,0,0,null,matrix.clone());}
    public final LegacyMatrixState matrices = new LegacyMatrixState(this);
    public void loadName(int name) { addCmd(Op.LOAD_NAME,0,0,0,0,null,Integer.valueOf(name)); }

    public record GuiItemDraw(net.minecraft.world.item.ItemStack stack, int x, int y, boolean decorations, String text, Object font, float depth) {}
    public void renderGuiItem(net.minecraft.world.item.ItemStack stack,int x,int y,boolean decorations,String text,Object font,float depth) {
        addCmd(Op.RENDER_GUI_ITEM,0,0,0,0,null,new GuiItemDraw(stack.copy(),x,y,decorations,text,font,depth));
    }

    public record ItemDraw(net.minecraft.world.item.ItemStack stack, int seed) {}

    public void renderItem(net.minecraft.world.item.ItemStack stack,int seed) {
        addCmd(Op.RENDER_ITEM,0,0,0,0,null,new ItemDraw(stack.copy(),seed));
    }

    /** NGTTessellator.draw */
    public static final class TessDraw {
        public final int mode;
        public final float[] verts;
        /** (GL_SRC_ALPHA, GL_ONE) */
        public final boolean additive;
        public final float[] normals;
        public final boolean cullFront;
        public final boolean useCurrentColor;

        public TessDraw(int mode, float[] verts) {
            this(mode, verts, false, false);
        }

        public TessDraw(int mode, float[] verts, boolean additive) {
            this(mode, verts, additive, false);
        }

        public TessDraw(int mode, float[] verts, boolean additive, boolean cullFront) {
            this(mode,verts,additive,cullFront,null);
        }

        public TessDraw(int mode, float[] verts, boolean additive, boolean cullFront, float[] normals) {
            this(mode,verts,additive,cullFront,normals,false);
        }
        public TessDraw(int mode, float[] verts, boolean additive, boolean cullFront, float[] normals, boolean useCurrentColor) {
            this.useCurrentColor=useCurrentColor;
            this.normals = normals;
            this.mode = mode;
            this.verts = verts;
            this.additive = additive;
            this.cullFront = cullFront;
        }
    }

    /** 1 ★ for final */
    public static final class Cmd {
        public Op op;
        public float a, b, c, d;
        public String name;
        public Object payload;
        /** RENDER_PARTS / RENDER_GROUPS jp.ngt.rtm.rend… */
        public Object partsRef;
        public LegacyRenderState.Snapshot state;

        Cmd(Op op, float a, float b, float c, float d, String name) {
            this(op, a, b, c, d, name, null);
        }

        Cmd(Op op, float a, float b, float c, float d, String name, Object payload) {
            set(op, a, b, c, d, name, payload);
        }

        void set(Op op, float a, float b, float c, float d, String name, Object payload) {
            this.op = op;
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
            this.name = name;
            this.payload = payload;
            this.partsRef = null;
            this.state = null;
        }
    }

    private static final ThreadLocal<GLRecorder> ACTIVE = new ThreadLocal<>();

    private final List<Cmd> cmds = new ArrayList<>();
    private final LegacyRenderState state = new LegacyRenderState();
    public LegacyRenderState state() { return this.state; }

    public static GLRecorder active() {
        return ACTIVE.get();
    }

    public static void activate(GLRecorder recorder) {
        ACTIVE.set(recorder);
    }

    public static void deactivate() {
        GL11Facade.resetImmediate();
        ACTIVE.remove();
    }

    /** value front contentKey / hasGeometry / has… */
    private int contentHash = 1;
    private boolean geometry;
    private boolean tess;
    /** (renderLightEffect normal … */
    private boolean viewDependent;

    /** count (cmds.size forarray ) */
    private int size;

    /** RENDER_PARTS/RENDER_GROUPS Parts instance… */
    private Object pendingPartsRef;

    /** rear RENDER_PARTS/RENDER_GROUPS Parts instance … */
    public void partsRef(Object parts) {
        this.pendingPartsRef = parts;
    }

    /** from for */
    private void add(Cmd cmd) {
        addCmd(cmd.op, cmd.a, cmd.b, cmd.c, cmd.d, cmd.name, cmd.payload, cmd.state);
        // color for instancereference
        if (cmd.partsRef != null && this.size > 0) {
            this.cmds.get(this.size - 1).partsRef = cmd.partsRef;
        }
    }

    /** payload */
    private void addCmd(Op op, float a, float b, float c, float d, String name) {
        addCmd(op, a, b, c, d, name, null);
    }

    /** */
    private void addCmd(Op op, float a, float b, float c, float d, String name, Object payload) {
        boolean geometry = op == Op.RENDER_PARTS || op == Op.RENDER_GROUPS || op == Op.DRAW_MODEL_GROUP
                || op == Op.DRAW_TEXT || op == Op.DRAW_TESS || op == Op.RENDER_BLOCK || op == Op.RENDER_ITEM || op == Op.RENDER_GUI_ITEM;
        addCmd(op, a, b, c, d, name, payload, geometry ? this.state.snapshot() : null);
    }

    private void addCmd(Op op, float a, float b, float c, float d, String name, Object payload,
                        LegacyRenderState.Snapshot state) {
        Cmd cmd;
        if (this.size < this.cmds.size()) {
            cmd = this.cmds.get(this.size);
            cmd.set(op, a, b, c, d, name, payload);
        } else {
            cmd = new Cmd(op, a, b, c, d, name, payload);
            this.cmds.add(cmd);
        }
        this.size++;
        // Parts instancereference 1 ( )
        cmd.partsRef = this.pendingPartsRef;
        this.pendingPartsRef = null;
        cmd.state = state;
        this.contentHash = 31 * this.contentHash + cmdKey(cmd);
        if (state != null && !this.brightnessSet) {
            this.ambientBrightness = true;
        }
        switch (op) {
            case RENDER_PARTS, RENDER_GROUPS, DRAW_MODEL_GROUP, RENDER_BLOCK, RENDER_ITEM, RENDER_GUI_ITEM, DRAW_TEXT -> this.geometry = true;
            case DRAW_TESS -> {
                this.geometry = true;
                this.tess = true;
            }
            default -> {
            }
        }
    }

    public void clear() {
        // ★array Cmd writeposition return
        this.state.clear();
        this.matrices.clear();
        this.size = 0;
        this.contentHash = 1;
        this.geometry = false;
        this.tess = false;
        this.viewDependent = false;
        this.lightSignature = 0L;
        this.scriptBrightness = false;
        this.ambientBrightness = false;
        this.brightnessSet = false;
        this.pendingPartsRef = null;
    }

    /** range */
    public List<Cmd> getCommands() {
        return this.size == this.cmds.size() ? this.cmds : this.cmds.subList(0, this.size);
    }

    public boolean isEmpty() {
        return this.size == 0;
    }

    /** 1 (PUSH/TRANSLATE/…) … */
    public boolean hasGeometry() {
        return this.geometry;
    }

    /** NGTTessellator rendering (DRAW_TESS) 1 include */
    public boolean hasTess() {
        return this.tess;
    }

    public void push() {
        this.addCmd(Op.PUSH, 0, 0, 0, 0, null);
    }

    public void pop() {
        this.addCmd(Op.POP, 0, 0, 0, 0, null);
    }

    /** NaN/Inf script implementation undefined→NaN … */
    private static float finite(float v) {
        return Float.isFinite(v) ? v : 0.0F;
    }

    public void translate(float x, float y, float z) {
        this.addCmd(Op.TRANSLATE, finite(x), finite(y), finite(z), 0, null);
    }

    public void rotate(float deg, float x, float y, float z) {
        deg = finite(deg);
        x = finite(x);
        y = finite(y);
        z = finite(z);
        // play Quaternion generate avoid (payload)
        org.joml.Quaternionf quat = null;
        org.joml.Vector3f axis = new org.joml.Vector3f(x, y, z);
        if (axis.lengthSquared() > 1.0e-6F) {
            axis.normalize();
            quat = new org.joml.Quaternionf().rotationAxis(deg * ((float) Math.PI / 180.0F), axis);
        }
        this.addCmd(Op.ROTATE, deg, x, y, z, null, quat);
    }

    /** glMultMatrix 16 payload play … */
    public void multMatrix(float[] matrix) {
        if (matrix == null || matrix.length < 16) {
            return;
        }
        for (float v : matrix) {
            if (!Float.isFinite(v)) {
                return;
            }
        }
        this.addCmd(Op.MULT_MATRIX, 0, 0, 0, 0, null, matrix.clone());
    }

    public void scale(float x, float y, float z) {
        // NaN/Inf 0 (0 )
        float sx = Float.isFinite(x) ? x : 1.0F;
        float sy = Float.isFinite(y) ? y : 1.0F;
        float sz = Float.isFinite(z) ? z : 1.0F;
        this.addCmd(Op.SCALE, sx, sy, sz, 0, null);
    }

    public void color(float r, float g, float b, float a) {
        this.state().color(r,g,b,a);
        this.addCmd(Op.COLOR, r, g, b, a, null);
    }

    /** brightness brightness vertex world … */
    private long lightSignature;

    public long getLightSignature() {
        return this.lightSignature;
    }

    /** スクリプトが自分で決めた明るさ。ワールドから引き直すことはできない。 */
    private boolean scriptBrightness;
    /** 明るさ指定より前に形状がある = 呼び出し側の明るさで描かれる。 */
    private boolean ambientBrightness;
    private boolean brightnessSet;

    public interface BrightnessSampler {
        int sample(double x, double y, double z);
    }

    public boolean hasScriptBrightness() {
        return this.scriptBrightness;
    }

    public boolean usesAmbientBrightness() {
        return this.ambientBrightness;
    }

    /** ワールド座標から引いた明るさ。座標を残し、明るさの変化だけなら #resampleBrightness で更新できる。 */
    public void sampledBrightness(int packedLight, double x, double y, double z) {
        this.brightnessSet = true;
        this.addCmd(Op.BRIGHTNESS, packedLight, 0, 0, 0, null, new double[]{x, y, z});
    }

    /** @return 1 つでも変わったら true */
    public boolean resampleBrightness(BrightnessSampler sampler) {
        boolean changed = false;
        for (int i = 0; i < this.size; i++) {
            Cmd cmd = this.cmds.get(i);
            if (cmd.op == Op.BRIGHTNESS && cmd.payload instanceof double[] at) {
                int light = sampler.sample(at[0], at[1], at[2]);
                if (light != (int) cmd.a) {
                    cmd.a = light;
                    changed = true;
                }
            }
        }
        return changed;
    }

    public void brightness(int packedLight) {
        this.scriptBrightness = true;
        this.brightnessSet = packedLight >= 0;
        this.lightSignature = this.lightSignature * 31L + packedLight;
        this.addCmd(Op.BRIGHTNESS, packedLight, 0, 0, 0, null);
    }

    public void renderParts(String objName) {
        // 描画側は名前集合の同一性で結合メッシュを引くので、同じ名前には常に同じ集合を渡す。
        java.util.Set<String> names = SINGLE_NAMES.computeIfAbsent(objName,
                n -> java.util.Set.of(n.trim().toLowerCase(java.util.Locale.ROOT)));
        this.addCmd(Op.RENDER_PARTS, 0, 0, 0, 0, objName, names);
    }

    private static final java.util.Map<String, java.util.Set<String>> SINGLE_NAMES =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Map<java.util.Set<String>, java.util.Set<String>> SHARED_NAMES =
            new java.util.concurrent.ConcurrentHashMap<>();

    /** 中身が同じ集合を 1 つのインスタンスにそろえる。 */
    public static java.util.Set<String> sharedNames(java.util.Set<String> names) {
        java.util.Set<String> shared = SHARED_NAMES.get(names);
        if (shared == null) {
            java.util.Set<String> copy = java.util.Collections.unmodifiableSet(new java.util.LinkedHashSet<>(names));
            shared = SHARED_NAMES.putIfAbsent(copy, copy);
            if (shared == null) {
                shared = copy;
            }
        }
        return shared;
    }

    /** group Set rendering (defaultrail for) */
    public void renderGroups(java.util.Set<String> normalizedNames) {
        this.addCmd(Op.RENDER_GROUPS, 0, 0, 0, 0, null, normalizedNames);
    }

    /** texture (null default ) */
    public void bindTexture(net.minecraft.resources.ResourceLocation texture) {
        this.addCmd(Op.BIND_TEXTURE, 0, 0, 0, 0, null, texture);
    }

    /** bindTexture path play texture check */
    public record TexBind(net.minecraft.resources.ResourceLocation location, String rawPath) {}

    public void bindTexture(net.minecraft.resources.ResourceLocation texture, String rawPath) {
        this.addCmd(Op.BIND_TEXTURE, 0, 0, 0, 0, null, new TexBind(texture, rawPath));
    }

    public void drawTess(TessDraw draw) {
        this.addCmd(Op.DRAW_TESS, 0, 0, 0, 0, null, draw);
    }

    /** block rendering ( for) */
    public void renderBlock(Object blockState, float x, float y, float z) {
        this.addCmd(Op.RENDER_BLOCK, x, y, z, 0, null, blockState);
    }

    /** (GLHelper callList for… */
    public void appendFrom(GLRecorder other) {
        if (other != null && other != this) {
            for (Cmd cmd : other.getCommands()) {
                add(cmd);
            }
        }
    }

    public void drawModelGroup(Object model, String groupName) {
        this.drawModelGroup(model, groupName, false);
    }

    /** play (VehicleScriptRenderers) vertexnormal normal */
    public void drawModelGroup(Object model, String groupName, boolean smoothing) {
        this.addCmd(Op.DRAW_MODEL_GROUP, smoothing ? 1.0F : 0.0F, 0, 0, 0, groupName, model);
    }

    /** inner from checkkey */
    public int contentKey() {
        return this.contentHash;
    }

    /** (normal renderLightEffect) */
    public void markViewDependent() {
        this.viewDependent = true;
    }

    public boolean isViewDependent() {
        return this.viewDependent;
    }

    /** value ( function) key front */
    public static int mixKey(int value) {
        int e = value;
        e *= 0x9E3779B1;
        e ^= e >>> 15;
        e *= 0x85EBCA6B;
        e ^= e >>> 13;
        return e;
    }

    /** Set inner key order ( ) */
    public static int setKey(java.util.Set<?> set) {
        if (set == null) {
            return 0;
        }
        int h = 0;
        for (Object element : set) {
            h += mixKey(element == null ? 0 : element.hashCode());
        }
        return 31 * h + set.size();
    }

    /** 1 inner */
    private static int cmdKey(Cmd cmd) {
        int key = 31 * cmd.op.ordinal() + java.util.Objects.hashCode(cmd.state);
        key = 31 * key + Float.floatToIntBits(cmd.a);
        key = 31 * key + Float.floatToIntBits(cmd.b);
        key = 31 * key + Float.floatToIntBits(cmd.c);
        key = 31 * key + Float.floatToIntBits(cmd.d);
        key = 31 * key + (cmd.name == null ? 0 : cmd.name.hashCode());
        key = 31 * key + payloadKey(cmd.payload);
        return key;
    }

    private static int payloadKey(Object payload) {
        if (payload == null) {
            return 0;
        }
        // Comment translated.
        if (payload instanceof Number number) return number.hashCode();
        if (payload instanceof java.util.Set<?> set) {
            // ★Set.hashCode
            return setKey(set);
        }
        if (payload instanceof double[] da) {
            return java.util.Arrays.hashCode(da);
        }
        if (payload instanceof float[] fa) {
            return java.util.Arrays.hashCode(fa);
        }
        if (payload instanceof GuiItemDraw item) {
            return java.util.Objects.hash(net.minecraft.world.item.ItemStack.hashItemAndComponents(item.stack()),item.stack().getCount(),item.x(),item.y(),item.decorations(),item.text(),System.identityHashCode(item.font()),item.depth());
        }
        if (payload instanceof ItemDraw item) {
            return 31 * (31 * net.minecraft.world.item.ItemStack.hashItemAndComponents(item.stack()) + item.stack().getCount()) + item.seed();
        }
        if (payload instanceof TessDraw td) {
            int hash = 31 * td.mode + java.util.Arrays.hashCode(td.verts);
            hash = 31 * hash + java.util.Arrays.hashCode(td.normals);
            hash = 31 * hash + Boolean.hashCode(td.additive);
            return 31 * (31 * hash + Boolean.hashCode(td.cullFront)) + Boolean.hashCode(td.useCurrentColor);
        }
        if (payload instanceof net.minecraft.resources.ResourceLocation
                || payload instanceof TexBind
                || payload instanceof org.joml.Quaternionf
                || payload instanceof net.minecraft.world.level.block.state.BlockState) {
            return payload.hashCode();
        }
        // model (DRAW_MODEL_GROUP payload) loadrear …
        return System.identityHashCode(payload);
    }
}
