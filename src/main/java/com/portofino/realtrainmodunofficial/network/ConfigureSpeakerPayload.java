package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** GuiSpeaker で選んだ音をサーバーへ送る */
public record ConfigureSpeakerPayload(BlockPos pos, int index, String sound) implements CustomPacketPayload {
    public static final Type<ConfigureSpeakerPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "configure_speaker"));

    public static final StreamCodec<ByteBuf, ConfigureSpeakerPayload> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, ConfigureSpeakerPayload::pos,
        ByteBufCodecs.INT, ConfigureSpeakerPayload::index,
        ByteBufCodecs.STRING_UTF8, ConfigureSpeakerPayload::sound,
        ConfigureSpeakerPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(ConfigureSpeakerPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            var player = context.player();
            if (payload.index() >= 1 && payload.index() <= 64
                    && player.level().isLoaded(payload.pos())
                    && player.distanceToSqr(payload.pos().getCenter()) <= 4096.0D
                    && player.level().getBlockEntity(payload.pos()) instanceof InstalledObjectBlockEntity speaker
                    && speaker.isSpeaker()) {
                speaker.setSpeakerSound(payload.index(), payload.sound());
            }
        });
    }
}
