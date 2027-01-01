package com.portofino.realtrainmodunofficial.client.model;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import jp.ngt.ngtlib.block.NGTObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** NGTO 形式の車両モデル */
public final class NgtoModelGeometry {

    /** x y z nx ny nz u v 色 明るさ */
    public static final int STRIDE = 10;

    private NgtoModelGeometry() {
    }

    public static boolean isNgtz(String modelFile) {
        return modelFile != null && modelFile.toLowerCase(Locale.ROOT).endsWith(".ngtz");
    }

    public record Part(String name, float[] opaque, float[] translucent) {
    }

    /** 材質 0: 透けない, 1: 透ける。画像はブロックの一覧 */
    public static jp.ngt.ngtlib.renderer.model.PolygonModel model(byte[] bytes, String file, float scale) {
        var model = model(buildParts(bytes, file, scale), file);
        if (model.groupObjects.isEmpty()) throw new jp.ngt.ngtlib.renderer.model.ModelFormatException("Can't load NGTO : " + file);
        return model;
    }

    static jp.ngt.ngtlib.renderer.model.PolygonModel model(List<Part> parts, String file) {
        var model = new jp.ngt.ngtlib.renderer.model.PolygonModel(file, 7, jp.ngt.ngtlib.renderer.model.VecAccuracy.MEDIUM);
        model.getMaterials().put("default", new jp.ngt.ngtlib.renderer.model.Material((byte) 0,
            new jp.ngt.mccompat.ResourceLocation("textures/atlas/blocks.png")));
        for (Part part : parts) {
            var group = new jp.ngt.ngtlib.renderer.model.GroupObject(part.name(), 7);
            ModelShapes.quads(group, part.opaque(), 0, STRIDE);
            ModelShapes.quads(group, part.translucent(), 1, STRIDE);
            model.groupObjects.add(group);
        }
        ModelShapes.bounds(model);
        return model;
    }

