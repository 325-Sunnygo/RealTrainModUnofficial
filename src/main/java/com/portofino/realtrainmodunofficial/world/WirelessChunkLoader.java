package com.portofino.realtrainmodunofficial.world;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.common.world.chunk.TicketController;

/** 無線の信号変換器が読み込み続けるチャンク。設定はワールドに保存し、起動時に掛け直す。 */
public final class WirelessChunkLoader extends SavedData {
    public static final TicketController CONTROLLER = new TicketController(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "wireless_chunk_loader"),
        (level, tickets) -> java.util.List.copyOf(tickets.getBlockTickets().keySet()).forEach(tickets::removeAllTickets));

    private static final String NAME = "rtmu_wireless_chunks";
    /** 大きな値を入れてもサーバーが止まらないように */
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

    /** range が 0 以下なら解除 */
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

    private static void force(ServerLevel level, BlockPos pos, int range, boolean add) {
        int cx = pos.getX() >> 4;
        int cz = pos.getZ() >> 4;
        for (int x = cx - range; x <= cx + range; x++) {
            for (int z = cz - range; z <= cz + range; z++) {
                CONTROLLER.forceChunk(level, pos, x, z, add, true);
            }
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
