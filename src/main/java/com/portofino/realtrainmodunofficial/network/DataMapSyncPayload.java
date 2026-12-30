package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** DataMap の変更 (サーバー → 見ているクライアント) */
public record DataMapSyncPayload(DataMapChange change) implements CustomPacketPayload {
    public static final Type<DataMapSyncPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "data_map_sync"));

    public static final StreamCodec<ByteBuf, DataMapSyncPayload> STREAM_CODEC =
        DataMapChange.STREAM_CODEC.map(DataMapSyncPayload::new, DataMapSyncPayload::change);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(DataMapSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> payload.change().apply(context.player().level()));
    }
}
