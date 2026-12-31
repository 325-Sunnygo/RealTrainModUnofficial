package com.portofino.realtrainmodunofficial.client.model;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.GZIPInputStream;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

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
        var model = new jp.ngt.ngtlib.renderer.model.PolygonModel(file, 7, jp.ngt.ngtlib.renderer.model.VecAccuracy.MEDIUM);
        model.getMaterials().put("default", new jp.ngt.ngtlib.renderer.model.Material((byte) 0,
            new jp.ngt.mccompat.ResourceLocation("textures/atlas/blocks.png")));
        for (Part part : buildParts(bytes, file, scale)) {
            var group = new jp.ngt.ngtlib.renderer.model.GroupObject(part.name(), 7);
            ModelShapes.quads(group, part.opaque(), 0, STRIDE);
            ModelShapes.quads(group, part.translucent(), 1, STRIDE);
            model.groupObjects.add(group);
        }
        if (model.groupObjects.isEmpty()) throw new jp.ngt.ngtlib.renderer.model.ModelFormatException("Can't load NGTO : " + file);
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
        CompoundTag root = readNgto(fileBytes);
        if (root == null) {
            return null;
        }
        int sizeX = Math.max(root.getInt("SizeX"), 1);
        int sizeY = Math.max(root.getInt("SizeY"), 1);
        int sizeZ = Math.max(root.getInt("SizeZ"), 1);
        int[] ids = readCellIds(root, sizeX * sizeY * sizeZ);
        if (ids == null) {
            RealTrainModUnofficial.LOGGER.warn("[NGTO] BData/IData がありません");
            return null;
        }
        Map<Integer, BlockState> palette = readPalette(root);
        BlockState[] cells = new BlockState[ids.length];
        for (int i = 0; i < ids.length; i++) {
            BlockState state = palette.get(ids[i]);
            cells[i] = state == null ? Blocks.AIR.defaultBlockState() : state;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return null;
        }
        // 本家と同じく Minecraft のブロック描画に任せる (AO・面の明るさ・草や葉の色)
        View view = new View(cells, sizeX, sizeY, sizeZ);
        Capture opaque = new Capture(), translucent = new Capture();
        RandomSource random = RandomSource.create();
        var renderer = mc.getBlockRenderer().getModelRenderer();
        var pose = new com.mojang.blaze3d.vertex.PoseStack();
        float unit = scale > 0.0F ? scale : 1.0F;
        pose.scale(unit, unit, unit);
        pose.translate(-sizeX * 0.5F, 0.0F, -sizeZ * 0.5F);
        var pos = new net.minecraft.core.BlockPos.MutableBlockPos();
        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {
                for (int z = 0; z < sizeZ; z++) {
                    BlockState state = cells[index(x, y, z, sizeY, sizeZ)];
                    if (state.isAir() || state.getRenderShape() != net.minecraft.world.level.block.RenderShape.MODEL) {
                        continue;
                    }
                    pos.set(x, y, z);
                    pose.pushPose();
                    pose.translate(x, y, z);
                    renderer.tesselateBlock(view, mc.getBlockRenderer().getBlockModel(state), state, pos, pose,
                        ItemBlockRenderTypes.getChunkRenderType(state) == RenderType.translucent() ? translucent : opaque,
                        true, random, state.getSeed(pos), net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
                    pose.popPose();
                }
            }
        }
        Geometry geometry = new Geometry(opaque.toArray(), translucent.toArray());
        return geometry.isEmpty() ? null : geometry;
    }

    /** ブロックの並びを小さな世界として見せる (本家 NGTWorld) */
    private static final class View implements net.minecraft.world.level.BlockAndTintGetter {
        private final BlockState[] cells;
        private final int sizeX, sizeY, sizeZ;

        View(BlockState[] cells, int sizeX, int sizeY, int sizeZ) {
            this.cells = cells;
            this.sizeX = sizeX;
            this.sizeY = sizeY;
            this.sizeZ = sizeZ;
        }

        private boolean inside(int x, int y, int z) {
            return x >= 0 && y >= 0 && z >= 0 && x < this.sizeX && y < this.sizeY && z < this.sizeZ;
        }

        private BlockState state(int x, int y, int z) {
            return this.inside(x, y, z) ? this.cells[index(x, y, z, this.sizeY, this.sizeZ)] : Blocks.AIR.defaultBlockState();
        }

        @Override public BlockState getBlockState(net.minecraft.core.BlockPos pos) { return this.state(pos.getX(), pos.getY(), pos.getZ()); }
        @Override public net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.core.BlockPos pos) { return this.getBlockState(pos).getFluidState(); }
        @Override public net.minecraft.world.level.block.entity.BlockEntity getBlockEntity(net.minecraft.core.BlockPos pos) { return null; }
        @Override public int getHeight() { return this.sizeY; }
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
            if (this.inside(x, y, z) && state.canOcclude()) return state.getLightEmission();
            int light = this.special(layer, x, y + 1, z);
            light = Math.max(light, this.special(layer, x + 1, y, z));
            light = Math.max(light, this.special(layer, x - 1, y, z));
            light = Math.max(light, this.special(layer, x, y, z + 1));
            return Math.max(light, this.special(layer, x, y, z - 1));
        }

        private int special(net.minecraft.world.level.LightLayer layer, int x, int y, int z) {
            if (layer == net.minecraft.world.level.LightLayer.BLOCK) return this.state(x, y, z).getLightEmission();
            for (int above = y + 1; above < this.sizeY; above++) {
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

        private void flush() {
            if (this.open) for (float value : this.vertex) this.out.add(value);
            this.open = false;
        }

        @Override
        public com.mojang.blaze3d.vertex.VertexConsumer addVertex(float x, float y, float z) {
            this.flush();
            this.open = true;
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

    private static int index(int x, int y, int z, int sizeY, int sizeZ) {
        return x * sizeY * sizeZ + y * sizeZ + z;
    }

    private static CompoundTag readNgto(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        try {
            CompoundTag outer = NbtIo.read(new java.io.DataInputStream(new ByteArrayInputStream(bytes)),
                NbtAccounter.unlimitedHeap());
            if (outer == null) {
                return null;
            }
            if (!outer.contains("ByteData", Tag.TAG_BYTE_ARRAY)) {
                return outer;
            }
            byte[] inner = outer.getByteArray("ByteData");
            try (InputStream in = new GZIPInputStream(new ByteArrayInputStream(inner))) {
                return NbtIo.read(new java.io.DataInputStream(in), NbtAccounter.unlimitedHeap());
            }
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("[NGTO] 読み込みに失敗", e);
            return null;
        }
    }

    private static int[] readCellIds(CompoundTag root, int expected) {
        if (root.contains("IData", Tag.TAG_INT_ARRAY)) {
            return root.getIntArray("IData");
        }
        if (root.contains("Blocks", Tag.TAG_INT_ARRAY)) {
            return root.getIntArray("Blocks");
        }
        if (!root.contains("BData", Tag.TAG_BYTE_ARRAY)) {
            return null;
        }
        byte[] raw = root.getByteArray("BData");
        int[] ids = new int[raw.length];
        for (int i = 0; i < raw.length; i++) {
            ids[i] = (raw[i] + 128) & 0xFF;
        }
        if (ids.length < expected) {
            RealTrainModUnofficial.LOGGER.warn("[NGTO] セル数が足りません ({} < {})", ids.length, expected);
        }
        return ids;
    }

    private static Map<Integer, BlockState> readPalette(CompoundTag root) {
        Map<Integer, BlockState> palette = new HashMap<>();
        palette.put(0, Blocks.AIR.defaultBlockState());
        ListTag list = root.getList("IdList", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            CompoundTag set = entry.getCompound("Set");
            String name = set.getString("Block");
            int meta = set.getInt("Meta");
            palette.put(entry.getInt("Id"), jp.ngt.ngtlib.block.LegacyBlockStates.toState(name, meta));
        }
        return palette;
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
