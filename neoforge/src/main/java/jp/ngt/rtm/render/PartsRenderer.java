package jp.ngt.rtm.render;

import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.GLHelper;
import jp.ngt.ngtlib.renderer.GLRecorder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.script.ScriptEngine;

/** 描画スクリプトの土台 */
public class PartsRenderer {
    public static java.util.Calendar CALENDAR = java.util.Calendar.getInstance();

    private static boolean timeAccessed;

    public static void markTimeAccessed() {
        timeAccessed = true;
    }

    public static void clearTimeAccessed() {
        timeAccessed = false;
    }

    public static boolean wasTimeAccessed() {
        return timeAccessed;
    }

    public static final String PACKAGE_NAME = "jp.ngt.rtm.render";
    public static final net.minecraft.resources.ResourceLocation TEX_LIGHT =
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("rtm", "textures/effect/light.png");
    public static java.util.Map<String, Class<?>> rendererMap = new java.util.HashMap<>();
    protected static final double BRIGHTNESS_RATE = 1.0D / 256.0D;
    protected static final boolean DEBUG = false;
    protected static final byte DIV_NUM = 32;
    protected static final float ANGLE = (float) (Math.PI * 2.0D / (double) DIV_NUM);

    protected ScriptEngine script;
    protected ModelObject modelObj = new ModelObject();
    protected Object modelSet;
    protected final java.util.List<Parts> partsList = new java.util.ArrayList<>();
    protected final java.util.Map<Integer, Object> dataMap = new java.util.HashMap<>();

    protected final java.util.List<ActionParts> targetsList = new java.util.ArrayList<>();
    public Object hittedEntity;
    protected final java.util.Map<Object, ActionParts> hittedParts = new java.util.WeakHashMap<>();
    private int mouseHoldCount, dragStartPos;

    public int currentMatId;
    public int currentPass;

    /** 例外の出たパス (ビット) */
    private int failedPasses;

    public PartsRenderer(String... par1) {
    }

    protected void execRenderScript(Object entity, int pass, float partialTick) {
        if (this.script == null) {
            return;
        }
        try {
            this.failedPasses &= ~(1 << pass);
            jp.ngt.ngtlib.io.ScriptUtil.doScriptFunction(this.script, "render", entity, pass, partialTick);
        } catch (Throwable t) {
            this.failedPasses |= 1 << pass;
            Throwable cause = t.getCause() != null ? t.getCause() : t;
            if (cause instanceof NoSuchMethodException
                    && String.valueOf(cause.getMessage()).contains("render")) {
                return; // render が無ければ素のモデル (本家)
            }
            this.logFailure("render " + pass, cause);
        }
    }

