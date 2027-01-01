package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import com.portofino.realtrainmodunofficial.client.render.gpu.Lamps;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import jp.apple.appleextended.config.AppleConfig;
import jp.ngt.ngtlib.renderer.LegacyRenderState;
import jp.ngt.ngtlib.util.NGTUtil;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.util.TrainState.TrainStateType;
import jp.ngt.rtm.modelpack.cfg.TrainConfig;
import jp.ngt.rtm.modelpack.cfg.VehicleBaseConfig;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** 車体・灯・方向幕・光芒 (本家 RenderVehicleBase) */
public final class VehicleBody {
    /** 灯の点き方。列車でなければ全部 0 */
    private record Lights(int mode, int dir, boolean front, boolean back, boolean single) {
        static final Lights NONE = new Lights(0, 0, false, false, false);

        static Lights of(Entity entity, VehicleDefinition def) {
            if (!(entity instanceof EntityTrainBase train)) return NONE;
            int dir = train.getTrainDirection();
            boolean front = train.getConnectedTrain(dir) == null, back = train.getConnectedTrain(1 - dir) == null;
            return new Lights(train.getTrainStateData(TrainStateType.State_Light.id), dir, front, back,
                def.isSingleTrain() && front && back);
        }

        /** 0: 消灯, 1: 前照灯, 2: 尾灯 */
        boolean draws(int index) {
            return switch (index) {
                case 0 -> mode == 0 || mode == 1;
                case 1 -> mode == 1 && (single ? dir == 0 : front) || mode == 2;
                default -> mode == 1 && (single ? dir == 1 : !front && back) || mode == 2;
            };
        }
    }

    private VehicleBody() {}

    /**
     * pose は向きまで掛けた物。entity はプレビューなら null
     * @return モデルが無ければ false
     */
    public static boolean draw(VehicleDefinition def, Entity entity, float partialTick, PoseStack pose, MultiBufferSource buffer,
                               int light, int overlay) {
        PackModel model = PackModels.of(def, def.getModel(), def::getModelSet, PackModels.Kind.VEHICLE);
        if (model == null || !(def.getModelSet().getConfig() instanceof VehicleBaseConfig config)) return false;
        boolean shadow = ShaderCompat.shadowPass(), cull = config.doCulling;
        Lights lights = Lights.of(entity, def);
        EntityTrainBase train = entity instanceof EntityTrainBase t ? t : null;
        int interior = train == null ? 0 : train.getTrainStateData(TrainStateType.State_InteriorLight.id);
        boolean lit = config.interiorLights != null && interior > 0 && train.shouldUseInteriorLight();
        int bodyLight = lit ? LightTexture.FULL_BRIGHT : light;

        Lamps slope = train == null || lit || shadow || ShaderCompat.active() ? null : slope(train, config, partialTick, pose, light);
        pose.pushPose();
        pose.translate(config.offset[0], config.offset[1], config.offset[2]);
        var brush = new Brush(pose, buffer, bodyLight, overlay);
        RailwayRenderer.lamps(lit && !shadow ? lamps(config, interior, train.level().getDayTime(), pose) : slope);
        try {
            model.draw(entity, 0, MaterialPass.BODY, cull, partialTick, 0, brush);
            RailwayRenderer.lamps(slope);
            if (model.object.light && !shadow) {
                for (int i = 0; i < 3; i++) {
                    if (lights.draws(i)) model.draw(entity, i + 2, i == 0 ? MaterialPass.SOLID : MaterialPass.LAMP, cull, partialTick, i + 1, brush);
                }
            }
        } finally {
            RailwayRenderer.lamps(null);
        }
        if (!shadow && config.rollsignTexture != null) rollsigns(def, config, train, brush);
        // 半透明の地形より後 (本家 pass 1)
        boolean glass = model.object.alphaBlend, cones = !shadow && lights.mode > 0 && entity != null && !ShaderCompat.active();
        if (glass || cones) {
            LatePass.submit(pose, buffer, (late, target) -> {
                if (glass) {
                    RailwayRenderer.lamps(slope);
                    try {
                        model.draw(entity, 1, MaterialPass.GLASS, cull, partialTick, 0, new Brush(late, target, bodyLight, overlay));
                    } finally {
                        RailwayRenderer.lamps(null);
                    }
                }
                if (cones) {
                    int ambient = NGTUtil.getLightValue(entity.level(), Mth.floor(entity.getX()), Mth.floor(entity.getY() + 0.5D), Mth.floor(entity.getZ()));
                    VehicleLightEffect.render(def, lights.mode, lights.dir, lights.front, lights.back, entity.getX(), entity.getY(),
                        entity.getZ(), entity.getYRot(), entity.getXRot(), ambient, late, target);
                }
            });
        }
        pose.popPose();
        return true;
    }

    /** 前後の台車の位置で明るさを測り、間をなめらかに繋ぐ (AE)。差が無ければ null */
    private static Lamps slope(EntityTrainBase train, VehicleBaseConfig config, float partialTick, PoseStack pose, int from) {
        if (!AppleConfig.enableSmoothLight || !(config instanceof TrainConfig cfg) || cfg.trainDistance < 0.5F) return null;
        float half = cfg.trainDistance;
        Vector3f origin = RailwayRenderer.place(pose, 0, 0, 0), ahead = RailwayRenderer.place(pose, 0, 0, 1).sub(origin);
        Vec3 at = train.getPosition(partialTick);
        int y = Mth.floor(at.y + 0.5D);
        float[] front = new float[2], rear = new float[2];
        if (!smoothLight(train.level(), at.x + ahead.x * half, y, at.z + ahead.z * half, front)
            || !smoothLight(train.level(), at.x - ahead.x * half, y, at.z - ahead.z * half, rear)
            || Math.abs(front[0] - rear[0]) < 1 && Math.abs(front[1] - rear[1]) < 1) return null;
        float[] planes = new float[10];
        for (int i = 0; i < 2; i++) {
            float step = (front[i] - rear[i]) / (2 * half);
            planes[i * 4] = ahead.x * step;
            planes[i * 4 + 1] = ahead.y * step;
            planes[i * 4 + 2] = ahead.z * step;
            planes[i * 4 + 3] = (front[i] + rear[i]) / 2 - ahead.dot(origin) * step;
        }
        planes[8] = from & 0xFFFF;
        planes[9] = from >>> 16;
        return Lamps.slope(planes);
    }

