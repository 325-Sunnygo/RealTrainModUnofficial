package com.portofino.realtrainmodunofficial.fabric;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;

/** IEntityWithComplexSpawn の追加データ。 */
public record SpawnDataPayload(int entityId, byte[] data) implements CustomPacketPayload {
    public static final Type<SpawnDataPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "spawn_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SpawnDataPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SpawnDataPayload::entityId,
            ByteBufCodecs.BYTE_ARRAY, SpawnDataPayload::data, SpawnDataPayload::new);

    static void register() {
        PayloadTypeRegistry.playS2C().register(TYPE, CODEC);
    }

    public static SpawnDataPayload of(Entity entity, IEntityWithComplexSpawn complex) {
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), entity.registryAccess());
        try {
            complex.writeSpawnData(buffer);
            byte[] data = new byte[buffer.readableBytes()];
            buffer.readBytes(data);
            return new SpawnDataPayload(entity.getId(), data);
        } finally {
            buffer.release();
        }
    }

    void apply(Entity entity) {
        if (entity instanceof IEntityWithComplexSpawn complex) {
            var buffer = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data), entity.registryAccess());
            try {
                complex.readSpawnData(buffer);
            } finally {
                buffer.release();
            }
        }
    }

    @Override
    public Type<SpawnDataPayload> type() {
        return TYPE;
    }
}
