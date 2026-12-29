package jp.apple.appleextended;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** サウンダーの設定 (画面 → サーバー) */
public record SounderPayload(BlockPos pos, String sound, String soundOff, boolean loop, boolean redstoneSwitch)
        implements CustomPacketPayload {
    public static final Type<SounderPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("arse", "sounder"));
    private static final StreamCodec<ByteBuf, String> SOUND = ByteBufCodecs.stringUtf8(SounderBlockEntity.MAX_SOUND_LENGTH);
    public static final StreamCodec<ByteBuf, SounderPayload> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, SounderPayload::pos,
        SOUND, SounderPayload::sound,
        SOUND, SounderPayload::soundOff,
        ByteBufCodecs.BOOL, SounderPayload::loop,
        ByteBufCodecs.BOOL, SounderPayload::redstoneSwitch,
        SounderPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    static void handle(SounderPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (AppleExtended.canEdit(context.player(), payload.pos)
                    && context.player().level().getBlockEntity(payload.pos) instanceof SounderBlockEntity sounder) {
                sounder.configure(payload.sound, payload.soundOff, payload.loop, payload.redstoneSwitch);
            }
        });
    }
}
