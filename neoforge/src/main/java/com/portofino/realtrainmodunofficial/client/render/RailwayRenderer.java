package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import com.portofino.realtrainmodunofficial.client.render.gpu.Bundle;
import com.portofino.realtrainmodunofficial.client.render.gpu.DrawQueue;
import com.portofino.realtrainmodunofficial.client.render.gpu.Engine;
import com.portofino.realtrainmodunofficial.client.render.gpu.Extent;
import com.portofino.realtrainmodunofficial.client.render.gpu.Geometry;
import com.portofino.realtrainmodunofficial.client.render.gpu.Lamps;
import com.portofino.realtrainmodunofficial.client.render.gpu.Stream;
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
    private static boolean active, pack, late, framed, failed, bypassed, capturing;

    private RailwayRenderer() {}

    public static void reset() {
        Scene.invalidate();
        ScriptMeshes.clear();
        LegacyRenderTypes.clear();
        active = framed = false;
        queue = null;
        strokes.clear();
        Engine.reset();
    }

    /** メッシュをエンジンで描くか */
    public static boolean meshing() { return active && !bypassed; }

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
        Placed.begin();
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

    public static void finishShadow() {
        Placed.drawRest();
        finish("shadow");
    }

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

    /** body が buffer に書く頂点を集める。まだ描かない */
    public static <T> T capture(Supplier<T> body) {
        boolean bypass = bypassed, before = capturing;
        bypassed = capturing = true;
        try {
            return body.get();
        } finally {
            bypassed = bypass;
            capturing = before;
        }
    }

    /** 描いた範囲をここに足す。前の値を返す */
    static Extent measure(Extent extent) { return active ? queue.measure(extent) : null; }

    /** エンジンの外で描いた。範囲は分からない */
    static void unmeasured() {
        if (capturing) return;
        if (queue != null) queue.unmeasured();
        Scene.live();
    }

    /** カメラ基準の箱が画面に入るか */
    static boolean sees(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
        return !active || queue.sees(minX, minY, minZ, maxX, maxY, maxZ);
    }

    /** エンジンに渡せる物か */
    private static boolean accepts(Brush brush) {
        if (meshing() && brush.overlay == OverlayTexture.NO_OVERLAY) return true;
        unmeasured();
        return false;
    }

    /** ここから別の物。他の物との重なり順は決めない */
    public static void next() {
        if (active) queue.next();
    }

    /** 先に描いた物の上に重ねる */
    public static void onTop(Runnable draw) {
        if (!active) {
            draw.run();
            return;
        }
        Scene.live();
        boolean previous = queue.inOrder(true);
        try {
            draw.run();
        } finally {
            if (active) queue.inOrder(previous);
        }
    }

    /** 車内だけに当たる光。影パックは使わない */
    static void lamps(Lamps value) {
        if (value != null) Scene.live();
        if (active) queue.lamps(value == null || pack ? null : value);
    }

    /** カメラ基準の位置 */
    static Vector3f place(PoseStack pose, float x, float y, float z) {
        return active ? queue.place(RenderSystem.getModelViewMatrix(), pose.last().pose(), x, y, z) : new Vector3f(x, y, z);
    }

    /** 影パックに伝える物の種類 */
    private static void identify() {
        if (!pack) return;
        var ids = ShaderCompat.vertexIds();
        if (ids == null) queue.identity(0, 0, 0);
        else queue.identity(ids.entity(), ids.block(), ids.item());
    }

    private static void prepare(Brush brush) {
        identify();
        LegacyColorBuffer.modulate(brush.buffer, brush.red, brush.green, brush.blue, brush.alpha, tint);
    }

    /** 同じ材質のピースをまとめて描く。描けなければ false */
    public static boolean submit(Geometry.Pieces pieces, Surface surface, int layer, Brush brush) {
        if (!accepts(brush)) return false;
        int previous = queue.layer(layer);
        try {
            prepare(brush);
            record(null, pieces, surface, layer, brush.light, brush);
            queue.submit(pieces, surface, RenderSystem.getModelViewMatrix(), brush.pose.last().pose(), brush.light,
                tint[0], tint[1], tint[2], tint[3]);
            return true;
        } catch (RuntimeException ex) {
            disable(ex);
            return false;
        } finally {
            if (active) queue.layer(previous);
        }
    }

    /** 並びをまとめて描く。色は並びの中。描けなければ false */
    static boolean submit(Bundle bundle, int layer, int ambient, Brush brush) {
        if (!accepts(brush)) return false;
        if (bundle.empty()) return true;
        int previous = queue.layer(layer);
        try {
            prepare(brush);
            record(bundle, null, null, layer, ambient, brush);
            queue.submit(bundle, RenderSystem.getModelViewMatrix(), brush.pose.last().pose(), ambient, tint);
            return true;
        } catch (RuntimeException ex) {
            disable(ex);
            return false;
        } finally {
            if (active) queue.layer(previous);
        }
    }

    private static void record(Bundle bundle, Geometry.Pieces pieces, Surface surface, int layer, int light, Brush brush) {
        Tape tape = Scene.tape();
        if (tape != null) tape.add(Scene.late(), bundle, pieces, surface, layer, light, tint, brush.pose.last().pose());
    }

    /** 記録した物をもう一度渡す。layer: 負なら今のまま */
    static boolean submit(Bundle bundle, Geometry.Pieces pieces, Surface surface, int layer, int light, float[] color, Matrix4f pose) {
        if (!meshing()) return false;
        int previous = layer < 0 ? -1 : queue.layer(layer);
        try {
            identify();
            var view = RenderSystem.getModelViewMatrix();
            if (bundle != null) queue.submit(bundle, view, pose, light, color);
            else queue.submit(pieces, surface, view, pose, light, color[0], color[1], color[2], color[3]);
            return true;
        } catch (RuntimeException ex) {
            disable(ex);
            return false;
        } finally {
            if (active && previous >= 0) queue.layer(previous);
        }
    }

    /** 記録した頂点をもう一度渡す。at: ずれ */
    static boolean submit(int[] vertices, Surface surface, int layer, Matrix4f at) {
        if (!meshing()) return false;
        int previous = queue.layer(layer);
        identify();
        queue.stream(surface, RenderSystem.getModelViewMatrix()).append(vertices, at.m30(), at.m31(), at.m32());
        queue.layer(previous);
        return true;
    }

    /** owner と一緒に消えるメッシュを描く。描けなければ false */
    static boolean submit(Object owner, Surface surface, boolean quads, Brush brush, Supplier<MeshCapture.Sink> vertices) {
        return submit(owner, surface, brush, () -> convert(vertices.get(), quads)) != null;
    }

    /** 描いたメッシュ。描けなければ null */
    static Geometry submit(Object owner, Surface surface, Brush brush, Supplier<Geometry.Builder> shape) {
        if (surface == null || !accepts(brush)) return null;
        try {
            prepare(brush);
            Geometry mesh = Engine.get().mesh(owner, shape);
            if (mesh == null) {
                unmeasured();
                return null;
            }
            record(null, mesh.whole(), surface, -1, brush.light, brush);
            queue.submit(mesh.whole(), surface, RenderSystem.getModelViewMatrix(), brush.pose.last().pose(), brush.light,
                tint[0], tint[1], tint[2], tint[3]);
            return mesh;
        } catch (RuntimeException ex) {
            disable(ex);
            return null;
        }
    }

    static void retire(Object owner) {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(() -> retire(owner));
            return;
        }
        if (queue != null) Engine.get().retire(owner);
    }

    static Geometry.Builder convert(MeshCapture.Sink sink, boolean quads) {
        int corners = quads ? 4 : 3;
        if (sink.count == 0 || sink.count % corners != 0) return null;
        var out = new Geometry.Builder(sink.count);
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

    /** エンジンを通さず描く */
    private static VertexConsumer direct(MultiBufferSource buffer, RenderType type) {
        unmeasured();
        return buffer.getBuffer(type);
    }

    /** 頂点をその場で書く先 */
    private static VertexConsumer stream(Surface surface, Matrix4fc modelView) {
        identify();
        Surface shared = LegacyRenderTypes.shared(surface);
        Stream stream = queue.stream(shared, modelView);
        Scene.writes(stream, shared, queue.layer(), queue.upright(modelView));
        return stream;
    }

    private static VertexConsumer stream(MultiBufferSource buffer, Surface surface, Matrix4fc modelView) {
        return LegacyColorBuffer.applyTint(buffer, stream(surface, modelView));
    }

    /** type: 影パックと、エンジンが使えない時の描き方 */
    private static VertexConsumer stream(MultiBufferSource buffer, Surface surface, RenderType type) {
        return meshing() ? stream(buffer, pack ? surface.with(type) : surface, RenderSystem.getModelViewMatrix()) : direct(buffer, type);
    }

    /** Minecraft の描き方で頂点を書く先。同じ絵にできる物はエンジンで描く */
    static VertexConsumer open(MultiBufferSource buffer, RenderType type) {
        var match = meshing() ? MinecraftSurfaces.of(type) : null;
        if (match == null) return direct(buffer, type);
        var modelView = RenderSystem.getModelViewMatrix();
        return stream(buffer, match.surface(), match.closer() ? new Matrix4f(modelView).scale(.99975586F) : modelView);
    }

    /** Minecraft の描画に渡す書き込み先 */
    public static MultiBufferSource buffers(MultiBufferSource buffer) {
        return meshing() && !(buffer instanceof EngineBuffers) ? new EngineBuffers(buffer) : buffer;
    }

    public static VertexConsumer cutout(MultiBufferSource buffer, ResourceLocation texture) {
        return stream(buffer, Surface.cutout(texture, DynamicTextureRegistry.blur(texture)), RenderType.entityCutoutNoCull(texture));
    }

    public static VertexConsumer translucent(MultiBufferSource buffer, ResourceLocation texture) {
        return stream(buffer, Surface.translucent(texture, DynamicTextureRegistry.blur(texture)), RenderType.entityTranslucent(texture));
    }

    private static final Surface COLOR = Surface.color(false), ADDITIVE = Surface.color(true), BEAM = Surface.beam();

    public static VertexConsumer colors(MultiBufferSource buffer, RenderType type, boolean additive) {
        return stream(buffer, additive ? ADDITIVE : COLOR, type);
    }

    /** 明るさも霧も受けない光の筒 */
    public static VertexConsumer beam(MultiBufferSource buffer) { return stream(buffer, BEAM, GlowTypes.BEAM); }

    /** 明るさも霧も受けない画像 */
    public static VertexConsumer flash(MultiBufferSource buffer, ResourceLocation texture) {
        return stream(buffer, Surface.flash(texture), GlowTypes.flash(texture));
    }

    /** 明るさだけ受ける色の面。重ねて塗る物 */
    private static final Surface PAINT = new Surface(null, false, Surface.BACK, Surface.ALWAYS, 0, Surface.FLAT, true, true,
        true, 770, 771, 770, 771, true, Surface.LEQUAL, false, 0, 0, false, null);

    public static VertexConsumer paint(MultiBufferSource buffer) {
        return stream(buffer, PAINT, RenderType.entityTranslucentCull(LegacyRenderTypes.white()));
    }

    /** 今の状態で頂点を書く先 */
    public static VertexConsumer vertices(MultiBufferSource buffer, ResourceLocation texture, VertexFormat.Mode mode) {
        if (mode == VertexFormat.Mode.QUADS && meshing())
            return stream(buffer, LegacyRenderTypes.surface(texture, 1), RenderSystem.getModelViewMatrix());
        RenderType type = LegacyRenderTypes.of(texture, mode);
        return mode == VertexFormat.Mode.DEBUG_LINES ? lines(buffer, type, LegacyRenderState.playback().lineWidth(), false) : direct(buffer, type);
    }

    /** 同じ頂点を 4 つずつ書く */
    static VertexConsumer points(MultiBufferSource buffer, ResourceLocation texture) {
        return lines(buffer, LegacyRenderTypes.points(texture), LegacyRenderState.playback().pointSize(), false, true);
    }

    public static VertexConsumer lines(MultiBufferSource buffer, RenderType type, float width, boolean strip) {
        return lines(buffer, type, width, strip, false);
    }

    /** 影パックの線は、パックの線の描き方に任せる */
    private static VertexConsumer lines(MultiBufferSource buffer, RenderType type, float width, boolean strip, boolean points) {
        return meshing() && !pack ? LegacyColorBuffer.applyTint(buffer, strokes(width, strip, points)) : direct(buffer, type);
    }

    private static VertexConsumer strokes(float width, boolean strip, boolean points) {
        var input = new MeshCapture.Sink(32);
        var clip = new Matrix4f(projection).mul(RenderSystem.getModelViewMatrix());
        // 太さは画面の大きさで決まる。頂点は最後に書く
        unmeasured();
        strokes.add(new Stroke(input, queue.stream(LegacyRenderTypes.shared(COLOR), RenderSystem.getModelViewMatrix()), clip, width, strip, points));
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
