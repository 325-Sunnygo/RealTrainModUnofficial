package com.portofino.realtrainmodunofficial.mixin;

import jp.ngt.mccompat.DataWatcher;
import jp.ngt.mccompat.world.WorldListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 見え始めた人へ DataWatcher の値を送る。増減を WorldListener へ知らせる */
@Mixin(Entity.class)
public abstract class EntityNewsMixin {
    @Inject(method = "startSeenByPlayer", at = @At("HEAD"))
    private void rtmu$sendWatcher(ServerPlayer player, CallbackInfo info) {
        DataWatcher.sendAdded((Entity) (Object) this, player);
    }

    @Inject(method = "setRemoved", at = @At("HEAD"))
    private void rtmu$removed(Entity.RemovalReason reason, CallbackInfo info) {
        Entity entity = (Entity) (Object) this;
        WorldListener.tell(entity.level(), each -> each.func_72709_b(entity));
    }

    @Inject(method = "setLevelCallback", at = @At("HEAD"))
    private void rtmu$added(EntityInLevelCallback callback, CallbackInfo info) {
        Entity entity = (Entity) (Object) this;
        if (callback != EntityInLevelCallback.NULL) WorldListener.tell(entity.level(), each -> each.func_72703_a(entity));
    }
}
