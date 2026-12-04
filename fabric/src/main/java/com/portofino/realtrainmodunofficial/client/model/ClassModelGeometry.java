package com.portofino.realtrainmodunofficial.client.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.MinecartModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** RTM Java vehiclemodel (*.class) */
public final class ClassModelGeometry {

    /** 1 vertex x, y, z, nx, ny, nz, u, v */
    public static final int STRIDE = 8;

    private ClassModelGeometry() {
    }

    /** *.class model */
    public static boolean isSupported(String modelFile) {
        return builtinName(modelFile) != null;
    }

    /** texture ( textures ) */
    public static String defaultTexture(String modelFile) {
        String name = builtinName(modelFile);
        if (name == null) {
            return null;
        }
        return switch (name) {
            case "modelbogie.class" -> "textures/train/bogie.png";
            case "modeltrain_223h.class" -> "textures/train/223/223h.png";
            case "modeltrain_223nd.class" -> "textures/train/223/223nd.png";
            case "modeltrain_kiha600.class" -> "textures/train/kiha600/kiha600.png";
            case "modeltrain_test3.class" -> "textures/train/kiha600/kiha600.png";
            case "modelcontainer_bigchest.class" -> "minecraft:textures/entity/chest/normal.png";
            // minecart texture original
            case "modeltrain_minecart.class" -> "minecraft:textures/entity/minecart.png";
            default -> null;
        };
    }

    /** model display ( group ) script from reference */
    public static String groupName(String modelFile) {
        String name = builtinName(modelFile);
        if (name == null) {
            return "body";
        }
        return name.startsWith("modelbogie") ? "bogie" : "body";
    }

    /** (4 vertex/ ) vertexarray support null */
    public static float[] build(String modelFile) {
        String name = builtinName(modelFile);
        if (name == null) {
            return null;
        }
        return switch (name) {
            case "modelbogie.class" -> capture(bakeBogie(), 1.0F, 0.0F);
            case "modeltrain_223h.class" -> bakeLegacyTechneBoxes(MODEL_223H_BOXES, 1024.0F, 1024.0F, -90.0F);
            case "modeltrain_223nd.class" -> bakeLegacyTechneBoxes(MODEL_223ND_BOXES, 1024.0F, 1024.0F, 90.0F);
            case "modeltrain_kiha600.class" -> capture(bakeKiha600(), 1.0F, 90.0F);
            case "modeltrain_test3.class" -> capture(bakeTest3(), 1.0F, 90.0F);
            case "modelcontainer_bigchest.class" -> capture(bakeBigChest(), 3.0F, 0.0F);
            // Legacy behavior.
            case "modeltrain_minecart.class" -> capture(MinecartModel.createBodyLayer().bakeRoot(), 3.0F, 90.0F);
            default -> null;
        };
    }

    private static String builtinName(String modelFile) {
        if (modelFile == null || modelFile.isBlank()) {
            return null;
        }
        String normalized = modelFile.replace('\\', '/').trim().toLowerCase(Locale.ROOT);
        int slash = normalized.lastIndexOf('/');
        String leaf = slash >= 0 ? normalized.substring(slash + 1) : normalized;
        return switch (leaf) {
            case "modelbogie.class",
                 "modeltrain_223h.class",
                 "modeltrain_223nd.class",
                 "modeltrain_kiha600.class",
                 "modeltrain_test3.class",
                 "modelcontainer_bigchest.class",
                 "modeltrain_minecart.class" -> leaf;
            default -> null;
        };
    }

