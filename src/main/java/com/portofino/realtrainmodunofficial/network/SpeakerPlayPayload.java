package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import jp.ngt.rtm.sound.ClientSounds;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** PacketPlaySound : server client */
public record SpeakerPlayPayload(int entityId, double x, double y, double z, String soundId,
                                 float volume, float pitch, float range)
        implements CustomPacketPayload {

    /** entityId の代わり: その座標のブロックから鳴らす / その座標に置く */
    public static final int TILE = -1;
    public static final int POSITION = -2;

    public static final Type<SpeakerPlayPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "speaker_play")
    );

    public static final StreamCodec<ByteBuf, SpeakerPlayPayload> STREAM_CODEC = StreamCodec.of(
        (buf, msg) -> {
            FriendlyByteBuf b = new FriendlyByteBuf(buf);
            b.writeInt(msg.entityId);
            b.writeDouble(msg.x);
            b.writeDouble(msg.y);
            b.writeDouble(msg.z);
            b.writeUtf(msg.soundId, 256);
            b.writeFloat(msg.volume);
            b.writeFloat(msg.pitch);
            b.writeFloat(msg.range);
        },
        buf -> {
            FriendlyByteBuf b = new FriendlyByteBuf(buf);
            return new SpeakerPlayPayload(b.readInt(), b.readDouble(), b.readDouble(), b.readDouble(),
                    b.readUtf(256), b.readFloat(), b.readFloat(), b.readFloat());
        });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(SpeakerPlayPayload payload, IPayloadContext context) {
        context.enqueueWork(() ->
            payload.play(context.player().level()));
    }

    private void play(net.minecraft.world.level.Level level) {
        if (this.entityId == POSITION) {
            ClientSounds.playAt(this.x, this.y, this.z, this.soundId, this.volume, this.pitch);
        } else if (this.entityId == TILE) {
            var tile = level.getBlockEntity(net.minecraft.core.BlockPos.containing(this.x, this.y, this.z));
            if (tile != null) {
                ClientSounds.play(tile, this.soundId, this.volume, this.pitch, this.range);
            }
        } else {
            var entity = level.getEntity(this.entityId);
            if (entity != null) {
                ClientSounds.play(entity, this.soundId, this.volume, this.pitch, this.range);
            }
        }
    }
}
