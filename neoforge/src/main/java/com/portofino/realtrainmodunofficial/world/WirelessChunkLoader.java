package com.portofino.realtrainmodunofficial.world;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

/** 無線の信号変換器の周りを読み込み続ける */
public final class WirelessChunkLoader extends SavedData {
    /** 植物の成長やモブの湧きは起きない */
    private static final TicketType<BlockPos> TICKET = TicketType.create("rtmu_wireless", BlockPos::compareTo);

    private static final String NAME = "rtmu_wireless_chunks";
    /** 大きな値でサーバーを止めない */
    private static final int MAX_RANGE = 8;

    private final Long2IntMap ranges = new Long2IntOpenHashMap();

    private static WirelessChunkLoader get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
            new Factory<>(WirelessChunkLoader::new, WirelessChunkLoader::load, null), NAME);
    }

    public static void start(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            for (Long2IntMap.Entry entry : get(level).ranges.long2IntEntrySet()) {
                force(level, BlockPos.of(entry.getLongKey()), entry.getIntValue(), true);
            }
        }
    }

    /** 0 以下なら解除 */
    public static void set(ServerLevel level, BlockPos pos, int range) {
        WirelessChunkLoader data = get(level);
        int next = Math.clamp(range, 0, MAX_RANGE);
        int previous = data.ranges.getOrDefault(pos.asLong(), 0);
        if (previous == next) {
            return;
        }
        if (previous > 0) {
            force(level, pos, previous, false);
            data.ranges.remove(pos.asLong());
        }
        if (next > 0) {
            force(level, pos, next, true);
            data.ranges.put(pos.asLong(), next);
        }
        data.setDirty();
    }

    /** 範囲のブロックが動く 1 枚 */
    private static void force(ServerLevel level, BlockPos pos, int range, boolean add) {
        ChunkPos chunk = new ChunkPos(pos);
        if (add) {
            level.getChunkSource().addRegionTicket(TICKET, chunk, range + 1, pos);
        } else {
            level.getChunkSource().removeRegionTicket(TICKET, chunk, range + 1, pos);
        }
    }

    private static WirelessChunkLoader load(CompoundTag tag, HolderLookup.Provider registries) {
        WirelessChunkLoader data = new WirelessChunkLoader();
        long[] positions = tag.getLongArray("Pos");
        int[] ranges = tag.getIntArray("Range");
        for (int i = 0; i < Math.min(positions.length, ranges.length); i++) {
            data.ranges.put(positions[i], ranges[i]);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        long[] positions = this.ranges.keySet().toLongArray();
        int[] values = new int[positions.length];
        for (int i = 0; i < positions.length; i++) {
            values[i] = this.ranges.get(positions[i]);
        }
        tag.putLongArray("Pos", positions);
        tag.putIntArray("Range", values);
        return tag;
    }
}
