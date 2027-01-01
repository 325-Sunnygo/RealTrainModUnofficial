package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import com.portofino.realtrainmodunofficial.client.render.gpu.DrawQueue;
import com.portofino.realtrainmodunofficial.client.render.gpu.Engine;
import com.portofino.realtrainmodunofficial.client.render.gpu.Geometry;
import com.portofino.realtrainmodunofficial.client.render.gpu.Lamps;
import com.portofino.realtrainmodunofficial.client.render.gpu.Surface;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import jp.ngt.ngtlib.renderer.LegacyRenderState;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** 描画エンジンの入口 */
public final class RailwayRenderer {
    private record Stroke(MeshCapture.Sink input, VertexConsumer output, Matrix4f clip, float width,
                          boolean strip, boolean points) {}
    private static final List<Stroke> strokes = new ArrayList<>();
    private static final Matrix4f view = new Matrix4f(), projection = new Matrix4f();
    private static final float[] tint = new float[4];
    private static DrawQueue queue;
    private static boolean active, pack, late, framed, failed, bypassed;

    private RailwayRenderer() {}

    public static void reset() {
        ScriptMeshes.clear();
        LegacyRenderTypes.clear();
        active = framed = false;
        queue = null;
        strokes.clear();
        Engine.reset();
    }

    /** メッシュをエンジンで描くか */
    public static boolean meshing() { return active && !bypassed; }

    /** 頂点もエンジンで描くか */
    public static boolean streaming() { return meshing() && !pack; }

    /** true の間は buffer に描く。前の値を返す */
    static boolean bypass(boolean value) {
        boolean previous = bypassed;
        bypassed = value;
        return previous;
    }

    /** modelView: カメラの向き。この時点ではまだ RenderSystem に入っていない */
    static void begin(Matrix4fc modelView, Matrix4fc projectionMatrix) {
        active = framed = false;
        if (failed || Minecraft.getInstance().level == null) return;
        try {
            prepare(modelView, projectionMatrix);
            framed = true;
        } catch (RuntimeException ex) {
            disable(ex);
        }
    }

    private static void prepare(Matrix4fc modelView, Matrix4fc projectionMatrix) {
        if (queue == null) queue = Engine.get().queue();
        Engine.get().beginFrame();
        pack = ShaderCompat.active();
        view.set(modelView);
        projection.set(projectionMatrix);
        start(false);
    }

    /** 影パックの影。ワールドより先 */
    public static void beginShadow() {
        active = framed = false;
        if (failed || !ShaderCompat.active() || Minecraft.getInstance().level == null) return;
        try {
            prepare(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix());
        } catch (RuntimeException ex) {
            disable(ex);
        }
    }

    public static void finishShadow() { finish("shadow"); }

    static void beginLatePass() {
        if (framed) start(true);
    }

    private static void start(boolean afterTranslucent) {
        strokes.clear();
        queue.begin(view, projection, pack, afterTranslucent);
        late = afterTranslucent;
        active = true;
    }

    static void finish() { finish(late ? "late" : "solid"); }

    private static void finish(String phase) {
        if (!active) return;
        active = false;
        try {
            strokes.forEach(RailwayRenderer::expand);
            strokes.clear();
            Engine.get().draw(queue, phase);
        } catch (RuntimeException ex) {
            disable(ex);
        }
    }

    private static void disable(RuntimeException ex) {
        failed = true;
        RealTrainModUnofficial.LOGGER.error("RTMU's renderer is disabled for this session", ex);
        reset();
    }

    /** 先に描いた物の上に重ねる */
    public static void onTop(Runnable draw) {
        if (!active) {
            draw.run();
            return;
        }
        boolean previous = queue.inOrder(true);
        try {
            draw.run();
        } finally {
            if (active) queue.inOrder(previous);
        }
    }

    /** 車内だけに当たる光。影パックは使わない */
    static void lamps(Lamps value) {
        if (active) queue.lamps(value == null || pack ? null : value);
    }

    /** カメラ基準の位置 */
    static Vector3f place(PoseStack pose, float x, float y, float z) {
        return active ? queue.place(RenderSystem.getModelViewMatrix(), pose.last().pose(), x, y, z) : new Vector3f(x, y, z);
    }

