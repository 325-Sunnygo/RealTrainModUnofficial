package com.portofino.realtrainmodunofficial.network;

import io.netty.buffer.ByteBuf;
import jp.ngt.rtm.modelpack.state.DataEntry;
import jp.ngt.rtm.modelpack.state.DataMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 本家 PacketDataMap の中身: DataMap の値 1 つの書き込みか削除。
 *
 * @param entityId 持ち主のエンティティ。ブロックなら -1
 * @param entry    空なら削除
 */
public record DataMapChange(int entityId, long pos, String key, int flag, CompoundTag entry) {
    private static final int MAX_KEY = 1024;

    public static final StreamCodec<ByteBuf, DataMapChange> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, DataMapChange::entityId,
        ByteBufCodecs.VAR_LONG, DataMapChange::pos,
        ByteBufCodecs.stringUtf8(MAX_KEY), DataMapChange::key,
        ByteBufCodecs.VAR_INT, DataMapChange::flag,
        ByteBufCodecs.COMPOUND_TAG, DataMapChange::entry,
        DataMapChange::new);

    /** @param value null なら削除 */
    public static DataMapChange of(Object owner, String key, DataEntry<?> value, int flag) {
        CompoundTag tag = new CompoundTag();
        if (value != null) {
            value.writeToNBT(tag);
        }
        return owner instanceof Entity entity ? new DataMapChange(entity.getId(), 0L, key, flag, tag)
            : new DataMapChange(-1, ((BlockEntity) owner).getBlockPos().asLong(), key, flag, tag);
    }

    public void sendToServer() {
        PacketDistributor.sendToServer(new DataMapClientSyncPayload(this));
    }

    public void sendToTracking(Object owner) {
        if (owner instanceof Entity entity) {
            PacketDistributor.sendToPlayersTrackingEntity(entity, new DataMapSyncPayload(this));
        } else if (owner instanceof BlockEntity be && be.getLevel() instanceof ServerLevel level) {
            PacketDistributor.sendToPlayersTrackingChunk(level, new ChunkPos(be.getBlockPos()), new DataMapSyncPayload(this));
        }
    }

    void apply(Level level) {
        Object target;
        if (this.entityId >= 0) {
            target = level.getEntity(this.entityId);
        } else {
            BlockPos blockPos = BlockPos.of(this.pos);
            target = level.isLoaded(blockPos) ? level.getBlockEntity(blockPos) : null;
        }
        DataMap dataMap = DataMap.of(target);
        if (dataMap == null) {
            return;
        }
        DataEntry<?> value = this.entry.isEmpty() ? null : DataEntry.fromNBT(this.entry, this.flag);
        if (value != null || this.entry.isEmpty()) {
            dataMap.applyChange(this.key, value, this.flag);
        }
    }
}
