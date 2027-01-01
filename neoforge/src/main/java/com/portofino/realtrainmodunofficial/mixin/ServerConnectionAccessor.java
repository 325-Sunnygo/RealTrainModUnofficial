package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.network.Connection;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** プレイヤーの通信路 */
@Mixin(ServerCommonPacketListenerImpl.class)
public interface ServerConnectionAccessor {
    @Accessor("connection")
    Connection rtmu$connection();
}
