package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import io.netty.buffer.ByteBuf;
import jp.ngt.rtm.entity.EntityInstalledObject;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.Map;

/** レール上の設置物の DataForm。サーバーで反映し、見えている全員に同じ内容を配る。 */
public record SetEntityDataMapPayload(int entityId, Map<String, String> values) implements CustomPacketPayload {
    private static final int MAX_FIELDS = 256;

    public static final Type<SetEntityDataMapPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "set_entity_data_map"));

    public static final StreamCodec<ByteBuf, SetEntityDataMapPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, SetEntityDataMapPayload::entityId,
        ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.STRING_UTF8, MAX_FIELDS),
        SetEntityDataMapPayload::values,
        SetEntityDataMapPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(SetEntityDataMapPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().level().getEntity(payload.entityId()) instanceof EntityInstalledObject entity
                    && context.player().canInteractWithEntity(entity, 4.0D)) {
                apply(entity, payload.values());
                PacketDistributor.sendToPlayersTrackingEntity(entity, payload);
            }
        });
    }

    public static void handleOnClient(SetEntityDataMapPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().level().getEntity(payload.entityId()) instanceof EntityInstalledObject entity) {
                apply(entity, payload.values());
            }
        });
    }

    private static void apply(EntityInstalledObject entity, Map<String, String> values) {
        entity.getModelSet();
        values.forEach(entity.getResourceState().getDataMap()::setValueText);
    }
}
