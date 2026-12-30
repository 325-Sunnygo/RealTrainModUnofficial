package jp.ngt.mccompat;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

import java.util.Map;

/** 1.7.10 net.minecraft.util.EnumParticleTypes compatibility */
public enum EnumParticleTypes {
    EXPLOSION_NORMAL(ParticleTypes.POOF, "explode"),
    EXPLOSION_LARGE(ParticleTypes.EXPLOSION, "largeexplode"),
    EXPLOSION_HUGE(ParticleTypes.EXPLOSION_EMITTER, "hugeexplosion"),
    SMOKE_NORMAL(ParticleTypes.SMOKE, "smoke"),
    SMOKE_LARGE(ParticleTypes.LARGE_SMOKE, "largesmoke"),
    CLOUD(ParticleTypes.CLOUD, "cloud"),
    FLAME(ParticleTypes.FLAME, "flame"),
    LAVA(ParticleTypes.LAVA, "lava"),
    CRIT(ParticleTypes.CRIT, "crit"),
    SPLASH(ParticleTypes.SPLASH, "splash"),
    WATER_BUBBLE(ParticleTypes.BUBBLE, "bubble"),
    WATER_DROP(ParticleTypes.RAIN, "droplet"),
    DRIP_WATER(ParticleTypes.DRIPPING_WATER, "dripWater"),
    SUSPENDED(ParticleTypes.UNDERWATER, "suspended"),
    SNOWBALL(ParticleTypes.ITEM_SNOWBALL, "snowballpoof"),
    FIREWORKS_SPARK(ParticleTypes.FIREWORK, "fireworksSpark"),
    WATER_SPLASH(ParticleTypes.SPLASH, "splash"),
    WATER_WAKE(ParticleTypes.FISHING, "wake"),
    SUSPENDED_DEPTH(ParticleTypes.UNDERWATER, "depthsuspend"),
    CRIT_MAGIC(ParticleTypes.ENCHANTED_HIT, "magicCrit"),
    SPELL(ParticleTypes.EFFECT, "spell"),
    SPELL_INSTANT(ParticleTypes.INSTANT_EFFECT, "instantSpell"),
    SPELL_MOB(net.minecraft.core.particles.ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT,-1), "mobSpell"),
    SPELL_MOB_AMBIENT(net.minecraft.core.particles.ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT,0x26FFFFFF), "mobSpellAmbient"),
    SPELL_WITCH(ParticleTypes.WITCH, "witchMagic"),
    DRIP_LAVA(ParticleTypes.DRIPPING_LAVA, "dripLava"),
    VILLAGER_ANGRY(ParticleTypes.ANGRY_VILLAGER, "angryVillager"),
    VILLAGER_HAPPY(ParticleTypes.HAPPY_VILLAGER, "happyVillager"),
    TOWN_AURA(ParticleTypes.MYCELIUM, "townaura"),
    NOTE(ParticleTypes.NOTE, "note"),
    PORTAL(ParticleTypes.PORTAL, "portal"),
    ENCHANTMENT_TABLE(ParticleTypes.ENCHANT, "enchantmenttable"),
    FOOTSTEP(ParticleTypes.POOF, "footstep"),
    REDSTONE(net.minecraft.core.particles.DustParticleOptions.REDSTONE, "reddust"),
    SNOW_SHOVEL(ParticleTypes.POOF, "snowshovel"),
    SLIME(ParticleTypes.ITEM_SLIME, "slime"),
    BARRIER(block(net.minecraft.world.level.block.Blocks.BARRIER,ParticleTypes.BLOCK_MARKER), "barrier"),
    ITEM_CRACK(ParticleTypes.ITEM_SNOWBALL, "iconcrack"),
    BLOCK_CRACK(block(net.minecraft.world.level.block.Blocks.STONE,ParticleTypes.BLOCK), "blockcrack"),
    BLOCK_DUST(block(net.minecraft.world.level.block.Blocks.STONE,ParticleTypes.BLOCK), "blockdust"),
    ITEM_TAKE(ParticleTypes.POOF, "take"),
    MOB_APPEARANCE(ParticleTypes.ELDER_GUARDIAN, "mobappearance"),
    DRAGON_BREATH(ParticleTypes.DRAGON_BREATH, "dragonbreath"),
    END_ROD(ParticleTypes.END_ROD, "endRod"),
    DAMAGE_INDICATOR(ParticleTypes.DAMAGE_INDICATOR, "damageIndicator"),
    SWEEP_ATTACK(ParticleTypes.SWEEP_ATTACK, "sweepAttack"),
    FALLING_DUST(block(net.minecraft.world.level.block.Blocks.SAND,ParticleTypes.FALLING_DUST), "fallingdust"),
    TOTEM(ParticleTypes.TOTEM_OF_UNDYING, "totem"),
    SPIT(ParticleTypes.SPIT, "spit"),
    HEART(ParticleTypes.HEART, "heart");

    public final ParticleOptions particle;
    public final String legacyName;

    EnumParticleTypes(ParticleOptions particle, String legacyName) {
        this.particle = particle;
        this.legacyName = legacyName;
    }

    private static ParticleOptions block(net.minecraft.world.level.block.Block block,
                                         net.minecraft.core.particles.ParticleType<net.minecraft.core.particles.BlockParticleOption> type) {
        return new net.minecraft.core.particles.BlockParticleOption(type, block.defaultBlockState());
    }

    /** getByName。無い名前は本家と同じく null */
    public static EnumParticleTypes func_186831_a(String name) {
        return name == null ? null : BY_LEGACY.get(name.toLowerCase(java.util.Locale.ROOT));
    }

    /** getParticleName */
    public String func_179346_b() {
        return this.legacyName;
    }

    private static final Map<String, EnumParticleTypes> BY_LEGACY;

    static {
        java.util.HashMap<String, EnumParticleTypes> m = new java.util.HashMap<>();
        for (EnumParticleTypes t : values()) {
            m.put(t.legacyName.toLowerCase(java.util.Locale.ROOT), t);
        }
        BY_LEGACY = java.util.Collections.unmodifiableMap(m);
    }

    /** 1.7.10 ("explode" ) from ParticleOptions */
    public static ParticleOptions particleByLegacyName(String name) {
        if (name != null) {
            EnumParticleTypes t = BY_LEGACY.get(name.toLowerCase(java.util.Locale.ROOT));
            if (t != null) {
                return t.particle;
            }
        }
        return ParticleTypes.SMOKE;
    }
}
