package com.portofino.realtrainmodunofficial.script;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.ClientHooks;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.util.PackTextDecoder;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import net.minecraft.world.entity.player.Player;

import javax.script.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TrainScriptSystem {

    private static final String SCRIPT_PATH_KEY = "__ptScriptPath";

    /** JavaScript prelude prepended to user scripts. Defines NGTText and other helpers in pure JS. */
    private static final String SCRIPT_MODEL_KEY = "__ptScriptModel";
    private static TrainScriptSystem instance;
    private ScriptEngine engine;
    /** Exposes RTMCore.VERSION to scripts. The real class is the single source of truth. */
    private static final String SCRIPT_CORE_VERSION = jp.ngt.rtm.RTMCore.VERSION;
    private static final Set<String> REPORTED_SCRIPT_ERRORS = ConcurrentHashMap.newKeySet();

    // Compatibility shim classes previously used as JS reimplementation targets were removed (unified into real classes + PRELUDE).

    // Compatibility shim classes previously used as JS reimplementation targets were removed (unified into real classes + PRELUDE).

    private TrainScriptSystem() {
    }

    public static TrainScriptSystem getInstance() {
        if (instance == null) {
            instance = new TrainScriptSystem();
        }
        return instance;
    }

    public void initialize() {
        engine = createScriptEngine();
        if (engine == null) {
            RealTrainModUnofficial.LOGGER.warn("Nashorn script engine not available (org.openjdk.nashorn).");
        }
    }


    private static ScriptEngine getScriptEngine() {
        TrainScriptSystem system = getInstance();
        if (system.engine != null) {
            return system.engine;
        }

        return createScriptEngine();
    }

    /** Script engine uses only the jp.ngt.ngtlib.io.ScriptUtil implementation. */
    private static ScriptEngine createScriptEngine() {
        return jp.ngt.ngtlib.io.ScriptUtil.createEngine();
    }







    public static ScriptEngine loadStandaloneScript(String scriptPath, String script, String modelName) {
        ScriptEngine scriptEngine = createScriptEngine();
        if (scriptEngine == null) {
            return null;
        }
        try {
            ScriptModelRenderer renderer = new ScriptModelRenderer(null, modelName);
            // Binding is renderer-only, matching the original contract (KaizPatchX ScriptUtil:…
            scriptEngine.put("renderer", renderer);
            scriptEngine.put("model", renderer.getModel());
            scriptEngine.put(SCRIPT_PATH_KEY, scriptPath == null ? "" : scriptPath);
            scriptEngine.put(SCRIPT_MODEL_KEY, modelName == null ? "" : modelName);
            // Server/sound scripts do not render (no GL calls), so they share the same pack-side context as vehicle rendering.
            scriptEngine.eval(PackScriptSource.PRELUDE + PackScriptSource.prepare(script, scriptPath));
            invokeScriptInit(scriptEngine, renderer);
            return scriptEngine;
        } catch (ScriptException e) {
            reportScriptError(scriptEngine, "load(standalone)", e);
            RealTrainModUnofficial.LOGGER.error("Failed to execute standalone script: {}", scriptPath, e);
        } catch (Exception e) {
            reportScriptError(scriptEngine, "load(standalone)", e);
            RealTrainModUnofficial.LOGGER.error("Unexpected error loading standalone script: {}", scriptPath, e);
        }
        return null;
    }

    private static String quoteJs(String value) {
        return "'" + value.replace("\\", "\\\\").replace("'", "\\'") + "'";
    }

    private static void invokeScriptInit(ScriptEngine scriptEngine, ScriptModelRenderer renderer) {
        Object initModel = renderer.getModel();
        // Used to distinguish silent exits (native/memory related). Emitted once per model.
        RealTrainModUnofficial.LOGGER.info("[RTMU] model script init: {}", renderer.getModelName());
        if (scriptEngine instanceof Invocable invocable) {
            try {
                invocable.invokeFunction("init", renderer, initModel);
                RealTrainModUnofficial.LOGGER.info("[RTMU] model script init done: {}", renderer.getModelName());
                return;
            } catch (NoSuchMethodException ignored) {
                try {
                    invocable.invokeFunction("init");
                    return;
                } catch (NoSuchMethodException ignored2) {
                    // no init function with either signature
                } catch (ScriptException e) {
                    RealTrainModUnofficial.LOGGER.error("Failed to invoke init(renderer, model) for model script", e);
                    return;
                } catch (RuntimeException e) {
                    RealTrainModUnofficial.LOGGER.warn("Old model script init failed; keeping script available for render fallback", e);
                    return;
                }
            } catch (ScriptException e) {
                RealTrainModUnofficial.LOGGER.error("Failed to invoke init for model script", e);
                return;
            } catch (RuntimeException e) {
                RealTrainModUnofficial.LOGGER.warn("Old model script init failed; keeping script available for render fallback", e);
                return;
            }
        }

        // The init() (no-arg) fallback was removed.
    }


    /** Faithful to the jp.ngt.ngtlib.io.ScriptUtil#doScriptIgnoreError behavior. */
    private static void reportScriptFailure(ScriptEngine scriptEngine, String phase, Throwable error) {
        if (scriptEngine == null) {
            return;
        }
        String key = System.identityHashCode(scriptEngine) + "\u0000" + phase;
        if (LOGGED_SCRIPT_FAILURES.add(key)) {
            reportScriptError(scriptEngine, phase, error);
        }
        noteScriptFailure(key, scriptEngine, phase, error);
    }

    // -------------------------------------------------…

    /** Like the , failed scripts are always retried on the next tick. */
    private static void noteScriptFailure(String key, ScriptEngine scriptEngine, String phase,
                                          Throwable error) {
        // reportScriptFailure logs once per (engine, phase).
    }

    /** The has no stopped state. Always returns false. */
    private static boolean isScriptDisabled(ScriptEngine scriptEngine, String phase) {
        return false;
    }

    private static void noteScriptSuccess(ScriptEngine scriptEngine, String phase) {
    }

    /** Set of (engine, phase) pairs that have already been logged. */
    private static final java.util.Set<String> LOGGED_SCRIPT_FAILURES =
        java.util.concurrent.ConcurrentHashMap.newKeySet();

    private static void reportScriptError(ScriptEngine scriptEngine, String phase, Throwable error) {
        if (scriptEngine == null || error == null) {
            return;
        }
        Object rawScriptPath = scriptEngine.get(SCRIPT_PATH_KEY);
        Object rawModelName = scriptEngine.get(SCRIPT_MODEL_KEY);
        String scriptPath = rawScriptPath == null ? "(unknown script)" : rawScriptPath.toString();
        String modelName = rawModelName == null ? "" : rawModelName.toString();
        String detail = error.getMessage();
        if (detail == null || detail.isBlank()) {
            detail = error.getClass().getSimpleName();
        }
        String summary = scriptPath
            + (modelName.isBlank() ? "" : " [" + modelName + "]")
            + " @ " + phase + " : " + detail;
        if (REPORTED_SCRIPT_ERRORS.add(summary)) {
            ClientHooks.showScriptErrorMessage(summary);
        }
    }

    /** Runs the sound script once per tick. A SoundScriptExecutor must be provided. */
    public static void invokeSoundScript(ScriptEngine scriptEngine, net.minecraft.world.entity.Entity train) {
        if (scriptEngine == null || train == null) {
            return;
        }
        SoundScriptExecutor su = train instanceof jp.ngt.rtm.entity.train.EntityTrainBase legacy
                ? legacy.getSoundUpdater()
                : new SoundScriptExecutor(train);
        su.updateAts();
        try {
            scriptEngine.put("executer", su);
            scriptEngine.put("executor", su);
            // In the original, su is also visible globally. Scripts may define onUpdate with no args or reference su from helper functions.
            scriptEngine.put("su", su);
        } catch (Throwable ignored) {
        }
        if (!(scriptEngine instanceof Invocable invocable)) {
            return;
        }
        // Legacy behavior.
        if (isScriptDisabled(scriptEngine, "onUpdate(su) [sound]")) {
            return;
        }
        try {
            invocable.invokeFunction("onUpdate", su);
            noteScriptSuccess(scriptEngine, "onUpdate(su) [sound]");
        } catch (NoSuchMethodException ignored) {
            // A sound script without onUpdate produces no sound in the original.
        } catch (Throwable e) {
            reportScriptFailure(scriptEngine, "onUpdate(su) [sound]", e);
        }
    }

    public static final class ScriptModelRenderer
            implements com.portofino.realtrainmodunofficial.client.ActionPartsHost {
        private final Object model;
        private final MqoModelLoader.MqoModel mqoModel;
        private final String defaultModelName;
        private PoseStack poseStack;
        private MultiBufferSource buffer;
        private int packedLight;
        private int basePackedLight;
        private boolean lightmapMaxForced;
        private int overlay;
        private int currentPass;
        private Object currentEntity;
        private net.minecraft.resources.ResourceLocation boundTexture;
        private float colorRed = 1.0F;
        private float colorGreen = 1.0F;
        private float colorBlue = 1.0F;
        private float colorAlpha = 1.0F;
        private boolean uvWindowActive;
        private float uvU0;
        private float uvV0;
        private float uvU1 = 1.0F;
        private float uvV1 = 1.0F;
        private boolean uvOffsetActive;
        private float uvOffsetU;
        private float uvOffsetV;
        private int matrixDepth = 0;
        private Vec3 scriptLocalOrigin = Vec3.ZERO;
        private final ArrayDeque<Vec3> scriptLocalStack = new ArrayDeque<>();
        private int renderPartsCalls = 0;
        private int renderedBatchCount = 0;
        private final Set<String> scriptedOpaqueGroups = new LinkedHashSet<>();
        private final Set<String> scriptedTranslucentGroups = new LinkedHashSet<>();
        // Emissive rendering (pass>=2) is a separate path used when lights are ON.
        private final Set<String> scriptedEmissiveGroups = new LinkedHashSet<>();
        // Tracks the first pass that rendered translucency (-1 = not rendered yet).
        private int firstTranslucentPass = -1;
        // Groups registered via registerParts during init —…
        private final Set<String> scriptRegisteredGroups = new LinkedHashSet<>();
        /** Parts/ActionParts passed to registerParts. */
        private final List<jp.ngt.rtm.render.Parts> scriptTargets = new ArrayList<>();
        /** PartsRenderer.hittedEntity / hittedParts (script-accessible hit state). */
        public Object hittedEntity;
        public final Map<Object, jp.ngt.rtm.render.Parts> hittedParts = new java.util.HashMap<>();
        private final Map<Long, Object> scriptData = new HashMap<>();
        private boolean replayCacheDisabledForFrame = false;
        private final List<TessVertex> tessellatorVertices = new ArrayList<>();
        private float tessColorRed = 1.0F;
        private float tessColorGreen = 1.0F;
        private float tessColorBlue = 1.0F;
        private float tessColorAlpha = 1.0F;
        private float tessNormalX = 0.0F;
        private float tessNormalY = 1.0F;
        private float tessNormalZ = 0.0F;
        private boolean tessNormalSet = false;

        private static final class TessVertex {
            final float x;
            final float y;
            final float z;
            final float u;
            final float v;

            TessVertex(float x, float y, float z, float u, float v) {
                this.x = x;
                this.y = y;
                this.z = z;
                this.u = u;
                this.v = v;
            }
        }

        // Deferred translucent rendering: queue translucent draws and flush after all opaque parts for correct ordering.
        private boolean deferTranslucent = false;
        private final List<DeferredTranslucent> deferredTranslucents = new ArrayList<>();

        private static final class DeferredTranslucent {
            final Set<String> groups;
            final int pass;
            final int packedLight;
            final int overlay;
            final float r, g, b, a;
            final net.minecraft.resources.ResourceLocation boundTexture;
            final org.joml.Matrix4f pose;
            final org.joml.Matrix3f normal;
            // UV window state (e.g. destination signs where CustomAnimator left setUvWindow active).
            final boolean uvWindowActive;
            final float uvU0, uvV0, uvU1, uvV1;
            DeferredTranslucent(Set<String> groups, int pass, int packedLight, int overlay,
                                float r, float g, float b, float a,
                                net.minecraft.resources.ResourceLocation boundTexture,
                                org.joml.Matrix4f pose, org.joml.Matrix3f normal,
                                boolean uvWindowActive, float uvU0, float uvV0, float uvU1, float uvV1) {
                this.groups = groups; this.pass = pass; this.packedLight = packedLight; this.overlay = overlay;
                this.r = r; this.g = g; this.b = b; this.a = a; this.boundTexture = boundTexture;
                this.pose = pose; this.normal = normal;
                this.uvWindowActive = uvWindowActive;
                this.uvU0 = uvU0; this.uvV0 = uvV0; this.uvU1 = uvU1; this.uvV1 = uvV1;
            }
        }

        public void setDeferTranslucent(boolean v) {
            this.deferTranslucent = v;
            if (!v) this.deferredTranslucents.clear();
        }

        /** Flush queued translucent rendering after all opaque rendering. */
        public void flushDeferredTranslucent(PoseStack poseStack, MultiBufferSource buffer) {
            if (deferredTranslucents.isEmpty() || mqoModel == null) return;
            boolean prevDefer = this.deferTranslucent;
            this.deferTranslucent = false; // flush 中は即描画 現在のコンテキストを退避
            int sPass = this.currentPass, sLight = this.packedLight, sOverlay = this.overlay;
            float sr = this.colorRed, sg = this.colorGreen, sb = this.colorBlue, sa = this.colorAlpha;
            net.minecraft.resources.ResourceLocation sTex = this.boundTexture;
            boolean sUvActive = this.uvWindowActive;
            float sUu0 = this.uvU0, sUv0 = this.uvV0, sUu1 = this.uvU1, sUv1 = this.uvV1;
            try {
                for (DeferredTranslucent d : deferredTranslucents) {
                    this.currentPass = d.pass;
                    this.packedLight = d.packedLight;
                    this.overlay = d.overlay;
                    this.colorRed = d.r; this.colorGreen = d.g; this.colorBlue = d.b; this.colorAlpha = d.a;
                    this.boundTexture = d.boundTexture;
                    // Restore UV window (for entries queued while setUvWindow was active, e.g. destination signs)
                    this.uvWindowActive = d.uvWindowActive;
                    this.uvU0 = d.uvU0; this.uvV0 = d.uvV0; this.uvU1 = d.uvU1; this.uvV1 = d.uvV1;
                    poseStack.pushPose();
                    try {
                        poseStack.last().pose().set(d.pose);
                        poseStack.last().normal().set(d.normal);
                        mqoModel.renderNamedGroups(poseStack, buffer, d.packedLight, d.overlay, true, d.groups, this);
                    } finally {
                        poseStack.popPose();
                    }
                }
            } finally {
                // Restore context
                this.currentPass = sPass; this.packedLight = sLight; this.overlay = sOverlay;
                this.colorRed = sr; this.colorGreen = sg; this.colorBlue = sb; this.colorAlpha = sa;
                this.boundTexture = sTex;
                this.uvWindowActive = sUvActive;
                this.uvU0 = sUu0; this.uvV0 = sUv0; this.uvU1 = sUu1; this.uvV1 = sUv1;
                this.deferTranslucent = prevDefer;
                deferredTranslucents.clear();
            }
        }

        /** Render translucent immediately or enqueue for deferred pass. Returns true if deferred. */
        private boolean enqueueOrDrawTranslucent(PoseStack poseStack, MultiBufferSource buffer,
                                                 int pass, Set<String> groups) {
            if (!deferTranslucent) return false;
            org.joml.Matrix4f pose = new org.joml.Matrix4f(poseStack.last().pose());
            org.joml.Matrix3f normal = new org.joml.Matrix3f(poseStack.last().normal());
            deferredTranslucents.add(new DeferredTranslucent(
                new LinkedHashSet<>(groups), pass, this.packedLight, this.overlay,
                this.colorRed, this.colorGreen, this.colorBlue, this.colorAlpha,
                this.boundTexture, pose, normal,
                this.uvWindowActive, this.uvU0, this.uvV0, this.uvU1, this.uvV1));
            return true;
        }

        // Script Replay Cache: replay recorded op list for identical-state frames to skip JS execution.
        public static final int OP_TRANSLATE = 1;
        public static final int OP_ROTATE_AXIS = 2;   // rotate(angle, axis, x, y, z)
        public static final int OP_ROTATE_FREE = 3;   // rotate(angle, x, y, z)
        public static final int OP_PUSH = 4;
        public static final int OP_POP = 5;
        public static final int OP_SCALE = 6;
        public static final int OP_RENDER_PARTS = 7;
        public static final int OP_SET_COLOR = 8;
        public static final int OP_RESET_COLOR = 9;
        public static final int OP_BIND_TEX = 10;
        public static final int OP_CLEAR_TEX = 11;
        public static final int OP_SET_UV_WINDOW = 12;
        public static final int OP_CLEAR_UV_WINDOW = 13;
        public static final int OP_SET_LIGHTMAP_MAX = 14;
        public static final int OP_BIND_LEGACY_ROLLSIGN = 15;
        public static final int OP_RENDER_TEXTURE_WINDOW = 16;
        public static final int OP_ENABLE_LIGHTING = 17;
        public static final int OP_SET_BRIGHTNESS = 18;

        public static final class OpList {
            int[] kinds = new int[32];
            float[] floats = new float[32 * 5];
            String[] strings = new String[32];
            char[] chars = new char[32];
            int size = 0;
            void add(int kind, float f0, float f1, float f2, float f3, float f4, String s, char c) {
                if (size == kinds.length) {
                    int n = size * 2;
                    kinds = java.util.Arrays.copyOf(kinds, n);
                    floats = java.util.Arrays.copyOf(floats, n * 5);
                    strings = java.util.Arrays.copyOf(strings, n);
                    chars = java.util.Arrays.copyOf(chars, n);
                }
                kinds[size] = kind;
                int b = size * 5;
                floats[b] = f0; floats[b+1] = f1; floats[b+2] = f2; floats[b+3] = f3; floats[b+4] = f4;
                strings[size] = s;
                chars[size] = c;
                size++;
            }
            void clear() { size = 0; }
        }

        // (passKey, stateHash) -> recording.
        private static final int REPLAY_CACHE_MAX = 256;
        private final Map<Long, OpList> replayCache = new java.util.LinkedHashMap<>(64, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<Long, OpList> e) {
                return size() > REPLAY_CACHE_MAX;
            }
        };
        private OpList currentRecording;  // null = recording off
        private boolean replaying = false;
        private long currentSignature = 0L;

        public boolean isReplaying() { return replaying; }

        private void recordOp(int kind, float f0, float f1, float f2, float f3, float f4, String s, char c) {
            if (currentRecording != null) {
                currentRecording.add(kind, f0, f1, f2, f3, f4, s, c);
            }
        }

        /** Compress pass+entity state into a long. Includes only values that affect branching. */
        public long computeReplaySignature(int pass, Object entity) {
            if (!(entity instanceof jp.ngt.rtm.entity.train.EntityTrainBase t)) return 0L;
            if (Math.abs(t.getSpeed()) > 0.001F) {
                return 0L;
            }
            int doorL = Math.round(t.doorMoveL * 32.0F);
            int doorR = Math.round(t.doorMoveR * 32.0F);
            int lightMode = t.getTrainStateData(jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Light.id);
            int notch = t.getNotch();
            int rev = t.getTrainDirection();
            int dest = t.getTrainStateData(jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Destination.id);
            int interior = t.getTrainStateData(jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_InteriorLight.id);
            long h = pass;
            h = h * 31 + doorL;
            h = h * 31 + doorR;
            h = h * 31 + lightMode;
            h = h * 31 + notch;
            h = h * 31 + rev;
            h = h * 31 + dest;
            h = h * 31 + interior;
            return h == 0L ? 1L : h;
        }

        public boolean tryReplayCachedScript(long signature) {
            if (signature == 0L) return false;
            OpList list = replayCache.get(signature);
            if (list == null) return false;
            replaying = true;
            try {
                executeOpList(list);
            } finally {
                replaying = false;
            }
            return true;
        }

        public void beginRecording(long signature) {
            replayCacheDisabledForFrame = false;
            if (signature == 0L) {
                currentRecording = null;
                currentSignature = 0L;
                return;
            }
            currentSignature = signature;
            OpList existing = replayCache.get(signature);
            if (existing == null) {
                existing = new OpList();
            } else {
                existing.clear();
            }
            currentRecording = existing;
        }

        public void endRecording(boolean keep) {
            if (currentRecording != null && keep && currentSignature != 0L && !replayCacheDisabledForFrame) {
                replayCache.put(currentSignature, currentRecording);
            }
            currentRecording = null;
            currentSignature = 0L;
            replayCacheDisabledForFrame = false;
        }

        public void disableReplayCacheForFrame() {
            replayCacheDisabledForFrame = true;
            currentRecording = null;
        }

        private void executeOpList(OpList list) {
            for (int i = 0; i < list.size; i++) {
                int k = list.kinds[i];
                int b = i * 5;
                float f0 = list.floats[b], f1 = list.floats[b+1], f2 = list.floats[b+2], f3 = list.floats[b+3], f4 = list.floats[b+4];
                String s = list.strings[i];
                switch (k) {
                    case OP_TRANSLATE -> translate(f0, f1, f2);
                    case OP_ROTATE_AXIS -> rotate(f0, String.valueOf(list.chars[i]), f1, f2, f3);
                    case OP_ROTATE_FREE -> rotate(f0, f1, f2, f3);
                    case OP_PUSH -> pushMatrix();
                    case OP_POP -> popMatrix();
                    case OP_SCALE -> scale(f0, f1, f2);
                    case OP_RENDER_PARTS -> renderParts(s);
                    case OP_SET_COLOR -> setColor(f0, f1, f2, f3);
                    case OP_RESET_COLOR -> resetColor();
                    case OP_BIND_TEX -> bindScriptTextureFromRecord(s, Math.round(f0));
                    case OP_CLEAR_TEX -> clearScriptTexture();
                    case OP_SET_UV_WINDOW -> setUvWindow(f0, f1, f2, f3);
                    case OP_CLEAR_UV_WINDOW -> clearUvWindow();
                    case OP_SET_LIGHTMAP_MAX -> setLightmapMaxBrightness();
                    case OP_SET_BRIGHTNESS -> setBrightness(Math.round(f0));
                    case OP_ENABLE_LIGHTING -> enableLighting();
                    case OP_RENDER_TEXTURE_WINDOW -> renderTextureWindowFromRecord(s, Math.round(f0), f1, f2, f3, f4);
                    default -> { /* skip */ }
                }
            }
        }

        private void bindScriptTextureFromRecord(String record, int frameIndex) {
            if (record == null || record.isBlank()) {
                clearScriptTexture();
                return;
            }
            String[] parts = record.split("\\n", 2);
            if (parts.length < 2 || parts[1].isBlank()) {
                clearScriptTexture();
                return;
            }
            bindScriptTexture(parts[0], parts[1], frameIndex);
        }

        // Cache for renderParts input -> parsed result. Near 100% hit rate assuming identical String instances.
        private final Map<String, ParsedGroupSet> renderPartsParseCache = new HashMap<>();

        // For emissive pass: track presentGroupNames per lightMode.

        // Precompiled regex for isEmissiveGroup (avoids recompiling on every call).
        private static final java.util.regex.Pattern DEST_N_PATTERN = java.util.regex.Pattern.compile("dest\\d+");
    // Cached reflection for SoundManager.playSoundScript (avoid lookup every call)
    private static volatile Class<?> CACHED_SOUND_MANAGER_CLASS;
    private static volatile java.lang.reflect.Method CACHED_PLAY_SOUND_SCRIPT_V3;
    private static volatile java.lang.reflect.Method CACHED_PLAY_SOUND_SCRIPT_V4;
        private static final java.util.regex.Pattern TYPE_N_PATTERN = java.util.regex.Pattern.compile("type\\d+");

        private static final class ParsedGroupSet {
            final List<String> filteredGroupNames;   // guide 除外後の元名前列
            final Set<String> normalizedNames;       // 正規化(lowercase trim) 後
            final Set<String> presentGroupNames;     // モデルに実在する正規化名
            final boolean legacyDisplaySelection;
            final boolean empty;
            final boolean hasAnyEmissiveGroup;       // filteredGroupNames に emissive が 1 つでもあるか
            ParsedGroupSet(List<String> filtered, Set<String> normalized, Set<String> present, boolean legacy, boolean hasEmissive) {
                this.filteredGroupNames = filtered;
                this.normalizedNames = normalized;
                this.presentGroupNames = present;
                this.legacyDisplaySelection = legacy;
                this.empty = filtered.isEmpty();
                this.hasAnyEmissiveGroup = hasEmissive;
            }
        }
        public final ScriptModelRenderer renderer = this;
        // RTM NGTRenderer/GLHelper aliases — scripts import…
        public final ScriptModelRenderer NGTRenderer = this;
        // NPC biped animation angles (set by setRotationAng…
        public float headAngleX, headAngleY, headAngleZ;
        public float bodyAngleX, bodyAngleY, bodyAngleZ;
        public float rightArmAngleX, rightArmAngleY, rightArmAngleZ;
        public float leftArmAngleX, leftArmAngleY, leftArmAngleZ;
        public float rightLegAngleX, rightLegAngleY, rightLegAngleZ;
        public float leftLegAngleX, leftLegAngleY, leftLegAngleZ;

        public ScriptModelRenderer(Object model, String defaultModelName) {
            this.model = model;
            this.mqoModel = model instanceof MqoModelLoader.MqoModel m ? m : null;
            this.defaultModelName = defaultModelName == null ? "" : defaultModelName;
        }

        // ---- API parity with the real PartsRenderer (to avoid missing methods on any path) ----

        /** preRender: default is no-op. */
        public void preRender(Object t, boolean smoothing, boolean culling, float partialTick) {
        }

        /** postRender: default is no-op. */
        public void postRender(Object t, boolean smoothing, boolean culling, float partialTick) {
        }

        /** getViewerVec: vector from target to viewer. */
        public static jp.ngt.ngtlib.math.Vec3 getViewerVec(double x, double y, double z) {
            return jp.ngt.rtm.render.PartsRenderer.getViewerVec(x, y, z);
        }

        /** validPath: checks whether the asset exists. */
        public boolean validPath(String path) {
            return path != null && !path.isBlank()
                    && jp.ngt.ngtlib.io.NGTFileLoader.findAsset(path) != null;
        }

        /** Active vehicle renderer (OpList path). */
        private static ScriptModelRenderer activeLightTarget;

        public static void setActiveLightTarget(ScriptModelRenderer renderer) {
            activeLightTarget = renderer;
        }

        public static void renderLightEffectS(Object normal, double x, double y, double z,
                                              float rL, float rS, float length,
                                              int color, int type, boolean reverse) {
            ScriptModelRenderer target = activeLightTarget;
            if (target != null) {
                target.renderLightEffect(normal, new double[]{x, y, z}, rL, rS, length, color, type, reverse);
                return;
            }
            jp.ngt.rtm.render.PartsRenderer.renderLightEffectS(
                normal, x, y, z, rL, rS, length, color, type, reverse);
        }

        /** Same argument signature as PartsRenderer.renderLightEffect. */
        public void renderLightEffect(Object normal, double[] pos, float rL, float rS,
                                      float length, int color, int type, boolean reverse) {
            if (pos == null || pos.length < 3 || poseStack == null || buffer == null) {
                return;
            }
            jp.ngt.ngtlib.math.Vec3 viewerVec =
                normal instanceof jp.ngt.ngtlib.math.Vec3
                    ? jp.ngt.rtm.render.PartsRenderer.getViewerVec(pos[0], pos[1], pos[2])
                    : null;
            com.mojang.blaze3d.vertex.VertexConsumer vc = buffer.getBuffer(
                com.portofino.realtrainmodunofficial.client.render.VehicleScriptRenderers.ADDITIVE_TESS);
            org.joml.Matrix4f mat = poseStack.last().pose();
            for (com.portofino.realtrainmodunofficial.client.render.LightEffectGeometry.Piece p
                    : com.portofino.realtrainmodunofficial.client.render.LightEffectGeometry.compute(
                        normal, viewerVec, rL, rS, length, color, type, reverse)) {
                emitLightPiece(vc, mat, p);
            }
        }

        /** Emit light geometry (stride 9) as immediate vertices. Additive blend + fullbright. */
        private void emitLightPiece(com.mojang.blaze3d.vertex.VertexConsumer vc,
                                    org.joml.Matrix4f mat,
                                    com.portofino.realtrainmodunofficial.client.render.LightEffectGeometry.Piece piece) {
            float[] v = piece.verts;
            int count = v.length / 9;
            if (piece.mode == com.portofino.realtrainmodunofficial.client.render.LightEffectGeometry.GL_TRIANGLES) {
                for (int t = 0; t + 2 < count; t += 3) {
                    emitLightVertex(vc, mat, v, t);
                    emitLightVertex(vc, mat, v, t + 1);
                    emitLightVertex(vc, mat, v, t + 2);
                }
            } else if (piece.mode == com.portofino.realtrainmodunofficial.client.render.LightEffectGeometry.GL_TRIANGLE_FAN) {
                for (int t = 1; t + 1 < count; t++) {
                    emitLightVertex(vc, mat, v, 0);
                    emitLightVertex(vc, mat, v, t);
                    emitLightVertex(vc, mat, v, t + 1);
                }
            }
        }

        private void emitLightVertex(com.mojang.blaze3d.vertex.VertexConsumer vc,
                                     org.joml.Matrix4f mat, float[] v, int index) {
            int o = index * 9;
            com.portofino.realtrainmodunofficial.client.render.VertexWriter.addVertex(vc, mat,
                    v[o], v[o + 1], v[o + 2])
                .setColor(v[o + 5], v[o + 6], v[o + 7], v[o + 8])
                .setUv(v[o + 3], v[o + 4])
                .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0)
                .setNormal(0.0F, 0.0F, 1.0F);
        }

        /** spawnParticle. */
        public void spawnParticle(Object entity, String name, double posX, double posY, double posZ,
                                  double speedX, double speedY, double speedZ) {
            net.minecraft.world.entity.Entity e =
                    jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(entity);
            if (e != null && e.level().isClientSide()) {
                e.level().addParticle(jp.ngt.mccompat.EnumParticleTypes.particleByLegacyName(name),
                        posX, posY, posZ, speedX, speedY, speedZ);
            }
        }

        public void debug(String msg) {
            jp.ngt.ngtlib.io.NGTLog.debug(msg);
        }

        /** getModelObj: getter for field-name access. */
        public Object getModelObj() {
            return this.getModelObject();
        }

        public Object getModel() {
            if (mqoModel != null) {
                return mqoModel.getScriptModel();
            }
            return model;
        }

        /** Returns the model object expected by legacy rende… */
        public Object getModelObject() {
            return getModel();
        }

        // ---- ActionPartsHost (ActionParts interaction on vehicle path, aligned with train path).

        @Override
        public List<jp.ngt.rtm.render.Parts> getTargetsList() {
            return this.scriptTargets;
        }

        @Override
        public jp.ngt.ngtlib.renderer.model.PolygonModel getPolygonModel() {
            if (this.mqoModel != null && this.mqoModel.getScriptModel() != null) {
                return this.mqoModel.getScriptModel().model;
            }
            return null;
        }

        @Override
        public javax.script.ScriptEngine getScript() {
            return this.mqoModel != null ? this.mqoModel.getScriptEngine() : null;
        }

        @Override
        public void setHoveredParts(Object entity, jp.ngt.rtm.render.Parts part) {
            this.hittedEntity = entity;
            if (part != null) {
                this.hittedParts.put(entity, part);
            } else {
                this.hittedParts.remove(entity);
            }
        }

        /** ActionParts.renderOutline: render outline of hovered part immediately. */
        public void renderActionOutline(jp.ngt.rtm.render.ActionParts ap, int color) {
            if (ap == null || poseStack == null || buffer == null) {
                return;
            }
            jp.ngt.ngtlib.renderer.model.GroupObject[] outline = ap.getOutlineModels(getPolygonModel());
            if (outline == null || outline.length == 0) {
                return;
            }
            // Legacy behavior.
            com.mojang.blaze3d.systems.RenderSystem.enableCull();
            org.lwjgl.opengl.GL11.glCullFace(org.lwjgl.opengl.GL11.GL_FRONT);
            com.mojang.blaze3d.vertex.VertexConsumer vc = buffer.getBuffer(
                com.portofino.realtrainmodunofficial.client.render.VehicleScriptRenderers.OUTLINE_TESS);
            org.joml.Matrix4f mat = poseStack.last().pose();
            float r = ((color >>> 16) & 0xFF) / 255.0F;
            float g = ((color >>> 8) & 0xFF) / 255.0F;
            float b = (color & 0xFF) / 255.0F;
            for (jp.ngt.ngtlib.renderer.model.GroupObject go : outline) {
                float[] v = jp.ngt.rtm.render.ActionParts.buildOutlineTriangles(go, r, g, b);
                int count = v.length / 9;
                for (int t = 0; t + 2 < count; t += 3) {
                    for (int k = 0; k < 3; k++) {
                        int o = (t + k) * 9;
                        com.portofino.realtrainmodunofficial.client.render.VertexWriter.addVertex(vc, mat,
                                v[o], v[o + 1], v[o + 2])
                            .setColor(v[o + 5], v[o + 6], v[o + 7], v[o + 8])
                            .setUv(v[o + 3], v[o + 4])
                            .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                            .setLight(0xF000F0)
                            .setNormal(0.0F, 0.0F, 1.0F);
                    }
                }
            }
            // Front-face culling is determined by GL state at flush time, so flush immediately then restore.
            if (buffer instanceof net.minecraft.client.renderer.MultiBufferSource.BufferSource bs) {
                bs.endBatch(com.portofino.realtrainmodunofficial.client.render.VehicleScriptRenderers.OUTLINE_TESS);
            }
            org.lwjgl.opengl.GL11.glCullFace(org.lwjgl.opengl.GL11.GL_BACK);
        }

        /** Returns the model object as a legacy model-set pl… */
        public Object getModelSet() {
            return getModel();
        }

        public Object registerParts(Object parts) {
            // Allows ActionPartsPicker to dispatch onRightClick/onRightDrag.
            if (parts instanceof jp.ngt.rtm.render.Parts rtmParts) {
                this.scriptTargets.add(rtmParts);
            }
            List<String> names = extractGroupNames(parts);
            List<String> usable = new ArrayList<>();
            int rejected = 0;
            if (names != null) {
                for (String name : names) {
                    String normalized = normalizeLegacyGroupName(name);
                    if (!normalized.isEmpty() && mqoModel != null && mqoModel.hasGroupNamed(normalized)) {
                        scriptRegisteredGroups.add(normalized);
                        usable.add(name);
                    } else {
                        rejected++;
                    }
                }
            }
            // Legacy behavior.
            return new ScriptParts(this, usable, parts);
        }

        /** When script calls bogieF.render(renderer), use the current poseStack... */
        public static final class ScriptParts {
            private final ScriptModelRenderer renderer;
            private final List<String> groupNames;
            /** Parts/ActionParts passed to registerParts (used for outline rendering). */
            private final Object sourceParts;

            public ScriptParts(ScriptModelRenderer renderer, List<String> groupNames) {
                this(renderer, groupNames, null);
            }

            public ScriptParts(ScriptModelRenderer renderer, List<String> groupNames, Object sourceParts) {
                this.renderer = renderer;
                this.groupNames = groupNames == null ? List.of() : List.copyOf(groupNames);
                this.sourceParts = sourceParts;
            }

            public List<String> getGroupNames() {
                return groupNames;
            }

            /** RTM compatible: render group with the given renderer's current poseStack. */
            public void render(Object rendererArg) {
                ScriptModelRenderer target = (rendererArg instanceof ScriptModelRenderer smr) ? smr : renderer;
                if (target == null) {
                    return;
                }
                target.renderRegisteredGroups(groupNames);
                // Legacy behavior.
                if (this.sourceParts instanceof jp.ngt.rtm.render.ActionParts ap
                        && target.currentPass == jp.ngt.rtm.render.RenderPass.LIGHT.id
                        && target.hittedParts.get(target.hittedEntity) == ap) {
                    target.renderActionOutline(ap,
                        jp.ngt.rtm.render.ActionParts.outlineColor(
                            jp.ngt.rtm.render.ActionParts.isRightButtonDownClient()));
                }
            }

            /** No-arg variant (used by some RTM scripts). */
            public void render() {
                if (renderer != null) {
                    renderer.renderRegisteredGroups(groupNames);
                }
            }

            /** Compatible with Parts.getObjects. */
            public jp.ngt.ngtlib.renderer.model.GroupObject[] getObjects(Object model) {
                if (!(model instanceof jp.ngt.ngtlib.renderer.model.PolygonModel pm)) {
                    return new jp.ngt.ngtlib.renderer.model.GroupObject[0];
                }
                java.util.List<jp.ngt.ngtlib.renderer.model.GroupObject> found = new java.util.ArrayList<>();
                for (String name : this.groupNames) {
                    if (name == null) {
                        continue;
                    }
                    for (jp.ngt.ngtlib.renderer.model.GroupObject obj : pm.groupObjects) {
                        if (name.equals(obj.name) || name.equalsIgnoreCase(obj.name)) {
                            found.add(obj);
                            break;
                        }
                    }
                }
                return found.toArray(new jp.ngt.ngtlib.renderer.model.GroupObject[0]);
            }
        }

        /** Render the specified group-name list with the current poseStack. */
        /** Whether the group name is a bogie/wheel (running gear) group. Used to suppress script rendering on .class bogie vehicles. */
        private static boolean isBogieGroupName(String x) {
            if (x == null) return false;
            return x.contains("bogie") || x.contains("truck") || x.contains("wheel")
                || x.contains("daisya") || x.contains("sharin") || x.contains("台車") || x.contains("車輪");
        }

        public void renderRegisteredGroups(List<String> rawNames) {
            if (rawNames == null || rawNames.isEmpty() || mqoModel == null
                || poseStack == null || buffer == null) {
                return;
            }
            renderPartsCalls++;
            java.util.Set<String> normalized = new java.util.LinkedHashSet<>();
            for (String n : rawNames) {
                String x = normalizeLegacyGroupName(n);
                if (x.isEmpty()) continue;
                if (currentPass >= 2 && isLightOffGroup(x)) continue;
                normalized.add(x);
            }
            if (normalized.isEmpty()) return;
            if (currentPass >= 2) {
                normalized = filterLegacyScriptEmissiveGroups(normalized);
                if (normalized.isEmpty()) return;
            }
            // Angle-variant filter for coupling bend. Exclude bent variants only when a 0-degree base exists.
            if (!shouldKeepNumberedVariantGroups(normalized)) {
                normalized = filterAngleVariantGroups(normalized);
            }
            if (normalized.isEmpty()) return;
            try {
                int renderPackedLight = effectivePackedLightForScriptParts(normalized);
                // Legacy behavior.
                if (currentPass != 1) {
                    mqoModel.renderNamedGroups(poseStack, buffer, renderPackedLight, overlay, false, normalized, this);
                    scriptedOpaqueGroups.addAll(normalized);
                }

                if (currentPass >= 2) {
                    // Emissive pass: renderSelectedBatches handles emissive textures...
                    if (!enqueueOrDrawTranslucent(poseStack, buffer, currentPass, normalized)) {
                        mqoModel.renderNamedGroups(poseStack, buffer, renderPackedLight, overlay, true, normalized, this);
                    }
                    scriptedTranslucentGroups.addAll(normalized);
                } else {
                    // Normal translucent (AlphaBlend = body/windows/interior) follows original RTM behavior.
                    if (currentPass == 1) {
                        if (!enqueueOrDrawTranslucent(poseStack, buffer, currentPass, normalized)) {
                            mqoModel.renderNamedGroups(poseStack, buffer, renderPackedLight, overlay, true, normalized, this);
                        }
                        scriptedTranslucentGroups.addAll(normalized);
                    }
                }
                // Record into replay cache. Without recording, JS-skipped frames after the first would miss this.
                if (!replaying) {
                    String joined = String.join(",", normalized);
                    recordOp(OP_RENDER_PARTS, 0, 0, 0, 0, 0, joined, ' ');
                }
            } catch (Throwable ignored) {
                // Prevent one group rendering failure from affecting others.
            }
        }

        // Angle suffix threshold. "-number" at or above this is a coupling bend angle variant (degrees); below this is not.
        private static final int ANGLE_SUFFIX_THRESHOLD = 10;

        /** Exclude coupling bend angle/mirror variants. Drop only angle-numbered variants; keep (mx) mirror and sections. */
        private java.util.Set<String> filterAngleVariantGroups(java.util.Set<String> names) {
            // Do not draw bent variants (with angle numbers). Keep only base/(mx) mirror/sections.
            java.util.Set<String> out = new java.util.LinkedHashSet<>(names.size());
            for (String n : names) {
                if (!isBendVariant(n)) {
                    out.add(n);
                }
            }
            return out;
        }

        private static String stripMirrorSuffix(String n) {
            // Strip trailing parens that are mirror/direction tokens before angle detection.
            String s = n;
            while (s.length() >= 3 && s.endsWith(")")) {
                int open = s.lastIndexOf('(');
                if (open <= 0 || open >= s.length() - 1) break;
                String inside = s.substring(open + 1, s.length() - 1);
                if (inside.isEmpty()) break;
                boolean mirrorToken = true;
                for (int i = 0; i < inside.length(); i++) {
                    char c = inside.charAt(i);
                    if (c != 'm' && c != 'x' && c != 'y' && c != 'z' && c != 'r') {
                        mirrorToken = false;
                        break;
                    }
                }
                if (!mirrorToken) break;
                s = s.substring(0, open);
            }
            return s;
        }

        /** Return trailing "-number" value ((mx) stripped first). Returns -1 if none. */
        private static int angleSuffixValue(String n) {
            String s = stripMirrorSuffix(n);
            int dash = s.lastIndexOf('-');
            if (dash <= 0 || dash == s.length() - 1) return -1;
            for (int i = dash + 1; i < s.length(); i++) {
                if (!Character.isDigit(s.charAt(i))) return -1;
            }
            try {
                return Integer.parseInt(s.substring(dash + 1));
            } catch (NumberFormatException e) {
                return -1;
            }
        }

        /** Has angle suffix (-NN, NN>=THRESHOLD) -> coupling bend variant. */
        private static boolean isBendVariant(String n) {
            return angleSuffixValue(n) >= ANGLE_SUFFIX_THRESHOLD;
        }

        private boolean shouldKeepNumberedVariantGroups(java.util.Set<String> names) {
            if (!(currentEntity instanceof jp.ngt.rtm.entity.train.EntityTrainBase train)) {
                return false;
            }
            String id = train.getModelName();
            if (id == null) {
                return false;
            }
            String lowerId = id.toLowerCase(Locale.ROOT);
            // TTP/TkmTP body-35/body-90/common-35/bogie-35
            return lowerId.startsWith("ttp_");
        }

        public boolean hasAlphaPassContent() {
            if (mqoModel == null) {
                return true;
            }
            if (!scriptRegisteredGroups.isEmpty()) {
                return true;
            }
            return mqoModel.hasTranslucentBatches()
                || mqoModel.hasGroupNamed("alpha")
                || mqoModel.hasGroupNamed("doorFL1")
                || mqoModel.hasGroupNamed("doorFR1")
                || mqoModel.hasGroupNamed("doorBL1")
                || mqoModel.hasGroupNamed("doorBR1");
        }

        public boolean hasEmissivePassContent() {
            if (mqoModel == null) {
                return true;
            }
            if (!scriptRegisteredGroups.isEmpty()) {
                return true;
            }
            return mqoModel.hasGroupNamed("light")
                || mqoModel.hasGroupNamed("lightF")
                || mqoModel.hasGroupNamed("lightB")
                || mqoModel.hasGroupNamed("ExLightF")
                || mqoModel.hasGroupNamed("ExLightB")
                || mqoModel.hasGroupNamed("ElightF")
                || mqoModel.hasGroupNamed("ElightB")
                || mqoModel.hasGroupNamed("dest")
                || mqoModel.hasGroupNamed("type")
                || mqoModel.hasLegacyLightTextures();
        }

        public jp.ngt.rtm.modelpack.cfg.TrainConfig getConfig() {
            if (currentEntity instanceof jp.ngt.rtm.entity.train.EntityTrainBase train) {
                Object config = train.getResourceState().getResourceSet().getConfig();
                if (config instanceof jp.ngt.rtm.modelpack.cfg.TrainConfig tc) {
                    return tc;
                }
            }
            jp.ngt.rtm.modelpack.cfg.TrainConfig fallback = new jp.ngt.rtm.modelpack.cfg.TrainConfig();
            fallback.trainName = defaultModelName;
            fallback.init();
            return fallback;
        }

        public String getResourceName() {
            if (currentEntity instanceof jp.ngt.rtm.entity.train.EntityTrainBase train) {
                return train.getModelName();
            }
            return defaultModelName.isBlank() ? "train" : defaultModelName;
        }

        public String getModelName() {
            if (currentEntity instanceof jp.ngt.rtm.entity.train.EntityTrainBase train) {
                return train.getModelName();
            }
            if (currentEntity instanceof InstalledObjectBlockEntity blockEntity) {
                return blockEntity.getModelName();
            }
            return defaultModelName;
        }

        public void setRenderContext(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int overlay, int pass, Object entity) {
            restoreMatrixDepth(0);
            this.poseStack = poseStack;
            this.buffer = buffer;
            // pass2+ ( )
            this.packedLight = packedLight;
            this.basePackedLight = packedLight;
            this.lightmapMaxForced = false;
            this.overlay = overlay;
            this.currentPass = pass;
            this.currentEntity = entity;
            this.boundTexture = null;
            resetColor();
            clearUvWindow();
            clearUvOffset();
            this.matrixDepth = 0;
            this.scriptLocalOrigin = Vec3.ZERO;
            this.scriptLocalStack.clear();
        }

        public void clearRenderContext() {
            restoreMatrixDepth(0);
            this.poseStack = null;
            this.buffer = null;
            this.currentEntity = null;
            this.boundTexture = null;
            this.currentPass = 0;
            resetColor();
            clearUvWindow();
            clearUvOffset();
            this.matrixDepth = 0;
            this.scriptLocalOrigin = Vec3.ZERO;
            this.scriptLocalStack.clear();
        }

        public Object scriptEntityFor(Object entity) {
            return entity;
        }

        public void setColor(double red, double green, double blue, double alpha) {
            this.colorRed = Mth.clamp((float) red, 0.0F, 1.0F);
            this.colorGreen = Mth.clamp((float) green, 0.0F, 1.0F);
            this.colorBlue = Mth.clamp((float) blue, 0.0F, 1.0F);
            this.colorAlpha = Mth.clamp((float) alpha, 0.0F, 1.0F);
            recordOp(OP_SET_COLOR, (float)red, (float)green, (float)blue, (float)alpha, 0, null, ' ');
        }

        public void resetColor() {
            this.colorRed = 1.0F;
            this.colorGreen = 1.0F;
            this.colorBlue = 1.0F;
            this.colorAlpha = 1.0F;
            recordOp(OP_RESET_COLOR, 0, 0, 0, 0, 0, null, ' ');
        }

        public int getColorRed255() {
            return Mth.clamp(Math.round(colorRed * 255.0F), 0, 255);
        }

        public int getColorGreen255() {
            return Mth.clamp(Math.round(colorGreen * 255.0F), 0, 255);
        }

        public int getColorBlue255() {
            return Mth.clamp(Math.round(colorBlue * 255.0F), 0, 255);
        }

        public int applyAlpha255(int alpha) {
            return Mth.clamp(Math.round(Mth.clamp(alpha, 0, 255) * colorAlpha), 0, 255);
        }

        public void resetRenderStatistics() {
            this.renderPartsCalls = 0;
            this.renderedBatchCount = 0;
            this.scriptedOpaqueGroups.clear();
            this.scriptedTranslucentGroups.clear();
            this.scriptedEmissiveGroups.clear();
            this.firstTranslucentPass = -1;
        }

        public int getRenderPartsCalls() {
            return renderPartsCalls;
        }

        public int getRenderedBatchCount() {
            return renderedBatchCount;
        }

        public int getCurrentPass() {
            return currentPass;
        }

        public Object getCurrentEntity() {
            return currentEntity;
        }

        public void onBatchRendered() {
            renderedBatchCount++;
        }

        public int currentMatId;

        public net.minecraft.resources.ResourceLocation getBoundTexture() {
            return boundTexture;
        }

        public void clearScriptTexture() {
            boundTexture = null;
            recordOp(OP_CLEAR_TEX, 0, 0, 0, 0, 0, null, ' ');
        }

        public void setUvWindow(double u0, double v0, double u1, double v1) {
            disableReplayCacheForFrame();
            uvWindowActive = true;
            uvU0 = (float) u0;
            uvV0 = (float) v0;
            uvU1 = (float) u1;
            uvV1 = (float) v1;
            recordOp(OP_SET_UV_WINDOW, uvU0, uvV0, uvU1, uvV1, 0, null, ' ');
        }

        public void clearUvWindow() {
            uvWindowActive = false;
            uvU0 = 0.0F;
            uvV0 = 0.0F;
            uvU1 = 1.0F;
            uvV1 = 1.0F;
            recordOp(OP_CLEAR_UV_WINDOW, 0, 0, 0, 0, 0, null, ' ');
        }

        /** UV / CPU */
        public boolean hasUvWindow() {
            return uvWindowActive || uvOffsetActive;
        }

        public void setUvOffset(double u, double v) {
            disableReplayCacheForFrame();
            uvOffsetActive = true;
            uvOffsetU = (float) u;
            uvOffsetV = (float) v;
        }

        public void clearUvOffset() {
            uvOffsetActive = false;
            uvOffsetU = 0.0F;
            uvOffsetV = 0.0F;
        }

        public float mapU(float u) {
            float result = uvOffsetActive ? u + uvOffsetU : u;
            return uvWindowActive ? uvU0 + (uvU1 - uvU0) * result : result;
        }

        public float mapV(float v) {
            float result = uvOffsetActive ? v + uvOffsetV : v;
            return uvWindowActive ? uvV0 + (uvV1 - uvV0) * result : result;
        }

        public float mapU(float u, float sourceMin, float sourceMax) {
            float result = uvOffsetActive ? u + uvOffsetU : u;
            if (!uvWindowActive) {
                return result;
            }
            float width = sourceMax - sourceMin;
            float normalized = Math.abs(width) < 1.0E-6F ? 0.5F : (result - sourceMin) / width;
            return uvU0 + (uvU1 - uvU0) * normalized;
        }

        public float mapV(float v, float sourceMin, float sourceMax) {
            float result = uvOffsetActive ? v + uvOffsetV : v;
            if (!uvWindowActive) {
                return result;
            }
            float height = sourceMax - sourceMin;
            float normalized = Math.abs(height) < 1.0E-6F ? 0.5F : (result - sourceMin) / height;
            return uvV0 + (uvV1 - uvV0) * normalized;
        }

        public void bindScriptTexture(String domain, String path, int frameIndex) {
            String safeDomain = domain == null || domain.isBlank() ? "minecraft" : domain;
            boundTexture = MqoModelLoader.getScriptTexture(safeDomain, path, frameIndex);
            if (path != null && !path.isBlank()) {
                recordOp(OP_BIND_TEX, frameIndex, 0, 0, 0, 0, safeDomain + "\n" + path, ' ');
            }
        }

        public List<Object> getScriptModelObjects(String groupsCsv) {
            return Collections.emptyList();
        }

        public void markScriptManagedParts(Object parts) {
            if (parts == null) {
                return;
            }
            List<String> groupNames = extractGroupNames(parts);
            for (String name : groupNames) {
                String normalized = normalizeLegacyGroupName(name);
                if (!normalized.isEmpty() && mqoModel != null && mqoModel.hasGroupNamed(normalized)) {
                    scriptRegisteredGroups.add(normalized);
                }
            }
        }

        public List<List<List<Double>>> getScriptQuadVertexLists(Object parts) {
            List<List<List<Double>>> out = new ArrayList<>();
            if (mqoModel == null || parts == null) return out;
            List<String> groupNames = extractGroupNames(parts);
            if (groupNames.isEmpty()) return out;
            Set<String> groups = new LinkedHashSet<>();
            for (String name : groupNames) {
                String normalized = normalizeLegacyGroupName(name);
                if (!normalized.isEmpty()) {
                    groups.add(normalized);
                }
            }
            if (groups.isEmpty()) return out;
            for (float[] q : mqoModel.getGroupQuadCorners(groups)) {
                if (q == null || q.length < 12) continue;
                q = sortQuadCornersForLegacyOverlay(q);
                List<List<Double>> face = new ArrayList<>(4);
                for (int i = 0; i < 4; i++) {
                    List<Double> vertex = new ArrayList<>(3);
                    vertex.add((double) q[i * 3]);
                    vertex.add((double) q[i * 3 + 1]);
                    vertex.add((double) q[i * 3 + 2]);
                    face.add(vertex);
                }
                out.add(face);
            }
            return out;
        }

        private static float[] sortQuadCornersForLegacyOverlay(float[] q) {
            float cx = 0.0F;
            float cy = 0.0F;
            float cz = 0.0F;
            for (int i = 0; i < 4; i++) {
                cx += q[i * 3];
                cy += q[i * 3 + 1];
                cz += q[i * 3 + 2];
            }
            cx *= 0.25F;
            cy *= 0.25F;
            cz *= 0.25F;

            float e1x = q[3] - q[0];
            float e1y = q[4] - q[1];
            float e1z = q[5] - q[2];
            float e2x = q[9] - q[0];
            float e2y = q[10] - q[1];
            float e2z = q[11] - q[2];
            float nx = e1y * e2z - e1z * e2y;
            float ny = e1z * e2x - e1x * e2z;
            float nz = e1x * e2y - e1y * e2x;
            float nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (nl < 1.0E-6F) {
                return q;
            }
            nx /= nl;
            ny /= nl;
            nz /= nl;

            float upRefX = 0.0F;
            float upRefY = 1.0F;
            float upRefZ = 0.0F;
            if (Math.abs(ny) > 0.98F) {
                upRefX = 0.0F;
                upRefY = 0.0F;
                upRefZ = 1.0F;
            }
            float rx = upRefY * nz - upRefZ * ny;
            float ry = upRefZ * nx - upRefX * nz;
            float rz = upRefX * ny - upRefY * nx;
            float rl = (float) Math.sqrt(rx * rx + ry * ry + rz * rz);
            if (rl < 1.0E-6F) {
                return q;
            }
            rx /= rl;
            ry /= rl;
            rz /= rl;
            float ux = ny * rz - nz * ry;
            float uy = nz * rx - nx * rz;
            float uz = nx * ry - ny * rx;

            java.util.List<float[]> vertices = new java.util.ArrayList<>(4);
            for (int i = 0; i < 4; i++) {
                float vx = q[i * 3];
                float vy = q[i * 3 + 1];
                float vz = q[i * 3 + 2];
                float dx = vx - cx;
                float dy = vy - cy;
                float dz = vz - cz;
                float localX = dx * rx + dy * ry + dz * rz;
                float localY = dx * ux + dy * uy + dz * uz;
                vertices.add(new float[] { vx, vy, vz, localX, localY });
            }
            vertices.sort((a, b) -> {
                int byY = Float.compare(b[4], a[4]);
                return byY != 0 ? byY : Float.compare(a[3], b[3]);
            });
            java.util.List<float[]> top = new java.util.ArrayList<>(vertices.subList(0, 2));
            java.util.List<float[]> bottom = new java.util.ArrayList<>(vertices.subList(2, 4));
            top.sort(java.util.Comparator.comparingDouble(v -> v[3]));
            bottom.sort(java.util.Comparator.comparingDouble(v -> v[3]));

            float[] out = new float[12];
            float[][] ordered = new float[][] { top.get(0), bottom.get(0), bottom.get(1), top.get(1) };
            for (int i = 0; i < 4; i++) {
                out[i * 3] = ordered[i][0];
                out[i * 3 + 1] = ordered[i][1];
                out[i * 3 + 2] = ordered[i][2];
            }
            return out;
        }

        public void tessellatorStart() {
            disableReplayCacheForFrame();
            tessellatorVertices.clear();
            tessColorRed = colorRed;
            tessColorGreen = colorGreen;
            tessColorBlue = colorBlue;
            tessColorAlpha = colorAlpha;
            tessNormalX = 0.0F;
            tessNormalY = 1.0F;
            tessNormalZ = 0.0F;
            tessNormalSet = false;
        }

        public void tessellatorAddVertex(double x, double y, double z) {
            tessellatorAddVertexWithUV(x, y, z, 0.0D, 0.0D);
        }

        public void tessellatorAddVertexWithUV(double x, double y, double z, double u, double v) {
            tessellatorVertices.add(new TessVertex((float) x, (float) y, (float) z, mapU((float) u, 0.0F, 1.0F), mapV((float) v, 0.0F, 1.0F)));
        }

        public void tessellatorSetColor(double r, double g, double b, double a) {
            tessColorRed = Mth.clamp((float) r, 0.0F, 1.0F);
            tessColorGreen = Mth.clamp((float) g, 0.0F, 1.0F);
            tessColorBlue = Mth.clamp((float) b, 0.0F, 1.0F);
            tessColorAlpha = Mth.clamp((float) a, 0.0F, 1.0F);
        }

        public void tessellatorSetNormal(double x, double y, double z) {
            tessNormalX = (float) x;
            tessNormalY = (float) y;
            tessNormalZ = (float) z;
            tessNormalSet = true;
        }

        public void tessellatorDraw() {
            if (tessellatorVertices.isEmpty() || poseStack == null || buffer == null) {
                tessellatorVertices.clear();
                return;
            }
            onBatchRendered();
            net.minecraft.resources.ResourceLocation texture = boundTexture;
            if (texture == null) {
                texture = MqoModelLoader.getScriptTexture("minecraft", "textures/block/white_wool.png", 0);
            }
            com.mojang.blaze3d.vertex.VertexConsumer vc =
                buffer.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucent(texture));
            org.joml.Matrix4f mat = poseStack.last().pose();
            int r = Math.round(Mth.clamp(tessColorRed, 0.0F, 1.0F) * 255.0F);
            int g = Math.round(Mth.clamp(tessColorGreen, 0.0F, 1.0F) * 255.0F);
            int b = Math.round(Mth.clamp(tessColorBlue, 0.0F, 1.0F) * 255.0F);
            int a = Math.round(Mth.clamp(tessColorAlpha, 0.0F, 1.0F) * 255.0F);
            final float overlayBias = 0.0035F;
            for (int i = 0; i + 3 < tessellatorVertices.size(); i += 4) {
                TessVertex v0 = tessellatorVertices.get(i);
                TessVertex v1 = tessellatorVertices.get(i + 1);
                TessVertex v3 = tessellatorVertices.get(i + 3);
                float nx = tessNormalX;
                float ny = tessNormalY;
                float nz = tessNormalZ;
                if (!tessNormalSet) {
                    float e1x = v1.x - v0.x, e1y = v1.y - v0.y, e1z = v1.z - v0.z;
                    float e2x = v3.x - v0.x, e2y = v3.y - v0.y, e2z = v3.z - v0.z;
                    nx = e1y * e2z - e1z * e2y;
                    ny = e1z * e2x - e1x * e2z;
                    nz = e1x * e2y - e1y * e2x;
                    float nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                    if (nl > 1.0E-6F) {
                        nx /= nl;
                        ny /= nl;
                        nz /= nl;
                    } else {
                        nx = 0.0F;
                        ny = 1.0F;
                        nz = 0.0F;
                    }
                }
                for (int c = 0; c < 4; c++) {
                    TessVertex vtx = tessellatorVertices.get(i + c);
                    // addVertex(Matrix4f,..) new Vector3f
                    com.portofino.realtrainmodunofficial.client.render.VertexWriter.addVertex(vc, mat,
                            vtx.x + nx * overlayBias,
                            vtx.y + ny * overlayBias,
                            vtx.z + nz * overlayBias)
                        .setColor(r, g, b, a)
                        .setUv(vtx.u, vtx.v)
                        .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                        .setLight(packedLight)
                        .setNormal(nx, ny, nz);
                }
            }
            tessellatorVertices.clear();
        }

        /** gif/ rendering */
        public void renderGifOnGroup(String groupsCsv, String domain, String path, int frameIndex) {
            if (mqoModel == null || poseStack == null || buffer == null || groupsCsv == null) return;
            java.util.Set<String> groups = new java.util.HashSet<>();
            for (String g : groupsCsv.split("[ ,]+")) {
                if (!g.isBlank()) groups.add(g.trim());
            }
            renderTextureWindowOnNormalizedGroupsWithRecord(groups, domain, path, frameIndex,
                0.0F, 0.0F, 1.0F, 1.0F);
        }

        public void renderGifOnParts(Object parts, String domain, String path, int frameIndex) {
            if (parts == null) return;
            java.util.List<String> groupNames = extractGroupNames(parts);
            if (groupNames.isEmpty()) return;
            java.util.Set<String> groups = new java.util.LinkedHashSet<>();
            for (String name : groupNames) {
                String normalized = normalizeLegacyGroupName(name);
                if (!normalized.isEmpty()) {
                    groups.add(normalized);
                }
            }
            renderTextureWindowOnNormalizedGroupsWithRecord(groups, domain, path, frameIndex,
                0.0F, 0.0F, 1.0F, 1.0F);
        }

        public void renderTextureWindowOnParts(Object parts, String domain, String path, int frameIndex,
                                               double u0, double v0, double u1, double v1) {
            if (parts == null || path == null || path.isBlank()) return;
            java.util.List<String> groupNames = extractGroupNames(parts);
            if (groupNames.isEmpty()) return;
            java.util.Set<String> groups = new java.util.LinkedHashSet<>();
            for (String name : groupNames) {
                String normalized = normalizeLegacyGroupName(name);
                if (!normalized.isEmpty()) {
                    groups.add(normalized);
                }
            }
            if (groups.isEmpty()) return;
            renderTextureWindowOnNormalizedGroupsWithRecord(groups, domain, path, frameIndex,
                (float) u0, (float) v0, (float) u1, (float) v1);
        }

        private void renderTextureWindowOnNormalizedGroupsWithRecord(java.util.Set<String> groups, String domain, String path,
                                                                     int frameIndex, float u0, float v0, float u1, float v1) {
            if (groups == null || groups.isEmpty() || path == null || path.isBlank()) return;
            disableReplayCacheForFrame();
            if (!replaying) {
                String record = String.join(",", groups) + "\n"
                    + (domain == null || domain.isBlank() ? "minecraft" : domain) + "\n"
                    + path;
                recordOp(OP_RENDER_TEXTURE_WINDOW, frameIndex, u0, v0, u1, v1, record, ' ');
            }
            renderTextureWindowOnNormalizedGroups(groups, domain, path, frameIndex, u0, v0, u1, v1);
        }

        private void renderTextureWindowFromRecord(String record, int frameIndex,
                                                   float u0, float v0, float u1, float v1) {
            if (record == null || record.isBlank()) return;
            String[] parts = record.split("\\n", 3);
            if (parts.length < 3) return;
            java.util.Set<String> groups = new java.util.LinkedHashSet<>();
            for (String group : parts[0].split(",")) {
                if (!group.isBlank()) {
                    groups.add(group.trim());
                }
            }
            renderTextureWindowOnNormalizedGroups(groups, parts[1], parts[2], frameIndex, u0, v0, u1, v1);
        }

        private void renderTextureWindowOnNormalizedGroups(java.util.Set<String> groups, String domain, String path,
                                                           int frameIndex, float u0, float v0, float u1, float v1) {
            renderTexturedQuadsOnNormalizedGroups(groups, domain, path, frameIndex, u0, v0, u1, v1);
        }

        private void renderGifOnNormalizedGroups(java.util.Set<String> groups, String domain, String path, int frameIndex) {
            renderTexturedQuadsOnNormalizedGroups(groups, domain, path, frameIndex, 0.0F, 0.0F, 1.0F, 1.0F);
        }

        private void renderTexturedQuadsOnNormalizedGroups(java.util.Set<String> groups, String domain, String path,
                                                           int frameIndex, float u0, float v0, float u1, float v1) {
            if (mqoModel == null || poseStack == null || buffer == null || groups == null || groups.isEmpty()) return;
            java.util.List<float[]> quads = mqoModel.getGroupQuadCorners(groups);
            if (quads.isEmpty()) return;
            onBatchRendered();
            net.minecraft.resources.ResourceLocation tex =
                MqoModelLoader.getScriptTexture(domain == null || domain.isBlank() ? "minecraft" : domain, path, frameIndex);
            com.mojang.blaze3d.vertex.VertexConsumer vc =
                buffer.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucent(tex));
            org.joml.Matrix4f mat = poseStack.last().pose();
            int light = packedLight;
            for (float[] q : quads) {
                q = orientOverlayQuad(q);
                // ( 0 1, 0 3 ) z-fight
                float e1x = q[3] - q[0], e1y = q[4] - q[1], e1z = q[5] - q[2];
                float e2x = q[9] - q[0], e2y = q[10] - q[1], e2z = q[11] - q[2];
                float nx = e1y * e2z - e1z * e2y, ny = e1z * e2x - e1x * e2z, nz = e1x * e2y - e1y * e2x;
                float nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                if (nl > 1.0E-6F) { nx /= nl; ny /= nl; nz /= nl; } else { nx = ny = nz = 0; }
                float off = 0.003F;
                float[][] uv = {{u0, v0}, {u0, v1}, {u1, v1}, {u1, v0}};
                for (int c = 0; c < 4; c++) {
                    float vx = q[c * 3] + nx * off, vy = q[c * 3 + 1] + ny * off, vz = q[c * 3 + 2] + nz * off;
                    com.portofino.realtrainmodunofficial.client.render.VertexWriter.addVertex(vc, mat, vx, vy, vz)
                        .setColor(255, 255, 255, 255)
                        .setUv(uv[c][0], uv[c][1])
                        .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                        .setLight(light)
                        .setNormal(nx, ny, nz);
                }
            }
        }

        private static float[] orientOverlayQuad(float[] q) {
            if (q == null || q.length < 12) {
                return q;
            }
            float e1x = q[3] - q[0], e1y = q[4] - q[1], e1z = q[5] - q[2];
            float e2x = q[9] - q[0], e2y = q[10] - q[1], e2z = q[11] - q[2];
            float nx = e1y * e2z - e1z * e2y;
            float ny = e1z * e2x - e1x * e2z;
            float nz = e1x * e2y - e1y * e2x;
            float nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (nl > 1.0E-6F) {
                nx /= nl; ny /= nl; nz /= nl;
            } else {
                nx = 0; ny = 1; nz = 0;
            }

            float upx = 0.0F, upy = 1.0F, upz = 0.0F;
            if (Math.abs(ny) > 0.65F) {
                upx = 0.0F; upy = 0.0F; upz = -1.0F;
            }
            float dot = upx * nx + upy * ny + upz * nz;
            upx -= nx * dot; upy -= ny * dot; upz -= nz * dot;
            float ul = (float) Math.sqrt(upx * upx + upy * upy + upz * upz);
            if (ul <= 1.0E-6F) {
                upx = 0.0F; upy = 0.0F; upz = -1.0F;
                dot = upx * nx + upy * ny + upz * nz;
                upx -= nx * dot; upy -= ny * dot; upz -= nz * dot;
                ul = (float) Math.sqrt(upx * upx + upy * upy + upz * upz);
            }
            if (ul > 1.0E-6F) {
                upx /= ul; upy /= ul; upz /= ul;
            }
            float rx = upy * nz - upz * ny;
            float ry = upz * nx - upx * nz;
            float rz = upx * ny - upy * nx;
            float rl = (float) Math.sqrt(rx * rx + ry * ry + rz * rz);
            if (rl > 1.0E-6F) {
                rx /= rl; ry /= rl; rz /= rl;
            }

            float cx = 0, cy = 0, cz = 0;
            for (int i = 0; i < 4; i++) {
                cx += q[i * 3]; cy += q[i * 3 + 1]; cz += q[i * 3 + 2];
            }
            cx *= 0.25F; cy *= 0.25F; cz *= 0.25F;

            int tl = -1, bl = -1, br = -1, tr = -1;
            float bestTl = -Float.MAX_VALUE, bestBl = -Float.MAX_VALUE;
            float bestBr = -Float.MAX_VALUE, bestTr = -Float.MAX_VALUE;
            for (int i = 0; i < 4; i++) {
                float dx = q[i * 3] - cx, dy = q[i * 3 + 1] - cy, dz = q[i * 3 + 2] - cz;
                float su = dx * rx + dy * ry + dz * rz;
                float sv = dx * upx + dy * upy + dz * upz;
                float sTl = -su + sv, sBl = -su - sv, sBr = su - sv, sTr = su + sv;
                if (sTl > bestTl) { bestTl = sTl; tl = i; }
                if (sBl > bestBl) { bestBl = sBl; bl = i; }
                if (sBr > bestBr) { bestBr = sBr; br = i; }
                if (sTr > bestTr) { bestTr = sTr; tr = i; }
            }
            if (tl < 0 || bl < 0 || br < 0 || tr < 0) {
                return q;
            }
            float[] out = new float[12];
            int[] order = {tl, bl, br, tr};
            for (int i = 0; i < 4; i++) {
                int src = order[i] * 3;
                out[i * 3] = q[src];
                out[i * 3 + 1] = q[src + 1];
                out[i * 3 + 2] = q[src + 2];
            }
            return out;
        }

        public void bindAnimatedScriptTexture(String domain, String path, double tick, double fps) {
            disableReplayCacheForFrame();
            boundTexture = MqoModelLoader.getScriptTextureByTick(domain, path, tick, fps);
        }

        public int getScriptTextureFrameCount(String domain, String path) {
            return MqoModelLoader.getScriptTextureData(domain, path).frames().size();
        }

        public int getScriptTextureWidth(String domain, String path) {
            return MqoModelLoader.getScriptTextureData(domain, path).width();
        }

        public int getScriptTextureHeight(String domain, String path) {
            return MqoModelLoader.getScriptTextureData(domain, path).height();
        }

        public void bindTexture(Object texture) {
            if (texture == null) {
                clearScriptTexture();
                return;
            }
            try {
                String domain = readTextureComponent(texture, "func_110624_b", "namespace", "domain");
                String path = readTextureComponent(texture, "func_110623_a", "path", "resourcePath");
                if (path == null || path.isBlank()) {
                    clearScriptTexture();
                    return;
                }
                bindScriptTexture(domain == null || domain.isBlank() ? "minecraft" : domain, path, 0);
            } catch (Exception e) {
                clearScriptTexture();
            }
        }

        private static final class ScriptReflectCache {
            final java.lang.reflect.Method hasMember;
            final java.lang.reflect.Method getMember;
            final java.lang.reflect.Method isArray;
            final java.lang.reflect.Method getSize;
            final java.lang.reflect.Method get;
            final java.lang.reflect.Method execute;
            final java.util.concurrent.ConcurrentHashMap<String, java.lang.reflect.Method> noArgMethods = new java.util.concurrent.ConcurrentHashMap<>();
            final java.util.concurrent.ConcurrentHashMap<String, java.lang.reflect.Field> publicFields = new java.util.concurrent.ConcurrentHashMap<>();

            ScriptReflectCache(Class<?> type) {
                this.hasMember = findMethod(type, "hasMember", String.class);
                this.getMember = findMethod(type, "getMember", String.class);
                this.isArray = findMethod(type, "isArray");
                this.getSize = findMethod(type, "getSize");
                this.get = findMethod(type, "get", Object.class);
                this.execute = findMethod(type, "execute", Object[].class);
            }

            private static java.lang.reflect.Method findMethod(Class<?> type, String name, Class<?>... params) {
                try {
                    return type.getMethod(name, params);
                } catch (NoSuchMethodException e) {
                    return null;
                }
            }

            java.lang.reflect.Method getNoArgMethod(Class<?> type, String name) {
                return noArgMethods.computeIfAbsent(name, n -> {
                    java.lang.reflect.Method m = findMethod(type, n);
                    return m != null ? m : SENTINEL_METHOD;
                });
            }

            java.lang.reflect.Field getPublicField(Class<?> type, String name) {
                return publicFields.computeIfAbsent(name, n -> {
                    try {
                        return type.getField(n);
                    } catch (NoSuchFieldException e) {
                        return SENTINEL_FIELD;
                    }
                });
            }
        }

        private static final java.lang.reflect.Method SENTINEL_METHOD;
        private static final java.lang.reflect.Field SENTINEL_FIELD;
        static {
            try {
                SENTINEL_METHOD = Object.class.getMethod("toString");
                SENTINEL_FIELD = ScriptReflectCache.class.getDeclaredField("hasMember");
            } catch (NoSuchMethodException | NoSuchFieldException e) {
                throw new ExceptionInInitializerError(e);
            }
        }

        private static final ClassValue<ScriptReflectCache> SCRIPT_REFLECT_CACHE = new ClassValue<>() {
            @Override
            protected ScriptReflectCache computeValue(Class<?> type) {
                return new ScriptReflectCache(type);
            }
        };

        private static String readTextureComponent(Object texture, String methodName, String... fieldNames) {
            Class<?> type = texture.getClass();
            ScriptReflectCache cache = SCRIPT_REFLECT_CACHE.get(type);
            try {
                if (cache.hasMember != null && cache.getMember != null) {
                    if (Boolean.TRUE.equals(cache.hasMember.invoke(texture, methodName))) {
                        Object fn = cache.getMember.invoke(texture, methodName);
                        if (fn != null) {
                            java.lang.reflect.Method exec = SCRIPT_REFLECT_CACHE.get(fn.getClass()).execute;
                            if (exec != null) {
                                try {
                                    Object value = exec.invoke(fn, (Object) new Object[0]);
                                    if (value != null) return String.valueOf(value);
                                } catch (Exception ignored) {
                                }
                            }
                        }
                    }
                    for (String fieldName : fieldNames) {
                        if (Boolean.TRUE.equals(cache.hasMember.invoke(texture, fieldName))) {
                            Object value = cache.getMember.invoke(texture, fieldName);
                            if (value != null) {
                                return String.valueOf(value);
                            }
                        }
                    }
                }
            } catch (Exception ignored) {
            }
            java.lang.reflect.Method m = cache.getNoArgMethod(type, methodName);
            if (m != SENTINEL_METHOD) {
                try {
                    Object value = m.invoke(texture);
                    if (value != null) {
                        return String.valueOf(value);
                    }
                } catch (Exception ignored) {
                }
            }
            for (String fieldName : fieldNames) {
                java.lang.reflect.Field f = cache.getPublicField(type, fieldName);
                if (f != SENTINEL_FIELD) {
                    try {
                        Object value = f.get(texture);
                        if (value != null) {
                            return String.valueOf(value);
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
            return null;
        }

        /** Disables lighting for old model scripts. */
        public void disableLighting() {
            // Modern rendering keeps lighting in the packed lig…
        }

        /** Enables lighting for old model scripts. */
        public void enableLighting() {
            this.packedLight = basePackedLight;
            this.lightmapMaxForced = false;
            recordOp(OP_ENABLE_LIGHTING, 0, 0, 0, 0, 0, null, ' ');
        }

        /** Applies a packed light value requested by old mod… */
        public void setBrightness(Object value) {
            if (value instanceof Number number) {
                this.packedLight = number.intValue();
                this.lightmapMaxForced = false;
                recordOp(OP_SET_BRIGHTNESS, this.packedLight, 0, 0, 0, 0, null, ' ');
            } else {
                this.packedLight = basePackedLight;
                this.lightmapMaxForced = false;
                recordOp(OP_SET_BRIGHTNESS, this.packedLight, 0, 0, 0, 0, null, ' ');
            }
        }

        /** Forces full brightness for emissive script parts. */
        public void setLightmapMaxBrightness() {
            this.packedLight = 0x00F000F0;
            this.lightmapMaxForced = true;
            recordOp(OP_SET_LIGHTMAP_MAX, 0, 0, 0, 0, 0, null, ' ');
        }

        @SuppressWarnings("unchecked")
        public void renderParts(Object groups) {
            if (mqoModel == null || poseStack == null || buffer == null) {
                return;
            }
            renderPartsCalls++;
            // ActionParts :
            if (groups instanceof java.util.Collection<?> coll
                    && com.portofino.realtrainmodunofficial.client.render.ActionPartsPickBuffer.isActive()) {
                java.util.Set<String> norm = new java.util.LinkedHashSet<>(coll.size());
                for (Object o : coll) {
                    if (o == null) {
                        continue;
                    }
                    String n = normalizeLegacyGroupName(String.valueOf(o));
                    if (!n.isEmpty()) {
                        norm.add(n);
                    }
                }
                // FBO : ActionParts ID
                com.portofino.realtrainmodunofficial.client.render.ActionPartsPickBuffer.emitGroups(
                    norm, this.poseStack, this.packedLight, this.overlay);
            }
            int baseDepth = matrixDepth;
            int savedPackedLight = packedLight;
            boolean savedLightmapMaxForced = lightmapMaxForced;
            try {
                // cache SL script groupsStr
                List<String> groupNames;
                Set<String> normalizedNames;
                Set<String> presentGroupNames;
                boolean legacyDisplaySelection;
                if (groups instanceof String s) {
                    String parseCacheKey = currentPass + "\u0000" + s;
                    ParsedGroupSet cached = renderPartsParseCache.get(parseCacheKey);
                    if (cached == null) {
                        List<String> raw = expandSerializedGroupNames(s);
                        raw = stripLegacyPlaceholderGroups(raw);
                        List<String> filtered = new ArrayList<>(raw.size());
                        for (String g : raw) {
                            String n = normalizeLegacyGroupName(g);
                            if (n.endsWith("_guide") || n.endsWith("[obj]") || n.endsWith("_atari") || n.endsWith(" atari")) continue;
                            if (currentPass >= 2 && isLightOffGroup(n)) continue;
                            filtered.add(g);
                        }
                        boolean legacy = isLegacyDisplaySelection(filtered);
                        Set<String> norm = new LinkedHashSet<>(filtered.size());
                        for (String g : filtered) {
                            String n = normalizeLegacyGroupName(g);
                            if (!n.isEmpty()) norm.add(n);
                        }
                        Set<String> present = new LinkedHashSet<>(norm.size());
                        for (String n : norm) {
                            if (mqoModel.hasGroupNamed(n)) present.add(n);
                        }
                        boolean hasEmissive = false;
                        for (String g : filtered) { if (isEmissiveGroup(g)) { hasEmissive = true; break; } }
                        cached = new ParsedGroupSet(filtered, norm, present, legacy, hasEmissive);
                        renderPartsParseCache.put(parseCacheKey, cached);
                    }
                    if (cached.empty) {
                        return;
                    }
                    // pass 2 OP_RENDER_PARTS emissive
                    if (currentRecording != null) {
                        recordOp(OP_RENDER_PARTS, 0, 0, 0, 0, 0, s, ' ');
                    }
                    groupNames = cached.filteredGroupNames;
                    legacyDisplaySelection = cached.legacyDisplaySelection;
                    if (legacyDisplaySelection && currentPass != 2) {
                        return;
                    }
                    normalizedNames = cached.normalizedNames;
                    presentGroupNames = cached.presentGroupNames;
                } else {
                    // Collection/ cache
                    List<String> extracted = stripLegacyPlaceholderGroups(extractGroupNames(groups));
                    List<String> filtered = new ArrayList<>(extracted.size());
                    for (String g : extracted) {
                        String n = normalizeLegacyGroupName(g);
                        if (n.endsWith("_guide") || n.endsWith("[obj]") || n.endsWith("_atari") || n.endsWith(" atari")) continue;
                        if (currentPass >= 2 && isLightOffGroup(n)) continue;
                        filtered.add(g);
                    }
                    groupNames = filtered;
                    legacyDisplaySelection = isLegacyDisplaySelection(groupNames);
                    if (legacyDisplaySelection && currentPass != 2) {
                        return;
                    }
                    if (currentEntity instanceof jp.ngt.rtm.entity.train.EntityTrainBase && groupNames.isEmpty()) {
                        return;
                    }
                    normalizedNames = new LinkedHashSet<>(groupNames.size());
                    for (String g : groupNames) {
                        String name = normalizeLegacyGroupName(g);
                        if (!name.isEmpty()) {
                            normalizedNames.add(name);
                        }
                    }
                    if (currentPass >= 2) {
                        normalizedNames = filterLegacyScriptEmissiveGroups(normalizedNames);
                    }
                    presentGroupNames = new LinkedHashSet<>(normalizedNames.size());
                    for (String name : normalizedNames) {
                        if (mqoModel.hasGroupNamed(name)) {
                            presentGroupNames.add(name);
                        }
                    }
                    if (currentPass >= 2 && (normalizedNames.isEmpty() || presentGroupNames.isEmpty())) {
                        return;
                    }
                }
                if (groups instanceof String && currentPass >= 2) {
                    normalizedNames = filterLegacyScriptEmissiveGroups(normalizedNames);
                    presentGroupNames = new LinkedHashSet<>(normalizedNames.size());
                    for (String name : normalizedNames) {
                        if (mqoModel.hasGroupNamed(name)) {
                            presentGroupNames.add(name);
                        }
                    }
                    if (normalizedNames.isEmpty() || presentGroupNames.isEmpty()) {
                        return;
                    }
                }
                if (currentPass == 1) {
                    scriptedTranslucentGroups.addAll(presentGroupNames);
                } else if (currentPass < 2) {
                    scriptedOpaqueGroups.addAll(presentGroupNames);
                }
                int renderPackedLight = effectivePackedLightForScriptParts(presentGroupNames);
                currentMatId = 0;
                if (legacyDisplaySelection) {
                    boolean boundRollsign = false;
                    try {
                        mqoModel.renderNamedGroups(
                            poseStack,
                            buffer,
                            renderPackedLight,
                            overlay,
                            false,
                            normalizedNames,
                            this
                        );
                    } finally {
                        if (boundRollsign) {
                            clearUvWindow();
                            clearScriptTexture();
                        }
                    }
                } else {
                    if (currentPass >= 2) {
                        // Emissive pass: RTM light groups (lightF, lightB e…
                        mqoModel.renderNamedGroups(poseStack, buffer, renderPackedLight, overlay, false, normalizedNames, this);
                        mqoModel.renderNamedGroups(poseStack, buffer, renderPackedLight, overlay, true, normalizedNames, this);
                    } else {
                        if (currentPass <= 0) {
                            mqoModel.renderNamedGroups(poseStack, buffer, renderPackedLight, overlay, false, normalizedNames, this);
                        } else {
                            mqoModel.renderNamedGroups(
                                poseStack,
                                buffer,
                                renderPackedLight,
                                overlay,
                                true,
                                normalizedNames,
                                this
                            );
                        }
                    }
                }
            } finally {
                packedLight = savedPackedLight;
                lightmapMaxForced = savedLightmapMaxForced;
                // renderParts
                while (matrixDepth > baseDepth) {
                    poseStack.popPose();
                    matrixDepth--;
                }
            }
        }

        private int effectivePackedLightForScriptParts(Set<String> presentGroupNames) {
            if (!(currentEntity instanceof jp.ngt.rtm.entity.train.EntityTrainBase train)) {
                return packedLight;
            }
            // pass 3/4 = /
            if (currentPass >= 3) {
                return 0xF000F0;
            }
            if (lightmapMaxForced) {
                return packedLight;
            }
            if (packedLight == basePackedLight) {
                return packedLight;
            }
            if (presentGroupNames == null || presentGroupNames.isEmpty()) {
                return basePackedLight;
            }
            for (String name : presentGroupNames) {
                String lower = name == null ? "" : name.toLowerCase(Locale.ROOT);
                if (!isInteriorEmissionGroup(lower) && !isLegacyDisplayGroup(lower)) {
                    return basePackedLight;
                }
            }
            if (train.getTrainStateData(jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_InteriorLight.id) <= 0) {
                for (String name : presentGroupNames) {
                    String lower = name == null ? "" : name.toLowerCase(Locale.ROOT);
                    if (isInteriorEmissionGroup(lower)) {
                        return basePackedLight;
                    }
                }
            }
            return packedLight;
        }

        private static String normalizeLegacyGroupName(String groupName) {
            return groupName == null ? "" : groupName.trim().toLowerCase(Locale.ROOT);
        }

        private static boolean isLightOffGroup(String lowerGroupName) {
            if (lowerGroupName == null || lowerGroupName.isBlank()) {
                return false;
            }
            boolean lightLike = lowerGroupName.contains("light") || lowerGroupName.contains("lamp");
            if (!lightLike) {
                return false;
            }
            return lowerGroupName.endsWith("_off")
                || lowerGroupName.endsWith("-off")
                || lowerGroupName.endsWith("off")
                || lowerGroupName.contains("_off_")
                || lowerGroupName.contains("-off-");
        }

        private List<String> stripLegacyPlaceholderGroups(List<String> groupNames) {
            if (groupNames == null || groupNames.isEmpty() || mqoModel == null) {
                return groupNames;
            }
            boolean hasIndexedDest = mqoModel.hasGroupNamed("dest0");
            boolean hasIndexedType = mqoModel.hasGroupNamed("type0");
            boolean hasAnimatedDoors = mqoModel.hasGroupNamed("doorFL")
                || mqoModel.hasGroupNamed("doorFR")
                || mqoModel.hasGroupNamed("doorBL")
                || mqoModel.hasGroupNamed("doorBR");
            boolean hasCabLeverStates = mqoModel.hasGroupNamed("L_F")
                || mqoModel.hasGroupNamed("L_M")
                || mqoModel.hasGroupNamed("L_B");
            List<String> result = new ArrayList<>(groupNames.size());
            for (String group : groupNames) {
                if (group == null) {
                    continue;
                }
                String lower = group.trim().toLowerCase(Locale.ROOT);
                if (hasIndexedDest && lower.equals("dest")) continue;
                if (hasIndexedType && lower.equals("type")) continue;
                if (hasCabLeverStates && lower.equals("lever")) continue;
                if (hasAnimatedDoors && lower.equals("door")) continue;
                result.add(group);
            }
            return result;
        }

        private boolean isLegacyDisplaySelection(List<String> groupNames) {
            if (groupNames == null || groupNames.isEmpty()) {
                return false;
            }
            for (String groupName : groupNames) {
                if (!isLegacyDisplayGroup(groupName)) {
                    return false;
                }
            }
            return true;
        }

        private static boolean isAllDigitsFrom(String s, int start) {
            int len = s.length();
            if (len <= start) return false;
            for (int i = start; i < len; i++) {
                if (!Character.isDigit(s.charAt(i))) return false;
            }
            return true;
        }

        private boolean isLegacyDisplayGroup(String groupName) {
            if (groupName == null) {
                return false;
            }
            String lower = groupName.trim().toLowerCase(Locale.ROOT);
            return lower.equals("dest")
                || lower.equals("type")
                || (lower.startsWith("dest") && isAllDigitsFrom(lower, 4))
                || (lower.startsWith("type") && isAllDigitsFrom(lower, 4));
        }

        private boolean shouldRenderLightGroup(jp.ngt.rtm.entity.train.EntityTrainBase train, String groupName) {
            if (train == null || groupName == null) {
                return true;
            }
            String lower = groupName.toLowerCase(Locale.ROOT);
            if (lower.equals("lightf") || lower.equals("lightb")) {
                // RTM script lightF/lightB JS
                return true;
            }
            boolean head = lower.contains("hlight") || lower.contains("headlight") || lower.contains("head_light") || lower.equals("lightf");
            boolean tail = lower.contains("tlight") || lower.contains("taillight") || lower.contains("tail_light") || lower.equals("lightb");
            boolean auxiliary = lower.contains("elight");
            if (!head && !tail && !auxiliary) {
                return true;
            }
            int mode = train.getTrainStateData(jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Light.id);
            if (mode <= 0) {
                return false;
            }
            if (head) {
                return mode == 1 || mode == 3 || mode == 2;
            }
            if (tail) {
                return mode >= 2;
            }
            return true;
        }

        private boolean shouldRenderInteriorGroup(String groupName, boolean renderInterior) {
            return true;
        }

        private Set<String> filterLegacyScriptEmissiveGroups(Set<String> groupNames) {
            if (groupNames == null || groupNames.isEmpty()) {
                return groupNames;
            }
            jp.ngt.rtm.entity.train.EntityTrainBase train =
                currentEntity instanceof jp.ngt.rtm.entity.train.EntityTrainBase t ? t : null;
            boolean interiorOn = train != null
                && train.getTrainStateData(jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_InteriorLight.id) > 0;
            Set<String> result = new LinkedHashSet<>(groupNames.size());
            for (String name : groupNames) {
                if (shouldRenderLegacyScriptEmissiveGroup(train, name, interiorOn)) {
                    result.add(name);
                }
            }
            return result;
        }

        private boolean shouldRenderLegacyScriptEmissiveGroup(jp.ngt.rtm.entity.train.EntityTrainBase train,
                                                               String groupName, boolean interiorOn) {
            if (groupName == null || groupName.isBlank()) {
                return false;
            }
            String lower = groupName.toLowerCase(Locale.ROOT);
            if (train != null) {
                // Light ( )
                if (currentPass >= 3) {
                    return true;
                }
                // pass 2 =
                return interiorOn && isInteriorEmissionGroup(lower);
            }
            if (isLegacyDisplayGroup(lower)) {
                return true;
            }
            if (isInteriorEmissionGroup(lower)) {
                return interiorOn;
            }
            // Automatic gate pass/fail display (sign_F / sign_B). The original renders this in pass 2.
            if (lower.startsWith("sign_") || lower.equals("sign")) {
                return true;
            }
            if (lower.matches("lamp_\\d+")) {
                return false;
            }
            if (lower.contains("doorlamp")) {
                return false;
            }
            // Name-based filtering does not exist in the original, but RTMU needs it for per-group rendering.
            if (lower.contains("light") || lower.contains("lamp") || lower.contains("marker")) {
                return shouldRenderLightGroup(train, lower) && !isLightOffGroup(lower);
            }
            return false;
        }

        private boolean isInteriorEmissionGroup(String lowerGroupName) {
            return lowerGroupName.contains("light")
                || lowerGroupName.contains("lamp")
                || lowerGroupName.contains("_ceil")
                || lowerGroupName.contains("led_box")
                || lowerGroupName.contains("led");
        }

        private boolean bindLegacyRollsignTextureIfPresent(List<String> groupNames) {
            if (!(currentEntity instanceof jp.ngt.rtm.entity.train.EntityTrainBase train)) {
                return false;
            }
            var definition = com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry.getById(train.getModelName());
            if (definition == null) {
                return false;
            }
            String rollsignTexture = definition.getRollsignTexture();
            if (rollsignTexture == null || rollsignTexture.isBlank()) {
                return false;
            }
            int count = Math.max(1, definition.getRollsignNames().isEmpty() ? 1 : definition.getRollsignNames().size());
            int rawDest = train.getTrainStateData(
                jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Destination.id);
            int index = Math.floorMod(rawDest, count);
            float v0 = index / (float) count;
            float v1 = (index + 1.0F) / (float) count;
            bindScriptTexture("minecraft", rollsignTexture, 0);
            setUvWindow(0.0, v0, 1.0, v1);
            return true;
        }

        private boolean isEmissiveGroup(String groupName) {
            if (groupName == null) {
                return false;
            }
            String lower = groupName.toLowerCase(Locale.ROOT);
            return lower.contains("light")
                || lower.contains("lamp")
                || lower.contains("marker")
                || lower.contains("led")
                || lower.contains("幕")
                || lower.contains("roll")
                || lower.equals("dest")
                || lower.equals("type")
                || DEST_N_PATTERN.matcher(lower).matches()
                || TYPE_N_PATTERN.matcher(lower).matches()
                || lower.contains("destination");
        }

        public void renderPart(String group) {
            renderParts(group);
        }

        public void render(Object groups) {
            renderParts(groups);
        }

        public boolean hasScriptRenderedGroups() {
            // RTM scripts own every group registered via regist…
            return !scriptRegisteredGroups.isEmpty()
                || !scriptedOpaqueGroups.isEmpty()
                || !scriptedTranslucentGroups.isEmpty();
        }

        /** script */
        public void clearScriptRegisteredGroups() {
            scriptRegisteredGroups.clear();
            scriptedOpaqueGroups.clear();
            scriptedTranslucentGroups.clear();
            scriptedEmissiveGroups.clear();
        }

        public boolean shouldRenderBakedGroup(String groupName, boolean translucent) {
            String normalized = normalizeLegacyGroupName(groupName);
            if (normalized.isEmpty()) {
                return true;
            }
            // Do not draw angle-bent variants (they scatter at origin pose).
            if (isBendVariant(normalized)) {
                return false;
            }
            // Bogie/wheel groups also always render baked (prefer overlap over disappearing).
            boolean isBogieLike = isBogieLikeGroup(normalized);
            if (isBogieLike) {
                return !scriptedOpaqueGroups.contains(normalized)
                    && !scriptedTranslucentGroups.contains(normalized);
            }
            // Groups registered by the script in init are fully…
            if (scriptRegisteredGroups.contains(normalized)) {
                return false;
            }
            // If a switch family is registered, drop unregistered siblings from baked rendering too.
            if (scriptRegisteredAnyInSelectorFamily(normalized)) {
                return false;
            }
            // If any type* is registered, do not draw unregistered type* variants.
            if (normalized.startsWith("type") && scriptRegisteredAnyWithPrefix("type")) {
                return false;
            }
            return !scriptedOpaqueGroups.contains(normalized)
                && !scriptedTranslucentGroups.contains(normalized);
        }

        /** True if scriptRegisteredGroups contains at least one group starting with the given prefix. */
        private boolean scriptRegisteredAnyWithPrefix(String prefix) {
            for (String g : scriptRegisteredGroups) {
                if (g.startsWith(prefix)) {
                    return true;
                }
            }
            return false;
        }

        private boolean currentTrainHasSeparateBogieModel() {
            if (!(currentEntity instanceof jp.ngt.rtm.entity.train.EntityTrainBase train)) {
                return false;
            }
            VehicleDefinition def = VehicleRegistry.getById(train.getModelName());
            return def != null && def.getBogies().stream()
                .anyMatch(b -> b.modelFile() != null && !b.modelFile().isBlank());
        }

        private static boolean isBogieLikeGroup(String normalized) {
            if (normalized == null || normalized.isBlank()) {
                return false;
            }
            return normalized.contains("bogie")
                || normalized.contains("wheel")
                || normalized.contains("truck")
                || normalized.contains("daisya")
                || normalized.contains("daisha")
                || normalized.contains("sharin")
                || normalized.startsWith("台車");
        }

        private boolean scriptRegisteredAnyInSelectorFamily(String normalizedGroupName) {
            if (scriptRegisteredGroups.isEmpty()) {
                return false;
            }
            String family = selectorFamilyKey(normalizedGroupName);
            if (family == null || family.length() < 3) {
                return false;
            }
            for (String registered : scriptRegisteredGroups) {
                String registeredFamily = selectorFamilyKey(registered);
                if (family.equals(registeredFamily)) {
                    return true;
                }
            }
            return false;
        }

        private static final java.util.regex.Pattern TRAILING_NUM_PATTERN = java.util.regex.Pattern.compile("[_-]?\\d+$");
        private static final java.util.regex.Pattern STATE_SUFFIX_1 = java.util.regex.Pattern.compile("(?i)([_-]?(on|off))\\d*$");
        private static final java.util.regex.Pattern STATE_SUFFIX_2 = java.util.regex.Pattern.compile("(?i)([_-]?(on|off))([_-].*)$");
        private static final java.util.regex.Pattern TRAILING_SEP_PATTERN = java.util.regex.Pattern.compile("[_-]+$");
        private static final java.util.regex.Pattern LV_PATTERN = java.util.regex.Pattern.compile("lv[_-]?[fnb]");

        private static String selectorFamilyKey(String groupName) {
            if (groupName == null || groupName.isBlank()) {
                return null;
            }
            String lower = groupName.trim().toLowerCase(Locale.ROOT);

            // Pack-specific but stable RTM selector families.
            if (lower.startsWith("cp6_hood")) return "cp6_hood";
            if (lower.startsWith("cp7_hood")) return "cp7_hood";
            if (lower.startsWith("ex16_light_f_")) return "ex16_light_f";
            if (lower.startsWith("ex16_light_r_")) return "ex16_light_r";
            if (lower.startsWith("doorlamp_")) return stripStateSuffix(lower);
            if (lower.startsWith("mark_number")) return "mark_number";
            if (lower.startsWith("mark_old")) return "mark_old";
            if (lower.startsWith("mark_new")) return "mark_new";
            if (lower.startsWith("under_panel")) return "under_panel";
            if (lower.startsWith("under") && lower.length() > 5 && Character.isDigit(lower.charAt(5))) return "under";
            if (lower.startsWith("notch") && lower.length() > 5 && Character.isDigit(lower.charAt(5))) return "notch";
            if (lower.startsWith("brake") && lower.length() > 5 && Character.isDigit(lower.charAt(5))) return "brake";
            if (LV_PATTERN.matcher(lower).matches()) return "lv";

            // Generic state meshes used by many RTM scripts.
            if (lower.contains("light") || lower.contains("lamp") || lower.contains("marker")) {
                String stripped = stripStateSuffix(lower);
                stripped = TRAILING_NUM_PATTERN.matcher(stripped).replaceAll("");
                return stripped.length() >= 3 ? stripped : null;
            }
            return null;
        }

        private static String stripStateSuffix(String lowerGroupName) {
            String stripped = STATE_SUFFIX_1.matcher(lowerGroupName).replaceAll("");
            stripped = STATE_SUFFIX_2.matcher(stripped).replaceAll("$2");
            stripped = TRAILING_SEP_PATTERN.matcher(stripped).replaceAll("");
            return stripped.isEmpty() ? lowerGroupName : stripped;
        }

        public int getMatrixDepth() {
            return matrixDepth;
        }

        public void restoreMatrixDepth(int targetDepth) {
            if (poseStack == null) {
                matrixDepth = Math.max(0, targetDepth);
                return;
            }
            int safeTarget = Math.max(0, targetDepth);
            while (matrixDepth > safeTarget) {
                poseStack.popPose();
                matrixDepth--;
            }
        }

        /** script ( ) */
        public float getWheelRotationR(Object entity) {
            if (entity instanceof jp.ngt.rtm.entity.train.EntityTrainBase train) {
                return train.wheelRotationR;
            }
            return 0.0F;
        }

        public int getTick(Object entity) {
            jp.ngt.rtm.render.PartsRenderer.markTimeAccessed();
            if (entity instanceof Entity e) {
                return e.tickCount;
            }
            if (entity instanceof net.minecraft.world.level.block.entity.BlockEntity be) {
                return be.getLevel() == null ? 0 : (int) be.getLevel().getGameTime();
            }
            return 0;
        }

        public long getSystemTime() {
            jp.ngt.rtm.render.PartsRenderer.markTimeAccessed();
            return System.currentTimeMillis() / 1000L;
        }

        /** Returns legacy renderer scratch data addressed by… */
        public Object getData(long key) {
            return scriptData.getOrDefault(key, 0);
        }

        /** Stores legacy renderer scratch data addressed by… */
        public void setData(long key, Object value) {
            scriptData.put(key, value == null ? 0 : value);
        }

        public int getMCTime(Object entity) {
            return (int) (getWorldDayTime(entity) % 24000L);
        }

        public int getMCTime() {
            return getMCTime(currentEntity);
        }

        public int getMCHour(Object entity) {
            int time = getMCTime(entity);
            return (time / 1000 + 6) % 24;
        }

        /** Returns the current world hour for old scripts th… */
        public int getMCHour() {
            return getMCHour(currentEntity);
        }

        public int getMCMinute(Object entity) {
            int time = getMCTime(entity);
            return (int) ((time % 1000) * 0.06F);
        }

        /** Returns the current world minute for old scripts… */
        public int getMCMinute() {
            return getMCMinute(currentEntity);
        }

        public float getMovingCount(Object entity) {
            if (entity instanceof InstalledObjectBlockEntity blockEntity) {
                return blockEntity.getBarMoveCount() / 90.0F;
            }
            return 0.0F;
        }

        public int getLightState(Object entity) {
            if (entity instanceof InstalledObjectBlockEntity blockEntity) {
                // Follows original getLightState: light = RS power +/-1, crossing = blink counter, signal = aspect.
                if (blockEntity.getCategory()
                        == com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory.LIGHT) {
                    return blockEntity.isPowered() ? 1 : -1;
                }
                return blockEntity.getLightCount();
            }
            return -1;
        }

        private long getWorldDayTime(Object entity) {
            jp.ngt.rtm.render.PartsRenderer.markTimeAccessed();
            try {
                if (entity instanceof Entity e) {
                    return e.level() == null ? 0 : e.level().dayTime();
                }
                if (entity instanceof net.minecraft.world.level.block.entity.BlockEntity be) {
                    return be.getLevel() == null ? 0 : be.getLevel().dayTime();
                }
                net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
                if (mc.level != null) {
                    return mc.level.dayTime();
                }
            } catch (Exception ignored) {
            }
            return 0;
        }

        public float sigmoid(double x) {
            if (x <= 0.0D) {
                return 0.0F;
            }
            if (x >= 1.0D) {
                return 1.0F;
            }
            double centered = (x - 0.5D) * 5.0D;
            double curved = centered / Math.sqrt(1.0D + centered * centered);
            return (float) ((curved + 1.0D) * 0.5D);
        }

        public boolean isRenderingTrain() {
            return currentEntity instanceof jp.ngt.rtm.entity.train.EntityTrainBase;
        }

        public boolean isRenderingInteriorLitTrain() {
            return currentEntity instanceof jp.ngt.rtm.entity.train.EntityTrainBase t
                && t.getTrainStateData(jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_InteriorLight.id) > 0;
        }

        private jp.ngt.rtm.entity.train.EntityTrainBase extractTrain(Object entity) {
            if (entity instanceof jp.ngt.rtm.entity.train.EntityTrainBase t) return t;
            return currentEntity instanceof jp.ngt.rtm.entity.train.EntityTrainBase t ? t : null;
        }

        public float getDoorMovementL(Object entity) {
            jp.ngt.rtm.entity.train.EntityTrainBase t = extractTrain(entity);
            return t == null ? 0.0F : Math.min(1.0F, t.doorMoveL / 60.0F);
        }

        public float getDoorMovementR(Object entity) {
            jp.ngt.rtm.entity.train.EntityTrainBase t = extractTrain(entity);
            return t == null ? 0.0F : Math.min(1.0F, t.doorMoveR / 60.0F);
        }

        public float getDoorMovementL() { return getDoorMovementL(currentEntity); }
        public float getDoorMovementR() { return getDoorMovementR(currentEntity); }

        public float getPantographMovementBack(Object entity) {
            jp.ngt.rtm.entity.train.EntityTrainBase t = extractTrain(entity);
            return t == null ? 1.0F : t.pantograph_B / 40.0F;
        }

        public float getPantographMovementFront(Object entity) {
            jp.ngt.rtm.entity.train.EntityTrainBase t = extractTrain(entity);
            return t == null ? 1.0F : t.pantograph_F / 40.0F;
        }

        public float getPantographMovementBack() { return getPantographMovementBack(currentEntity); }
        public float getPantographMovementFront() { return getPantographMovementFront(currentEntity); }

        public void pushMatrix() {
            if (poseStack != null) {
                poseStack.pushPose();
                matrixDepth++;
            }
            scriptLocalStack.push(scriptLocalOrigin);
            recordOp(OP_PUSH, 0, 0, 0, 0, 0, null, ' ');
        }

        public void popMatrix() {
            if (poseStack != null && matrixDepth > 0) {
                poseStack.popPose();
                matrixDepth--;
            }
            scriptLocalOrigin = scriptLocalStack.isEmpty() ? Vec3.ZERO : scriptLocalStack.pop();
            recordOp(OP_POP, 0, 0, 0, 0, 0, null, ' ');
        }

        public void translate(float x, float y, float z) {
            // NaN/Infinite : script undefined NaN p
            if (!Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(z)) return;
            if (poseStack != null) {
                poseStack.translate(x, y, z);
            }
            scriptLocalOrigin = scriptLocalOrigin.add(x, y, z);
            recordOp(OP_TRANSLATE, x, y, z, 0, 0, null, ' ');
        }

        public void rotate(float angle, float x, float y, float z) {
            // NaN/Infinite
            if (!Float.isFinite(angle) || !Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(z)) return;
            recordOp(OP_ROTATE_FREE, angle, x, y, z, 0, null, ' ');
            if (poseStack == null) {
                return;
            }
            // 0 - SL rod 0
            if (angle == 0.0f) return;
            if (x == 1.0f && y == 0.0f && z == 0.0f) {
                poseStack.mulPose(Axis.XP.rotationDegrees(angle));
            } else if (x == 0.0f && y == 1.0f && z == 0.0f) {
                poseStack.mulPose(Axis.YP.rotationDegrees(angle));
            } else if (x == 0.0f && y == 0.0f && z == 1.0f) {
                poseStack.mulPose(Axis.ZP.rotationDegrees(angle));
            }
            // (RTM script )
        }

        public void rotate(double angle, String axis, double originX, double originY, double originZ) {
            if (poseStack == null || axis == null || axis.isBlank()) {
                return;
            }
            // NaN/Infinite
            if (!Double.isFinite(angle) || !Double.isFinite(originX)
                || !Double.isFinite(originY) || !Double.isFinite(originZ)) return;

            float a = (float) angle;
            float x = (float) originX;
            float y = (float) originY;
            float z = (float) originZ;
            // translate + rotate(float, ...) + translate

            translate(x, y, z);
            switch (axis.trim().toUpperCase()) {
                case "X" -> rotate(a, 1.0f, 0.0f, 0.0f);
                case "Y" -> rotate(a, 0.0f, 1.0f, 0.0f);
                case "Z" -> rotate(a, 0.0f, 0.0f, 1.0f);
                default -> {
                    RealTrainModUnofficial.LOGGER.warn("Unsupported rotate axis in script: {}", axis);
                }
            }
            translate(-x, -y, -z);
        }

        public void scale(float x, float y, float z) {
            // NaN/Infinite/Zero : 0 NaN matrix
            if (!Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(z)) return;
            if (x == 0.0f || y == 0.0f || z == 0.0f) return;
            if (poseStack != null) {
                poseStack.scale(x, y, z);
            }
            recordOp(OP_SCALE, x, y, z, 0, 0, null, ' ');
        }

        private static final int EXPAND_GROUP_CACHE_MAX = 256;
        private static final java.util.concurrent.ConcurrentHashMap<String, List<String>> EXPAND_GROUP_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

        private static List<String> extractGroupNames(Object groups) {
            if (groups == null) {
                return Collections.emptyList();
            }
            if (groups instanceof String s) {
                return expandSerializedGroupNames(s);
            }
            if (groups instanceof List<?> list) {
                // fast path for Java List (common)
                if (list.isEmpty()) return Collections.emptyList();
                boolean allStrings = true;
                for (int i = 0, n = list.size(); i < n; i++) {
                    if (!(list.get(i) instanceof String)) { allStrings = false; break; }
                }
                if (allStrings) {
                    // Many scripts pass a pre-split list of group names
                    List<String> out = new ArrayList<>(list.size());
                    for (int i = 0, n = list.size(); i < n; i++) {
                        String v = (String) list.get(i);
                        List<String> expanded = expandSerializedGroupNames(v);
                        if (expanded.isEmpty()) continue;
                        if (expanded.size() == 1) out.add(expanded.get(0));
                        else out.addAll(expanded);
                    }
                    return out.isEmpty() ? Collections.emptyList() : out;
                }
                List<String> out = new ArrayList<>(list.size());
                for (int i = 0, n = list.size(); i < n; i++) {
                    Object value = list.get(i);
                    if (value == null) continue;
                    List<String> expanded = expandSerializedGroupNames(String.valueOf(value));
                    if (expanded.isEmpty()) continue;
                    if (expanded.size() == 1) out.add(expanded.get(0));
                    else out.addAll(expanded);
                }
                return out.isEmpty() ? Collections.emptyList() : out;
            }
            if (groups instanceof java.util.Collection<?> collection) {
                if (collection.isEmpty()) return Collections.emptyList();
                List<String> out = new ArrayList<>(collection.size());
                for (Object value : collection) {
                    if (value == null) continue;
                    List<String> expanded = expandSerializedGroupNames(String.valueOf(value));
                    if (expanded.isEmpty()) continue;
                    if (expanded.size() == 1) out.add(expanded.get(0));
                    else out.addAll(expanded);
                }
                return out.isEmpty() ? Collections.emptyList() : out;
            }
            if (groups.getClass().isArray()) {
                int len = java.lang.reflect.Array.getLength(groups);
                if (len == 0) return Collections.emptyList();
                List<String> out = new ArrayList<>(len);
                for (int i = 0; i < len; i++) {
                    Object value = java.lang.reflect.Array.get(groups, i);
                    if (value == null) continue;
                    List<String> expanded = expandSerializedGroupNames(String.valueOf(value));
                    if (expanded.isEmpty()) continue;
                    if (expanded.size() == 1) out.add(expanded.get(0));
                    else out.addAll(expanded);
                }
                return out.isEmpty() ? Collections.emptyList() : out;
            }
            if (groups instanceof Map<?, ?> map) {
                Object lengthValue = map.get("length");
                if (lengthValue instanceof Number lengthNumber) {
                    int length = lengthNumber.intValue();
                    List<String> result = new ArrayList<>(Math.max(0, length));
                    for (int i = 0; i < length; i++) {
                        Object value = map.get(String.valueOf(i));
                        if (value != null) {
                            List<String> expanded = expandSerializedGroupNames(String.valueOf(value));
                            if (expanded.size() == 1) result.add(expanded.get(0));
                            else result.addAll(expanded);
                        }
                    }
                    return result.isEmpty() ? Collections.emptyList() : result;
                }
                if (map.isEmpty()) return Collections.emptyList();
                List<String> result = new ArrayList<>(map.size());
                for (Object value : map.values()) {
                    if (value == null) continue;
                    List<String> expanded = expandSerializedGroupNames(String.valueOf(value));
                    if (expanded.size() == 1) result.add(expanded.get(0));
                    else result.addAll(expanded);
                }
                return result.isEmpty() ? Collections.emptyList() : result;
            }

            List<String> scriptObjectGroups = extractScriptObjectGroupNames(groups);
            return scriptObjectGroups == null ? Collections.emptyList() : scriptObjectGroups;
        }

        private static List<String> expandSerializedGroupNames(String groups) {
            if (groups == null) return Collections.emptyList();
            String raw = groups.trim();
            if (raw.isEmpty()) return Collections.emptyList();

            List<String> cached = EXPAND_GROUP_CACHE.get(raw);
            if (cached != null) return cached;

            List<String> result;
            if (raw.indexOf(',') < 0 && raw.indexOf('\n') < 0 && raw.indexOf('\r') < 0) {
                String single = normalizeLegacyGroupName(raw);
                result = single.isEmpty() ? Collections.emptyList() : Collections.singletonList(single);
            } else {
                // split on comma, newline, or carriage return without regex
                ArrayList<String> tmp = new ArrayList<>(4);
                int len = raw.length();
                int start = 0;
                for (int i = 0; i <= len; i++) {
                    char c = (i == len) ? ',' : raw.charAt(i);
                    if (c == ',' || c == '\n' || c == '\r') {
                        if (i > start) {
                            String token = raw.substring(start, i).trim();
                            if (!token.isEmpty()) {
                                String normalized = normalizeLegacyGroupName(token);
                                if (!normalized.isEmpty()) tmp.add(normalized);
                            }
                        }
                        start = i + 1;
                    }
                }
                if (tmp.isEmpty()) result = Collections.emptyList();
                else if (tmp.size() == 1) result = Collections.singletonList(tmp.get(0));
                else result = Collections.unmodifiableList(tmp);
            }

            if (EXPAND_GROUP_CACHE.size() > EXPAND_GROUP_CACHE_MAX) {
                EXPAND_GROUP_CACHE.clear();
            }
            EXPAND_GROUP_CACHE.put(raw, result);
            return result;
        }

        private static List<String> extractScriptObjectGroupNames(Object groups) {
            try {
                ScriptReflectCache cache = SCRIPT_REFLECT_CACHE.get(groups.getClass());
                if (cache.hasMember != null && cache.getMember != null) {
                    if (Boolean.TRUE.equals(cache.hasMember.invoke(groups, "groupsStr"))) {
                        Object strVal = cache.getMember.invoke(groups, "groupsStr");
                        if (strVal instanceof String s && !s.isBlank()) {
                            List<String> result = expandSerializedGroupNames(s);
                            if (!result.isEmpty()) {
                                return result;
                            }
                        }
                    }
                }

                if (cache.isArray != null && Boolean.TRUE.equals(cache.isArray.invoke(groups))) {
                    Integer length = getScriptObjectLength(groups, cache);
                    if (length != null && length >= 0) {
                        List<String> out = getScriptObjectElements(groups, cache, length);
                        return out.isEmpty() ? Collections.emptyList() : out;
                    }
                }
            } catch (Exception ignored) {
            }

            return null;
        }

        private static Integer getScriptObjectLength(Object groups, ScriptReflectCache cache) {
            try {
                if (cache.hasMember != null && cache.getMember != null
                        && Boolean.TRUE.equals(cache.hasMember.invoke(groups, "length"))) {
                    Object lengthValue = cache.getMember.invoke(groups, "length");
                    if (lengthValue instanceof Number lengthNumber) {
                        return lengthNumber.intValue();
                    }
                }
            } catch (Exception ignored) {
            }

            try {
                if (cache.getSize != null) {
                    Object sizeValue = cache.getSize.invoke(groups);
                    if (sizeValue instanceof Number lengthNumber) {
                        return lengthNumber.intValue();
                    }
                }
            } catch (Exception ignored) {
            }

            return null;
        }

        private static List<String> getScriptObjectElements(Object groups, ScriptReflectCache cache, int length) {
            List<String> result = new ArrayList<>(Math.max(0, length));
            try {
                if (cache.getMember != null) {
                    for (int i = 0; i < length; i++) {
                        Object value = cache.getMember.invoke(groups, String.valueOf(i));
                        if (value != null) {
                            List<String> expanded = expandSerializedGroupNames(String.valueOf(value));
                            if (expanded.size() == 1) result.add(expanded.get(0));
                            else result.addAll(expanded);
                        }
                    }
                    return result;
                }
            } catch (Exception ignored) {
            }
            try {
                if (cache.get != null) {
                    for (int i = 0; i < length; i++) {
                        Object value = cache.get.invoke(groups, i);
                        if (value != null) {
                            List<String> expanded = expandSerializedGroupNames(String.valueOf(value));
                            if (expanded.size() == 1) result.add(expanded.get(0));
                            else result.addAll(expanded);
                        }
                    }
                    return result;
                }
            } catch (Exception ignored) {
            }
            return Collections.emptyList();
        }

        // ---- NPC biped animation ----

        public void setRotationAngles(Object entity, Object partialTick) {
            float pt = partialTick instanceof Number n ? n.floatValue() : 0.0F;
            float speed = 0.0F;
            boolean onGround = true;
            if (entity instanceof jp.ngt.rtm.entity.train.EntityTrainBase train) {
                speed = Math.abs(train.getSpeed());
            }
            float swingProgress = Math.min(1.0F, speed * 10.0F);
            float swing = Mth.cos(swingProgress * (float) Math.PI * 0.6662F) * 2.0F;
            headAngleX = 0.0F;
            headAngleY = 0.0F;
            headAngleZ = 0.0F;
            bodyAngleX = 0.0F;
            bodyAngleY = 0.0F;
            bodyAngleZ = 0.0F;
            rightArmAngleX = swing * 0.5F;
            rightArmAngleY = 0.0F;
            rightArmAngleZ = 0.0F;
            leftArmAngleX = -swing * 0.5F;
            leftArmAngleY = 0.0F;
            leftArmAngleZ = 0.0F;
            rightLegAngleX = -swing * 0.5F;
            rightLegAngleY = 0.0F;
            rightLegAngleZ = 0.0F;
            leftLegAngleX = swing * 0.5F;
            leftLegAngleY = 0.0F;
            leftLegAngleZ = 0.0F;
        }

        public void rotateAndRender(Object parts, double pivotX, double pivotY, double pivotZ,
                                    double angleX, double angleY, double angleZ) {
            if (poseStack == null) return;
            pushMatrix();
            translate((float) pivotX, (float) pivotY, (float) pivotZ);
            if (angleZ != 0) poseStack.mulPose(Axis.ZP.rotationDegrees((float) angleZ));
            if (angleY != 0) poseStack.mulPose(Axis.YP.rotationDegrees((float) angleY));
            if (angleX != 0) poseStack.mulPose(Axis.XP.rotationDegrees((float) angleX));
            translate(-(float) pivotX, -(float) pivotY, -(float) pivotZ);
            renderParts(parts);
            popMatrix();
        }

        // ---- Entity position/orientation getters (rendere…

        public double getX(Object entity) {
            if (entity instanceof net.minecraft.world.entity.Entity e) return e.getX();
            if (entity instanceof net.minecraft.world.level.block.entity.BlockEntity be)
                return be.getBlockPos().getX();
            return 0.0;
        }

        public double getY(Object entity) {
            if (entity instanceof net.minecraft.world.entity.Entity e) return e.getY();
            if (entity instanceof net.minecraft.world.level.block.entity.BlockEntity be)
                return be.getBlockPos().getY();
            return 0.0;
        }

        public double getZ(Object entity) {
            if (entity instanceof net.minecraft.world.entity.Entity e) return e.getZ();
            if (entity instanceof net.minecraft.world.level.block.entity.BlockEntity be)
                return be.getBlockPos().getZ();
            return 0.0;
        }

        public float getYaw(Object entity) {
            if (entity instanceof net.minecraft.world.entity.Entity e) return e.getYRot();
            return 0.0F;
        }

        public float getPitch(Object entity) {
            if (entity instanceof net.minecraft.world.entity.Entity e) return e.getXRot();
            return 0.0F;
        }

        public Object getWorld(Object entity) {
            if (entity instanceof net.minecraft.world.entity.Entity e) return e.level();
            if (entity instanceof net.minecraft.world.level.block.entity.BlockEntity be) return be.getLevel();
            return null;
        }

        // ---- Block/entity state queries ----

        public boolean isPowered(Object entity) {
            if (entity instanceof InstalledObjectBlockEntity be) return be.isPowered();
            if (entity instanceof net.minecraft.world.level.block.entity.BlockEntity be) {
                net.minecraft.world.level.Level lvl = be.getLevel();
                if (lvl != null) return lvl.hasNeighborSignal(be.getBlockPos());
            }
            return false;
        }

        public boolean isOpaqueCube(Object entity) { return false; }

        public boolean isRidden(Object entity) {
            if (entity instanceof net.minecraft.world.entity.Entity e)
                return !e.getPassengers().isEmpty();
            return false;
        }

        public int getLodState(Object entity) { return 0; }

        /** fixture meta = clicked face (0-5). */
        public int getMetadata(Object entity) {
            if (entity instanceof InstalledObjectBlockEntity be) {
                int face = be.getMountFace();
                return face >= 0 ? face : 1;
            }
            return 0;
        }

        public boolean isSwitchRail(Object entity) {
            if (entity instanceof net.minecraft.world.level.block.entity.BlockEntity be) {
                net.minecraft.world.level.Level lvl = be.getLevel();
                if (lvl != null) {
                    net.minecraft.world.level.block.state.BlockState state = lvl.getBlockState(be.getBlockPos());
                    String blockId = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
                    return blockId.contains("switch") || blockId.contains("point");
                }
            }
            return false;
        }

        // ---- Rail/wire rendering helpers (stubs for scrip…

        public void renderStaticParts(Object entity, double posX, double posY, double posZ) {
            // renderParts with null renders all groups — serves…
            if (mqoModel != null && poseStack != null && buffer != null) {
                renderParts(scriptRegisteredGroups.isEmpty() ? "base" : scriptRegisteredGroups.iterator().next());
            }
        }

        // Legacy behavior.

        public void renderRailMapStatic(Object... args) {}

        public void renderWireDeflection(Object... args) {}

        // ---- Brightness / lighting helpers ----

        public float getBrightness(Object world, double x, double y, double z) {
            return 1.0F;
        }

        public float getBrightness(Object world, int x, int y, int z) {
            return 1.0F;
        }

        // ---- Light position and surface normal helpers (s…

        public double[] getLightPos(Object entity, double offX, double offY, double offZ,
                                    double offYaw, double yaw) {
            double ex = getX(entity) + offX;
            double ey = getY(entity) + offY;
            double ez = getZ(entity) + offZ;
            // Forward renderLightEffect(Object, double[] pos, ...) to the matching implementation.
            return new double[]{ ex, ey, ez };
        }

        public float[] getNormal(Object entity, double nx, double ny, double nz,
                                 double pitch, double yaw) {
            return new float[]{ (float) nx, (float) ny, (float) nz };
        }

        // ---- Rotation by Axis enum value ----

        public float getRotation(Object entity, int axisId) {
            if (entity instanceof InstalledObjectBlockEntity be) {
                switch (axisId) {
                    case 3, 4 -> { return be.getYaw(); } // POSITIVE_Y / NEGATIVE_Y
                    default   -> { return 0.0F; }
                }
            }
            return 0.0F;
        }

        // Inventory-dependent scripts must run again when t…
        public Object getInventoryItem(Object entity, int slot) {
            disableReplayCacheForFrame();
            return jp.ngt.ngtlib.renderer.LegacyItemRenderer.inventoryItem(entity,slot);
        }

        public int getStackSize(Object stack) {
            var nativeStack=jp.ngt.mccompat.ItemStackCompat.unwrap(stack);
            return nativeStack==null ? 0 : nativeStack.getCount();
        }

        public void renderItem(Object entity, Object item) {
            disableReplayCacheForFrame();
            var stack=jp.ngt.mccompat.ItemStackCompat.unwrap(item);
            if(stack==null || stack.isEmpty()) return;
            if(jp.ngt.ngtlib.renderer.GLRecorder.active()!=null) {
                jp.ngt.ngtlib.renderer.LegacyItemRenderer.INSTANCE.renderItem(entity,item,0);
            } else if(poseStack!=null && buffer!=null) {
                var minecraft=net.minecraft.client.Minecraft.getInstance();
                minecraft.getItemRenderer().renderStatic(stack,net.minecraft.world.item.ItemDisplayContext.FIXED,
                        packedLight,overlay,poseStack,buffer,minecraft.level,
                        entity instanceof net.minecraft.world.entity.Entity nativeEntity ? nativeEntity.getId():0);
            }
        }

        // ---- Player camera / view ----

        public float getPlayerYaw() {
            try {
                net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
                if (mc.player != null) return mc.player.getYRot();
            } catch (Exception ignored) {}
            return 0.0F;
        }

        // ---- System clock helpers ----

        public long getSystemTimeMillis() {
            jp.ngt.rtm.render.PartsRenderer.markTimeAccessed();
            return System.currentTimeMillis();
        }

        public int getSystemHour() {
            return java.time.LocalTime.now().getHour();
        }

        public int getSystemMinute() {
            return java.time.LocalTime.now().getMinute();
        }

        public int getSystemSecond() {
            return java.time.LocalTime.now().getSecond();
        }

        public int getSystemMillisecond() {
            return (int) (System.currentTimeMillis() % 1000L);
        }

        // ---- Color as int (returned by renderer.getColor(…

        public int getColor(Object entity) { return 0xFFFFFF; }
    }

    /** GL11 poseStack */
    // Compatibility shim classes previously used as JS reimplementation targets were removed (unified into real classes + PRELUDE).

    /** new Parts(...) registerParts */
    // Compatibility shim classes previously used as JS reimplementation targets were removed (unified into real classes + PRELUDE).

    /** NGTText stub. Each method is unified into a single definition. */
    // Compatibility shim classes previously used as JS reimplementation targets were removed (unified into real classes + PRELUDE).

    /** RTM jp.ngt.ngtlib.io.NGTLog */
    // Compatibility shim classes previously used as JS reimplementation targets were removed (unified into real classes + PRELUDE).

    /** RTM jp.ngt.ngtlib.util.NGTUtil */
    // Compatibility shim classes previously used as JS reimplementation targets were removed (unified into real classes + PRELUDE).

    /** RTM jp.ngt.ngtlib.math.NGTMath */
    // Compatibility shim classes previously used as JS reimplementation targets were removed (unified into real classes + PRELUDE).
}
