package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import com.portofino.realtrainmodunofficial.client.render.gpu.Surface;
import jp.ngt.ngtlib.renderer.LegacyRenderState;
import jp.ngt.ngtlib.renderer.LegacyRenderState.Snapshot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;

/** 固定機能の状態 → RenderType と Surface */
public final class LegacyRenderTypes extends RenderType {
    private static final int LIMIT = 4096;
    private static final ResourceLocation WHITE = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    private record Key(ResourceLocation texture, Snapshot state, VertexFormat.Mode mode, boolean points, float alpha, boolean pack) {}

    private static final Map<Key, RenderType> types = new HashMap<>();
    private static final Map<Key, Surface> surfaces = new HashMap<>();
    /** 同じ設定は同じ物にする */
    private static final Map<Surface, Surface> shared = new HashMap<>();
    /** 溜めた頂点の描き方 */
    private static final Map<RenderType, Surface> captured = new HashMap<>();
    private static final Matrix4f fogView = new Matrix4f();
    private static ShaderInstance shader;
    private static int stamp;

    static ResourceLocation white() { return WHITE; }

    private LegacyRenderTypes() {
        super("legacy_unused", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, false, () -> {}, () -> {});
    }

    public static void register(RegisterShadersEvent event) throws IOException {
        var id = ResourceLocation.fromNamespaceAndPath("realtrainmodunofficial", "legacy_entity");
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id, DefaultVertexFormat.NEW_ENTITY), loaded -> {
            shader = loaded;
            RailwayRenderer.reset();
            LegacyPointRenderType.reset();
        });
    }

    static void clear() {
        types.clear();
        surfaces.clear();
        shared.clear();
        captured.clear();
        MinecraftSurfaces.clear();
        stamp++;
    }

    /** 変わったら Surface を取り直す */
    /** 変わったら、前に作った描き方は使えない */
    public static int stamp() { return stamp * 2 + (ShaderCompat.active() ? 1 : 0); }

    /** 画像が変わったら作り直す */
    static void forgetTexture(ResourceLocation texture) {
        types.keySet().removeIf(key -> texture.equals(key.texture));
        surfaces.keySet().removeIf(key -> texture.equals(key.texture));
        captured.values().removeIf(surface -> texture.equals(surface.texture()));
        MinecraftSurfaces.clear();
        stamp++;
    }

    /** 今の状態で頂点を描く型 */
    public static RenderType of(ResourceLocation texture, VertexFormat.Mode mode) { return of(texture, mode, 1F); }

    static RenderType of(ResourceLocation texture, VertexFormat.Mode mode, float alpha) {
        return type(key(texture, mode, false, alpha));
    }

    static RenderType points(ResourceLocation texture) {
        return type(key(texture, VertexFormat.Mode.QUADS, true, 1F));
    }

    /** 今の状態でメッシュを描く時の設定 */
    public static Surface surface(ResourceLocation texture, float alpha) {
        Key key = key(texture, VertexFormat.Mode.TRIANGLES, false, alpha);
        Surface known = surfaces.get(key);
        if (known == null) {
            if (surfaces.size() > LIMIT) clear();
            surfaces.put(key, known = describe(key, key.pack ? type(key) : null));
        }
        return known;
    }

    /** 中身が同じなら前と同じ物を返す */
    static Surface shared(Surface surface) {
        Surface known = shared.putIfAbsent(surface, surface);
        return known == null ? surface : known;
    }

    /** 溜めた頂点をメッシュで描く時の設定 */
    static Surface surface(RenderType type) {
        Surface own = captured.get(type);
        if (own != null) return own;
        var match = MinecraftSurfaces.of(type);
        return match == null || match.closer() || type.sortOnUpload() ? null : match.surface();
    }

    private static Key key(ResourceLocation texture, VertexFormat.Mode mode, boolean points, float alpha) {
        // α は影パックの画像分けだけに使う
        boolean pack = ShaderCompat.active();
        return new Key(texture == null ? WHITE : texture, LegacyRenderState.playback(), mode, points, pack ? alpha : 1F, pack);
    }

    private static RenderType type(Key key) {
        RenderType known = types.get(key);
        if (known == null) {
            // 状態が増え続けても溜めない
            if (types.size() > LIMIT) clear();
            types.put(key, known = create(key));
            if (!key.points) captured.put(known, describe(key, key.pack ? known : null));
        }
        return known;
    }

    private static Surface describe(Key key, RenderType type) {
        Snapshot s = key.state;
        return shared(new Surface(key.texture, s.texture(), s.cull() ? s.cullFace() : Surface.NO_CULL,
            s.alphaTestFunction(), s.alphaReference(), s.lighting() ? Surface.FIXED : Surface.FLAT, true, s.fog(),
            s.blend(), s.source(), s.destination(), s.sourceAlpha(), s.destinationAlpha(),
            s.depthTest(), s.depthFunction(), s.depthWrite(),
            s.textureU(), s.textureV(), DynamicTextureRegistry.blur(key.texture), type));
    }

    private static RenderType create(Key key) {
        Snapshot s = key.state;
        boolean pack = key.pack;
        var transparency = new TransparencyStateShard("legacy_blend", () -> {
            if (s.blend()) {
                RenderSystem.enableBlend();
                RenderSystem.blendFuncSeparate(s.source(), s.destination(), s.sourceAlpha(), s.destinationAlpha());
            } else {
                RenderSystem.disableBlend();
            }
            GL11.glCullFace(s.cullFace());
        }, () -> {
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            GL11.glCullFace(Surface.BACK);
        });
        ResourceLocation texture = pack
            ? IrisTexturePasses.select(s.texture() ? key.texture : IrisTexturePasses.white(), s, key.alpha) : key.texture;
        RenderType type = create("rtmu_legacy", DefaultVertexFormat.NEW_ENTITY, key.mode, 1536, true, false,
            CompositeState.builder()
                .setShaderState(pack ? packProgram(s.blend(), s.depthWrite()) : new ShaderStateShard(() -> configure(s)))
                .setTextureState(new TextureStateShard(texture, DynamicTextureRegistry.blur(key.texture), false))
                .setTransparencyState(transparency)
                .setDepthTestState(s.depthTest() ? depth(s.depthFunction()) : NO_DEPTH_TEST)
                .setWriteMaskState(s.depthWrite() ? COLOR_DEPTH_WRITE : COLOR_WRITE)
                .setCullState(s.cull() && !key.points ? CULL : NO_CULL)
                .setTexturingState(pack && (s.textureU() != 0 || s.textureV() != 0) ? shifted(s.textureU(), s.textureV()) : DEFAULT_TEXTURING)
                .setLightmapState(LIGHTMAP)
                .setOverlayState(OVERLAY)
                .setLineState(new LineStateShard(OptionalDouble.of(s.lineWidth())))
                .createCompositeState(true));
        return key.points ? new LegacyPointRenderType(type, s.pointSize()) : type;
    }

    /** 影パックに UV のずれを伝える */
    private static TexturingStateShard shifted(float u, float v) {
        return new TexturingStateShard("legacy_uv", () -> RenderSystem.setTextureMatrix(new Matrix4f().translation(u, v, 0)),
            RenderSystem::resetTextureMatrix);
    }

    static ShaderStateShard packProgram(boolean blend, boolean depthWrite) {
        return blend && !depthWrite ? RENDERTYPE_ENTITY_SOLID_SHADER : RENDERTYPE_ENTITY_CUTOUT_SHADER;
    }

    /** 標準の物は 519 だと試験を切ってしまい、深度も書かれない */
    private static DepthTestStateShard depth(int function) {
        if (function == Surface.LEQUAL) return LEQUAL_DEPTH_TEST;
        return new DepthTestStateShard("legacy_depth", function) {
            @Override public void setupRenderState() {
                RenderSystem.enableDepthTest();
                RenderSystem.depthFunc(function);
            }

            @Override public void clearRenderState() {
                RenderSystem.disableDepthTest();
                RenderSystem.depthFunc(Surface.LEQUAL);
            }
        };
    }

    private static ShaderInstance configure(Snapshot s) {
        if (shader == null) throw new IllegalStateException("Legacy shader has not been registered");
        shader.safeGetUniform("LegacyUvOffset").set(s.textureU(), s.textureV());
        shader.safeGetUniform("LegacyLighting").set(s.lighting() ? 1 : 0);
        shader.safeGetUniform("LegacyTexture").set(s.texture() ? 1 : 0);
        shader.safeGetUniform("LegacyFog").set(s.fog() ? 1 : 0);
        shader.safeGetUniform("LegacyAlphaFunction").set(s.alphaTestFunction());
        shader.safeGetUniform("LegacyAlphaReference").set(s.alphaReference());
        shader.safeGetUniform("LegacyFogView").set(fogView.rotation(
            Minecraft.getInstance().gameRenderer.getMainCamera().rotation()));
        return shader;
    }
}
