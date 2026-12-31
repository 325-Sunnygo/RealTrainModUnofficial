package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import io.netty.buffer.ByteBuf;
import jp.ngt.rtm.entity.ClientMotionBuffer;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 列車の姿勢 (S→C) */
public record TrainMotionPayload(int entityId, double x, double y, double z, float[] angles) implements CustomPacketPayload {
    public static final Type<TrainMotionPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "train_motion"));

    public static final StreamCodec<ByteBuf, TrainMotionPayload> STREAM_CODEC = StreamCodec.of(
        (buffer, payload) -> {
            buffer.writeInt(payload.entityId);
            buffer.writeDouble(payload.x);
            buffer.writeDouble(payload.y);
            buffer.writeDouble(payload.z);
            for (float angle : payload.angles) {
                buffer.writeFloat(angle);
            }
        },
        buffer -> {
            int id = buffer.readInt();
            double x = buffer.readDouble();
            double y = buffer.readDouble();
            double z = buffer.readDouble();
            float[] angles = new float[ClientMotionBuffer.ANGLES];
            for (int i = 0; i < angles.length; i++) {
                angles[i] = buffer.readFloat();
            }
            return new TrainMotionPayload(id, x, y, z, angles);
        });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(TrainMotionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().level().getEntity(payload.entityId) instanceof EntityTrainBase train) {
                train.receiveMotion(payload.x, payload.y, payload.z, payload.angles);
            }
        });
    }
}
