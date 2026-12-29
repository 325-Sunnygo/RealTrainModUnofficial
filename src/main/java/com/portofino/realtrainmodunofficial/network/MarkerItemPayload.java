package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.item.MarkerItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 本家 PacketMarkerItemSettings */
public record MarkerItemPayload(int slot, int height) implements CustomPacketPayload {
    public static final Type<MarkerItemPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "marker_item"));

    public static final StreamCodec<ByteBuf, MarkerItemPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, MarkerItemPayload::slot,
        ByteBufCodecs.VAR_INT, MarkerItemPayload::height,
        MarkerItemPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(MarkerItemPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ItemStack stack = context.player().getInventory().getSelected();
            if (context.player().getInventory().selected == payload.slot() && stack.getItem() instanceof MarkerItem) {
                MarkerItem.setMarkerHeight(stack, payload.height());
            }
        });
    }
}
