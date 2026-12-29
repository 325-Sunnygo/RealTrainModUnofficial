package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RTMUConfig;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import io.netty.buffer.ByteBuf;
import jp.ngt.rtm.RTMConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 本家 PacketNotice のうち、コマンドがクライアントへ送る物 */
public record ClientNoticePayload(String notice, String value) implements CustomPacketPayload {
    public static final String USE_1122_MARKER = "use1122marker";
    public static final String FLY_SPEED = "flySpeed";

    public static final Type<ClientNoticePayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "client_notice"));

    public static final StreamCodec<ByteBuf, ClientNoticePayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8, ClientNoticePayload::notice,
        ByteBufCodecs.STRING_UTF8, ClientNoticePayload::value,
        ClientNoticePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(ClientNoticePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> payload.apply(context.player()));
    }

    private void apply(Player player) {
        switch (this.notice) {
            case USE_1122_MARKER -> {
                boolean use = "flip".equals(this.value) ? !RTMConfig.use1122Marker : Boolean.parseBoolean(this.value);
                RTMUConfig.set("use1122Marker", use);
                player.displayClientMessage(Component.literal("Config: use1122marker = " + use), false);
            }
            case FLY_SPEED -> {
                player.getAbilities().setFlyingSpeed(Float.parseFloat(this.value) / 20.0F);
                player.displayClientMessage(Component.literal("FlySpeed set " + this.value), false);
            }
            default -> {
            }
        }
    }
}
