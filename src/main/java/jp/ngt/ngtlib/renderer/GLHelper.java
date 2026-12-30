package jp.ngt.ngtlib.renderer;

/** jp.ngt.ngtlib.renderer.GLHelper scriptcompatibility */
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

    // ---- (NGTO Builder use) ----…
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

    /** old generateGLList(null) call (argument unused) */
    public static DisplayList generateGLList(Object previous) {
        return previous instanceof DisplayList list && GL_LISTS.containsKey(list.value) ? handle(list.value) : generateGLList();
    }

    public static void startCompile(DisplayList list) { startCompile(list.value); }

    public static void startCompile(int list) {
        if(list<=0) throw new IllegalArgumentException("Invalid display list");
        COMPILATIONS.get().push(new Compilation(GLRecorder.active(),list));
        GLRecorder rec = new GLRecorder();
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
            current.appendFrom(stored);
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

    // ---- texture UV (direction /rotation ) ---- texture movement …
    public static void preMoveTexUV(float u, float v) {
        LegacyRenderState.current().pushTexture(u,v);
    }

    public static void postMoveTexUV() {
        LegacyRenderState.current().popTexture();
    }

    /** originalsetColor: 0xRRGGBB + alpha(0-255) currentcolor set (GLRe… */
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

    /** originalclearGLList: 1.21 GL use forno-op */
    public static void clearGLList() {
    }

    /** discard */
    public static void initGLList() {
        LIST_HANDLES.forEach(list->list.value=0); LIST_HANDLES.clear();
        GL_LISTS.clear();
    }

    /** current display */
    public static boolean isCompiling() {
        return !COMPILATIONS.get().isEmpty();
    }

    /** originalisValid(DisplayList) */
    public static boolean isValid(Object par1) {
        return par1 instanceof DisplayList list ? list.value>0 : par1 instanceof Number number && number.intValue()>0;
    }

    /** Compile, link and validate source strings in the… */
    public static int getShaderProgram(String vsh, String fsh) {
        return LegacyShaderProgram.create(vsh,fsh);
    }

    /** (1.12.2) 深度の値から実際の距離を求める */
    public static double getRealDistance(double distance) {
        double near = 0.05D;
        double far = net.minecraft.client.Minecraft.getInstance().gameRenderer.getDepthFar();
        return 2.0D * near * far / (far + near - (2.0D * distance - 1.0D) * (far - near));
    }

    /** (1.12.2) 明るさのなめらかな補間。こちらでは描画側が常に行う */
    public static void beginLightGradientState() {
    }

    public static void endLightGradientState() {
    }
}