    public static List<Part> buildParts(byte[] fileBytes, String modelFile, float scale) {
        if (!isNgtz(modelFile)) {
            Geometry single = build(fileBytes, scale);
            return single == null ? List.of()
                : List.of(new Part("default", single.opaque(), single.translucent()));
        }
        List<Part> parts = new ArrayList<>();
        try (java.util.zip.ZipInputStream zip =
                 new java.util.zip.ZipInputStream(new ByteArrayInputStream(fileBytes))) {
            java.util.zip.ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    continue;
                }
                String name = entry.getName();
                int slash = name.lastIndexOf('/');
                String partName = (slash >= 0 ? name.substring(slash + 1) : name)
                    .replace(".ngto", "").replace(".NGTO", "");
                Geometry geometry = build(zip.readAllBytes(), scale);
                if (geometry != null) {
                    parts.add(new Part(partName, geometry.opaque(), geometry.translucent()));
                }
            }
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("[NGTZ] 読み込みに失敗 {}", modelFile, e);
        }
        return parts;
    }

    public record Geometry(float[] opaque, float[] translucent) {
        public boolean isEmpty() {
            return (opaque == null || opaque.length == 0)
                && (translucent == null || translucent.length == 0);
        }
    }

    public static Geometry build(byte[] fileBytes, float scale) {
        NGTObject ngto = NGTObject.load(new ByteArrayInputStream(fileBytes));
        return ngto == null ? null : build(ngto, scale > 0.0F ? scale : 1.0F, true);
    }

    /** center: 底の中心を原点にする */
    public static Geometry build(NGTObject ngto, float scale, boolean center) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) return null;
        // 本家と同じく Minecraft のブロック描画に任せる (AO・面の明るさ・草や葉の色)
        View view = new View(ngto);
        Capture opaque = new Capture(), translucent = new Capture();
        RandomSource random = RandomSource.create();
        var renderer = mc.getBlockRenderer().getModelRenderer();
        var pose = new com.mojang.blaze3d.vertex.PoseStack();
        pose.scale(scale, scale, scale);
        if (center) pose.translate(-ngto.xSize * 0.5F, 0.0F, -ngto.zSize * 0.5F);
        var pos = new net.minecraft.core.BlockPos.MutableBlockPos();
        ngto.forEachBlock((set, x, y, z) -> {
            BlockState state = set.state;
            pos.set(x, y, z);
            pose.pushPose();
            pose.translate(x, y, z);
            if (state.getRenderShape() == net.minecraft.world.level.block.RenderShape.MODEL) {
                renderer.tesselateBlock(view, mc.getBlockRenderer().getBlockModel(state), state, pos, pose,
                    ItemBlockRenderTypes.getChunkRenderType(state) == RenderType.translucent() ? translucent : opaque,
                    true, random, state.getSeed(pos), net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
            }
            if (!state.getFluidState().isEmpty()) {
                // 液体は 16 マスごとの位置で出る
                Capture out = ItemBlockRenderTypes.getRenderLayer(state.getFluidState()) == RenderType.translucent() ? translucent : opaque;
                mc.getBlockRenderer().renderLiquid(pos, view, out.at(pose.last(), x & 15, y & 15, z & 15), state, state.getFluidState());
                out.at(null, 0, 0, 0);
            }
            pose.popPose();
        });
        Geometry geometry = new Geometry(opaque.toArray(), translucent.toArray());
        return geometry.isEmpty() ? null : geometry;
    }

    /** 彫刻: 1 マスずつの箱に、ブロックの画像の同じ場所を貼る (本家) */
    public static Geometry sculpture(NGTObject ngto) {
        FloatList opaque = new FloatList(), translucent = new FloatList();
        View view = new View(ngto);
        var shaper = Minecraft.getInstance().getBlockRenderer().getBlockModelShaper();
        float size = ngto.xSize;
        ngto.forEachBlock((set, x, y, z) -> {
            var at = new net.minecraft.core.BlockPos(x, y, z);
            FloatList out = ItemBlockRenderTypes.getChunkRenderType(set.state) == RenderType.translucent() ? translucent : opaque;
            for (Direction side : Direction.values()) {
                if (!Block.shouldRenderFace(set.state, view, at, side, at.relative(side))) continue;
                List<BakedQuad> quads = shaper.getBlockModel(set.state).getQuads(set.state, side, RandomSource.create(42L));
                var icon = quads.isEmpty() ? shaper.getParticleIcon(set.state) : quads.get(0).getSprite();
                int shade = Math.round(view.getShade(side, true) * 255.0F);
                float color = Float.intBitsToFloat(0xFF000000 | shade << 16 | shade << 8 | shade);
                for (float[] corner : SIDES[side.ordinal()]) {
                    float px = x + corner[0], py = y + corner[1], pz = z + corner[2];
                    float u = switch (side.getAxis()) { case Y, Z -> side == Direction.NORTH ? 2 * x + 1 - px : px; default -> side == Direction.EAST ? 2 * z + 1 - pz : pz; };
                    float v = side.getAxis() == Direction.Axis.Y ? pz : size - py;
                    for (float value : new float[]{px, py, pz, side.getStepX(), side.getStepY(), side.getStepZ(),
                        icon.getU(u / size), icon.getV(v / size), color, 0.0F}) out.add(value);
                }
            }
        });
        Geometry geometry = new Geometry(opaque.toArray(), translucent.toArray());
        return geometry.isEmpty() ? null : geometry;
    }

    /** 下 上 北 南 西 東 */
    private static final float[][][] SIDES = {
        {{0, 0, 1}, {0, 0, 0}, {1, 0, 0}, {1, 0, 1}}, {{1, 1, 1}, {1, 1, 0}, {0, 1, 0}, {0, 1, 1}},
        {{0, 1, 0}, {1, 1, 0}, {1, 0, 0}, {0, 0, 0}}, {{0, 1, 1}, {0, 0, 1}, {1, 0, 1}, {1, 1, 1}},
        {{0, 1, 1}, {0, 1, 0}, {0, 0, 0}, {0, 0, 1}}, {{1, 0, 1}, {1, 0, 0}, {1, 1, 0}, {1, 1, 1}}};

    /** ブロックの並びを小さな世界として見せる (本家 NGTWorld) */
    private static final class View implements net.minecraft.world.level.BlockAndTintGetter {
        private final NGTObject ngto;

        View(NGTObject ngto) {
            this.ngto = ngto;
        }

        private BlockState state(int x, int y, int z) {
            return this.ngto.getBlockSet(x, y, z).state;
        }

        @Override public BlockState getBlockState(net.minecraft.core.BlockPos pos) { return this.state(pos.getX(), pos.getY(), pos.getZ()); }
        @Override public net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.core.BlockPos pos) { return this.getBlockState(pos).getFluidState(); }
        @Override public net.minecraft.world.level.block.entity.BlockEntity getBlockEntity(net.minecraft.core.BlockPos pos) { return null; }
        @Override public int getHeight() { return Math.max(64, this.ngto.ySize); }
        @Override public int getMinBuildHeight() { return 0; }
        @Override public net.minecraft.world.level.lighting.LevelLightEngine getLightEngine() { return null; }

        @Override
        public float getShade(Direction direction, boolean shade) {
            if (!shade) return 1.0F;
            return switch (direction) {
                case DOWN -> 0.5F;
                case UP -> 1.0F;
                case NORTH, SOUTH -> 0.8F;
                default -> 0.6F;
            };
        }

        /** 草や葉の色は海のバイオーム (本家) */
        @Override
        public int getBlockTint(net.minecraft.core.BlockPos pos, net.minecraft.world.level.ColorResolver resolver) {
            var level = Minecraft.getInstance().level;
            if (level == null) return -1;
            var biome = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME)
                .get(net.minecraft.world.level.biome.Biomes.OCEAN);
            return biome == null ? -1 : resolver.getColor(biome, pos.getX(), pos.getZ());
        }

        /** 空: 上に何も無ければ 15。ブロック: 自分が出す光。外や光を通す所は周りの最大 */
        @Override
        public int getBrightness(net.minecraft.world.level.LightLayer layer, net.minecraft.core.BlockPos pos) {
            int x = pos.getX(), y = pos.getY(), z = pos.getZ();
            BlockState state = this.state(x, y, z);
            if (this.ngto.isValidPos(x, y, z) && state.canOcclude()) return state.getLightEmission();
            int light = this.special(layer, x, y + 1, z);
            light = Math.max(light, this.special(layer, x + 1, y, z));
            light = Math.max(light, this.special(layer, x - 1, y, z));
            light = Math.max(light, this.special(layer, x, y, z + 1));
            return Math.max(light, this.special(layer, x, y, z - 1));
        }

        private int special(net.minecraft.world.level.LightLayer layer, int x, int y, int z) {
            if (layer == net.minecraft.world.level.LightLayer.BLOCK) return this.state(x, y, z).getLightEmission();
            for (int above = y + 1; above < this.ngto.ySize; above++) {
                if (!this.state(x, above, z).isAir()) return 0;
            }
            return 15;
        }

        @Override
        public int getRawBrightness(net.minecraft.core.BlockPos pos, int amount) {
            return Math.max(this.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos) - amount,
                this.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos));
        }
    }

    /** ブロック描画の出力を受ける */
    private static final class Capture implements com.mojang.blaze3d.vertex.VertexConsumer {
        final FloatList out = new FloatList();
        private final float[] vertex = new float[STRIDE];
        private boolean open;
        private com.mojang.blaze3d.vertex.PoseStack.Pose shifted;
        private float originX, originY, originZ;

        /** 位置を引いてから置く。null で元に戻す */
        Capture at(com.mojang.blaze3d.vertex.PoseStack.Pose pose, float x, float y, float z) {
            this.shifted = pose;
            this.originX = x;
            this.originY = y;
            this.originZ = z;
            return this;
        }

        private void flush() {
            if (this.open) for (float value : this.vertex) this.out.add(value);
            this.open = false;
        }

        @Override
        public com.mojang.blaze3d.vertex.VertexConsumer addVertex(float x, float y, float z) {
            this.flush();
            this.open = true;
            if (this.shifted != null) {
                var at = this.shifted.pose().transformPosition(x - this.originX, y - this.originY, z - this.originZ, new org.joml.Vector3f());
                x = at.x;
                y = at.y;
                z = at.z;
            }
            this.vertex[0] = x;
            this.vertex[1] = y;
            this.vertex[2] = z;
            this.vertex[8] = Float.intBitsToFloat(-1);
            this.vertex[9] = 0.0F;
            return this;
        }

        @Override
        public com.mojang.blaze3d.vertex.VertexConsumer setColor(int red, int green, int blue, int alpha) {
            this.vertex[8] = Float.intBitsToFloat(alpha << 24 | red << 16 | green << 8 | blue);
            return this;
        }

        @Override
        public com.mojang.blaze3d.vertex.VertexConsumer setUv(float u, float v) {
            this.vertex[6] = u;
            this.vertex[7] = v;
            return this;
        }

        @Override public com.mojang.blaze3d.vertex.VertexConsumer setUv1(int u, int v) { return this; }

        @Override
        public com.mojang.blaze3d.vertex.VertexConsumer setUv2(int u, int v) {
            this.vertex[9] = Float.intBitsToFloat(u & 0xFFFF | v << 16);
            return this;
        }

        @Override
        public com.mojang.blaze3d.vertex.VertexConsumer setNormal(float x, float y, float z) {
            this.vertex[3] = x;
            this.vertex[4] = y;
            this.vertex[5] = z;
            return this;
        }

        float[] toArray() {
            this.flush();
            return this.out.toArray();
        }
    }

    private static final class FloatList {
        private float[] data = new float[4096];
        private int size;

        void add(float value) {
            if (this.size == this.data.length) {
                float[] grown = new float[this.data.length * 2];
                System.arraycopy(this.data, 0, grown, 0, this.size);
                this.data = grown;
            }
            this.data[this.size++] = value;
        }

        int size() {
            return this.size;
        }

        float[] toArray() {
            float[] out = new float[this.size];
            System.arraycopy(this.data, 0, out, 0, this.size);
            return out;
        }
    }
}
