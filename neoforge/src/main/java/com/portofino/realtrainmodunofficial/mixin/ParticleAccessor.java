package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 粒子の色 */
@Mixin(Particle.class)
public interface ParticleAccessor {
    @Accessor("rCol")
    float rtmu$red();

    @Accessor("gCol")
    float rtmu$green();

    @Accessor("bCol")
    float rtmu$blue();

    @Accessor("alpha")
    void rtmu$alpha(float value);
}
