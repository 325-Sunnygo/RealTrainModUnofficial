package jp.ngt.mccompat;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

import java.util.Map;

/** 旧 EnumParticleTypes */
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

    /** 無い名前は null */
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

    /** 名前と後ろに付いた番号 (blockcrack_1_0)。無い名前は null */
    public static Named named(String name) {
        if (name == null) {
            return null;
        }
        String[] part = name.split("_");
        EnumParticleTypes type = func_186831_a(part[0]);
        if (type == null) {
            return null;
        }
        int[] data = java.util.Arrays.stream(part).skip(1).mapToInt(Integer::parseInt).toArray();
        return new Named(type, type.func_179345_d() == 1 && data.length > 1 ? new int[]{data[0] | data[1] << 12} : data);
    }

    public record Named(EnumParticleTypes type, int[] data) {
    }

    public static ParticleOptions particleByLegacyName(String name) {
        Named found = named(name);
        return found == null ? ParticleTypes.SMOKE : found.type.with(0.0D, 0.0D, 0.0D, found.data);
    }

    /** 速さの 3 つが色になる物 */
    public boolean colored() {
        return this == REDSTONE || this == SPELL_MOB || this == SPELL_MOB_AMBIENT;
    }

    /** 番号か色を付ける */
    public ParticleOptions with(double red, double green, double blue, int... data) {
        if (this == REDSTONE) {
            return new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(red == 0.0D ? 1.0F : (float) red, (float) green, (float) blue), 1.0F);
        }
        if (this.colored()) {
            return net.minecraft.core.particles.ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT,
                net.minecraft.util.FastColor.ARGB32.colorFromFloat(this == SPELL_MOB ? 1.0F : 0.15F, (float) red, (float) green, (float) blue));
        }
        if (data == null || data.length == 0) {
            return this.particle;
        }
        if (this == ITEM_CRACK) {
            net.minecraft.world.item.ItemStack stack = LegacyItemForms.stack(net.minecraft.world.item.Item.byId(data[0]), 1, data.length > 1 ? data[1] : 0);
            return stack.isEmpty() ? this.particle : new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, stack);
        }
        return this.particle instanceof net.minecraft.core.particles.BlockParticleOption block
            ? new net.minecraft.core.particles.BlockParticleOption(block.getType(), jp.ngt.mccompat.init.Blocks.stateFor(LegacyBlockIds.block(data[0] & 4095), data[0] >> 12 & 15))
            : this.particle;
    }

    /** spawnParticle */
    public static void spawn(net.minecraft.world.level.Level world, EnumParticleTypes type, boolean far, double x, double y, double z, double vx, double vy, double vz, int... data) {
        if (type != null && type.colored()) {
            world.addParticle(type.with(vx, vy, vz, data), far, x, y, z, 0.0D, 0.0D, 0.0D);
        } else if (type != null) {
            world.addParticle(type.with(vx, vy, vz, data), far, x, y, z, vx, vy, vz);
        }
    }

    /** spawnParticle: 見ている人へ */
    public static void send(net.minecraft.server.level.ServerLevel world, EnumParticleTypes type, double x, double y, double z, int count, double dx, double dy, double dz, double speed, int... data) {
        double scale = count == 0 ? speed : 0.0D;
        world.sendParticles(type.with(dx * scale, dy * scale, dz * scale, data), x, y, z, count, dx, dy, dz, speed);
    }

    /** getParticleID */
    public int func_179348_c() {
        return this.ordinal();
    }

    public static EnumParticleTypes func_179342_a(int id) {
        return id < 0 || id >= values().length ? null : values()[id];
    }

    public static java.util.Set<String> func_186832_a() {
        return BY_LEGACY.keySet();
    }

    /** getArgumentCount: ブロック・アイテムの番号が要る物 */
    public int func_179345_d() {
        return this == ITEM_CRACK ? 2 : this == BLOCK_CRACK || this == BLOCK_DUST || this == FALLING_DUST ? 1 : 0;
    }

    /** getShouldIgnoreRange */
    public boolean func_179344_e() {
        return this == EXPLOSION_NORMAL || this == EXPLOSION_LARGE || this == EXPLOSION_HUGE || this == MOB_APPEARANCE || this == DRAGON_BREATH;
    }
}
