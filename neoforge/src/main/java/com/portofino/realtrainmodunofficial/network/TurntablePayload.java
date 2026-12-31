package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import io.netty.buffer.ByteBuf;
import jp.ngt.rtm.rail.TileEntityTurnTableCore;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 転車台の角度 (S→C) */
public record TurntablePayload(BlockPos pos, float rotation) implements CustomPacketPayload {
    public static final Type<TurntablePayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "turntable"));

    public static final StreamCodec<ByteBuf, TurntablePayload> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, TurntablePayload::pos,
        ByteBufCodecs.FLOAT, TurntablePayload::rotation,
        TurntablePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(TurntablePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().level().getBlockEntity(payload.pos) instanceof TileEntityTurnTableCore core) {
                core.setRotation(payload.rotation);
            }
        });
    }
}
