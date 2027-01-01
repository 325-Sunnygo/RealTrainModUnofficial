package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 戦闘記録の持ち主 */
@Mixin(CombatTracker.class)
public interface CombatTrackerAccessor {
    @Accessor("mob")
    LivingEntity rtmu$mob();
}
