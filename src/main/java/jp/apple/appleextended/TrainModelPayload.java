package jp.apple.appleextended;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 車両の置物の設定 (画面 → サーバー) */
public record TrainModelPayload(BlockPos pos, String model, TrainModelBlockEntity.Placement placement)
        implements CustomPacketPayload {
    public static final Type<TrainModelPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("appleextended", "train_model"));
    public static final StreamCodec<FriendlyByteBuf, TrainModelPayload> STREAM_CODEC = StreamCodec.of(
        (buffer, payload) -> {
            TrainModelBlockEntity.Placement p = payload.placement;
            buffer.writeBlockPos(payload.pos).writeUtf(payload.model, 256);
            for (float value : new float[]{p.x(), p.y(), p.z(), p.pitch(), p.yaw(), p.roll(), p.scale()}) {
                buffer.writeFloat(value);
            }
        },
        buffer -> new TrainModelPayload(buffer.readBlockPos(), buffer.readUtf(256), new TrainModelBlockEntity.Placement(
            buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
            buffer.readFloat(), buffer.readFloat())));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    static void handle(TrainModelPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (payload.placement.isValid() && AppleExtended.canEdit(context.player(), payload.pos)
                    && context.player().level().getBlockEntity(payload.pos) instanceof TrainModelBlockEntity block) {
                block.configure(payload.model, payload.placement);
            }
        });
    }
}
