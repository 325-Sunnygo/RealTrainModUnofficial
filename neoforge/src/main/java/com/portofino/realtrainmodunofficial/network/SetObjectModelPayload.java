package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 置いた物のモデル変更 (C→S) */
public record SetObjectModelPayload(BlockPos pos, String definitionId, String dataMap, int color) implements CustomPacketPayload {
    /** 色は変えない */
    private static final int KEEP_COLOR = -1;

    public SetObjectModelPayload(BlockPos pos, String definitionId) {
        this(pos, definitionId, "", KEEP_COLOR);
    }

    public static final Type<SetObjectModelPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "set_object_model"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetObjectModelPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBlockPos(p.pos());
                buf.writeUtf(p.definitionId(), 256);
                buf.writeUtf(p.dataMap());
                buf.writeInt(p.color());
            },
            buf -> new SetObjectModelPayload(buf.readBlockPos(), buf.readUtf(256), buf.readUtf(), buf.readInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(SetObjectModelPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!player.level().isLoaded(payload.pos())
                    || player.distanceToSqr(payload.pos().getCenter()) > 64.0D) {
                return;
            }
            if (!(player.level().getBlockEntity(payload.pos()) instanceof InstalledObjectBlockEntity be)
                    || !jp.ngt.ngtlib.util.PermissionManager.INSTANCE.hasPermission(player, jp.ngt.rtm.RTMCore.CHANGE_MODEL)) {
                return;
            }
            InstalledObjectDefinition definition = InstalledObjectRegistry.getById(payload.definitionId());
            if (definition == null || definition.getCategory() != be.getCategory()) {
                return;
            }
            be.setDefinition(definition.getId(), be.getCategory(), be.getYaw());
            if (!payload.dataMap().isBlank()) {
                com.portofino.realtrainmodunofficial.item.InstalledObjectItem.applyDataMap(payload.dataMap(), be);
            }
            if (payload.color() != KEEP_COLOR) {
                be.setWireColor(payload.color());
            }
            be.setChanged();
            player.level().sendBlockUpdated(payload.pos(), be.getBlockState(), be.getBlockState(), 3);
        });
    }
}
