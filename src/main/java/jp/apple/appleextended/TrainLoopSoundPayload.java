package jp.apple.appleextended;

import com.portofino.realtrainmodunofficial.ClientHooks;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 車両に付いた音の変更 (サーバー → 画面)。"none" は停止。 */
public record TrainLoopSoundPayload(int trainId, String sound, boolean loop) implements CustomPacketPayload {
    public static final Type<TrainLoopSoundPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("arse", "train_sound"));
    public static final StreamCodec<ByteBuf, TrainLoopSoundPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, TrainLoopSoundPayload::trainId,
        ByteBufCodecs.STRING_UTF8, TrainLoopSoundPayload::sound,
        ByteBufCodecs.BOOL, TrainLoopSoundPayload::loop,
        TrainLoopSoundPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    static void handle(TrainLoopSoundPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientHooks.playAttachedTrainSound(
            context.player().level().getEntity(payload.trainId), payload.sound, payload.loop));
    }
}
