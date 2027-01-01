package jp.ngt.ngtlib.renderer;

import jp.ngt.mccompat.EnumParticleTypes;
import jp.ngt.ngtlib.block.BlockUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.Level;

/** 粒子 (1.12.2) */
public final class NGTParticle {
    public static final NGTParticle INSTANCE = new NGTParticle();
    /** 1.12.2 の番号順 */
    private static final String[] IDS = ("EXPLOSION_NORMAL EXPLOSION_LARGE EXPLOSION_HUGE FIREWORKS_SPARK WATER_BUBBLE WATER_SPLASH WATER_WAKE SUSPENDED "
        + "SUSPENDED_DEPTH CRIT CRIT_MAGIC SMOKE_NORMAL SMOKE_LARGE SPELL SPELL_INSTANT SPELL_MOB SPELL_MOB_AMBIENT SPELL_WITCH DRIP_WATER DRIP_LAVA "
        + "VILLAGER_ANGRY VILLAGER_HAPPY TOWN_AURA NOTE PORTAL ENCHANTMENT_TABLE FLAME LAVA FOOTSTEP CLOUD REDSTONE SNOWBALL SNOW_SHOVEL SLIME HEART "
        + "BARRIER ITEM_CRACK BLOCK_CRACK BLOCK_DUST WATER_DROP ITEM_TAKE MOB_APPEARANCE DRAGON_BREATH END_ROD DAMAGE_INDICATOR SWEEP_ATTACK "
        + "FALLING_DUST TOTEM SPIT").split(" ");

    private NGTParticle() {
    }

    /** 無い名前は煙 */
    public static EnumParticleTypes getParticle(String name) {
        EnumParticleTypes type = EnumParticleTypes.func_186831_a(name);
        return type == null ? EnumParticleTypes.SMOKE_NORMAL : type;
    }

    /** 100 は火花 */
    public void spawnParticle(Object world, int particleID, boolean ignoreRange, double x, double y, double z,
                              double xSpeed, double ySpeed, double zSpeed, int... parameters) {
        Level level = BlockUtil.toLevel(world);
        ParticleOptions particle = particleID == jp.ngt.rtm.RTMParticle.PARTICLE_SPARK ? net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK
            : particleID >= 0 && particleID < IDS.length ? EnumParticleTypes.valueOf(IDS[particleID]).particle : null;
        if (level != null && level.isClientSide() && particle != null) {
            level.addParticle(particle, ignoreRange, x, y, z, xSpeed, ySpeed, zSpeed);
        }
    }
}
