package com.portofino.realtrainmodunofficial.world;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.common.world.chunk.TicketController;

/** RTM chunk (TrainState State_ChunkLoader) */
public final class TrainChunkLoader {

    public static final TicketController CONTROLLER = new TicketController(
            ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "train_chunk_loader"),
            (level, ticketHelper) -> {
                // world : entity train tick …
                ticketHelper.getEntityTickets().keySet().forEach(ticketHelper::removeAllTickets);
            });

    /** radius (1 = 3×3 chunk) */
    private static final int RADIUS = 1;

    private TrainChunkLoader() {
    }

    /** train currentposition update */
    public static long update(Entity train, boolean enabled, long lastChunk) {
        if (!(train.level() instanceof ServerLevel level)) {
            return lastChunk;
        }
        long current = ChunkPos.asLong(train.blockPosition());
        if (!enabled) {
            if (lastChunk != Long.MIN_VALUE) {
                setTickets(level, train, lastChunk, false);
            }
            return Long.MIN_VALUE;
        }
        if (current == lastChunk) {
            return lastChunk;
        }
        if (lastChunk != Long.MIN_VALUE) {
            setTickets(level, train, lastChunk, false);
        }
        setTickets(level, train, current, true);
        return current;
    }

    /** train call */
    public static void release(Entity train, long lastChunk) {
        if (lastChunk != Long.MIN_VALUE && train.level() instanceof ServerLevel level) {
            setTickets(level, train, lastChunk, false);
        }
    }

    private static void setTickets(ServerLevel level, Entity train, long chunkLong, boolean add) {
        int cx = ChunkPos.getX(chunkLong);
        int cz = ChunkPos.getZ(chunkLong);
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                CONTROLLER.forceChunk(level, train, cx + dx, cz + dz, add, true);
            }
        }
    }
}