    /** 同じ失敗は 1 回だけ */
    private void logFailure(String where, Throwable cause) {
        if (this.loggedScriptFailures.size() < 32 && this.loggedScriptFailures.add(where + cause)) {
            com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                "[RTMU] スクリプト内で例外 {} script={}: {}", where, this.scriptName, String.valueOf(cause));
        }
    }

    private final java.util.Set<String> loggedScriptFailures = new java.util.HashSet<>();

    public String scriptName;

    public boolean failedInPass(int pass) {
        return (this.failedPasses & 1 << pass) != 0;
    }

    public void setScript(ScriptEngine se) {
        this.script = se;
    }

    public void setScript(ScriptEngine engine, Object resource) {
        this.setScript(engine);
    }

    public ScriptEngine getScript() {
        return this.script;
    }

    public void init(Object modelSet, Object modelObject) {
        this.modelSet = modelSet;
        if (modelObject instanceof ModelObject mo) {
            this.modelObj = mo;
        }
        if (this.script != null) {
            try {
                ScriptUtil.doScriptFunction(this.script, "init", modelSet, this.modelObj);
            } catch (Throwable t) {
                Throwable cause = t.getCause() != null ? t.getCause() : t;
                if (!(cause instanceof NoSuchMethodException)) {
                    com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                        "[RTMU] スクリプトの init が落ちました script={}: {}",
                        this.scriptName == null ? "?" : this.scriptName, String.valueOf(cause));
                }
            }
        }
        this.partsList.forEach(parts -> parts.init(this));
    }

    public ModelObject getModelObject() {
        return this.modelObj;
    }

    public jp.ngt.ngtlib.renderer.model.PolygonModel getPolygonModel() {
        return this.modelObj.model;
    }

    /** モデルの JSON の smoothing */
    public boolean smoothing() {
        return this.modelSet instanceof jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> set
            && set.getConfig() instanceof jp.ngt.rtm.modelpack.cfg.ModelConfig config && config.smoothing;
    }

    /** 押せる部品があるか */
    public boolean hasActionParts() {
        return !this.targetsList.isEmpty();
    }

    /** 枠を付ける部品 */
    public ActionParts hovered() {
        return this.hittedParts.get(this.hittedEntity);
    }

    public boolean shouldRenderOutline(Object entity) {
        return this.hittedEntity == entity && this.hittedParts.get(entity) != null;
    }

    static boolean rightDown() {
        Minecraft mc = Minecraft.getInstance();
        return mc.screen == null && org.lwjgl.glfw.GLFW.glfwGetMouseButton(mc.getWindow().getWindow(),
            org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_RIGHT) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
    }

    /**
     * 視線の先の部品を選び、右クリックを伝える。
     * @param aimed 形が画面の中央に重なるか
     */
    public void pick(Object t, float partialTick, boolean aimed) {
        int hits = 0;
        if (aimed) {
            this.currentPass = RenderPass.PICK.id;
            GLHelper.startMousePicking(1.0F);
            try {
                this.execRenderScript(t, RenderPass.PICK.id, partialTick);
            } finally {
                hits = GLHelper.finishMousePicking();
            }
        }
        // 右クリック中は選んだ部品のまま
        ActionParts parts = hits > 0 ? this.nearest(hits) : rightDown() ? this.hittedParts.get(t) : null;
        if (parts != null) {
            this.hittedEntity = t;
        }
        this.hittedParts.put(t, parts);
        this.checkMouseAction(t);
    }

    private ActionParts nearest(int hits) {
        int id = 0;
        double depth = Double.MAX_VALUE;
        for (int i = 0; i < hits; i++) {
            if (GLHelper.getPickedObjDepth(i) < depth) {
                depth = GLHelper.getPickedObjDepth(i);
                id = GLHelper.getPickedObjId(i);
            }
        }
        return id > 0 && id <= this.targetsList.size() ? this.targetsList.get(id - 1) : null;
    }

    private void checkMouseAction(Object t) {
        if (!rightDown()) {
            this.mouseHoldCount = 0;
            return;
        }
        ActionParts parts = this.hittedParts.get(t);
        if (parts == null || this.hittedEntity != t) {
            return;
        }
        boolean first = this.mouseHoldCount++ == 0;
        if (parts.behavior == ActionType.TOGGLE) {
            if (first) {
                this.execAction("onRightClick", t, parts);
            }
            return;
        }
        // 本家は上が正
        var mouse = Minecraft.getInstance().mouseHandler;
        int at = (int) (parts.behavior == ActionType.DRAG_X ? mouse.xpos() : -mouse.ypos());
        if (first) {
            this.dragStartPos = at;
        }
        this.execAction("onRightDrag", t, parts, at - this.dragStartPos);
    }

    private void execAction(String function, Object... args) {
        try {
            ScriptUtil.doScriptFunction(this.script, function, args);
        } catch (Exception e) {
            this.logFailure(function, e.getCause() != null ? e.getCause() : e);
        }
    }

    public ModelObject getModelObj() {
        return this.modelObj;
    }

    public Parts registerParts(Parts par1) {
        this.partsList.add(par1);
        if (par1 instanceof ActionParts action) {
            action.id = this.targetsList.size() + 1;
            this.targetsList.add(action);
        }
        return par1;
    }

    public static PartsRenderer getRendererWithScript(Object resource, String... args)
            throws ReflectiveOperationException {
        if (resource instanceof ScriptEngine se) {
            return getRendererWithScript(se, args);
        }
        String script = jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getScript(resource);
        if (script == null || script.isBlank()) {
            return null;
        }
        ScriptEngine se = jp.ngt.ngtlib.io.ScriptUtil.doScript(script, String.valueOf(resource));
        return getRendererWithScript(se, args);
    }

    public static PartsRenderer getRendererWithScript(ScriptEngine se, String... args)
            throws ReflectiveOperationException {
        String className = se == null ? null : String.valueOf(se.get("renderClass"));
        Class<?> clazz = className == null || className.isEmpty() || "null".equals(className)
                ? PartsRenderer.class
                : rendererMap.computeIfAbsent(className, n -> {
                    try {
                        return Class.forName(n.contains(".") ? n : PACKAGE_NAME + "." + n);
                    } catch (ClassNotFoundException e) {
                        return PartsRenderer.class;
                    }
                });
        PartsRenderer renderer;
        try {
            renderer = (PartsRenderer) clazz.getConstructor(String[].class).newInstance((Object) args);
        } catch (NoSuchMethodException e) {
            renderer = (PartsRenderer) clazz.getDeclaredConstructor().newInstance();
        }
        renderer.setScript(se);
        if (se != null) {
            se.put("renderer", renderer);
        }
        return renderer;
    }

    public void rotate(float angle, char axis, float x, float y, float z) {
        GLRecorder r = GLRecorder.active();
        if (r == null) {
            return;
        }
        r.translate(x, y, z);
        switch (axis) {
            case 'X' -> r.rotate(angle, 1.0F, 0.0F, 0.0F);
            case 'Y' -> r.rotate(angle, 0.0F, 1.0F, 0.0F);
            case 'Z' -> r.rotate(angle, 0.0F, 0.0F, 1.0F);
            default -> {
            }
        }
        r.translate(-x, -y, -z);
    }

    public float sigmoid(float par1) {
        if (par1 == 1.0F || par1 == 0.0F) {
            return par1;
        }
        float f0 = (par1 - 0.5F) * 5.0F;
        float f1 = (float) ((double) f0 / Math.sqrt(1.0D + (double) f0 * (double) f0));
        return (f1 + 1.0F) * 0.5F;
    }

    public void renderStaticParts(Object tile, double x, double y, double z) {
    }

    public String getModelName() {
        if (this.modelSet instanceof jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> set
                && set.getConfig() instanceof jp.ngt.rtm.modelpack.cfg.ModelConfig cfg) {
            return cfg.getName();
        }
        return "";
    }

    public int getColor(Object entity) {
        if (entity instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity io) {
            return io.getWireColor();
        }
        if (entity instanceof jp.ngt.rtm.modelpack.IModelSelector selector
                && selector.getResourceState() instanceof jp.ngt.rtm.modelpack.state.ResourceState state) {
            return state.color;
        }
        return 16777215;
    }

    public int getMCTime() {
        markTimeAccessed();
        Level level = Minecraft.getInstance().level;
        return level == null ? 0 : (int) (level.getDayTime() % 24000L);
    }

    public int getMCHour() {
        return ((this.getMCTime() / 1000) + 6) % 24;
    }

    public int getMCMinute() {
        return (int) ((float) (this.getMCTime() % 1000) * 0.06F);
    }

    public int getSystemTime() {
        markTimeAccessed();
        return (int) ((System.currentTimeMillis() / 1000L) % 86400L);
    }

    public long getSystemTimeMillis() {
        markTimeAccessed();
        return System.currentTimeMillis();
    }
    public int getSystemHour() {
        markTimeAccessed();
        return CALENDAR.get(java.util.Calendar.HOUR_OF_DAY);
    }

    public int getSystemMinute() {
        markTimeAccessed();
        return CALENDAR.get(java.util.Calendar.MINUTE);
    }

    public int getSystemSecond() {
        markTimeAccessed();
        return CALENDAR.get(java.util.Calendar.SECOND);
    }

    public int getSystemMillisecond() {
        markTimeAccessed();
        CALENDAR.setTimeInMillis(System.currentTimeMillis());
        return CALENDAR.get(java.util.Calendar.MILLISECOND);
    }

    public Object getData(int id) {
        Object v = this.dataMap.get(id);
        return v != null ? v : 0;
    }

    public void setData(int id, Object value) {
        // 時刻を使うので毎フレーム実行
        markTimeAccessed();
        this.dataMap.put(id, value);
    }

    public void renderLightEffect(Object normal, double[] pos, float rL, float rS,
                                  float length, int color, int type, boolean reverse) {
        if (pos == null || pos.length < 3) {
            return;
        }
        GL11Facade.glDisable(GL11Facade.GL_CULL_FACE);
        GLHelper.disableLighting();
        GLHelper.setLightmapMaxBrightness();
        GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
        GL11Facade.glShadeModel(GL11Facade.GL_SMOOTH);
        GL11Facade.glDisable(GL11Facade.GL_ALPHA_TEST);
        GL11Facade.glEnable(GL11Facade.GL_BLEND);
        GL11Facade.glBlendFunc(GL11Facade.GL_SRC_ALPHA, GL11Facade.GL_ONE);
        GL11Facade.glDepthMask(false);

        renderLightEffectS(normal, pos[0], pos[1], pos[2], rL, rS, length, color, type, reverse);

        GL11Facade.glDepthMask(true);
        GL11Facade.glDisable(GL11Facade.GL_BLEND);
        GL11Facade.glShadeModel(GL11Facade.GL_FLAT);
        GL11Facade.glEnable(GL11Facade.GL_ALPHA_TEST);
        GL11Facade.glEnable(GL11Facade.GL_TEXTURE_2D);
        GLHelper.enableLighting();
        GL11Facade.glColor4f(1.0D, 1.0D, 1.0D, 1.0D);
        GL11Facade.glEnable(GL11Facade.GL_CULL_FACE);
    }

    public static void renderLightEffectS(Object normal, double x, double y, double z,
                                          float rL, float rS, float length, int color, int type, boolean reverse) {
        GLRecorder recorder = GLRecorder.active();
        if (recorder == null) {
            return;
        }
        jp.ngt.ngtlib.math.Vec3 viewer = normal instanceof jp.ngt.ngtlib.math.Vec3 ? getViewerVec(x, y, z) : null;
        if (viewer != null) {
            recorder.markViewDependent();
        }
        for (var piece : com.portofino.realtrainmodunofficial.client.render.LightEffectGeometry.compute(
                normal, viewer, rL, rS, length, color, type, reverse)) {
            recorder.drawTess(new GLRecorder.TessDraw(piece.mode, piece.verts));
        }
    }

    public void bindTexture(Object texture) {
        jp.ngt.ngtlib.util.NGTUtilClient.bindTexture(texture);
    }

    public boolean isRidden(Object entity) {
        if (entity instanceof net.minecraft.world.entity.Entity e) {
            return !e.getPassengers().isEmpty();
        }
        return false;
    }

    public boolean isPowered(Object entity) {
        if (entity instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity be) {
            return be.isPowered();
        }
        if (entity instanceof BlockEntity be) {
            Level lvl = be.getLevel();
            if (lvl != null) {
                return lvl.hasNeighborSignal(be.getBlockPos());
            }
        }
        return false;
    }

    public float getPlayerYaw() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        return mc.player != null ? mc.player.getYRot() : 0.0F;
    }

    public float getYaw(Object entity) {
        if (entity instanceof net.minecraft.world.entity.Entity e) {
            return e.getYRot();
        }
        return 0.0F;
    }

    public float getPlayerYaw(Object entity) {
        try {
            if (entity instanceof net.minecraft.world.entity.Entity e) {
                if (e.getControllingPassenger() instanceof net.minecraft.world.entity.LivingEntity living) {
                    return living.getYRot();
                }
                java.util.List<net.minecraft.world.entity.Entity> passengers = e.getPassengers();
                if (!passengers.isEmpty()
                        && passengers.get(0) instanceof net.minecraft.world.entity.LivingEntity living) {
                    return living.getYRot();
                }
                return e.getYRot();
            }
        } catch (Throwable ignored) {
        }
        return this.getPlayerYaw();
    }

    public Object getInventoryItem(Object entity, int slot) {
        return jp.ngt.ngtlib.renderer.LegacyItemRenderer.inventoryItem(entity,slot);
    }

    public int getStackSize(Object stack) {
        var nativeStack=jp.ngt.mccompat.ItemStackCompat.unwrap(stack);
        return nativeStack==null ? 0 : nativeStack.getCount();
    }

    public void renderItem(Object entity, Object item) {
        jp.ngt.ngtlib.renderer.LegacyItemRenderer.INSTANCE.renderItem(entity,item,0);
    }

    public int getBrightness(Object world, double x, double y, double z) {
        Level level = world instanceof Level l ? l
                : world instanceof jp.ngt.mccompat.WorldCompat wc ? wc.getLevel() : null;
        if (level != null) {
            BlockPos pos = new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
            return net.minecraft.client.renderer.LevelRenderer.getLightColor(level, pos);
        }
        return 0xF000F0;
    }

    public void setBrightness(int packedLight) {
        GLRecorder r = GLRecorder.active();
        if (r != null) {
            r.brightness(packedLight);
        }
    }

    public void disableLighting() {
        GLHelper.disableLighting();
    }

    public void enableLighting() {
        GLHelper.enableLighting();
    }

    public Level getWorld(Object tile) {
        if (tile instanceof BlockEntity be) {
            return be.getLevel();
        }
        return Minecraft.getInstance().level;
    }

    public int getX(Object tile) {
        return tile instanceof BlockEntity be ? be.getBlockPos().getX() : 0;
    }

    public int getY(Object tile) {
        return tile instanceof BlockEntity be ? be.getBlockPos().getY() : 0;
    }

    public int getZ(Object tile) {
        return tile instanceof BlockEntity be ? be.getBlockPos().getZ() : 0;
    }

    public double sigmoid(double x, double c) {
        return NGTMath.sigmoid(x, c);
    }

    public void spawnParticle(Object entity, String name, double posX, double posY, double posZ,
                              double speedX, double speedY, double speedZ) {
        Level level = getWorld(entity);
        if (level != null && level.isClientSide) {
            level.addParticle(jp.ngt.mccompat.EnumParticleTypes.particleByLegacyName(name),
                    posX, posY, posZ, speedX, speedY, speedZ);
        }
    }

    public void playSound(Object entity, String name, double posX, double posY, double posZ,
                          float volume, float pitch, boolean distanceDelay) {
        jp.ngt.ngtlib.util.MCWrapperClient.playSound(this.getWorld(entity), name, posX, posY, posZ,
                volume, pitch, distanceDelay);
    }

    public void debug(String msg, Object... args) {
        jp.ngt.ngtlib.io.NGTLog.debug(msg, args);
    }

    public void debug(String msg) {
        jp.ngt.ngtlib.io.NGTLog.debug(msg);
    }

    public void preRender(Object t, boolean smoothing, boolean culling, float par3) {
    }

    public void postRender(Object t, boolean smoothing, boolean culling, float par3) {
    }

    public void render(Object t, int pass, float partialTick) {
        this.currentPass = pass;
        this.execRenderScript(t, pass, partialTick);
    }

    public static jp.ngt.ngtlib.math.Vec3 getViewerVec(double x, double y, double z) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        net.minecraft.world.entity.Entity viewer = mc.getCameraEntity() != null ? mc.getCameraEntity() : mc.player;
        if (viewer == null) {
            return new jp.ngt.ngtlib.math.Vec3(0.0D, 1.0D, 0.0D);
        }
        return new jp.ngt.ngtlib.math.Vec3(
            viewer.getX() - x, viewer.getEyeY() - y, viewer.getZ() - z);
    }

    public boolean validPath(String path) {
        return path != null && !path.isBlank()
            && jp.ngt.ngtlib.io.NGTFileLoader.findAsset(path) != null;
    }

    public int getMetadata(Object tile) {
        if (tile instanceof BlockEntity be && be.getLevel() != null) {
            return jp.ngt.ngtlib.block.BlockUtil.getMetadata(be.getLevel(),
                be.getBlockPos().getX(), be.getBlockPos().getY(), be.getBlockPos().getZ());
        }
        return 0;
    }

    public void rotateAndRender(Parts parts, float x, float y, float z,
                                float rotationX, float rotationY, float rotationZ) {
        GLRecorder r = GLRecorder.active();
        if (r == null || parts == null) {
            return;
        }
        r.push();
        r.translate(x, y, z);
        r.rotate((float) Math.toDegrees(rotationZ), 0.0F, 0.0F, 1.0F);
        r.rotate((float) Math.toDegrees(rotationY), 0.0F, 1.0F, 0.0F);
        r.rotate((float) Math.toDegrees(rotationX), 1.0F, 0.0F, 0.0F);
        r.translate(-x, -y, -z);
        parts.render(this);
        r.pop();
    }
}
