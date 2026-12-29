package com.portofino.realtrainmodunofficial.mixin;

import com.portofino.realtrainmodunofficial.fabric.SpawnDataPayload;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 出現パケットの直後に追加データを送る。 */
@Mixin(ServerEntity.class)
public abstract class ServerEntityMixin {
    @Shadow
    @Final
    private Entity entity;

    @Inject(method = "sendPairingData", at = @At(value = "INVOKE", ordinal = 0, shift = At.Shift.AFTER,
            target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"))
    private void rtmu$spawnData(ServerPlayer player, Consumer<Packet<ClientGamePacketListener>> packets, CallbackInfo ci) {
        if (this.entity instanceof IEntityWithComplexSpawn complex) {
            @SuppressWarnings("unchecked")
            Packet<ClientGamePacketListener> packet = (Packet<ClientGamePacketListener>) (Packet<?>)
                    ServerPlayNetworking.createS2CPacket(SpawnDataPayload.of(this.entity, complex));
            packets.accept(packet);
        }
    }
}