    /** 周り 4 マスの間 */
    private static boolean smoothLight(Level level, double x, int y, double z, float[] out) {
        int x0 = Mth.floor(x - 0.5D), z0 = Mth.floor(z - 0.5D);
        float tx = (float) (x - 0.5D - x0), tz = (float) (z - 0.5D - z0);
        var pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 4; i++) {
            if (!level.isLoaded(pos.set(x0 + (i & 1), y, z0 + (i >> 1)))) return false;
            float weight = ((i & 1) == 0 ? 1 - tx : tx) * (i >> 1 == 0 ? 1 - tz : tz);
            int light = LevelRenderer.getLightColor(level, pos);
            out[0] += (light & 0xFFFF) * weight;
            out[1] += (light >>> 16) * weight;
        }
        return true;
    }

    /** 車内だけを照らす灯。4 つまで */
    private static Lamps lamps(VehicleBaseConfig config, int state, long time, PoseStack pose) {
        int count = Math.min(config.interiorLights.length, Lamps.MAX);
        float[] positions = new float[count * 3];
        for (int i = 0; i < count; i++) {
            float[] at = config.interiorLights[i].pos;
            Vector3f placed = RailwayRenderer.place(pose, at[0], at[1], at[2]);
            positions[i * 3] = placed.x;
            positions[i * 3 + 1] = placed.y;
            positions[i * 3 + 2] = placed.z;
        }
        if (state == 1) return new Lamps(positions, 1, 1, 1);
        // 虹色
        int hue = (int) (time * 15.0D) % 360;
        return switch (hue / 60) {
            case 0 -> new Lamps(positions, 1, hue / 60F, 0);
            case 1 -> new Lamps(positions, (120 - hue) / 60F, 1, 0);
            case 2 -> new Lamps(positions, 0, 1, (120 - hue) / 60F);
            case 3 -> new Lamps(positions, 0, (240 - hue) / 60F, 1);
            case 4 -> new Lamps(positions, (hue - 240) / 60F, 0, 1);
            default -> new Lamps(positions, 1, 0, (360 - hue) / 60F);
        };
    }

    private static void rollsigns(VehicleDefinition def, VehicleBaseConfig config, EntityTrainBase train, Brush brush) {
        if (config.rollsigns == null || config.rollsignNames == null) return;
        ResourceLocation texture = PackTextures.find(config.rollsignTexture, def.getPackName());
        var pose = brush.pose.last();
        // 一度明るくすると戻らない (本家)
        boolean[] bright = {false};
        RailwayRenderer.onTop(() -> {
            for (VehicleBaseConfig.Rollsign sign : config.rollsigns) {
                bright[0] |= !sign.disableLighting;
                float step = (sign.uv[3] - sign.uv[2]) / config.rollsignNames.length;
                float index = train == null ? 0 : sign.doAnimation ? train.getRollsignAnimation()
                    : train.getTrainStateData(TrainStateType.State_Destination.id);
                float uMin = sign.uv[0], uMax = sign.uv[1], vMin = sign.uv[2] + step * index, vMax = sign.uv[2] + step * (index + 1);
                int light = bright[0] ? LightTexture.FULL_BRIGHT : brush.light;
                var look = (sign.disableLighting ? MaterialPass.SOLID : MaterialPass.GLOW).state(true, false);
                try (var state = LegacyRenderState.use(look)) {
                    VertexConsumer out = RailwayRenderer.vertices(brush.buffer, texture, VertexFormat.Mode.QUADS);
                    for (float[][] quad : sign.pos) {
                        Vector3f normal = new Vector3f(quad[2][0] - quad[3][0], quad[2][1] - quad[3][1], quad[2][2] - quad[3][2])
                            .cross(quad[1][0] - quad[3][0], quad[1][1] - quad[3][1], quad[1][2] - quad[3][2]);
                        if (normal.lengthSquared() > 0) normal.normalize();
                        vertex(out, pose, quad[3], uMin, vMin, light, normal);
                        vertex(out, pose, quad[2], uMin, vMax, light, normal);
                        vertex(out, pose, quad[1], uMax, vMax, light, normal);
                        vertex(out, pose, quad[0], uMax, vMin, light, normal);
                    }
                }
            }
        });
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, float[] at, float u, float v, int light, Vector3f normal) {
        out.addVertex(pose, at[0], at[1], at[2]).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
            .setNormal(pose, normal.x, normal.y, normal.z);
    }

    /** 台車。面の向きは見ない (本家 RenderBogie) */
    public static void drawBogie(VehicleDefinition def, int index, Entity bogie, float partialTick, Brush brush) {
        var spec = def.getBogieModel(index);
        PackModel model = PackModels.of(spec, spec, def::getModelSet, PackModels.Kind.BOGIE);
        if (model != null) model.draw(bogie, 0, MaterialPass.SOLID, false, partialTick, 0, brush);
    }
}