    /** ModelPart vertex */
    private static float[] capture(ModelPart root, float extraScale, float rotYDeg) {
        PoseStack pose = new PoseStack();
        // Legacy behavior.
        pose.scale(extraScale, -extraScale, -extraScale);
        if (rotYDeg != 0.0F) {
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(rotYDeg));
        }
        Capture capture = new Capture();
        root.render(pose, capture, 0, 0);
        return capture.toArray();
    }

    private static ModelPart bakeTest3() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        addBox(root, "body", 0, 0, -160.0F, -41.0F, -23.0F, 320, 41, 46);
        return LayerDefinition.create(mesh, 1024, 1024).bakeRoot();
    }

    private static ModelPart bakeBigChest() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("base",
            CubeListBuilder.create().texOffs(0, 19).addBox(-7.0F, -10.0F, -7.0F, 14, 10, 14),
            PartPose.ZERO);
        root.addOrReplaceChild("lid",
            CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -14.0F, -7.0F, 14, 5, 14),
            PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    /** 1.7.10 ModelBox (mirror=true, flipFace) ベースの軽量直交ベーカー */
    private static float[] bakeLegacyTechneBoxes(float[][] boxes, float texW, float texH, float rotYDeg) {
        final float scale = 0.0625F;
        final org.joml.Matrix4f root = new org.joml.Matrix4f()
            .scale(1.0F, -1.0F, -1.0F)
            .rotateY((float) Math.toRadians(rotYDeg));
        final float[] out = new float[boxes.length * 6 * 4 * STRIDE];
        final float[] vx = new float[8];
        final float[] vy = new float[8];
        final float[] vz = new float[8];
        final org.joml.Matrix4f m = new org.joml.Matrix4f();
        final org.joml.Vector3f tmp = new org.joml.Vector3f();
        int w = 0;

        for (float[] b : boxes) {
            float tu = b[0], tv = b[1];
            float x1 = b[2], y1 = b[3], z1 = b[4];
            float dx = b[5], dy = b[6], dz = b[7];
            float x2 = x1 + dx, y2 = y1 + dy, z2 = z1 + dz;
            // mirror = true: swap x1 and x2
            float swap = x2;
            x2 = x1;
            x1 = swap;

            m.set(root)
                .translate(b[8] * scale, b[9] * scale, b[10] * scale)
                .rotateZYX(b[13], b[12], b[11]);

            float sx1 = x1 * scale, sx2 = x2 * scale;
            float sy1 = y1 * scale, sy2 = y2 * scale;
            float sz1 = z1 * scale, sz2 = z2 * scale;
            float[] rawX = {sx1, sx2, sx2, sx1, sx1, sx2, sx2, sx1};
            float[] rawY = {sy1, sy1, sy2, sy2, sy1, sy1, sy2, sy2};
            float[] rawZ = {sz1, sz1, sz1, sz1, sz2, sz2, sz2, sz2};
            for (int i = 0; i < 8; i++) {
                m.transformPosition(rawX[i], rawY[i], rawZ[i], tmp);
                vx[i] = tmp.x;
                vy[i] = tmp.y;
                vz[i] = tmp.z;
            }

            // 6 quads with 1.7.10 flipFace() applied ([3, 2, 1, 0])
            w = emitLegacyQuad(out, w, vx, vy, vz, 6, 2, 1, 5, (tu + dz + dx) / texW, (tv + dz) / texH, (tu + dz + dx + dz) / texW, (tv + dz + dy) / texH);
            w = emitLegacyQuad(out, w, vx, vy, vz, 3, 7, 4, 0, tu / texW, (tv + dz) / texH, (tu + dz) / texW, (tv + dz + dy) / texH);
            w = emitLegacyQuad(out, w, vx, vy, vz, 1, 0, 4, 5, (tu + dz) / texW, tv / texH, (tu + dz + dx) / texW, (tv + dz) / texH);
            w = emitLegacyQuad(out, w, vx, vy, vz, 6, 7, 3, 2, (tu + dz + dx) / texW, (tv + dz) / texH, (tu + dz + dx + dx) / texW, tv / texH);
            w = emitLegacyQuad(out, w, vx, vy, vz, 2, 3, 0, 1, (tu + dz) / texW, (tv + dz) / texH, (tu + dz + dx) / texW, (tv + dz + dy) / texH);
            w = emitLegacyQuad(out, w, vx, vy, vz, 7, 6, 5, 4, (tu + dz + dx + dz) / texW, (tv + dz) / texH, (tu + dz + dx + dz + dx) / texW, (tv + dz + dy) / texH);
        }
        return out;
    }

    private static int emitLegacyQuad(float[] out, int w, float[] vx, float[] vy, float[] vz,
                                      int i0, int i1, int i2, int i3,
                                      float u1, float v1, float u2, float v2) {
        float ax = vx[i1] - vx[i0], ay = vy[i1] - vy[i0], az = vz[i1] - vz[i0];
        float bx = vx[i2] - vx[i0], by = vy[i2] - vy[i0], bz = vz[i2] - vz[i0];
        float nx = ay * bz - az * by;
        float ny = az * bx - ax * bz;
        float nz = ax * by - ay * bx;
        float len = Mth.sqrt(nx * nx + ny * ny + nz * nz);
        if (len > 1.0E-5F) {
            nx /= len;
            ny /= len;
            nz /= len;
        } else {
            nx = 0.0F;
            ny = 1.0F;
            nz = 0.0F;
        }
        int[] idx = {i0, i1, i2, i3};
        float[] us = {u2, u1, u1, u2};
        float[] vs = {v2, v2, v1, v1};
        for (int k = 0; k < 4; k++) {
            int vi = idx[k];
            out[w++] = vx[vi];
            out[w++] = vy[vi];
            out[w++] = vz[vi];
            out[w++] = nx;
            out[w++] = ny;
            out[w++] = nz;
            out[w++] = us[k];
            out[w++] = vs[k];
        }
        return w;
    }

    private static ModelPart bakeKiha600() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // Legacy behavior.
        addBox(root, "yukasita", 0, 208, -158.0F, 0.0F, -21.0F, 316, 16, 42);
        addBox(root, "yukasita2", 0, 351, -157.0F, 0.0F, -20.0F, 314, 10, 40);
        addBox(root, "yuka", 0, 266, -159.0F, -41.0F, -22.0F, 318, 41, 44);
        addBox(root, "syatai", 0, 0, -160.0F, -41.0F, -23.0F, 320, 41, 46);
        addBox(root, "yane1", 0, 87, -160.0F, -42.0F, -22.0F, 320, 1, 44);
        addBox(root, "yane2", 0, 132, -160.0F, -43.0F, -20.0F, 320, 1, 40);
        addBox(root, "yane3", 0, 173, -160.0F, -44.0F, -17.0F, 320, 1, 34);
        return LayerDefinition.create(mesh, 1024, 1024).bakeRoot();
    }

    private static ModelPart bakeBogie() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // Legacy behavior.
        int[] i = {0};
        for (float[] b : BOGIE_BOXES) {
            root.addOrReplaceChild("p" + i[0]++,
                CubeListBuilder.create()
                    .texOffs((int) b[0], (int) b[1])
                    .addBox(b[2], b[3], b[4], b[5], b[6], b[7]),
                PartPose.offset(b[8], b[9], b[10]));
        }
        return LayerDefinition.create(mesh, 256, 256).bakeRoot();
    }

    private static void addBox(PartDefinition root, String name, int tu, int tv,
                               float x, float y, float z, int w, int h, int d) {
        root.addOrReplaceChild(name,
            CubeListBuilder.create().texOffs(tu, tv).addBox(x, y, z, w, h, d),
            PartPose.ZERO);
    }

    private static final float[][] MODEL_223H_BOXES = {
        {0, 0, -160.0F, -1.0F, -22.0F, 320, 1, 44, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {0, 45, -159.0F, 0.0F, -20.0F, 318, 14, 40, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {0, 100, -160.0F, -8.0F, -1.0F, 320, 8, 1, 0.0F, -43.0F, 24.0F, 0.7853982F, 0.0F, 0.0F},
        {0, 112, -160.0F, -30.0F, -1.0F, 320, 30, 1, 0.0F, -13.0F, 24.0F, 0.0F, 0.0F, 0.0F},
        {0, 148, -160.0F, 0.0F, -1.0F, 320, 13, 1, 0.0F, -13.0F, 24.0F, -0.1570796F, 0.0F, 0.0F},
        {0, 168, -160.0F, -8.0F, 0.0F, 320, 8, 1, 0.0F, -43.0F, -24.0F, -0.7853982F, 0.0F, 0.0F},
        {0, 182, -160.0F, -30.0F, 0.0F, 320, 30, 1, 0.0F, -13.0F, -24.0F, 0.0F, 0.0F, 0.0F},
        {0, 218, -160.0F, 0.0F, 0.0F, 320, 13, 1, 0.0F, -13.0F, -24.0F, 0.1570796F, 0.0F, 0.0F},
        {0, 240, -160.0F, -1.0F, -19.0F, 320, 1, 38, 0.0F, -47.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {0, 282, -1.0F, -4.0F, -19.0F, 1, 4, 38, 160.0F, -44.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {80, 282, -1.0F, -36.0F, -23.0F, 1, 36, 46, 160.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {180, 282, -1.0F, -8.0F, -22.0F, 1, 8, 44, 160.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {0, 370, 0.0F, -4.0F, -19.0F, 1, 4, 38, -142.0F, -44.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {80, 370, 0.0F, -36.0F, -23.0F, 1, 36, 46, -142.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {180, 370, 0.0F, -8.0F, -22.0F, 1, 8, 44, -142.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {280, 282, -24.0F, -6.0F, -12.0F, 48, 6, 24, -60.0F, -48.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {280, 282, -24.0F, -6.0F, -12.0F, 48, 6, 24, 60.0F, -48.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {0, 450, 0.0F, -7.0F, -20.0F, 1, 7, 40, -164.0F, -43.0F, 0.0F, 0.0F, 0.0F, 0.6981317F},
        {90, 455, 0.0F, -30.0F, -20.0F, 1, 30, 40, -164.0F, -13.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {180, 450, 0.0F, 0.0F, -20.0F, 1, 12, 40, -164.0F, -13.0F, 0.0F, 0.0F, 0.0F, -0.1745329F},
        {270, 450, -4.0F, -2.0F, -19.0F, 4, 16, 38, -160.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {360, 450, 0.0F, -4.0F, -22.0F, 1, 4, 44, -163.0F, -43.0F, 0.0F, 0.0F, 0.0F, 0.6981317F},
        {460, 450, 0.0F, -42.0F, -7.0F, 4, 42, 14, -164.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {0, 540, -1.0F, -30.0F, -6.0F, 1, 30, 6, -164.0F, -13.0F, 20.0F, 0.0F, -2.356194F, 0.0F},
        {20, 540, -1.0F, 0.0F, -6.0F, 1, 13, 6, -164.0F, -13.0F, 20.0F, 0.0F, -2.356194F, -0.1745329F},
        {40, 540, -2.0F, -2.0F, 0.0F, 2, 16, 5, -160.0F, 0.0F, 22.0F, 0.0F, -2.216568F, 0.0F},
        {60, 540, 0.0F, -30.0F, -6.0F, 1, 30, 6, -164.0F, -13.0F, -20.0F, 0.0F, -0.7853982F, 0.0F},
        {80, 540, 0.0F, 0.0F, -6.0F, 1, 13, 6, -164.0F, -13.0F, -20.0F, 0.0F, -0.7853982F, -0.1745329F},
        {100, 540, 0.0F, -2.0F, 0.0F, 2, 16, 5, -160.0F, 0.0F, -22.0F, 0.0F, -0.9250245F, 0.0F},
        {120, 540, 0.0F, -11.0F, -19.0F, 4, 11, 38, -164.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {740, 0, 0.0F, -38.0F, -8.0F, 5, 38, 16, 160.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {280, 370, -12.0F, -3.0F, -8.0F, 24, 3, 16, 120.0F, -48.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {360, 370, -2.0F, 0.0F, -14.0F, 4, 2, 28, 120.0F, -74.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {380, 420, 0.0F, 0.0F, -8.0F, 18, 1, 16, 120.0F, -74.0F, 0.0F, 0.0F, 0.0F, 0.5235988F},
        {380, 420, -18.0F, 0.0F, -8.0F, 18, 1, 16, 120.0F, -74.0F, 0.0F, 0.0F, 0.0F, -0.5235988F},
        {280, 420, -10.0F, 0.0F, -8.0F, 28, 1, 16, 120.0F, -56.0F, 0.0F, 0.0F, 0.0F, -0.5235988F},
        {280, 420, -18.0F, 0.0F, -8.0F, 28, 1, 16, 120.0F, -56.0F, 0.0F, 0.0F, 0.0F, 0.5235988F},
    };

    private static final float[][] MODEL_223ND_BOXES = {
        {0, 0, -160.0F, -1.0F, -22.0F, 320, 1, 44, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {0, 45, -159.0F, 0.0F, -20.0F, 318, 14, 40, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {0, 100, -160.0F, -8.0F, -1.0F, 320, 8, 1, 0.0F, -43.0F, 24.0F, 0.7853982F, 0.0F, 0.0F},
        {0, 112, -160.0F, -30.0F, -1.0F, 320, 30, 1, 0.0F, -13.0F, 24.0F, 0.0F, 0.0F, 0.0F},
        {0, 148, -160.0F, 0.0F, -1.0F, 320, 13, 1, 0.0F, -13.0F, 24.0F, -0.1570796F, 0.0F, 0.0F},
        {0, 168, -160.0F, -8.0F, 0.0F, 320, 8, 1, 0.0F, -43.0F, -24.0F, -0.7853982F, 0.0F, 0.0F},
        {0, 182, -160.0F, -30.0F, -1.0F, 320, 30, 1, 0.0F, -13.0F, -23.0F, 0.0F, 0.0F, 0.0F},
        {0, 218, -160.0F, 0.0F, 0.0F, 320, 13, 1, 0.0F, -13.0F, -24.0F, 0.1570796F, 0.0F, 0.0F},
        {0, 240, -160.0F, -1.0F, -19.0F, 320, 1, 38, 0.0F, -47.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {0, 282, -1.0F, -4.0F, -19.0F, 1, 4, 38, 160.0F, -44.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {80, 282, -1.0F, -36.0F, -23.0F, 1, 36, 46, 160.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {180, 282, -1.0F, -8.0F, -22.0F, 1, 8, 44, 160.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {0, 370, 0.0F, -4.0F, -19.0F, 1, 4, 38, -160.0F, -44.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {80, 370, 0.0F, -36.0F, -23.0F, 1, 36, 46, -160.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {180, 370, 0.0F, -8.0F, -22.0F, 1, 8, 44, -160.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {280, 282, -24.0F, -6.0F, -12.0F, 48, 6, 24, -60.0F, -48.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {280, 282, -24.0F, -6.0F, -12.0F, 48, 6, 24, 60.0F, -48.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {740, 0, -5.0F, -38.0F, -8.0F, 5, 38, 16, -160.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {740, 0, 0.0F, -38.0F, -8.0F, 5, 38, 16, 160.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {280, 370, -12.0F, -3.0F, -8.0F, 24, 3, 16, -120.0F, -48.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {360, 370, -2.0F, 0.0F, -14.0F, 4, 2, 28, -120.0F, -74.0F, 0.0F, 0.0F, 0.0F, 0.0F},
        {380, 420, 0.0F, 0.0F, -8.0F, 18, 1, 16, -120.0F, -74.0F, 0.0F, 0.0F, 0.0F, 0.5235988F},
        {380, 420, -18.0F, 0.0F, -8.0F, 18, 1, 16, -120.0F, -74.0F, 0.0F, 0.0F, 0.0F, -0.5235988F},
        {280, 420, -10.0F, 0.0F, -8.0F, 28, 1, 16, -120.0F, -56.0F, 0.0F, 0.0F, 0.0F, -0.5235988F},
        {280, 420, -18.0F, 0.0F, -8.0F, 28, 1, 16, -120.0F, -56.0F, 0.0F, 0.0F, 0.0F, 0.5235988F},
    };

    /** {tu, tv, x, y, z, w, h, d, posX, posY, posZ} */
    private static final float[][] BOGIE_BOXES = {
        {0, 0, -8, 0, -24, 16, 9, 48, 0, 4, 0},
        {0, 60, 0, 0, -25, 4, 9, 50, 10, 4, 0},
        {0, 60, -4, 0, -25, 4, 9, 50, -10, 4, 0},
        {130, 20, -5, 0, -7, 5, 12, 14, 19, 2, 0},
        {130, 20, 0, 0, -7, 5, 12, 14, -19, 2, 0},
        {130, 0, -20, 0, -7, 40, 2, 14, 0, 0, 0},
        {170, 20, -1, 1, -8, 2, 2, 8, 0, 0, -37},
        {170, 32, -3, 0, -12, 6, 4, 4, 0, 0, -37},
        {0, 0, -1, -6, -2, 1, 12, 4, 10, 10, -18},
        {0, 0, -1, -5, -4, 1, 10, 8, 10, 10, -18},
        {0, 0, -1, -4, -5, 1, 8, 10, 10, 10, -18},
        {0, 0, -1, -2, -6, 1, 4, 12, 10, 10, -18},
        {0, 0, -1, -7, -2, 1, 14, 4, 9, 10, -18},
        {0, 0, -1, -6, -4, 1, 12, 8, 9, 10, -18},
        {0, 0, -1, -5, -5, 1, 10, 10, 9, 10, -18},
        {0, 0, -1, -4, -6, 1, 8, 12, 9, 10, -18},
        {0, 0, -1, -2, -7, 1, 4, 14, 9, 10, -18},
        {0, 0, -1, -6, -2, 1, 12, 4, 10, 10, 18},
        {0, 0, -1, -5, -4, 1, 10, 8, 10, 10, 18},
        {0, 0, -1, -4, -5, 1, 8, 10, 10, 10, 18},
        {0, 0, -1, -2, -6, 1, 4, 12, 10, 10, 18},
        {0, 0, -1, -7, -2, 1, 14, 4, 9, 10, 18},
        {0, 0, -1, -6, -4, 1, 12, 8, 9, 10, 18},
        {0, 0, -1, -5, -5, 1, 10, 10, 9, 10, 18},
        {0, 0, -1, -4, -6, 1, 8, 12, 9, 10, 18},
        {0, 0, -1, -2, -7, 1, 4, 14, 9, 10, 18},
        {0, 0, 0, -6, -2, 1, 12, 4, -10, 10, -18},
        {0, 0, 0, -5, -4, 1, 10, 8, -10, 10, -18},
        {0, 0, 0, -4, -5, 1, 8, 10, -10, 10, -18},
        {0, 0, 0, -2, -6, 1, 4, 12, -10, 10, -18},
        {0, 0, 0, -7, -2, 1, 14, 4, -9, 10, -18},
        {0, 0, 0, -6, -4, 1, 12, 8, -9, 10, -18},
        {0, 0, 0, -5, -5, 1, 10, 10, -9, 10, -18},
        {0, 0, 0, -4, -6, 1, 8, 12, -9, 10, -18},
        {0, 0, 0, -2, -7, 1, 4, 14, -9, 10, -18},
        {0, 0, 0, -6, -2, 1, 12, 4, -10, 10, 18},
        {0, 0, 0, -5, -4, 1, 10, 8, -10, 10, 18},
        {0, 0, 0, -4, -5, 1, 8, 10, -10, 10, 18},
        {0, 0, 0, -2, -6, 1, 4, 12, -10, 10, 18},
        {0, 0, 0, -7, -2, 1, 14, 4, -9, 10, 18},
        {0, 0, 0, -6, -4, 1, 12, 8, -9, 10, 18},
        {0, 0, 0, -5, -5, 1, 10, 10, -9, 10, 18},
        {0, 0, 0, -4, -6, 1, 8, 12, -9, 10, 18},
        {0, 0, 0, -2, -7, 1, 4, 14, -9, 10, 18},
    };

    /** ModelPart#render vertex VertexConsumer */
    private static final class Capture implements VertexConsumer {
        private final List<float[]> vertices = new ArrayList<>();
        private float[] current;

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.current = new float[STRIDE];
            this.current[0] = x;
            this.current[1] = y;
            this.current[2] = z;
            this.vertices.add(this.current);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
            if (this.current != null) {
                float length = Mth.sqrt(normalX * normalX + normalY * normalY + normalZ * normalZ);
                if (length > 1.0E-5F) {
                    normalX /= length;
                    normalY /= length;
                    normalZ /= length;
                } else {
                    normalX = 0.0F;
                    normalY = 1.0F;
                    normalZ = 0.0F;
                }
                this.current[3] = normalX;
                this.current[4] = normalY;
                this.current[5] = normalZ;
            }
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            if (this.current != null) {
                this.current[6] = u;
                this.current[7] = v;
            }
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        float[] toArray() {
            // 4 vertex 1 count
            int faces = this.vertices.size() / 4;
            float[] out = new float[faces * 4 * STRIDE];
            for (int i = 0; i < faces * 4; i++) {
                System.arraycopy(this.vertices.get(i), 0, out, i * STRIDE, STRIDE);
            }
            return out;
        }
    }
}