    private static void prepare(Brush brush) {
        if (pack) {
            var ids = ShaderCompat.vertexIds();
            if (ids == null) queue.identity(0, 0, 0);
            else queue.identity(ids.entity(), ids.block(), ids.item());
        }
        LegacyColorBuffer.modulate(brush.buffer, brush.red, brush.green, brush.blue, brush.alpha, tint);
    }

    /** 同じ材質のピースをまとめて描く。描けなければ false */
    public static boolean submit(Geometry.Pieces pieces, int from, int to, Surface surface, int layer, Brush brush) {
        if (!meshing() || brush.overlay != OverlayTexture.NO_OVERLAY) return false;
        int previous = queue.layer(layer);
        try {
            prepare(brush);
            queue.submit(pieces, from, to, surface, RenderSystem.getModelViewMatrix(), brush.pose.last().pose(), brush.light,
                tint[0], tint[1], tint[2], tint[3]);
            return true;
        } catch (RuntimeException ex) {
            disable(ex);
            return false;
        } finally {
            if (active) queue.layer(previous);
        }
    }

    /** owner と一緒に消えるメッシュを描く。描けなければ false */
    static boolean submit(Object owner, Surface surface, boolean quads, Brush brush, Supplier<MeshCapture.Sink> vertices) {
        if (!meshing() || surface == null || brush.overlay != OverlayTexture.NO_OVERLAY) return false;
        try {
            prepare(brush);
            Geometry mesh = Engine.get().mesh(owner, () -> convert(vertices.get(), quads));
            if (mesh == null) return false;
            queue.submit(mesh, surface, RenderSystem.getModelViewMatrix(), brush.pose.last().pose(), brush.light,
                tint[0], tint[1], tint[2], tint[3]);
            return true;
        } catch (RuntimeException ex) {
            disable(ex);
            return false;
        }
    }

