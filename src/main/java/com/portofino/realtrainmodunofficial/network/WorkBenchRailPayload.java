package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.menu.WorkBenchMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 本家 PacketNotice "workbench,モデル,高さ" */
public record WorkBenchRailPayload(String model, float height) implements CustomPacketPayload {
    public static final Type<WorkBenchRailPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "work_bench_rail"));

    public static final StreamCodec<ByteBuf, WorkBenchRailPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8, WorkBenchRailPayload::model,
        ByteBufCodecs.FLOAT, WorkBenchRailPayload::height,
        WorkBenchRailPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(WorkBenchRailPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().containerMenu instanceof WorkBenchMenu menu) {
                menu.setRail(payload.model(), payload.height());
            }
        });
    }
}
