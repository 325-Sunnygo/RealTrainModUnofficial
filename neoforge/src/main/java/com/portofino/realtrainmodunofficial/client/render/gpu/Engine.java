package com.portofino.realtrainmodunofficial.client.render.gpu;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import com.portofino.realtrainmodunofficial.client.render.RailDrawQueue;
import com.portofino.realtrainmodunofficial.client.signboard.SolidTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.joml.Vector3f;
import org.lwjgl.PointerBuffer;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL33;
import org.lwjgl.system.MemoryUtil;

import java.io.IOException;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** 描画エンジン本体 (GL 3.2 core) */
public final class Engine {
    private static final boolean STATS = Boolean.getBoolean("rtmu.renderer.stats");
    /** 1 ピースのメッシュ用の番号 */
    private static final int SHARED = 4096;
    private static Engine instance;

    final Arena vertices = new Arena(Geometry.VERTEX_BYTES), indices = new Arena(4);
    /** 影パックだけが読む属性 */
    private final Arena extra = new Arena(Geometry.EXTRA_BYTES);
    final boolean shaderPack;
    /** 属性の番号の組 → VAO */
    private final Map<java.util.List<Integer>, Integer> packArrays = new HashMap<>(), packStreams = new HashMap<>();
    private int packGenerations = -1;
    final Images images = new Images();
    private final Program[] programs = new Program[AlphaTest.values().length * 2];
    private final Map<Identity, Geometry> meshes = new HashMap<>();
    private final ReferenceQueue<Object> dead = new ReferenceQueue<>();
    private final ArrayList<Geometry> retired = new ArrayList<>();
    private final BitSet slots = new BitSet(SHARED);
    private static int epochs;
    private final int epoch = ++epochs;
    private int flush;
    private int meshArray, meshGenerations = -1;
    private int streamArray, streamBuffer, streamExtra, quadIndices, quadCount;
    private int instanceBuffer, instanceTexture, tableBuffer, tableTexture;
    private ByteBuffer staging = MemoryUtil.memAlloc(1 << 16);
    private PointerBuffer offsets = MemoryUtil.memAllocPointer(256);
    private IntBuffer counts = MemoryUtil.memAllocInt(256);
    private int drawCalls, ranges;
    private final Map<String, Integer> statFrames = new HashMap<>();
    private long triangles;

    private Engine(boolean shaderPack) { this.shaderPack = shaderPack; }

    public static Engine get() {
        if (instance == null) instance = new Engine(ShaderCompat.loaded());
        return instance;
    }

    public static void reset() {
        if (instance == null) return;
        instance.delete();
        instance = null;
    }

    static void imageChanged(AbstractTexture texture) {
        if (instance == null) return;
        // 次に描く時に気付く
        for (Geometry geometry : instance.meshes.values()) geometry.forgetImage(texture);
        for (Geometry geometry : instance.models) geometry.forgetImage(texture);
    }

    private final java.util.Set<Geometry> models = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    public DrawQueue queue() { return new DrawQueue(this); }

    private static final class Identity extends WeakReference<Object> {
        final int hash;
        Identity(Object value, ReferenceQueue<Object> queue) {
            super(value, queue);
            hash = System.identityHashCode(value);
        }
        @Override public int hashCode() { return hash; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            Object value = get();
            return value != null && (other instanceof Identity id && id.get() == value || other instanceof Lookup l && l.value == value);
        }
    }

    private static final class Lookup {
        Object value;
        @Override public int hashCode() { return System.identityHashCode(value); }
        @Override public boolean equals(Object other) { return other instanceof Identity id && id.get() == value; }
    }
    private final Lookup lookup = new Lookup();

    /** owner と一緒に消えるメッシュ */
    public Geometry mesh(Object owner, Supplier<Geometry.Builder> source) {
        lookup.value = owner;
        Geometry geometry = meshes.get(lookup);
        lookup.value = null;
        if (geometry == null) {
            var builder = source.get();
            if (builder == null) return null;
            int slot = slots.nextClearBit(1);
            if (slot >= SHARED) slot = 0;
            else slots.set(slot);
            geometry = builder.build(slot);
            meshes.put(new Identity(owner, dead), geometry);
        }
        return geometry;
    }

    public void retire(Object owner) {
        lookup.value = owner;
        Geometry geometry = meshes.remove(lookup);
        lookup.value = null;
        if (geometry != null) retired.add(geometry);
    }

