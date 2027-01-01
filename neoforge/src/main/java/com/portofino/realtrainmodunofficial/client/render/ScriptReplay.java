package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.client.model.ModelMesh;
import com.portofino.realtrainmodunofficial.client.model.ModelShapes;
import com.portofino.realtrainmodunofficial.client.render.gpu.Bundle;
import com.portofino.realtrainmodunofficial.client.render.gpu.ScriptShader;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.ngtlib.renderer.LegacyItemRenderer;
import jp.ngt.ngtlib.renderer.LegacyRenderState;
import jp.ngt.ngtlib.renderer.LegacyRenderState.Snapshot;
import jp.ngt.ngtlib.renderer.model.GroupObject;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Optional;
import java.util.Set;

/** 記録した描画の再生 */
final class ScriptReplay {
    /**
     * 描く相手
     * @param mesh スクリプトの model の形。無ければ null
     * @param depth 重なる面の順番
     * @param from layer のうち描く材質 (to は含まない)
     */
    record Target(ModelMesh mesh, PolygonModel model, MaterialPass look, int depth, MaterialLayer layer, int from, int to) {
        /** モデルの無い記録 */
        static Target plain(MaterialPass look) { return new Target(null, null, look, 0, MaterialLayer.NONE, 0, 1); }

        boolean same(Target other) {
            return other != null && this.mesh == other.mesh && this.look == other.look && this.depth == other.depth
                && this.layer == other.layer && this.from == other.from && this.to == other.to;
        }
    }

    /** 1 回の描画 */
    private static final class Step {
        final Matrix4f transform = new Matrix4f();
        GLRecorder.Cmd command;
        ModelMesh.Run run;
        ResourceLocation texture;
        float red, green, blue, alpha;
        /** 負なら周りの明るさ */
        int light;
        /** 画面に直接置く */
        boolean absolute;
        /** 材質の順番 */
        int order;
    }

    /** 記録から描画だけ取り出した物 */
    private static final class Plan {
        final ArrayList<Step> steps = new ArrayList<>();
        int size, version;
        long content;
        Target target;
        /** モデルの部品だけ。1 回で渡せる */
        boolean simple;
        private final Bundle bundle = new Bundle();
        private int stamp;
        private boolean bundled, pack;

        Step next() {
            if (this.size == this.steps.size()) this.steps.add(new Step());
            Step step = this.steps.get(this.size++);
            step.run = null;
            step.order = 0;
            return step;
        }

        /** 材質の設定が変わるまで使い回す */
        Bundle bundle() {
            boolean active = ShaderCompat.active();
            if (this.bundled && this.pack == active && this.stamp == LegacyRenderTypes.stamp()) return this.bundle;
            Snapshot previous = LegacyRenderState.playback();
            this.bundle.clear();
            for (int i = 0; i < this.size; i++) {
                Step step = this.steps.get(i);
                LegacyRenderState.setPlayback(step.command.state);
                this.bundle.add(step.run.pieces(), LegacyRenderTypes.surface(step.texture, step.alpha), step.transform, step.light,
                    step.red, step.green, step.blue, step.alpha);
            }
            LegacyRenderState.setPlayback(previous);
            this.bundled = true;
            this.pack = active;
            this.stamp = LegacyRenderTypes.stamp();
            return this.bundle;
        }
    }

    private static final ArrayList<Matrix4f> matrices = new ArrayList<>();
    private static final ArrayList<Boolean> absolutes = new ArrayList<>();

    private ScriptReplay() {}

    static void replay(GLRecorder recorder, Target target, Brush brush) {
        Plan plan = plan(recorder, target);
        if (plan.size == 0 || plan.simple && RailwayRenderer.meshing()
            && RailwayRenderer.submit(plan.bundle(), target.depth, target.look.light(brush.light), brush)) return;
        Snapshot previous = LegacyRenderState.playback();
        ScriptShader.Use shader = ScriptShader.current();
        int light = brush.light, ambient = target.look.light(light);
        ScriptScreen screen = null;
        brush.pose.pushPose();
        var pose = brush.pose.last();
        Matrix4f matrix = pose.pose(), base = new Matrix4f(matrix);
        try {
            for (int i = 0; i < plan.size; i++) {
                Step step = plan.steps.get(i);
                if (step.command.state == null || step.absolute || step.command.shader != null) Scene.live();
                if (step.command.state == null) {
                    if (screen == null) screen = new ScriptScreen(brush.buffer);
                    screen.apply(step.command);
                    continue;
                }
                if (step.absolute) matrix.set(step.transform);
                else matrix.set(base).mul(step.transform);
                matrix.normal(pose.normal());
                LegacyRenderState.setPlayback(step.command.state);
                ScriptShader.activate(step.command.shader == null ? shader : step.command.shader);
                brush.light = step.light < 0 ? ambient : step.light;
                draw(step, target, brush.color(step.red, step.green, step.blue, step.alpha));
            }
        } finally {
            if (screen != null) screen.close();
            brush.pose.popPose();
            brush.light = light;
            brush.color(1, 1, 1, 1);
            LegacyRenderState.setPlayback(previous);
            ScriptShader.activate(shader);
        }
    }

