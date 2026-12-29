package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.menu.RailItemMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 本家 PacketRailItemSettings */
public record RailItemPayload(float height, boolean noBallast) implements CustomPacketPayload {
    public static final Type<RailItemPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "rail_item"));

    public static final StreamCodec<ByteBuf, RailItemPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.FLOAT, RailItemPayload::height,
        ByteBufCodecs.BOOL, RailItemPayload::noBallast,
        RailItemPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(RailItemPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().containerMenu instanceof RailItemMenu menu && menu.stillValid(context.player())) {
                menu.apply(payload.height(), payload.noBallast());
            }
        });
    }
}
