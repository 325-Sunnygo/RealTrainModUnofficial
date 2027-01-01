package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import jp.ngt.mccompat.forge.Side;
import jp.ngt.mccompat.forge.SimpleNetworkWrapper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 旧 SimpleNetworkWrapper の中身 */
public record LegacyMessagePayload(String channel, int id, byte[] data) implements CustomPacketPayload {
    public static final Type<LegacyMessagePayload> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "legacy_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, LegacyMessagePayload> STREAM_CODEC = StreamCodec.of(
        (buf, payload) -> buf.writeUtf(payload.channel).writeVarInt(payload.id).writeByteArray(payload.data),
        buf -> new LegacyMessagePayload(buf.readUtf(), buf.readVarInt(), buf.readByteArray()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(LegacyMessagePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                SimpleNetworkWrapper.receive(payload, Side.SERVER, player);
            } else {
                SimpleNetworkWrapper.receive(payload, Side.CLIENT, null);
            }
        });
    }
}
