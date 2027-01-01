package jp.ngt.mccompat.client;

import com.portofino.realtrainmodunofficial.mixin.ParticleEngineAccessor;
import jp.ngt.mccompat.EnumParticleTypes;
import net.minecraft.client.Minecraft;

import java.util.LinkedHashMap;
import java.util.Map;

/** ParticleFlame.Factory など */
public record ParticleFactory(String name) implements LegacyCallbacks.ParticleMaker {
    private static final String TABLE = """
        Barrier BARRIER,ParticleBlockDust BLOCK_DUST,ParticleBreaking ITEM_CRACK,ParticleBreaking$SlimeFactory SLIME,ParticleBreaking$SnowballFactory SNOWBALL,
        ParticleBubble WATER_BUBBLE,ParticleCloud CLOUD,ParticleCrit CRIT,ParticleCrit$MagicFactory CRIT_MAGIC,ParticleCrit$DamageIndicatorFactory DAMAGE_INDICATOR,
        ParticleDigging BLOCK_CRACK,ParticleDragonBreath DRAGON_BREATH,ParticleDrip$LavaFactory DRIP_LAVA,ParticleDrip$WaterFactory DRIP_WATER,
        ParticleEnchantmentTable$EnchantmentTable ENCHANTMENT_TABLE,ParticleEndRod END_ROD,ParticleExplosion EXPLOSION_NORMAL,ParticleExplosionHuge EXPLOSION_HUGE,
        ParticleExplosionLarge EXPLOSION_LARGE,ParticleFallingDust FALLING_DUST,ParticleFirework FIREWORKS_SPARK,ParticleFlame FLAME,ParticleFootStep FOOTSTEP,
        ParticleHeart HEART,ParticleHeart$AngryVillagerFactory VILLAGER_ANGRY,ParticleLava LAVA,ParticleMobAppearance MOB_APPEARANCE,ParticleNote NOTE,ParticlePortal PORTAL,
        ParticleRain WATER_DROP,ParticleRedstone REDSTONE,ParticleSmokeLarge SMOKE_LARGE,ParticleSmokeNormal SMOKE_NORMAL,ParticleSnowShovel SNOW_SHOVEL,
        ParticleSpell SPELL,ParticleSpell$AmbientMobFactory SPELL_MOB_AMBIENT,ParticleSpell$InstantFactory SPELL_INSTANT,ParticleSpell$MobFactory SPELL_MOB,
        ParticleSpell$WitchFactory SPELL_WITCH,ParticleSpit SPIT,ParticleSplash WATER_SPLASH,ParticleSuspend SUSPENDED,ParticleSuspendedTown TOWN_AURA,
        ParticleSuspendedTown$HappyVillagerFactory VILLAGER_HAPPY,ParticleSweepAttack SWEEP_ATTACK,ParticleTotem TOTEM,ParticleWaterWake WATER_WAKE""";

    public static Map<String, String> types() {
        Map<String, String> types = new LinkedHashMap<>();
        for (String each : TABLE.split(",\\s*")) {
            String[] part = each.split(" ");
            types.put(part[0].contains("$") ? part[0] : part[0] + "$Factory", part[1]);
        }
        return types;
    }

    @Override
    public Object func_178902_a(int id, Object world, double x, double y, double z, double vx, double vy, double vz, int... data) {
        EnumParticleTypes type = EnumParticleTypes.valueOf(this.name);
        boolean still = type.colored();
        return ((ParticleEngineAccessor) Minecraft.getInstance().particleEngine).rtmu$make(type.with(vx, vy, vz, data), x, y, z, still ? 0.0D : vx, still ? 0.0D : vy, still ? 0.0D : vz);
    }
}
