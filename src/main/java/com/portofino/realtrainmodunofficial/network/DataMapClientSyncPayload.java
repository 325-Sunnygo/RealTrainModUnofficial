package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** DataMap の変更 (クライアント → サーバー)。サーバーが反映して全員へ返す */
public record DataMapClientSyncPayload(DataMapChange change) implements CustomPacketPayload {
    public static final Type<DataMapClientSyncPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "data_map_client_sync"));

    public static final StreamCodec<ByteBuf, DataMapClientSyncPayload> STREAM_CODEC =
        DataMapChange.STREAM_CODEC.map(DataMapClientSyncPayload::new, DataMapClientSyncPayload::change);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(DataMapClientSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> payload.change().apply(context.player().level()));
    }
}
