package jp.ngt.mccompat.world;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import java.util.List;
import java.util.Random;

/** 1.12.2 の BiomeProvider、1.7.10 の WorldChunkManager */
public record BiomeProvider(Level level) {
    public Biome func_180631_a(BlockPos pos) { return this.level.getBiome(pos).value(); }
    public Biome func_180300_a(BlockPos pos, Object other) { return this.func_180631_a(pos); }
    public Biome func_76935_a(int x, int z) { return this.func_180631_a(new BlockPos(x, 64, z)); }
    public float func_76939_a(float temperature, int y) { return temperature; }
    public float[] func_76936_a(float[] result, int x, int z, int width, int length) {
        float[] out = result == null || result.length < width * length ? new float[width * length] : result;
        for (int i = 0; i < width * length; i++) {
            out[i] = com.portofino.realtrainmodunofficial.script.legacy.LegacyLevelMembers.OfBiome.downfall(this.func_76935_a(x + i % width, z + i / width));
        }
        return out;
    }
    public Biome[] func_76937_a(Biome[] result, int x, int z, int width, int length) { return this.fill(result, x << 2, z << 2, width, length, 4); }
    public Biome[] func_76933_b(Biome[] result, int x, int z, int width, int length) { return this.fill(result, x, z, width, length, 1); }
    public Biome[] func_76931_a(Biome[] result, int x, int z, int width, int length, boolean cache) { return this.fill(result, x, z, width, length, 1); }
    private Biome[] fill(Biome[] result, int x, int z, int width, int length, int step) {
        Biome[] out = result == null || result.length < width * length ? new Biome[width * length] : result;
        for (int i = 0; i < width * length; i++) {
            out[i] = this.func_76935_a(x + i % width * step, z + i / width * step);
        }
        return out;
    }
    public boolean func_76940_a(int x, int z, int radius, List<?> allowed) {
        for (Biome biome : this.fill(null, x - radius, z - radius, (radius >> 1) + 1, (radius >> 1) + 1, 4)) {
            if (!allowed.contains(biome)) {
                return false;
            }
        }
        return true;
    }
    public BlockPos func_180630_a(int x, int z, int range, List<?> wanted, Random random) {
        if (!(this.level instanceof ServerLevel server)) {
            return null;
        }
        Pair<BlockPos, ?> found = server.findClosestBiome3d(biome -> wanted.contains(biome.value()), new BlockPos(x, 64, z), range, 32, 64);
        return found == null ? null : found.getFirst();
    }
    public jp.ngt.mccompat.ChunkCoordinates func_150795_a(int x, int z, int range, List<?> wanted, Random random) {
        BlockPos found = this.func_180630_a(x, z, range, wanted, random);
        return found == null ? null : new jp.ngt.mccompat.ChunkCoordinates(found.getX(), 0, found.getZ());
    }
    public void func_76938_b() { }
    public boolean func_190944_c() { return false; }
    public Biome func_190943_d() { return null; }

    /** BiomeCache */
    public record Cache(BiomeProvider source) {
        public Block func_76840_a(int x, int z) { return new Block(this.source, x >> 4, z >> 4); }
        public Biome func_76837_b(int x, int z) { return this.source.func_76935_a(x, z); }
        public Biome func_180284_a(int x, int z, Object other) { return this.func_76837_b(x, z); }
        public Biome[] func_76839_e(int x, int z) { return this.func_76840_a(x, z).field_76891_c(); }
        public void func_76838_a() { }
    }

    /** BiomeCache.Block: 1 チャンク分 */
    public record Block(BiomeProvider source, int field_76888_d, int field_76889_e) {
        public Biome[] field_76891_c() { return this.source.func_76933_b(null, this.field_76888_d << 4, this.field_76889_e << 4, 16, 16); }
        public Biome[] getField_76891_c() { return this.field_76891_c(); }
        public int getField_76888_d() { return this.field_76888_d; }
        public int getField_76889_e() { return this.field_76889_e; }
        public long getField_76886_f() { return System.currentTimeMillis(); }
        public float[] getField_76890_b() { return this.source.func_76936_a(null, this.field_76888_d << 4, this.field_76889_e << 4, 16, 16); }
        public Biome func_76885_a(int x, int z) { return this.source.func_76935_a((this.field_76888_d << 4) + (x & 15), (this.field_76889_e << 4) + (z & 15)); }
    }

    /** BiomeGenBase.Height */
    public static final class Height {
        /** rootHeight, variation */
        public float field_150777_a, field_150776_b;

        public Height(float root, float variation) {
            this.field_150777_a = root;
            this.field_150776_b = variation;
        }

        /** attenuate */
        public Height func_150775_a() { return new Height(this.field_150777_a * 0.8F, this.field_150776_b * 0.6F); }
    }
}
