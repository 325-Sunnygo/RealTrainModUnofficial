package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import jp.ngt.rtm.rail.TileEntityMarker;
import jp.ngt.rtm.rail.util.RailPosition;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** マーカーの曲線の変更 (C→S) */
public record MarkerAnchorPayload(BlockPos markerPos, CompoundTag railPositionTag) implements CustomPacketPayload {

    public static final Type<MarkerAnchorPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "marker_anchor"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MarkerAnchorPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            MarkerAnchorPayload::markerPos,
            net.minecraft.network.codec.ByteBufCodecs.COMPOUND_TAG,
            MarkerAnchorPayload::railPositionTag,
            MarkerAnchorPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** 組のマーカーを全部送る */
    public static void send(TileEntityMarker core) {
        for (RailPosition rp : core.getAllRP()) {
            CompoundTag tag = rp.writeToNBT();
            tag.putInt("MarkerState", core.getMarkerState());
            PacketDistributor.sendToServer(new MarkerAnchorPayload(new BlockPos(rp.blockX, rp.blockY, rp.blockZ), tag));
        }
    }

    public static void handleOnServer(MarkerAnchorPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (player.distanceToSqr(payload.markerPos().getX(), payload.markerPos().getY(), payload.markerPos().getZ()) > 256.0D * 256.0D) {
                return;
            }
            if (!(player.level().getBlockEntity(payload.markerPos()) instanceof TileEntityMarker marker)) {
                return;
            }
            RailPosition rp = RailPosition.readFromNBT(payload.railPositionTag());
            if (rp == null) {
                return;
            }
            if(rp.blockX!=payload.markerPos().getX()||rp.blockY!=payload.markerPos().getY()||rp.blockZ!=payload.markerPos().getZ())return;
            if(payload.railPositionTag().contains("MarkerState"))marker.setMarkerState(payload.railPositionTag().getInt("MarkerState")&63);
            marker.setMarkerRP(rp);
            marker.setChanged();
            TileEntityMarker core = marker.getCoreMarker();
            if (core == null) {
                core = marker;
            }
            core.updateRailMap();
            core.setChanged();
            player.level().sendBlockUpdated(payload.markerPos(),
                    player.level().getBlockState(payload.markerPos()),
                    player.level().getBlockState(payload.markerPos()), 3);
            if (core != marker) {
                player.level().sendBlockUpdated(core.getBlockPos(),
                        player.level().getBlockState(core.getBlockPos()),
                        player.level().getBlockState(core.getBlockPos()), 3);
            }
        });
    }
}
