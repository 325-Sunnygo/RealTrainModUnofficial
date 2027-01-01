package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** 出さずに作るだけ */
@Mixin(ParticleEngine.class)
public interface ParticleEngineAccessor {
    @Invoker("makeParticle")
    <T extends ParticleOptions> Particle rtmu$make(T options, double x, double y, double z, double vx, double vy, double vz);
}
