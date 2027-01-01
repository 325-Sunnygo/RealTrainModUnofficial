package jp.ngt.rtm.world;

import net.minecraft.world.level.ChunkPos;

import java.util.Set;

/** チャンクの読み込み */
public final class RTMChunkManager {
    public static final RTMChunkManager INSTANCE = new RTMChunkManager();

    private RTMChunkManager() {
    }

    /** set を中心から radius 以内のチャンクにする */
    public void getChunksAround(Set<Object> set, int xChunk, int zChunk, int radius) {
        set.clear();
        for (int x = xChunk - radius; x <= xChunk + radius; x++) {
            for (int z = zChunk - radius; z <= zChunk + radius; z++) {
                set.add(new ChunkPos(x, z));
            }
        }
    }
}
