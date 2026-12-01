package jp.ngt.rtm.render;

import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.ngtlib.renderer.GLRecorder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.script.ScriptEngine;

/** jp.ngt.rtm.render.PartsRenderer (rail */
public class PartsRenderer implements com.portofino.realtrainmodunofficial.client.ActionPartsHost {
    public static java.util.Calendar CALENDAR = java.util.Calendar.getInstance();

    // script API (getTick/getSystemTime/getMCTime ) …
    private static boolean timeAccessed;

    /** API ★public */
    public static void markTimeAccessed() {
        timeAccessed = true;
    }

    /** 1 renderingfront flag */
    public static void clearTimeAccessed() {
        timeAccessed = false;
    }

    /** front rendering API */
    public static boolean wasTimeAccessed() {
        return timeAccessed;
    }

    /** PACKAGE_NAME: script renderClass */
    public static final String PACKAGE_NAME = "jp.ngt.rtm.render";
    /** rendererMap: renderClass → class */
    public static java.util.Map<String, Class<?>> rendererMap = new java.util.HashMap<>();
    /** BRIGHTNESS_RATE: value count */
    protected static final double BRIGHTNESS_RATE = 1.0D / 256.0D;
    protected static final boolean DEBUG = false;
    /** DIV_NUM: count */
    protected static final byte DIV_NUM = 32;
    /** ANGLE: DIV_NUM 1 angle ( ) */
    protected static final float ANGLE = (float) (Math.PI * 2.0D / (double) DIV_NUM);

    protected ScriptEngine script;
    /** modelObj (KaizPatchX PartsRenderer.jav */
    protected ModelObject modelObj = new ModelObject(null);
    protected Object modelSet;
    protected final java.util.List<Parts> partsList = new java.util.ArrayList<>();
    protected final java.util.Map<Integer, Object> dataMap = new java.util.HashMap<>();

    /** targetsList: possible (ActionParts) list */
    protected final java.util.List<Parts> targetsList = new java.util.ArrayList<>();
    /** hittedEntity: vehicle */
    public Object hittedEntity;
    /** hittedParts: vehicle */
    protected final java.util.Map<Object, Parts> hittedParts = new java.util.HashMap<>();

    /** material renderingpath current material ID (script directlyreference) */
    public int currentMatId;
    public int currentPass;

    /** render script exception ★ model transparent */
    private boolean scriptFailed;

    public PartsRenderer(String... par1) {
    }

