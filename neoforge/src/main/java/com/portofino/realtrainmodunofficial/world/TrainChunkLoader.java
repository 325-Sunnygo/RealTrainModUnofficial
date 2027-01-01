package com.portofino.realtrainmodunofficial.world;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** 列車の居る所だけ読み込む。放っておけば消えるので、外す処理は要らない */
public final class TrainChunkLoader extends SavedData {
    private static final String NAME = RealTrainModUnofficial.MODID + "_train_chunks";
    /** 中心のチャンクだけエンティティが動く。植物の成長やモブの湧きは起きない */
    private static final int RADIUS = 2;
    /** 延長する間隔 */
    public static final int RENEW = 20;
    private static final TicketType<ChunkPos> TICKET = type("", RENEW * 3);
    /** 起動直後、列車が動き出すまで */
    private static final TicketType<ChunkPos> START = type("_start", 600);

    private final Map<UUID, Long> trains = new HashMap<>();

    private static TicketType<ChunkPos> type(String suffix, int lifespan) {
        return TicketType.create(NAME + suffix, Comparator.comparingLong(ChunkPos::toLong), lifespan);
    }

    private static TrainChunkLoader get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new Factory<>(TrainChunkLoader::new, TrainChunkLoader::load, null), NAME);
    }

    /** 前回の場所から再開 */
    public static void start(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            for (long chunk : get(level).trains.values()) {
                add(level, START, new ChunkPos(chunk));
            }
        }
    }

    public static void load(ServerLevel level, int chunkX, int chunkZ) {
        add(level, TICKET, new ChunkPos(chunkX, chunkZ));
    }

    /** 同じチャンクなら何両いても 1 枚 */
    private static void add(ServerLevel level, TicketType<ChunkPos> type, ChunkPos pos) {
        level.getChunkSource().addRegionTicket(type, pos, RADIUS, pos);
    }

    public static void remember(ServerLevel level, UUID train, long chunk) {
        TrainChunkLoader data = get(level);
        data.trains.put(train, chunk);
        data.setDirty();
    }

    public static void forget(ServerLevel level, UUID train) {
        TrainChunkLoader data = get(level);
        if (data.trains.remove(train) != null) {
            data.setDirty();
        }
    }

    private static TrainChunkLoader load(CompoundTag nbt, HolderLookup.Provider provider) {
        TrainChunkLoader data = new TrainChunkLoader();
        for (String id : nbt.getAllKeys()) {
            data.trains.put(UUID.fromString(id), nbt.getLong(id));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag nbt, HolderLookup.Provider provider) {
        this.trains.forEach((id, chunk) -> nbt.putLong(id.toString(), chunk));
        return nbt;
    }
}