    /** モデルを捨てる時に呼ぶ */
    public static void close(Geometry geometry) {
        if (geometry == null || geometry.closed) return;
        if (instance != null) instance.retired.add(geometry);
    }

    /** 共有の表の幅 */
    int slots() { return Math.max(1, slots.length()); }

    /** 画像と、描く範囲を決める。GL の設定より前に呼ぶ */
    void prepare(Batch batch) {
        batch.texture = batch.surface.textured()
            ? Minecraft.getInstance().getTextureManager().getTexture(batch.surface.texture()) : SolidTexture.texture();
        if (batch.pieces == null) return;
        Geometry geometry = batch.pieces.geometry;
        if (geometry.vertexStart < 0 || geometry.epoch != epoch) {
            if (geometry.firstPiece == 0) models.add(geometry);
            geometry.upload(vertices, shaderPack ? extra : null, indices, epoch);
        }
        batch.pieces.ranges(batch.surface).view.track(batch.texture, this);
        batch.ranges = batch.pieces.ranges(batch.surface);
    }

    /** フレームの間に呼ぶ。キューは空 */
    public void beginFrame() {
        for (Object reference; (reference = dead.poll()) != null; ) {
            Geometry geometry = meshes.remove(reference);
            if (geometry != null) retired.add(geometry);
        }
        for (Geometry geometry : retired) {
            geometry.close(vertices, indices, epoch);
            if (geometry.firstPiece != 0) slots.clear(geometry.firstPiece);
        }
        retired.clear();
        images.install(indices);
    }

    public void draw(DrawQueue queue, String phase) {
        if (queue.empty()) {
            queue.clear();
            return;
        }
        int activeTexture = GlStateManager._getActiveTexture();
        try {
            queue.layout();
            upload(queue);
            if (queue.pack) {
                drawPack(queue);
            } else {
                setup();
                Surface previous = null;
                for (Draw draw : queue.draws) previous = draw(queue, draw, previous);
            }
            if (STATS && statFrames.merge(phase, 1, Integer::sum) % 240 == 1) {
                RealTrainModUnofficial.LOGGER.info("RTMU {}: {} submitted, {} culled, {} instances, {} draws, {} calls, {} ranges, {} triangles, {} MiB of {}",
                    phase, queue.submitted, queue.culled, queue.instanceCount, queue.draws.size(), drawCalls, ranges,
                    triangles, vertices.usedBytes() + indices.usedBytes() >> 20,
                    vertices.capacityBytes() + indices.capacityBytes() + extra.capacityBytes() >> 20);
            }
        } finally {
            restore(activeTexture);
            queue.clear();
            drawCalls = ranges = 0;
            triangles = 0;
        }
    }

    /** 変わる値を 3 回で送る */
    private void upload(DrawQueue queue) {
        create();
        flush++;
        upload(GL31.GL_TEXTURE_BUFFER, instanceBuffer, queue.instances, queue.instanceCount * queue.instanceFloats);
        upload(GL31.GL_TEXTURE_BUFFER, tableBuffer, queue.table, queue.tableSize);
        int count = 0, quads = 0;
        for (int i = 0; i < queue.streamed; i++) {
            Stream stream = queue.streams.get(i);
            stream.sort();
            stream.vertexBase = count;
            count += stream.count;
            quads = Math.max(quads, stream.count / 4);
        }
        if (count == 0) return;
        staging(count * Geometry.VERTEX_BYTES);
        var out = staging.asIntBuffer();
        for (int i = 0; i < queue.streamed; i++) out.put(queue.streams.get(i).data, 0, queue.streams.get(i).count * Geometry.VERTEX_INTS);
        upload(GL15.GL_ARRAY_BUFFER, streamBuffer, count * Geometry.VERTEX_INTS);
        if (queue.pack) {
            staging(count * PackVertices.STREAM_INTS * 4);
            out = staging.asIntBuffer();
            for (int i = 0; i < queue.streamed; i++) {
                Stream stream = queue.streams.get(i);
                PackVertices.quads(stream.data, stream.count, out.position(stream.vertexBase * PackVertices.STREAM_INTS));
            }
            upload(GL15.GL_ARRAY_BUFFER, streamExtra, count * PackVertices.STREAM_INTS);
        }
        if (quads > quadCount) growQuads(quads);
    }

