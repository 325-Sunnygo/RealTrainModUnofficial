package jp.ngt.mccompat;

import net.minecraft.world.level.chunk.LevelChunk;

/** 旧 Chunk */
public final class ChunkCompat {
    private final LevelChunk chunk;
    private int[] biomeCache;

    public ChunkCompat(LevelChunk chunk) {
        this.chunk = chunk;
    }

    /** getBiomeArray */
    public int[] func_76605_m() {
        if (this.biomeCache == null) {
            this.biomeCache = this.readBiomes();
        }
        return this.biomeCache;
    }

    /** setChunkModified */
    public void func_76630_e() {
        this.chunk.setUnsaved(true);
    }

    private int[] readBiomes() {
        int[] arr = new int[256];
        int quartY = Math.max(0, this.chunk.getSections().length * 4 - 1);
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                arr[(z << 4) | x] =
                    BiomeGenBase.idOf(this.chunk.getNoiseBiome(x >> 2, quartY, z >> 2));
            }
        }
        return arr;
    }
}
