package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 車両などのモデル変更 (C→S) */
public record ChangeEntityModelPayload(int entityId, String modelId, String dataMapValue,
                                       String customName, int color)
        implements CustomPacketPayload {

    public static final Type<ChangeEntityModelPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "change_entity_model")
    );

    public static final StreamCodec<ByteBuf, ChangeEntityModelPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT,
        ChangeEntityModelPayload::entityId,
        ByteBufCodecs.STRING_UTF8,
        ChangeEntityModelPayload::modelId,
        ByteBufCodecs.STRING_UTF8,
        ChangeEntityModelPayload::dataMapValue,
        ByteBufCodecs.STRING_UTF8,
        ChangeEntityModelPayload::customName,
        ByteBufCodecs.INT,
        ChangeEntityModelPayload::color,
        ChangeEntityModelPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(ChangeEntityModelPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player == null || payload.modelId() == null || payload.modelId().isBlank()) {
                return;
            }
            Entity entity = player.level().getEntity(payload.entityId());
            if (entity == null || !jp.ngt.ngtlib.util.PermissionManager.INSTANCE.hasPermission(player, jp.ngt.rtm.RTMCore.CHANGE_MODEL)) {
                return;
            }
            if (entity instanceof jp.ngt.rtm.entity.EntityInstalledObject installed) {
                if (player.distanceToSqr(installed) > 64.0D * 64.0D) {
                    return;
                }
                installed.setModelName(payload.modelId());
                var installedState = installed.getResourceState();
                if (installedState != null) {
                    installedState.color = payload.color();
                    if (payload.customName() != null && !payload.customName().isBlank()) {
                        installedState.setName(payload.customName());
                    }
                    if (payload.dataMapValue() != null && !payload.dataMapValue().isBlank()) {
                        installedState.setArg(payload.dataMapValue(), true);
                    }
                }
                return;
            }
            if (entity instanceof com.portofino.realtrainmodunofficial.entity.CarEntity car) {
                if (player.distanceToSqr(car) > 64.0D * 64.0D) {
                    return;
                }
                car.setModelName(payload.modelId());
                var carState = car.getResourceState();
                carState.color = payload.color();
                if (payload.dataMapValue() != null && !payload.dataMapValue().isBlank()) {
                    carState.setArg(payload.dataMapValue(), true);
                }
                return;
            }
            if (entity instanceof jp.ngt.rtm.entity.vehicle.EntityTrolley trolley) {
                if (player.distanceToSqr(trolley) > 64.0D * 64.0D) {
                    return;
                }
                trolley.setModelName(payload.modelId());
                trolley.getResourceState().color = payload.color();
                if (payload.dataMapValue() != null && !payload.dataMapValue().isBlank()) {
                    trolley.getResourceState().setArg(payload.dataMapValue(), true);
                }
                trolley.updateResourceState();
                return;
            }
            if (!(entity instanceof jp.ngt.rtm.entity.vehicle.EntityVehicleBase<?> vehicle)) {
                return;
            }
            if (player.distanceToSqr(vehicle) > 64.0D * 64.0D) {
                return;
            }

            vehicle.setModelName(payload.modelId());

            jp.ngt.rtm.modelpack.state.ResourceState state = vehicle.getResourceState();
            if (state != null) {
                state.color = payload.color();
                if (payload.customName() != null && !payload.customName().isBlank()) {
                    state.setName(payload.customName());
                }
                if (payload.dataMapValue() != null && !payload.dataMapValue().isBlank()) {
                    state.setArg(payload.dataMapValue(), true);
                }
            }

            vehicle.onModelChanged();
            vehicle.broadcastResourceState();
        });
    }
}