    private void create() {
        if (instanceBuffer != 0) return;
        instanceBuffer = GL15.glGenBuffers();
        tableBuffer = GL15.glGenBuffers();
        streamBuffer = GL15.glGenBuffers();
        streamExtra = GL15.glGenBuffers();
        quadIndices = GL15.glGenBuffers();
        instanceTexture = GL11.glGenTextures();
        tableTexture = GL11.glGenTextures();
        streamArray = GL30.glGenVertexArrays();
        meshArray = GL30.glGenVertexArrays();
        GlStateManager._glBindVertexArray(streamArray);
        attributes(streamBuffer);
        GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, quadIndices);
        GlStateManager._glBindVertexArray(0);
    }

    private static void attributes(int buffer) {
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, buffer);
        int stride = Geometry.VERTEX_BYTES;
        for (int i = 0; i < 6; i++) GL20.glEnableVertexAttribArray(i);
        GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, stride, 0);
        GL20.glVertexAttribPointer(1, 2, GL11.GL_FLOAT, false, stride, 12);
        GL20.glVertexAttribPointer(2, 3, GL11.GL_BYTE, true, stride, 20);
        GL20.glVertexAttribPointer(3, 4, GL11.GL_UNSIGNED_BYTE, true, stride, 24);
        GL30.glVertexAttribIPointer(4, 1, GL11.GL_UNSIGNED_SHORT, stride, 28);
        GL30.glVertexAttribIPointer(5, 2, GL11.GL_UNSIGNED_BYTE, stride, 30);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
    }

    private void growQuads(int quads) {
        quadCount = Math.max(quads, Math.max(1024, quadCount * 2));
        staging(quadCount * 24);
        var out = staging.asIntBuffer();
        for (int i = 0; i < quadCount; i++) {
            int v = i * 4;
            out.put(v).put(v + 1).put(v + 2).put(v + 2).put(v + 3).put(v);
        }
        GlStateManager._glBindVertexArray(streamArray);
        GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, quadIndices);
        GL15.glBufferData(GL15.GL_ELEMENT_ARRAY_BUFFER, staging.limit(quadCount * 24), GL15.GL_STATIC_DRAW);
        GlStateManager._glBindVertexArray(0);
        staging.clear();
    }

    private void staging(int bytes) {
        staging.clear();
        if (staging.capacity() < bytes) {
            MemoryUtil.memFree(staging);
            staging = MemoryUtil.memAlloc(Math.max(bytes, staging.capacity() * 2));
        }
    }

    private void upload(int target, int buffer, float[] data, int length) {
        staging(length * 4);
        staging.asFloatBuffer().put(data, 0, length);
        upload(target, buffer, length);
    }

    private void upload(int target, int buffer, int[] data, int length) {
        staging(length * 4);
        staging.asIntBuffer().put(data, 0, length);
        upload(target, buffer, length);
    }

    private void upload(int target, int buffer, int length) {
        GL15.glBindBuffer(target, buffer);
        // GPU が読んでいるかもしれないので作り直す
        GL15.glBufferData(target, staging.limit(Math.max(4, length * 4)), GL15.GL_STREAM_DRAW);
        GL15.glBindBuffer(target, 0);
        staging.clear();
    }

    private int boundArray, boundTexture, boundProgram;
    private AbstractTexture boundSource;
    private Vector3f[] lights;
    private org.joml.Matrix4f matrix, view;

    private void setup() {
        lights = RailDrawQueue.currentShaderLights();
        if (lights == null) lights = new Vector3f[]{new Vector3f(.2F, 1, -.7F).normalize(), new Vector3f(-.2F, 1, .7F).normalize()};
        boundArray = boundTexture = boundProgram = -1;
        var mc = Minecraft.getInstance();
        mc.gameRenderer.lightTexture().turnOnLightLayer();
        mc.gameRenderer.overlayTexture().setupOverlayColor();
        bind(1, RenderSystem.getShaderTexture(1));
        bind(2, RenderSystem.getShaderTexture(2));
        bufferTexture(Program.INSTANCES, instanceTexture, GL30.GL_RGBA32F, instanceBuffer);
        bufferTexture(Program.TABLE, tableTexture, GL30.GL_R32I, tableBuffer);
        if (GL.getCapabilities().OpenGL33) for (int i = 0; i <= Program.TABLE; i++) GL33.glBindSampler(i, 0);
        int generation = vertices.generation * 31 + indices.generation;
        if (meshGenerations != generation) {
            meshGenerations = generation;
            GlStateManager._glBindVertexArray(meshArray);
            attributes(vertices.name());
            GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, indices.name());
            GlStateManager._glBindVertexArray(0);
        }
    }

    private static void bind(int unit, int texture) {
        RenderSystem.activeTexture(GL13_TEXTURE0 + unit);
        RenderSystem.bindTexture(texture);
    }
    private static final int GL13_TEXTURE0 = 0x84C0;

    private static void bufferTexture(int unit, int texture, int format, int buffer) {
        RenderSystem.activeTexture(GL13_TEXTURE0 + unit);
        GL11.glBindTexture(GL31.GL_TEXTURE_BUFFER, texture);
        GL31.glTexBuffer(GL31.GL_TEXTURE_BUFFER, format, buffer);
    }

    private void restore(int activeTexture) {
        for (int unit = Program.INSTANCES; unit <= Program.TABLE; unit++) {
            RenderSystem.activeTexture(GL13_TEXTURE0 + unit);
            GL11.glBindTexture(GL31.GL_TEXTURE_BUFFER, 0);
        }
        RenderSystem.activeTexture(activeTexture);
        var mc = Minecraft.getInstance();
        mc.gameRenderer.lightTexture().turnOffLightLayer();
        mc.gameRenderer.overlayTexture().teardownOverlayColor();
        GlStateManager._glUseProgram(0);
        GlStateManager._glBindVertexArray(0);
        BufferUploader.invalidate();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        GL11.glCullFace(Surface.BACK);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(Surface.LEQUAL);
        RenderSystem.depthMask(true);
    }

    private Surface draw(DrawQueue queue, Draw draw, Surface previous) {
        Batch head = draw.head;
        Surface surface = head.surface;
        if (surface != previous) state(surface);
        if (head.texture != boundSource || boundTexture < 0) {
            boundSource = head.texture;
            // getId で初めて作られる画像がある
            bind(0, boundTexture = head.texture.getId());
            head.texture.setFilter(surface.blur(), false);
        }
        matrix = queue.viewProjection;
        view = queue.view;
        if (head.stream != null) {
            if (head.stream.count < 4) return surface;
            array(streamArray);
            program(surface.test(), draw);
            int elements = head.stream.count / 4 * 6;
            GL32.glDrawElementsBaseVertex(GL11.GL_TRIANGLES, elements, GL11.GL_UNSIGNED_INT, 0L, head.stream.vertexBase);
            count(1, elements);
            return surface;
        }
        array(meshArray);
        if (draw.sureSize > 0) {
            program(AlphaTest.NONE, draw);
            ranges(draw.sure, draw.sureSize, draw.copies);
        }
        if (draw.testedSize > 0) {
            program(surface.test(), draw);
            ranges(draw.tested, draw.testedSize, draw.copies);
        }
        return surface;
    }

    private int primitive = GL11.GL_TRIANGLES;

    private void drawPack(DrawQueue queue) {
        int generation = (vertices.generation * 31 + indices.generation) * 31 + extra.generation;
        if (packGenerations != generation) {
            packGenerations = generation;
            packArrays.values().forEach(GL30::glDeleteVertexArrays);
            packArrays.clear();
        }
        packBuffer(PackShader.instanceUnit(), instanceTexture, GL30.GL_RGBA32F, instanceBuffer);
        packBuffer(PackShader.tableUnit(), tableTexture, GL30.GL_R32I, tableBuffer);
        PackSurface bound = null;
        RenderType type = null;
        boolean streaming = false;
        try {
            for (Draw draw : queue.draws) {
                boolean stream = draw.head.stream != null;
                if (draw.head.surface.type() != type) {
                    if (bound != null) bound.close();
                    bound = null;
                    type = draw.head.surface.type();
                    bound = new PackSurface(type, queue.view);
                    primitive = bound.primitive;
                    GlStateManager._glBindVertexArray(packArray(bound.program(), stream));
                } else if (stream != streaming) {
                    GlStateManager._glBindVertexArray(packArray(bound.program(), stream));
                }
                streaming = stream;
                pack(queue, draw, bound);
            }
        } finally {
            primitive = GL11.GL_TRIANGLES;
            if (bound != null) bound.close();
            packBuffer(PackShader.instanceUnit(), 0, 0, 0);
            packBuffer(PackShader.tableUnit(), 0, 0, 0);
        }
    }

    private void pack(DrawQueue queue, Draw draw, PackSurface bound) {
        PackShader program = bound.instanced;
        Stream stream = draw.head.stream;
        if (stream != null) {
            if (stream.count < 4) return;
            if (program == null) bound.single(queue.instances, draw.head.instances[0] * queue.instanceFloats);
            else program.place(draw);
            int elements = stream.count / 4 * 6;
            GL32.glDrawElementsBaseVertex(primitive, elements, GL11.GL_UNSIGNED_INT, 0L, stream.vertexBase);
            count(1, elements);
            return;
        }
        if (program == null) {
            // 表を読めないので 1 つずつ
            for (int copy = 0; copy < draw.copies; copy++) {
                for (Batch batch : draw.batches) {
                    int[] everything = batch.ranges.everything;
                    if (everything.length == 0) continue;
                    bound.single(queue.instances, batch.instances[copy] * queue.instanceFloats);
                    ranges(everything, everything.length, 1);
                }
            }
            return;
        }
        program.place(draw);
        // アルファテストはパックの物
        if (draw.testedSize > 0) draw.joinTested();
        if (draw.sureSize > 0) ranges(draw.sure, draw.sureSize, draw.copies);
    }

    /** 属性の番号はプログラムごとに違う */
    private int packArray(int program, boolean stream) {
        var at = PackShader.attributes(program);
        var arrays = stream ? packStreams : packArrays;
        Integer known = arrays.get(at);
        if (known == null) {
            arrays.put(at, known = GL30.glGenVertexArrays());
            GlStateManager._glBindVertexArray(known);
            int stride = Geometry.VERTEX_BYTES, extraStride = stream ? PackVertices.STREAM_INTS * 4 : Geometry.EXTRA_BYTES;
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, stream ? streamBuffer : vertices.name());
            pointer(at.get(PackShader.POSITION), 3, GL11.GL_FLOAT, false, stride, 0);
            pointer(at.get(PackShader.UV), 2, GL11.GL_FLOAT, false, stride, 12);
            pointer(at.get(PackShader.NORMAL), 3, GL11.GL_BYTE, true, stride, 20);
            pointer(at.get(PackShader.COLOR), 4, GL11.GL_UNSIGNED_BYTE, true, stride, 24);
            if (stream) integers(at.get(PackShader.LIGHT), GL11.GL_UNSIGNED_BYTE, stride, 30);
            else pointer(at.get(PackShader.PIECE), 1, GL11.GL_UNSIGNED_SHORT, false, stride, 28);
            pointer(at.get(PackShader.PIECE_LIGHT), 2, GL11.GL_UNSIGNED_BYTE, false, stride, 30);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, stream ? streamExtra : extra.name());
            pointer(at.get(PackShader.MIDDLE), 2, GL11.GL_FLOAT, false, extraStride, 0);
            pointer(at.get(PackShader.TANGENT), 4, GL11.GL_BYTE, true, extraStride, 8);
            if (stream) integers(at.get(PackShader.OVERLAY), GL11.GL_SHORT, extraStride, 12);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
            GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, stream ? quadIndices : indices.name());
        }
        // 定数属性は他で変えられる
        if (at.get(PackShader.OVERLAY) >= 0) GL30.glVertexAttribI2i(at.get(PackShader.OVERLAY), 0, 10);
        if (at.get(PackShader.LIGHT) >= 0) GL30.glVertexAttribI2i(at.get(PackShader.LIGHT), 0, 0);
        if (at.get(PackShader.ENTITY) >= 0) GL30.glVertexAttribI3i(at.get(PackShader.ENTITY), 0, 0, 0);
        return known;
    }

    private static void pointer(int at, int size, int type, boolean normalized, int stride, long offset) {
        if (at < 0) return;
        GL20.glEnableVertexAttribArray(at);
        GL20.glVertexAttribPointer(at, size, type, normalized, stride, offset);
    }

    /** 整数 2 つ */
    private static void integers(int at, int type, int stride, long offset) {
        if (at < 0) return;
        GL20.glEnableVertexAttribArray(at);
        GL30.glVertexAttribIPointer(at, 2, type, stride, offset);
    }

    /** Minecraft と Iris が見ていないユニット */
    private static void packBuffer(int unit, int texture, int format, int buffer) {
        org.lwjgl.opengl.GL13.glActiveTexture(GL13_TEXTURE0 + unit);
        GL11.glBindTexture(GL31.GL_TEXTURE_BUFFER, texture);
        if (texture != 0) GL31.glTexBuffer(GL31.GL_TEXTURE_BUFFER, format, buffer);
        org.lwjgl.opengl.GL13.glActiveTexture(GlStateManager._getActiveTexture());
    }

    private void array(int name) {
        if (boundArray != name) GlStateManager._glBindVertexArray(boundArray = name);
    }

    /** 使うプログラムに、この描画の値を入れる */
    private void program(AlphaTest test, Draw draw) {
        ScriptShader.Use use = draw.head.shader;
        Program program = use == null ? program(test, draw.mode != Draw.STREAM && draw.head.lamps == null) : use.shader().program;
        if (boundProgram != program.id) GL20.glUseProgram(boundProgram = program.id);
        program.begin(flush, matrix, view, lights);
        program.surface(draw.head.surface);
        if (use != null) use.shader().apply(use);
        program.lamps(draw.head.lamps);
        program.place(draw);
    }

    private Program program(AlphaTest test, boolean plain) {
        int index = test.ordinal() * 2 + (plain ? 1 : 0);
        Program known = programs[index];
        if (known != null) return known;
        try {
            known = programs[index] = new Program(test, plain);
        } catch (IOException ex) {
            throw new IllegalStateException("Railway shader is missing", ex);
        }
        boundProgram = known.id;
        return known;
    }

    private void ranges(int[] list, int size, int copies) {
        int n = size / 2;
        if (copies > 1 || n == 1) {
            for (int i = 0; i < size; i += 2) {
                if (copies > 1) GL31.glDrawElementsInstanced(primitive, list[i + 1], GL11.GL_UNSIGNED_INT, list[i] * 4L, copies);
                else GL11.glDrawElements(primitive, list[i + 1], GL11.GL_UNSIGNED_INT, list[i] * 4L);
                count(1, (long) list[i + 1] * copies);
            }
            return;
        }
        if (offsets.capacity() < n) {
            MemoryUtil.memFree(offsets);
            MemoryUtil.memFree(counts);
            offsets = MemoryUtil.memAllocPointer(n * 2);
            counts = MemoryUtil.memAllocInt(n * 2);
        }
        long total = 0;
        for (int i = 0; i < n; i++) {
            offsets.put(i, list[i * 2] * 4L);
            counts.put(i, list[i * 2 + 1]);
            total += list[i * 2 + 1];
        }
        GL14.nglMultiDrawElements(primitive, MemoryUtil.memAddress(counts), GL11.GL_UNSIGNED_INT, MemoryUtil.memAddress(offsets), n);
        count(n, total);
    }

    private void count(int n, long elements) {
        drawCalls++;
        ranges += n;
        triangles += elements / 3;
    }

    private static void state(Surface s) {
        if (s.blend()) {
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(s.source(), s.destination(), s.sourceAlpha(), s.destinationAlpha());
        } else {
            RenderSystem.disableBlend();
        }
        if (s.cullFace() == Surface.NO_CULL) {
            RenderSystem.disableCull();
        } else {
            RenderSystem.enableCull();
            GL11.glCullFace(s.cullFace());
        }
        if (s.depthTest()) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(s.depthFunction());
        } else {
            RenderSystem.disableDepthTest();
        }
        RenderSystem.depthMask(s.depthWrite());
    }

    private void delete() {
        vertices.delete();
        indices.delete();
        extra.delete();
        packArrays.values().forEach(GL30::glDeleteVertexArrays);
        packStreams.values().forEach(GL30::glDeleteVertexArrays);
        images.clear();
        meshes.clear();
        for (Program program : programs) if (program != null) program.delete();
        if (instanceBuffer != 0) {
            for (int buffer : new int[]{instanceBuffer, tableBuffer, streamBuffer, streamExtra, quadIndices}) GL15.glDeleteBuffers(buffer);
            GL11.glDeleteTextures(instanceTexture);
            GL11.glDeleteTextures(tableTexture);
            GL30.glDeleteVertexArrays(streamArray);
            GL30.glDeleteVertexArrays(meshArray);
        }
        MemoryUtil.memFree(staging);
        MemoryUtil.memFree(offsets);
        MemoryUtil.memFree(counts);
    }
}
