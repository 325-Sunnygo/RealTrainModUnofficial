package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 車両・貨物・NPC の色・名前・DataMap の全体。差分は DataMapSyncPayload が送る。 */
public record VehicleStatePayload(int entityId, CompoundTag state) implements CustomPacketPayload {
    public static final Type<VehicleStatePayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "vehicle_state"));

    public static final StreamCodec<RegistryFriendlyByteBuf, VehicleStatePayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, VehicleStatePayload::entityId,
        ByteBufCodecs.COMPOUND_TAG, VehicleStatePayload::state,
        VehicleStatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(VehicleStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level == null) {
                return;
            }
            net.minecraft.world.entity.Entity entity = minecraft.level.getEntity(payload.entityId());
            jp.ngt.rtm.modelpack.state.ResourceState state = jp.ngt.rtm.modelpack.state.DataMap.stateOf(entity);
            if (state != null) {
                state.readFromNBT(payload.state());
            }
        });
    }
}
