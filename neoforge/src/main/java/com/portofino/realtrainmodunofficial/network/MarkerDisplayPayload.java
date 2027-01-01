package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import io.netty.buffer.ByteBuf;
import jp.ngt.rtm.rail.TileEntityMarker;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** マーカーの表示モード (S→C) */
public record MarkerDisplayPayload(BlockPos pos, byte mode) implements CustomPacketPayload {
    public static final Type<MarkerDisplayPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "marker_display"));

    public static final StreamCodec<ByteBuf, MarkerDisplayPayload> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, MarkerDisplayPayload::pos,
        ByteBufCodecs.BYTE, MarkerDisplayPayload::mode,
        MarkerDisplayPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerLevel level, BlockPos pos, byte mode) {
        PacketDistributor.sendToPlayersTrackingChunk(level, new ChunkPos(pos), new MarkerDisplayPayload(pos, mode));
    }

    public static void handleOnClient(MarkerDisplayPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().level().getBlockEntity(payload.pos) instanceof TileEntityMarker marker) {
                marker.setDisplayMode(payload.mode);
            }
        });
    }
}