    private static Plan plan(GLRecorder recorder, Target target) {
        Plan plan = recorder.plan instanceof Plan known ? known : new Plan();
        recorder.plan = plan;
        int version = target.mesh == null ? 0 : target.mesh.version();
        if (plan.target != null && plan.content == recorder.contentKey() && plan.version == version && target.same(plan.target)) return plan;
        plan.content = recorder.contentKey();
        plan.bundled = false;
        plan.version = version;
        plan.target = target;
        plan.size = 0;
        var matrix = new Matrix4f();
        boolean absolute = false, screen = false;
        int depth = 0, light = -1;
        float red = 1, green = 1, blue = 1, alpha = target.look.alpha;
        ResourceLocation texture = null;
        for (var command : recorder.getCommands()) {
            switch (command.op) {
                case PUSH -> {
                    if (depth == matrices.size()) {
                        matrices.add(new Matrix4f());
                        absolutes.add(false);
                    }
                    matrices.get(depth).set(matrix);
                    absolutes.set(depth++, absolute);
                }
                case POP -> {
                    if (depth == 0) continue;
                    matrix.set(matrices.get(--depth));
                    absolute = absolutes.get(depth);
                }
                case TRANSLATE -> matrix.translate(command.a, command.b, command.c);
                case SCALE -> matrix.scale(command.a, command.b, command.c);
                case ROTATE -> {
                    if (command.payload instanceof Quaternionf turn) matrix.rotate(turn);
                }
                case MULT_MATRIX -> matrix.mul(new Matrix4f().set((float[]) command.payload));
                case LOAD_MATRIX -> {
                    matrix.set((float[]) command.payload);
                    absolute = screen;
                }
                case PROJECTION -> {
                    screen = !new Matrix4f().equals(new Matrix4f().set((float[]) command.payload));
                    absolute &= screen;
                    plan.next().command = command;
                }
                case COLOR_MASK -> plan.next().command = command;
                case COLOR -> {
                    red = command.a;
                    green = command.b;
                    blue = command.c;
                    alpha = command.d;
                }
                case BRIGHTNESS -> light = (int) command.a;
                case BIND_TEXTURE -> texture = (ResourceLocation) command.payload;
                case LOAD_NAME -> { }
                default -> {
                    int first = plan.size;
                    add(plan, command, target, texture);
                    for (int i = first; i < plan.size; i++) {
                        Step step = plan.steps.get(i);
                        step.command = command;
                        step.transform.set(matrix);
                        step.absolute = absolute;
                        step.red = red;
                        step.green = green;
                        step.blue = blue;
                        step.alpha = alpha;
                        step.light = light;
                    }
                }
            }
        }
        plan.simple = true;
        for (int i = 0; i < plan.size; i++) {
            Step step = plan.steps.get(i);
            plan.simple &= step.run != null && !step.absolute && step.command.shader == null;
        }
        // 透ける物は材質ごとに重ねる (本家)
        if (target.look.blend && target.to - target.from > 1 && !recorder.usesScreen()) {
            plan.steps.subList(0, plan.size).sort(Comparator.comparingInt(step -> step.order));
        }
        return plan;
    }

