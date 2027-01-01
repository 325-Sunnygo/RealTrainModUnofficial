package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 見せている Entity */
@Mixin(ServerEntity.class)
public interface ServerEntityAccessor {
    @Accessor("entity")
    Entity rtmu$entity();

    @Accessor("updateInterval")
    int rtmu$interval();

    @Accessor("tickCount")
    int rtmu$ticks();
}
