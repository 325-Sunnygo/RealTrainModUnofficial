package jp.apple.appleextended.train.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import com.portofino.realtrainmodunofficial.client.TrainControlKeyHandler;
import com.portofino.realtrainmodunofficial.client.TrainControlKeyMappings;
import com.portofino.realtrainmodunofficial.client.mirror.MirrorRenderer;
import jp.apple.appleextended.train.PlayerCameraCant;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.util.TrainState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** 前照灯が前を照らす。点けた列車がいる時だけ描く */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class TrainFrontLightRenderer {
    private static final int MAX_CARS = 8;
    /** シェーダーの MAX_LIGHTS と同じ */
    private static final int MAX_LIGHTS = MAX_CARS * 2;
    private static final float SPACING = 0.7F, FRONT_OFFSET = 3.0F, HEIGHT = 1.8F, LOW_TILT = 1.5F;
    private static final double SEARCH_RANGE = 128.0D;
    /** 届く距離、内側と外側の角度、明るさ */
    private static final float[] LOW = {35.0F, 12.0F, 32.0F, 0.5F}, HIGH = {90.0F, 6.0F, 18.0F, 0.7F};

    private static final List<EntityTrainBase> lit = new ArrayList<>();
    private static ShaderInstance shader;
    private static int depth = -1, width, height;

    private TrainFrontLightRenderer() {
    }

    public static void register(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
            ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "train_front_light"), DefaultVertexFormat.POSITION), s -> shader = s);
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        lit.clear();
        if (mc.level == null || mc.player == null) {
            return;
        }
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof EntityTrainBase train && TrainBeamState.isOn(train) && isFront(train)) {
                lit.add(train);
            }
        }
        boolean light = TrainControlKeyHandler.pressed(TrainControlKeyMappings.KEY_FRONT_LIGHT), beam = TrainControlKeyHandler.pressed(TrainControlKeyMappings.KEY_HIGH_BEAM);
        EntityTrainBase train = light || beam ? PlayerCameraCant.findTrain(mc.player) : null;
        if (train == null || !mc.player.isPassenger()) {
            return;
        }
        if (!isFront(train)) {
            show(mc, "invalid");
            return;
        }
        boolean on = light ? TrainBeamState.toggleOn(train) : TrainBeamState.isOn(train);
        if (light) {
            show(mc, on ? "on" : "off");
        }
        if (beam) {
            show(mc, (TrainBeamState.toggleHigh(train) ? "high" : "low") + (on ? "" : "_off"));
        }
    }

    private static boolean isFront(EntityTrainBase train) {
        return train.getVehicleState(TrainState.TrainStateType.Role) == TrainState.Role_Front.data;
    }

    private static void show(Minecraft mc, String name) {
        mc.player.displayClientMessage(Component.translatable("message.realtrainmodunofficial.front_light." + name), true);
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (lit.isEmpty() || shader == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL
                || ShaderCompat.active() || MirrorRenderer.rendering()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Vec3 camera = event.getCamera().getPosition();
        Matrix4f view = new Matrix4f().rotation(event.getCamera().rotation().conjugate(new Quaternionf()));
        float[] positions = new float[MAX_LIGHTS * 3], directions = new float[MAX_LIGHTS * 3], params = new float[MAX_LIGHTS * 4];
        int count = collect(camera, view, mc.getTimer().getGameTimeDeltaPartialTick(true), positions, directions, params);
        if (count > 0) {
            draw(mc.getMainRenderTarget(), event.getProjectionMatrix(), count, positions, directions, params);
        }
    }

    private static int collect(Vec3 camera, Matrix4f view, float partialTick, float[] positions, float[] directions, float[] params) {
        lit.removeIf(Entity::isRemoved);
        if (lit.size() > 1) {
            lit.sort(Comparator.comparingDouble(train -> train.distanceToSqr(camera)));
        }
        int count = 0;
        for (EntityTrainBase train : lit) {
            Vec3 at = train.getPosition(partialTick).subtract(camera);
            if (count == MAX_LIGHTS || at.lengthSqr() > SEARCH_RANGE * SEARCH_RANGE) {
                break;
            }
            boolean high = TrainBeamState.isHigh(train);
            float[] beam = high ? HIGH : LOW;
            float yaw = Mth.rotLerp(partialTick, train.yRotO, train.getYRot()) * Mth.DEG_TO_RAD;
            float pitch = (Mth.lerp(partialTick, train.xRotO, train.getXRot()) - (high ? 0.0F : LOW_TILT)) * Mth.DEG_TO_RAD;
            Vector3f dir = new Vector3f(Mth.sin(yaw) * Mth.cos(pitch), Mth.sin(pitch), Mth.cos(yaw) * Mth.cos(pitch));
            float[][] bogies = train.getConfig().getBogiePos();
            float length = Math.max(Math.abs(bogies[0][2]), Math.abs(bogies[1][2])) + FRONT_OFFSET;
            Vector3f facing = view.transformDirection(dir, new Vector3f());
            for (int side = -1; side <= 1; side += 2) {
                Vector3f pos = view.transformPosition(new Vector3f(
                    (float) at.x + dir.x * length + Mth.cos(yaw) * SPACING * side,
                    (float) at.y + dir.y * length + HEIGHT,
                    (float) at.z + dir.z * length - Mth.sin(yaw) * SPACING * side));
                put(positions, count * 3, pos.x, pos.y, pos.z);
                put(directions, count * 3, facing.x, facing.y, facing.z);
                put(params, count * 4, beam[0], Mth.cos(beam[1] * Mth.DEG_TO_RAD), Mth.cos(beam[2] * Mth.DEG_TO_RAD), beam[3] / 2.0F);
                count++;
            }
        }
        return count;
    }

    private static void put(float[] out, int index, float... values) {
        System.arraycopy(values, 0, out, index, values.length);
    }

    private static void draw(RenderTarget main, Matrix4f projection, int count, float[] positions, float[] directions, float[] params) {
        copyDepth(main);
        main.bindWrite(false);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        var quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        quad.addVertex(-1.0F, -1.0F, 0.0F);
        quad.addVertex(1.0F, -1.0F, 0.0F);
        quad.addVertex(1.0F, 1.0F, 0.0F);
        quad.addVertex(-1.0F, 1.0F, 0.0F);
        try (VertexBuffer vertices = new VertexBuffer(VertexBuffer.Usage.DYNAMIC)) {
            vertices.bind();
            vertices.upload(quad.buildOrThrow());
            shader.setSampler("Sampler0", depth);
            shader.safeGetUniform("Projection").set(projection);
            shader.safeGetUniform("ProjectionInverse").set(projection.invert(new Matrix4f()));
            shader.safeGetUniform("LightCount").set(count);
            shader.apply();
            // 配列は JSON で送れない
            GL20.glUniform3fv(GL20.glGetUniformLocation(shader.getId(), "LightPos"), positions);
            GL20.glUniform3fv(GL20.glGetUniformLocation(shader.getId(), "LightDir"), directions);
            GL20.glUniform4fv(GL20.glGetUniformLocation(shader.getId(), "LightParam"), params);
            vertices.draw();
            shader.clear();
        } finally {
            VertexBuffer.unbind();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
        }
    }

    /** 描く先の深度は同時に読めない */
    private static void copyDepth(RenderTarget main) {
        boolean resized = depth < 0 || width != main.width || height != main.height;
        if (depth < 0) {
            depth = TextureUtil.generateTextureId();
        }
        RenderSystem.bindTexture(depth);
        if (resized) {
            width = main.width;
            height = main.height;
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL14.GL_DEPTH_COMPONENT24, width, height, 0, GL11.GL_DEPTH_COMPONENT, GL11.GL_UNSIGNED_INT, (ByteBuffer) null);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        }
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);
    }
}