    /** 本家は材質の数だけスクリプトを呼ぶ */
    private static void add(Plan plan, GLRecorder.Cmd command, Target target, ResourceLocation bound) {
        Snapshot state = command.state;
        switch (command.op) {
            case RENDER_GROUPS -> groups(plan, command, target, bound);
            case DRAW_TESS, DRAW_MODEL_GROUP -> {
                // 透けなければ同じ画像を重ねても同じ
                int to = !state.blend() && (bound != null || !state.texture()) ? target.from + 1 : target.to;
                for (int order = target.from; order < to; order++) step(plan, null, target, order, bound);
            }
            default -> {
                if (target.from == 0) step(plan, null, target, 0, bound);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void groups(Plan plan, GLRecorder.Cmd command, Target target, ResourceLocation bound) {
        boolean own = command.model == target.model;
        ModelMesh mesh = own ? target.mesh : ModelShapes.mesh(command.model);
        if (mesh == null) return;
        int material = (int) command.a, current = target.layer.materials()[target.from];
        boolean follows = own && (material == GLRecorder.PASS || material == current && command.b == 0);
        for (ModelMesh.Run run : mesh.find((Set<String>) command.payload)) {
            if (follows) {
                int order = target.layer.orders()[run.material()];
                if (order >= target.from && order < target.to) step(plan, run, target, order, bound);
            } else if (material < 0 || run.material() == material) {
                int to = bound != null && !command.state.blend() ? target.from + 1 : target.to;
                for (int order = target.from; order < to; order++) step(plan, run, target, order, bound);
            }
        }
    }

    private static void step(Plan plan, ModelMesh.Run run, Target target, int order, ResourceLocation bound) {
        Step step = plan.next();
        step.run = run;
        step.order = order;
        step.texture = bound != null ? bound : target.layer.textures()[order];
    }

    private static void draw(Step step, Target target, Brush brush) {
        var command = step.command;
        ModelMesh.Run run = step.run;
        if (run != null) {
            if (RailwayRenderer.submit(run.pieces(), LegacyRenderTypes.surface(step.texture, step.alpha), target.depth, brush)) return;
            run.pieces().emit(brush.pose.last(), RailwayRenderer.vertices(brush.buffer, step.texture, VertexFormat.Mode.QUADS),
                brush.red, brush.green, brush.blue, brush.alpha, brush.light, brush.overlay);
            return;
        }
        switch (command.payload) {
            case GLRecorder.TessDraw draw -> {
                if (!draw.useCurrentColor) brush.color(1, 1, 1, 1);
                ScriptMeshes.draw(draw, step.texture, brush);
            }
            case GroupObject group -> ScriptGroups.draw(group, command.a != 0, step.texture, brush);
            case null, default -> extra(command, brush);
        }
    }

    /** Minecraft が頂点を作る物。中身が分からない物は Minecraft に任せる */
    private static void extra(GLRecorder.Cmd command, Brush brush) {
        var minecraft = Minecraft.getInstance();
        var buffer = RailwayRenderer.buffers(brush.buffer);
        switch (command.payload) {
            case GLRecorder.TextDraw text -> {
                if (flickers(text.text())) Scene.live();
                if (text.text() instanceof Component styled) {
                    minecraft.font.drawInBatch(styled, text.x(), text.y(), text.color(), text.shadow(),
                        brush.pose.last().pose(), buffer, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
                } else {
                    minecraft.font.drawInBatch((String) text.text(), text.x(), text.y(), text.color(), text.shadow(),
                        brush.pose.last().pose(), buffer, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
                }
            }
            case GLRecorder.GuiItemDraw item -> LegacyItemRenderer.replayGui(item, brush.pose, item(item.stack(), brush, buffer));
            case GLRecorder.ItemDraw item -> minecraft.getItemRenderer().renderStatic(item.stack(), ItemDisplayContext.FIXED,
                brush.light, brush.overlay, brush.pose, item(item.stack(), brush, buffer), minecraft.level, item.seed());
            case BlockState state when !state.isAir() -> {
                brush.pose.pushPose();
                brush.pose.translate(command.a, command.b, command.c);
                minecraft.getBlockRenderer().renderSingleBlock(state, brush.pose, buffer, brush.light, brush.overlay);
                brush.pose.popPose();
            }
            case GLRecorder.TileDraw draw -> {
                brush.pose.pushPose();
                brush.pose.translate(command.a, command.b, command.c);
                tile(draw.tile(), draw.partialTick(), brush);
                brush.pose.popPose();
            }
            case GLRecorder.EntityDraw draw -> {
                RailwayRenderer.unmeasured();
                minecraft.getEntityRenderDispatcher().render(draw.entity(), command.a, command.b, command.c,
                    draw.yaw(), draw.partialTick(), brush.pose, brush.buffer, brush.light);
            }
            case GLRecorder.NativeDraw draw -> {
                RailwayRenderer.unmeasured();
                draw.draw(brush.pose, brush.buffer, brush.light, brush.overlay);
            }
            case null, default -> { }
        }
    }

    /** 毎フレーム変わる文字 */
    private static boolean flickers(Object text) {
        return text instanceof Component styled ? styled.visit((style, part) -> style.isObfuscated() || part.contains("§k")
            ? FormattedText.STOP_ITERATION : Optional.empty(), Style.EMPTY).isPresent() : text instanceof String plain && plain.contains("§k");
    }

    /** 光沢は下の面と同じ深さに重ねる。下の面ごと Minecraft に任せる */
    private static MultiBufferSource item(ItemStack stack, Brush brush, MultiBufferSource buffer) {
        if (!stack.hasFoil()) return buffer;
        Scene.live();
        return brush.buffer;
    }

    private static <T extends BlockEntity> void tile(T tile, float partialTick, Brush brush) {
        // 自分の物は、変わるかどうかを中で決める
        if (!(tile instanceof InstalledObjectBlockEntity) && !(tile instanceof TileEntityLargeRailCore)) RailwayRenderer.unmeasured();
        var renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(tile);
        if (renderer != null) renderer.render(tile, partialTick, brush.pose, brush.buffer, brush.light, brush.overlay);
    }
}
