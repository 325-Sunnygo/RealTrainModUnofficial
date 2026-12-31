package net.neoforged.neoforge.network.handling;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.registration.PayloadRegistrar.PlayPayloadHandler;

/** 向きごとの受信処理 */
public record DirectionalPayloadHandler<T extends CustomPacketPayload>(
        PlayPayloadHandler<T> clientSide, PlayPayloadHandler<T> serverSide) implements PlayPayloadHandler<T> {
    @Override
    public void handle(T payload, IPayloadContext context) {
        (context.player().level().isClientSide() ? clientSide : serverSide).handle(payload, context);
    }
}
