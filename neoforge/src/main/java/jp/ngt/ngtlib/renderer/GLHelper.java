package jp.ngt.ngtlib.renderer;

/** 本家 GLHelper */
@SuppressWarnings("unused")
public final class GLHelper {
    private GLHelper() {
    }

    public static final GLHelper INSTANCE=new GLHelper();
    public static final jp.ngt.ngtlib.util.Locker LOCKER=new jp.ngt.ngtlib.util.Locker();

    public static void disableLighting() { GL11Facade.glDisable(GL11Facade.GL_LIGHTING); }
    public static void enableLighting() { GL11Facade.glEnable(GL11Facade.GL_LIGHTING); }

    public static void setLightmapMaxBrightness() {
        GLRecorder r = GLRecorder.active();
        if (r != null) {
            r.brightness(0xF000F0);
        }
    }

    public static void setBrightness(int packed) {
        GLRecorder r = GLRecorder.active();
        if (r != null) {
            r.brightness(packed);
        }
    }

    public static void setLightmapCoords(float u, float v) {
        GLRecorder r = GLRecorder.active();
        if (r != null) {
            r.brightness(((int) v << 16) | (int) u);
        }
    }

    public static void startMousePicking(float range) { LegacySelection.start(range); }
    public static int finishMousePicking() { return LegacySelection.finish(); }
    public static double getPickedObjDepth(int index) { return LegacySelection.hit(index).depth(); }
    public static int getPickedObjId(int index) { return LegacySelection.hit(index).id(); }

    private static final java.util.Map<Integer, GLRecorder> GL_LISTS =
        new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Set<DisplayList> LIST_HANDLES=java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static DisplayList handle(int value) { DisplayList list=new DisplayList(value); LIST_HANDLES.add(list); return list; }
    private static final java.util.concurrent.atomic.AtomicInteger NEXT_LIST_ID =
        new java.util.concurrent.atomic.AtomicInteger(1);
    private record Compilation(GLRecorder previous, int id) {}
    private static final ThreadLocal<java.util.Deque<Compilation>> COMPILATIONS=ThreadLocal.withInitial(java.util.ArrayDeque::new);

    public static DisplayList generateGLList() {
        return handle(NEXT_LIST_ID.getAndIncrement());
    }

    public static DisplayList generateGLList(Object previous) {
        return previous instanceof DisplayList list && GL_LISTS.containsKey(list.value) ? handle(list.value) : generateGLList();
    }

    public static void startCompile(DisplayList list) { startCompile(list.value); }

    public static void startCompile(int list) {
        if(list<=0) throw new IllegalArgumentException("Invalid display list");
        COMPILATIONS.get().push(new Compilation(GLRecorder.active(),list));
        GLRecorder rec = new GLRecorder(true);
        GL_LISTS.put(list, rec);
        GLRecorder.activate(rec);
    }

    public static void endCompile() {
        var stack=COMPILATIONS.get();
        if(stack.isEmpty()) throw new IllegalStateException("endCompile without startCompile");
        GLRecorder previous=stack.pop().previous();
        if(previous!=null) GLRecorder.activate(previous); else GLRecorder.deactivate();
        if(stack.isEmpty()) COMPILATIONS.remove();
    }

    public static boolean isGLList(int list) { return GL_LISTS.containsKey(list); }

    public static void callList(DisplayList list) { if(list!=null) callList(list.value); }

    public static void callList(int list) {
        GLRecorder current = GLRecorder.active();
        GLRecorder stored = GL_LISTS.get(list);
        if (current != null && stored != null) {
            current.call(stored);
        }
    }

    public static void deleteGLList(DisplayList list) { if(list!=null) { deleteGLList(list.value); list.value=0; } }

    public static void deleteGLList(int list) {
        GL_LISTS.remove(list);
    }

    public static void transform(double x, double y, double z, float yaw, float pitch, float roll) {
        GLRecorder r = GLRecorder.active();
        if (r != null) {
            r.translate((float) x, (float) y, (float) z);
            r.rotate(yaw, 0.0F, 1.0F, 0.0F);
            r.rotate(-pitch, 1.0F, 0.0F, 0.0F);
            r.rotate(roll, 0.0F, 0.0F, 1.0F);
        }
    }

    public static void preMoveTexUV(float u, float v) {
        LegacyRenderState.current().pushTexture(u,v);
    }

    public static void postMoveTexUV() {
        LegacyRenderState.current().popTexture();
    }

    public static void setColor(int rgb, int alpha) {
        float r = (rgb >> 16 & 0xFF) / 255.0F;
        float g = (rgb >> 8 & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;
        float a = alpha / 255.0F;
        jp.ngt.ngtlib.renderer.GLRecorder rec = jp.ngt.ngtlib.renderer.GLRecorder.active();
        if (rec != null) {
            rec.color(r, g, b, a);
        }
    }

    /** 消した番号の片付け。形は消した時に捨ててある */
    public static void clearGLList() {
        LIST_HANDLES.removeIf(list -> list.value == 0);
    }

    public static void initGLList() {
        LIST_HANDLES.forEach(list->list.value=0); LIST_HANDLES.clear();
        GL_LISTS.clear();
    }

    public static boolean isCompiling() {
        return !COMPILATIONS.get().isEmpty();
    }

    public static boolean isValid(Object par1) {
        return par1 instanceof DisplayList list ? list.value>0 : par1 instanceof Number number && number.intValue()>0;
    }

    public static int getShaderProgram(String vsh, String fsh) {
        return LegacyShaderProgram.create(vsh,fsh);
    }

    /** 1.12.2: 深度 → 距離 */
    public static double getRealDistance(double distance) {
        double near = 0.05D;
        double far = net.minecraft.client.Minecraft.getInstance().gameRenderer.getDepthFar();
        return 2.0D * near * far / (far + near - (2.0D * distance - 1.0D) * (far - near));
    }

    /** 1.12.2: 旧 OpenGL の明るさの補間の印。エンジンはいつも補間するので切り替える物が無い */
    public static void beginLightGradientState() {
    }

    public static void endLightGradientState() {
    }

    /** 1.12.2: 頂点を取っておく物 */
    public static GLObject generateVAO(int size) {
        return generateVA();
    }

    public static VBO generateVBO(int size) {
        return new VBO(NEXT_LIST_ID.getAndIncrement(), size);
    }

    public static VertexArray2 generateVA() {
        return new VertexArray2(NEXT_LIST_ID.getAndIncrement());
    }

    /** 1.12.2: ブロックの絵の大きさ */
    public static int getBlockTextureWidth() {
        return BlockAtlas.size().getWidth();
    }

    public static int getBlockTextureHeight() {
        return BlockAtlas.size().getHeight();
    }

    /** ARGB */
    public static java.nio.IntBuffer getBlockTexture(int width, int height) {
        return BlockAtlas.pixels(width, height);
    }

    public static void checkGLError(String message) {
        jp.ngt.ngtlib.util.NGTUtilClient.checkGLError(message);
    }

    public static void checkGLError(String message, boolean silent) {
        jp.ngt.ngtlib.util.NGTUtilClient.checkGLError(message, silent);
    }
}