    static void retire(Object owner) {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(() -> retire(owner));
            return;
        }
        if (queue != null) Engine.get().retire(owner);
    }

    private static Geometry.Builder convert(MeshCapture.Sink sink, boolean quads) {
        int corners = quads ? 4 : 3;
        if (sink.count == 0 || sink.count % corners != 0) return null;
        var out = new Geometry.Builder();
        out.piece();
        int[] index = new int[4];
        for (int i = 0; i < sink.count; i += corners) {
            for (int c = 0; c < corners; c++) {
                int f = (i + c) * 8, m = (i + c) * 3;
                float[] d = sink.data;
                index[c] = out.vertex(d[f], d[f + 1], d[f + 2], d[f + 3], d[f + 4], d[f + 5], d[f + 6], d[f + 7],
                    sink.meta[m], sink.meta[m + 1]);
            }
            out.triangle(index[0], index[1], index[2]);
            if (quads && index[2] != index[3]) out.triangle(index[2], index[3], index[0]);
        }
        return out;
    }

    private static VertexConsumer stream(Surface surface) {
        return queue.stream(surface, RenderSystem.getModelViewMatrix());
    }

    public static VertexConsumer cutout(MultiBufferSource buffer, ResourceLocation texture) {
        if (!streaming()) return buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        return stream(Surface.cutout(texture, DynamicTextureRegistry.blur(texture)));
    }

    public static VertexConsumer translucent(MultiBufferSource buffer, ResourceLocation texture) {
        if (!streaming()) return buffer.getBuffer(RenderType.entityTranslucent(texture));
        return stream(Surface.translucent(texture, DynamicTextureRegistry.blur(texture)));
    }

    private static final Surface COLOR = Surface.color(false), ADDITIVE = Surface.color(true);

    public static VertexConsumer colors(MultiBufferSource buffer, RenderType type, boolean additive) {
        if (!streaming()) return buffer.getBuffer(type);
        return stream(additive ? ADDITIVE : COLOR);
    }

    /** 明るさだけ受ける色の面。重ねて塗る物 */
    private static final Surface PAINT = new Surface(null, false, Surface.BACK, Surface.ALWAYS, 0, false, true, true,
        true, 770, 771, 770, 771, true, Surface.LEQUAL, false, 0, 0, false, null);

    public static VertexConsumer paint(MultiBufferSource buffer) {
        return streaming() ? stream(PAINT) : buffer.getBuffer(RenderType.entityTranslucentCull(LegacyRenderTypes.white()));
    }

    /** 今の状態で頂点を書く先 */
    public static VertexConsumer vertices(MultiBufferSource buffer, ResourceLocation texture, VertexFormat.Mode mode) {
        if (!streaming()) return LegacyShaderAttributes.wrap(buffer.getBuffer(LegacyRenderTypes.of(texture, mode)));
        var state = LegacyRenderState.playback();
        return LegacyColorBuffer.applyTint(buffer, switch (mode) {
            case QUADS -> stream(LegacyRenderTypes.surface(texture, 1));
            case DEBUG_LINES -> strokes(state.lineWidth(), false, false);
            default -> throw new IllegalArgumentException("Unsupported vertex mode: " + mode);
        });
    }

    /** 同じ頂点を 4 つずつ書く */
    static VertexConsumer points(MultiBufferSource buffer, ResourceLocation texture) {
        if (!streaming()) return buffer.getBuffer(LegacyRenderTypes.points(texture));
        return LegacyColorBuffer.applyTint(buffer, strokes(LegacyRenderState.playback().pointSize(), false, true));
    }

    public static VertexConsumer lines(MultiBufferSource buffer, RenderType type, float width, boolean strip) {
        return streaming() ? strokes(width, strip, false) : buffer.getBuffer(type);
    }

    private static VertexConsumer strokes(float width, boolean strip, boolean points) {
        var input = new MeshCapture.Sink(32);
        var clip = new Matrix4f(projection).mul(RenderSystem.getModelViewMatrix());
        strokes.add(new Stroke(input, stream(COLOR), clip, width, strip, points));
        return input;
    }

    /** 線と点を画面上の太さに広げる */
    private static void expand(Stroke stroke) {
        var window = Minecraft.getInstance().getWindow();
        float width = window.getWidth(), height = window.getHeight();
        Matrix4f inverse = new Matrix4f(stroke.clip).invert();
        var sink = stroke.input;
        int step = stroke.points ? 4 : stroke.strip ? 1 : 2;
        for (int i = 0; i + (stroke.points ? 0 : 1) < sink.count; i += step) {
            int j = stroke.points ? i : i + 1;
            Vector4f a = projected(stroke, i), b = projected(stroke, j);
            if (a.w <= 0 && b.w <= 0) continue;
            if (a.w < .001f && b.w >= .001f) a.lerp(b, (.001f-a.w)/(b.w-a.w));
            if (b.w < .001f && a.w >= .001f) b.lerp(a, (.001f-b.w)/(a.w-b.w));
            if (a.w <= 0 || b.w <= 0) continue;
            a.div(a.w); b.div(b.w);
            float dx = (b.x-a.x)*width, dy = (b.y-a.y)*height;
            float length = (float)Math.hypot(dx, dy);
            if (!stroke.points && length < .0001f) continue;
            float x = stroke.points ? 0 : -dy / length * stroke.width / width;
            float y = stroke.points ? stroke.width / height : dx / length * stroke.width / height;
            if (stroke.points) { a.x -= stroke.width / width; b.x += stroke.width / width; }
            corner(stroke, inverse, a, x, y, i);
            corner(stroke, inverse, a, -x, -y, i);
            corner(stroke, inverse, b, -x, -y, j);
            corner(stroke, inverse, b, x, y, j);
        }
    }

    private static Vector4f projected(Stroke stroke, int index) {
        var v = stroke.input.data;
        int i = index * 8;
        return stroke.clip.transform(new Vector4f(v[i], v[i+1], v[i+2], 1));
    }

    private static void corner(Stroke stroke, Matrix4f inverse, Vector4f p, float dx, float dy, int i) {
        var v = inverse.transform(new Vector4f(p.x + dx, p.y + dy, p.z, 1));
        int color = stroke.input.meta[i*3];
        stroke.output.addVertex(v.x/v.w, v.y/v.w, v.z/v.w)
            .setColor(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24);
    }
}