    /** script execute exception #scriptFailed */
    protected void execRenderScript(Object entity, int pass, float partialTick) {
        if (this.script == null) {
            return;
        }
        // ★ : render function only modelrendering otherwise exception
        // log renderingprocessing (script to )
        try {
            jp.ngt.ngtlib.io.ScriptUtil.doScriptFunction(this.script, "render", entity, pass, partialTick);
        } catch (Throwable t) {
            Throwable cause = t.getCause() != null ? t.getCause() : t;
            if (cause instanceof NoSuchMethodException
                    && String.valueOf(cause.getMessage()).contains("render")) {
                return; // render 関数が無いだけ = 素モデル描画 (本家仕様)
            }
            String key = pass + "|" + cause;
            if (this.loggedScriptFailures.size() < 32 && this.loggedScriptFailures.add(key)) {
                com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                        "[RTMU] 描画スクリプト内で例外 (描画は継続) pass={} script={}: {}",
                        pass, this.scriptName == null ? "?" : this.scriptName, String.valueOf(cause));
            }
        }
    }

    /** alreadylog failure (pass, exception) */
    private final java.util.Set<String> loggedScriptFailures = new java.util.HashSet<>();

    /** log for script */
    public String scriptName;

    /** render failure flag down */
    public boolean consumeScriptFailure() {
        boolean failed = this.scriptFailed;
        this.scriptFailed = false;
        return failed;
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
                // init script
                if (!(cause instanceof NoSuchMethodException)) {
                    // ★ init register constant script exception …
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

    /** targetsList: possible (ActionParts) list */
    @Override
    public java.util.List<Parts> getTargetsList() {
        return this.targetsList;
    }

    /** ActionPartsPicker for: groupvertex polygonmodel */
    @Override
    public jp.ngt.ngtlib.renderer.model.PolygonModel getPolygonModel() {
        return this.modelObj != null ? this.modelObj.model : null;
    }

    /** hittedParts / hittedEntity update (script reference ) */
    @Override
    public void setHoveredParts(Object entity, Parts part) {
        this.hittedEntity = entity;
        if (part != null) {
            this.hittedParts.put(entity, part);
        } else {
            this.hittedParts.remove(entity);
        }
    }

    /** modelObj Nashorn propertyreference getter */
    public ModelObject getModelObj() {
        return this.modelObj;
    }

    public Parts registerParts(Parts par1) {
        this.partsList.add(par1);
        // Legacy behavior.
        if (par1 != null && par1.isActionParts()) {
            par1.id = this.targetsList.size() + 1;
            this.targetsList.add(par1);
        }
        return par1;
    }

    /** getRendererWithScript(ResourceLocation pa */
    public static PartsRenderer getRendererWithScript(Object resource, String... args)
            throws ReflectiveOperationException {
        if (resource instanceof ScriptEngine se) {
            return getRendererWithScript(se, args);
        }
        String script = jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getScript(resource);
        if (script == null || script.isBlank()) {
            return null;
        }
        ScriptEngine se = jp.ngt.ngtlib.io.ScriptUtil.doScript(
                com.portofino.realtrainmodunofficial.script.PackScriptSource.PRELUDE
                        + com.portofino.realtrainmodunofficial.script.PackScriptSource.prepare(script, String.valueOf(resource)));
        return getRendererWithScript(se, args);
    }

    /** getRendererWithScript: script renderClass */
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
        PartsRenderer renderer = (PartsRenderer) clazz
                .getConstructor(String[].class).newInstance((Object) args);
        renderer.setScript(se);
        if (se != null) {
            se.put("renderer", renderer);
        }
        return renderer;
    }

    /** coordinates rotation (GL ) */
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

    /** sigmoid(float) */
    public float sigmoid(float par1) {
        if (par1 == 1.0F || par1 == 0.0F) {
            return par1;
        }
        float f0 = (par1 - 0.5F) * 5.0F;
        float f1 = (float) ((double) f0 / Math.sqrt(1.0D + (double) f0 * (double) f0));
        return (f1 + 1.0F) * 0.5F;
    }

    /** RailPartsRendererBase API vehicle/ */
    public void renderStaticParts(Object tile, double x, double y, double z) {
    }

    public String getModelName() {
        if (this.modelSet instanceof jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> set
                && set.getConfig() instanceof jp.ngt.rtm.modelpack.cfg.ModelConfig cfg) {
            return cfg.getName();
        }
        return "";
    }

    /** PartsRenderer.getColor: ResourceState.colo */
    public int getColor(Object entity) {
        if (entity instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity io) {
            return io.getWireColor();
        }
        // Legacy behavior.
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
        this.dataMap.put(id, value);
    }

    public void renderLightEffect(Object normal, double[] pos, float rL, float rS,
                                  float length, int color, int type, boolean reverse) {
        if (pos == null || pos.length < 3) {
            return;
        }
        renderLightEffectS(normal, pos[0], pos[1], pos[2], rL, rS, length, color, type, reverse);
    }

    /** PartsRenderer.renderLightEffectS */
    public static void renderLightEffectS(Object normal, double x, double y, double z,
                                          float rL, float rS, float length, int color, int type, boolean reverse) {
        GLRecorder recorder = GLRecorder.active();
        if (recorder == null) {
            return;
        }
        jp.ngt.ngtlib.math.Vec3 viewerVec =
            normal instanceof jp.ngt.ngtlib.math.Vec3 ? getViewerVec(x, y, z) : null;
        if (viewerVec != null) {
            // = key
            recorder.markViewDependent();
        }
        // Legacy behavior.
        recorder.brightness(0xF000F0);
        for (com.portofino.realtrainmodunofficial.client.render.LightEffectGeometry.Piece p
                : com.portofino.realtrainmodunofficial.client.render.LightEffectGeometry.compute(
                    normal, viewerVec, rL, rS, length, color, type, reverse)) {
            recorder.drawTess(new GLRecorder.TessDraw(p.mode, p.verts, true));
        }
        // rendering return (original enableLighting)
        recorder.brightness(-1);
    }

    /** Parts.render from (GLRecorder ) */
    public void recordRenderParts(String objName) {
        GLRecorder r = GLRecorder.active();
        if (r != null) {
            r.renderParts(objName);
        }
    }

    /** Parts.render from — name Set 1 */
    public void recordRenderPartsSet(java.util.Set<String> normalizedNames) {
        this.recordRenderPartsSet(normalizedNames, null);
    }

    /** Parts instance color (ActionParts) … */
    public void recordRenderPartsSet(java.util.Set<String> normalizedNames, Object partsRef) {
        GLRecorder r = GLRecorder.active();
        if (r != null) {
            r.partsRef(partsRef);
            r.renderGroups(normalizedNames);
        }
    }

    public void bindTexture(Object texture) {
        // GLRecorder BIND_TEXTURE (null default )
        jp.ngt.ngtlib.util.NGTUtilClient.bindTexture(texture);
    }

    /** (NPC/vehiclescript ) */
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

    /** rendering (driving ) player */
    public float getPlayerYaw() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        return mc.player != null ? mc.player.getYRot() : 0.0F;
    }

    /** (1.7.10) PartsRenderer.getPlayerYaw(entity) */
    /** RTM 1.7.10 compatibility: entity (yaw) */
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

    /** Empty legacy slots are null, including native Ite… */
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

    /** world.getLightBrightnessForSkyBlocks */
    public int getBrightness(Object world, double x, double y, double z) {
        if (world instanceof Level level) {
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

    /** GLHelper.disableLighting/enableLighting */
    public void disableLighting() {
        jp.ngt.ngtlib.renderer.GLHelper.disableLighting();
    }

    public void enableLighting() {
        jp.ngt.ngtlib.renderer.GLHelper.enableLighting();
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

    /** PartsRenderer.spawnParticle: (string) */
    public void spawnParticle(Object entity, String name, double posX, double posY, double posZ,
                              double speedX, double speedY, double speedZ) {
        Level level = getWorld(entity);
        if (level != null && level.isClientSide) {
            level.addParticle(jp.ngt.mccompat.EnumParticleTypes.particleByLegacyName(name),
                    posX, posY, posZ, speedX, speedY, speedZ);
        }
    }

    public void debug(String msg, Object... args) {
        jp.ngt.ngtlib.io.NGTLog.debug(msg, args);
    }

    public void debug(String msg) {
        jp.ngt.ngtlib.io.NGTLog.debug(msg);
    }

    /** originalpreRender: if */
    public void preRender(Object t, boolean smoothing, boolean culling, float par3) {
    }

    /** originalpostRender: if */
    public void postRender(Object t, boolean smoothing, boolean culling, float par3) {
    }

    /** originalrender: class implementation */
    public void render(Object t, int pass, float partialTick) {
        this.currentPass = pass;
        this.execRenderScript(t, pass, partialTick);
    }

    /** originalgetViewerVec: coordinates→ */
    public static jp.ngt.ngtlib.math.Vec3 getViewerVec(double x, double y, double z) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        net.minecraft.world.entity.Entity viewer = mc.getCameraEntity() != null ? mc.getCameraEntity() : mc.player;
        if (viewer == null) {
            return new jp.ngt.ngtlib.math.Vec3(0.0D, 1.0D, 0.0D);
        }
        return new jp.ngt.ngtlib.math.Vec3(
            viewer.getX() - x, viewer.getEyeY() - y, viewer.getZ() - z);
    }

    /** originalvalidPath: set exists */
    public boolean validPath(String path) {
        return path != null && !path.isBlank()
            && jp.ngt.ngtlib.io.NGTFileLoader.findAsset(path) != null;
    }



    /** originalTileEntityPartsRenderer.getMetadatacompatibility */
    public int getMetadata(Object tile) {
        if (tile instanceof BlockEntity be && be.getLevel() != null) {
            return jp.ngt.ngtlib.block.BlockUtil.getMetadata(be.getLevel(),
                be.getBlockPos().getX(), be.getBlockPos().getY(), be.getBlockPos().getZ());
        }
        return 0;
    }


    /** rotateAndRender: coordinates 3 rotation from */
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


    // ---- ★GraalJS compatibility (Nashorn Double→float convert GraalJS ) ----

    /** GraalJS for: Double argument axis string/ */
    public void rotate(double angle, Object axis, double x, double y, double z) {
        char c = String.valueOf(axis).charAt(0);
        this.rotate((float) angle, c, (float) x, (float) y, (float) z);
    }

    /** GraalJS for */
    public void rotateAndRender(Parts parts, double x, double y, double z,
                                double rotationX, double rotationY, double rotationZ) {
        this.rotateAndRender(parts, (float) x, (float) y, (float) z,
                (float) rotationX, (float) rotationY, (float) rotationZ);
    }



    // ==== ★GraalJS compatibility (tools/generate_graaljs_overloads.py generate) ====
    /** ★GraalJS compatibility (generate) */
    public void rotate(double angle, String axis, double x, double y, double z) {
    this.rotate((float) angle, String.valueOf(axis).charAt(0), (float) x, (float) y, (float) z);
    }

    /** ★GraalJS compatibility (generate) */
    public void renderLightEffect(Object normal, double[] pos, double rL, double rS, double length, double color, double type, boolean reverse) {
    this.renderLightEffect(normal, pos, (float) rL, (float) rS, (float) length, (int) color, (int) type, reverse);
    }

}
