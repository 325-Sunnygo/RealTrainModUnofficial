package com.portofino.realtrainmodunofficial.script.legacy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** 生き物・AI・ダメージ・効果・エンチャント */
@SuppressWarnings("unused")
public final class LegacyMobMembers {
    private LegacyMobMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(DamageSource.class, OfDamage.class, DamageStatics.class);
        registry.add(Entity.class, OfEntity.class, null);
        registry.add(LivingEntity.class, OfLiving.class, null);
        registry.add(Mob.class, OfMob.class, null);
        registry.add(PathfinderMob.class, OfCreature.class, null);
        registry.add(AgeableMob.class, OfAgeable.class, null);
        registry.add(Player.class, OfPlayer.class, PlayerStatics.class);
        registry.add(ServerPlayer.class, OfServerPlayer.class, null);
        registry.add(FoodData.class, OfFood.class, null);
        registry.add(PathNavigation.class, OfNavigator.class, null);
        registry.add(Path.class, OfPath.class, null);
        registry.add(LookControl.class, OfLook.class, null);
        registry.add(MoveControl.class, OfMove.class, null);
        registry.add(JumpControl.class, OfJump.class, null);
        registry.add(GoalSelector.class, OfTasks.class, null);
        registry.add(Goal.class, OfGoal.class, null);
        registry.add(Attributes.class, null, AttributeStatics.class);
        registry.add(Attribute.class, OfAttribute.class, null);
        registry.add(AttributeMap.class, OfAttributeMap.class, null);
        registry.add(AttributeInstance.class, OfAttributeInstance.class, null);
        registry.add(AttributeModifier.class, OfModifier.class, null);
        registry.add(MobEffect.class, OfPotion.class, PotionStatics.class);
        registry.add(MobEffectInstance.class, OfEffect.class, null);
        registry.add(Enchantment.class, OfEnchantment.class, EnchantmentStatics.class);
        registry.add(EnchantmentHelper.class, null, EnchantmentHelperStatics.class);
        registry.add(EntityType.class, null, EntityListStatics.class);
    }

    static RegistryAccess registries() {
        var server = ServerLifecycleHooks.getCurrentServer();
        return server != null ? server.registryAccess() : LegacyClientMembers.registries();
    }

    public static final class DamageStatics {
        static DamageSources sources() {
            var server = ServerLifecycleHooks.getCurrentServer();
            return server != null ? server.overworld().damageSources() : LegacyClientMembers.damageSources();
        }

        /** new DamageSource(名前, 相手, 持ち主) */
        static DamageSource create(Object[] arguments) {
            Object direct = arguments.length > 1 ? LegacyValues.unwrap(arguments[1]) : null;
            Object owner = arguments.length > 2 ? LegacyValues.unwrap(arguments[2]) : direct;
            return new DamageSource(sources().generic().typeHolder(), direct instanceof Entity e ? e : null, owner instanceof Entity e ? e : null);
        }

        public static DamageSource field_76372_a() { return sources().inFire(); }
        public static DamageSource field_180137_b() { return sources().lightningBolt(); }
        public static DamageSource field_76370_b() { return sources().onFire(); }
        public static DamageSource field_76371_c() { return sources().lava(); }
        public static DamageSource field_190095_e() { return sources().hotFloor(); }
        public static DamageSource field_76368_d() { return sources().inWall(); }
        public static DamageSource field_191291_g() { return sources().cramming(); }
        public static DamageSource field_76369_e() { return sources().drown(); }
        public static DamageSource field_76366_f() { return sources().starve(); }
        public static DamageSource field_76367_g() { return sources().cactus(); }
        public static DamageSource field_76379_h() { return sources().fall(); }
        public static DamageSource field_188406_j() { return sources().flyIntoWall(); }
        public static DamageSource field_76380_i() { return sources().fellOutOfWorld(); }
        public static DamageSource field_76377_j() { return sources().generic(); }
        public static DamageSource field_76376_m() { return sources().magic(); }
        public static DamageSource field_82727_n() { return sources().wither(); }
        public static DamageSource field_82728_o() { return sources().anvil(null); }
        public static DamageSource field_82729_p() { return sources().fallingBlock(null); }
        public static DamageSource field_188407_q() { return sources().dragonBreath(); }
        /** causePlayerDamage */
        public static DamageSource func_76365_a(Player player) { return sources().playerAttack(player); }
        public static DamageSource func_76358_a(LivingEntity entity) { return sources().mobAttack(entity); }
        public static DamageSource func_76356_a(Entity thrown, Entity owner) { return sources().thrown(thrown, owner); }
        public static DamageSource func_76353_a(Entity arrow, Entity owner) { return sources().thrown(arrow, owner); }
        public static DamageSource func_76354_b(Entity source, Entity owner) { return sources().indirectMagic(source, owner); }
        public static DamageSource func_92087_a(Entity entity) { return sources().thorns(entity); }
        /** causeExplosionDamage */
        public static DamageSource func_94539_a(Object explosion) { return explosion instanceof net.minecraft.world.level.Explosion e ? sources().explosion(e) : sources().explosion(null, null); }
        public static DamageSource func_188405_b(LivingEntity entity) { return sources().explosion(entity, entity); }
    }

    public static final class OfDamage {
        /** damageType */
        public static String field_76373_n(DamageSource d) { return d.getMsgId(); }
        public static boolean func_76352_a(DamageSource d) { return d.is(DamageTypeTags.IS_PROJECTILE); }
        public static boolean func_94541_c(DamageSource d) { return d.is(DamageTypeTags.IS_EXPLOSION); }
        public static boolean func_76363_c(DamageSource d) { return d.is(DamageTypeTags.BYPASSES_ARMOR); }
        public static boolean func_76357_e(DamageSource d) { return d.is(DamageTypeTags.BYPASSES_INVULNERABILITY); }
        public static boolean func_151517_h(DamageSource d) { return d.is(DamageTypeTags.BYPASSES_RESISTANCE); }
        public static boolean func_76347_k(DamageSource d) { return d.is(DamageTypeTags.IS_FIRE); }
        public static boolean func_82725_o(DamageSource d) { return d.is(DamageTypeTags.WITCH_RESISTANT_TO); }
        // 種類は変えられないので元のまま返す
        public static DamageSource func_76349_b(DamageSource d) { return d; }
        public static DamageSource func_94540_d(DamageSource d) { return d; }
        public static DamageSource func_76348_h(DamageSource d) { return d; }
        public static DamageSource func_76359_i(DamageSource d) { return d; }
        public static DamageSource func_151518_m(DamageSource d) { return d; }
        public static DamageSource func_76361_j(DamageSource d) { return d; }
        public static DamageSource func_76351_m(DamageSource d) { return d; }
        public static DamageSource func_82726_p(DamageSource d) { return d; }
    }

    public static final class OfEntity {
        /** isNonBoss */
        public static boolean func_184222_aU(Entity e) { return e.canChangeDimensions(e.level(), e.level()); }
        public static int func_82145_z(Entity e) { return e.getDimensionChangingDelay(); }
        public static boolean func_174832_aS(Entity e) { return !e.level().getWorldBorder().isWithinBounds(e.getBoundingBox()); }
        /** pushOutOfBlocks */
        public static boolean func_145771_j(Entity e, double x, double y, double z) { return false; }
        /** isLiquidPresentInAABB */
        public static boolean func_174809_b(Entity e, net.minecraft.world.phys.AABB box) { return e.level().noCollision(e, box) && !e.level().containsAnyLiquid(box); }
        public static void func_70081_e(Entity e, int amount) { if (!e.fireImmune()) e.hurt(e.damageSources().inFire(), amount); }
        /** tags */
        public static java.util.Set<String> field_184236_aF(Entity e) { return e.getTags(); }
        public static String field_189513_ar(Entity e) { return e.getStringUUID(); }
        public static boolean func_184219_q(Entity e, Entity passenger) { return e.getPassengers().isEmpty(); }
        public static void func_180426_a(Entity e, double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) { e.lerpTo(x, y, z, yaw, pitch, steps); }
        public static boolean func_174792_t_(Entity e) { return e.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_SENDCOMMANDFEEDBACK); }
        /** replaceItemInInventory */
        public static boolean func_174820_d(Entity e, int slot, ItemStack stack) { return e.getSlot(slot).set(stack == null ? ItemStack.EMPTY : stack); }
        /** getSwimSound 等の音は今の名前へ */
        public static void func_70077_a(Entity e, net.minecraft.world.entity.LightningBolt bolt) { if (e.level() instanceof ServerLevel w) e.thunderHit(w, bolt); }
    }

    public static final class OfLiving {
        /** getEntityAttribute */
        public static AttributeInstance func_110148_a(LivingEntity e, Object attribute) { return e.getAttribute(attribute(attribute)); }
        public static float field_110151_bq(LivingEntity e) { return e.getAbsorptionAmount(); }
        public static void field_110151_bq(LivingEntity e, float v) { e.setAbsorptionAmount(v); }
        public static Map<Holder<MobEffect>, MobEffectInstance> field_70713_bf(LivingEntity e) { return e.getActiveEffectsMap(); }
        /** revengeTarget */
        public static LivingEntity field_70755_b(LivingEntity e) { return e.getLastHurtByMob(); }
        public static void field_70755_b(LivingEntity e, LivingEntity v) { e.setLastHurtByMob(v); }
        public static int field_70756_c(LivingEntity e) { return e.getLastHurtByMobTimestamp(); }
        public static LivingEntity field_110150_bn(LivingEntity e) { return e.getLastHurtMob(); }
        public static int field_142016_bo(LivingEntity e) { return e.getLastHurtMobTimestamp(); }
        public static Player field_70717_bb(LivingEntity e) { return e.getKillCredit() instanceof Player p ? p : null; }
        public static int field_70708_bq(LivingEntity e) { return e.getNoActionTime(); }
        public static void field_70708_bq(LivingEntity e, int v) { e.setNoActionTime(v); }
        /** performHurtAnimation */
        public static void func_70057_ab(LivingEntity e) { e.animateHurt(0.0F); }
        public static void func_70669_a(LivingEntity e, ItemStack stack) { e.onEquippedItemBroken(stack.getItem(), EquipmentSlot.MAINHAND); }
        public static Object func_184596_c(LivingEntity e, MobEffect effect) { return e.removeEffectNoUpdate(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect)); }
        public static void func_70665_d(LivingEntity e, DamageSource source, float amount) { e.hurt(source, amount); }
    }

    public static final class OfMob {
        public static LookControl field_70749_g(Mob e) { return e.getLookControl(); }
        public static MoveControl field_70765_h(Mob e) { return e.getMoveControl(); }
        public static JumpControl field_70767_i(Mob e) { return e.getJumpControl(); }
        public static PathNavigation field_70699_by(Mob e) { return e.getNavigation(); }
        /** tasks, targetTasks */
        public static GoalSelector field_70714_bg(Mob e) { return e.goalSelector; }
        public static GoalSelector field_70715_bh(Mob e) { return e.targetSelector; }
        public static LivingEntity field_70696_bz(Mob e) { return e.getTarget(); }
        public static void field_70696_bz(Mob e, LivingEntity v) { e.setTarget(v); }
        public static boolean field_82172_bs(Mob e) { return e.canPickUpLoot(); }
        public static void field_82172_bs(Mob e, boolean v) { e.setCanPickUpLoot(v); }
        public static boolean field_82179_bU(Mob e) { return e.isPersistenceRequired(); }
        public static void field_82179_bU(Mob e, boolean v) { if (v) e.setPersistenceRequired(); }
        /** getLeashed */
        public static boolean field_110169_bv(Mob e) { return e.isLeashed(); }
        public static boolean func_110167_bD(Mob e) { return e.isLeashed(); }
        public static Entity func_110166_bE(Mob e) { return e.getLeashHolder(); }
        public static void func_110162_b(Mob e, Entity holder, boolean send) { e.setLeashedTo(holder, send); }
        public static boolean func_184652_a(Mob e, Player player) { return e.canBeLeashed(); }
        public static boolean func_70686_a(Mob e, Class<?> type) { return true; }
        public static boolean func_184645_a(Mob e, Player player, InteractionHand hand) { return e.interact(player, hand).consumesAction(); }
        public static boolean func_70601_bi(Mob e) { return e.checkSpawnRules(e.level(), MobSpawnType.NATURAL); }
        public static boolean func_82171_bF(Mob e) { return e.getControllingPassenger() != null; }
        /** onInitialSpawn */
        public static Object func_180482_a(Mob e, Object difficulty, Object data) {
            return e.level() instanceof ServerLevel w ? e.finalizeSpawn(w, w.getCurrentDifficultyAt(e.blockPosition()), MobSpawnType.MOB_SUMMONED, null) : null;
        }
    }

    public static final class OfCreature {
        /** setHomePosAndDistance */
        public static void func_175449_a(PathfinderMob e, BlockPos p, int distance) { e.restrictTo(p, distance); }
        public static void func_110171_b(PathfinderMob e, int x, int y, int z, int distance) { e.restrictTo(new BlockPos(x, y, z), distance); }
        public static BlockPos func_180486_cf(PathfinderMob e) { return e.getRestrictCenter(); }
        public static float func_110174_bM(PathfinderMob e) { return e.getRestrictRadius(); }
        public static boolean func_110175_bO(PathfinderMob e) { return e.hasRestriction(); }
        public static void func_110177_bN(PathfinderMob e) { e.clearRestriction(); }
        public static boolean func_110173_bK(PathfinderMob e) { return e.isWithinRestriction(); }
        public static boolean func_180485_d(PathfinderMob e, BlockPos p) { return e.isWithinRestriction(p); }
    }

    public static final class OfAgeable {
        /** getGrowingAge */
        public static int func_70874_b(AgeableMob e) { return e.getAge(); }
        public static void func_70873_a(AgeableMob e, int age) { e.setAge(age); }
        public static void func_110195_a(AgeableMob e, int seconds) { e.ageUp(seconds); }
        public static void func_175501_a(AgeableMob e, int seconds, boolean forced) { e.ageUp(seconds, forced); }
        public static Object func_90011_a(AgeableMob e, AgeableMob other) { return e.level() instanceof ServerLevel w ? e.getBreedOffspring(w, other) : null; }
    }

    public static final class OfPlayer {
        /** setSpawnPoint */
        public static void func_180473_a(Player e, BlockPos p, boolean forced) { if (e instanceof ServerPlayer player) player.setRespawnPosition(player.level().dimension(), p, 0.0F, forced, false); }
        public static void func_71063_a(Player e, jp.ngt.mccompat.ChunkCoordinates p, boolean forced) { func_180473_a(e, p == null ? null : new BlockPos(p.posX, p.posY, p.posZ), forced); }
        public static boolean func_82245_bX(Player e) { return e instanceof ServerPlayer player && player.isRespawnForced(); }
        public static BlockPos field_71077_c(Player e) { return e instanceof ServerPlayer player ? player.getRespawnPosition() : null; }
        /** openEditSign */
        public static void func_175141_a(Player e, Object sign) { if (sign instanceof net.minecraft.world.level.block.entity.SignBlockEntity tile) e.openTextEdit(tile, true); }
        /** trySleep */
        public static Object func_180469_a(Player e, BlockPos p) { return e.startSleepInBed(p).left().map(Object::toString).orElse("OK"); }
        public static boolean field_175153_bG(Player e) { return e.isReducedDebugInfo(); }
        public static void field_175153_bG(Player e, boolean v) { e.setReducedDebugInfo(v); }
        public static ItemStack field_184831_bT(Player e) { return e.getMainHandItem(); }
    }

    public static final class PlayerStatics {
        public static UUID func_146094_a(com.mojang.authlib.GameProfile profile) { return profile.getId(); }
        public static UUID func_175147_b(String name) { return net.minecraft.core.UUIDUtil.createOfflinePlayerUUID(name); }
        /** getBedSpawnLocation */
        public static BlockPos func_180467_a(Level w, BlockPos p, boolean forced) { return p; }
    }

    public static final class OfServerPlayer {
        /** language */
        public static String field_71148_cg(ServerPlayer e) { return e.clientInformation().language(); }
        public static int field_71139_cq(ServerPlayer e) { return e.containerMenu.containerId; }
        public static boolean field_193109_cv(ServerPlayer e) { return e.hasDisconnected(); }
        public static boolean func_175400_cq(ServerPlayer e) { return e.server.isPvpAllowed(); }
        /** sendAllContents */
        public static void func_71110_a(ServerPlayer e, Object menu, Object items) { e.containerMenu.sendAllDataToRemote(); }
        public static void func_175173_a(ServerPlayer e, Object menu, Object inventory) { e.containerMenu.sendAllDataToRemote(); }
    }

    public static final class OfFood {
        public static int field_75127_a(FoodData f) { return f.getFoodLevel(); }
        public static void field_75127_a(FoodData f, int v) { f.setFoodLevel(v); }
        public static float field_75125_b(FoodData f) { return f.getSaturationLevel(); }
        public static void field_75125_b(FoodData f, float v) { f.setSaturation(v); }
        public static float field_75126_c(FoodData f) { return f.getExhaustionLevel(); }
        public static void field_75126_c(FoodData f, float v) { f.setExhaustion(v); }
        public static int field_75124_e(FoodData f) { return f.getLastFoodLevel(); }
        /** addStats */
        public static void func_151686_a(FoodData f, Object item, ItemStack stack) {
            var food = stack.get(net.minecraft.core.component.DataComponents.FOOD);
            if (food != null) f.eat(food);
        }
    }

    public static final class OfNavigator {
        /** tryMoveToXYZ */
        public static boolean func_75492_a(PathNavigation n, double x, double y, double z, double speed) { return n.moveTo(x, y, z, speed); }
        public static boolean func_75497_a(PathNavigation n, Entity target, double speed) { return n.moveTo(target, speed); }
        public static boolean func_75484_a(PathNavigation n, Path path, double speed) { return n.moveTo(path, speed); }
        public static Path func_75488_a(PathNavigation n, double x, double y, double z) { return n.createPath(x, y, z, 1); }
        public static Path func_179680_a(PathNavigation n, BlockPos p) { return n.createPath(p, 1); }
        public static Path func_75494_a(PathNavigation n, Entity target) { return n.createPath(target, 1); }
        public static Path func_75505_d(PathNavigation n) { return n.getPath(); }
        public static boolean func_75500_f(PathNavigation n) { return n.isDone(); }
        public static void func_75499_g(PathNavigation n) { n.stop(); }
        public static void func_75489_a(PathNavigation n, double speed) { n.setSpeedModifier(speed); }
        public static void func_75501_e(PathNavigation n) { n.tick(); }
        public static boolean func_188555_b(PathNavigation n, BlockPos p) { return n.isStableDestination(p); }
        public static BlockPos field_188564_r(PathNavigation n) { return n.getTargetPos(); }
    }

    public static final class OfPath {
        public static int field_75883_c(Path p) { return p.getNodeCount(); }
        public static int field_75882_b(Path p) { return p.getNextNodeIndex(); }
        public static Vec3 func_186310_f(Path p) { return Vec3.atLowerCornerOf(p.getNextNodePos()); }
        public static Object func_189964_i(Path p) { return p.getTarget(); }
    }

    public static final class OfLook {
        /** setLookPositionWithEntity */
        public static void func_75651_a(LookControl c, Entity target, float yaw, float pitch) { c.setLookAt(target, yaw, pitch); }
        public static void func_75650_a(LookControl c, double x, double y, double z, float yaw, float pitch) { c.setLookAt(x, y, z, yaw, pitch); }
        public static boolean func_180424_b(LookControl c) { return c.isLookingAtTarget(); }
        public static double func_180423_e(LookControl c) { return c.getWantedX(); }
        public static double func_180422_f(LookControl c) { return c.getWantedY(); }
        public static double func_180421_g(LookControl c) { return c.getWantedZ(); }
    }

    public static final class OfMove {
        /** setMoveTo */
        public static void func_75642_a(MoveControl c, double x, double y, double z, double speed) { c.setWantedPosition(x, y, z, speed); }
        public static void func_188488_a(MoveControl c, float forward, float strafe) { c.strafe(forward, strafe); }
        public static boolean func_75640_a(MoveControl c) { return c.hasWanted(); }
        public static double func_75638_b(MoveControl c) { return c.getSpeedModifier(); }
        public static void func_75641_c(MoveControl c) { c.tick(); }
    }

    public static final class OfJump {
        public static void func_75660_a(JumpControl c) { c.jump(); }
    }

    public static final class OfTasks {
        /** addTask */
        public static void func_75776_a(GoalSelector s, int priority, Goal goal) { s.addGoal(priority, goal); }
        public static void func_85156_a(GoalSelector s, Goal goal) { s.removeGoal(goal); }
        public static void func_75774_a(GoalSelector s) { s.tick(); }
        public static Collection<?> field_75782_a(GoalSelector s) { return s.getAvailableGoals(); }
    }

    public static final class OfGoal {
        /** shouldExecute・startExecuting・updateTask・resetTask */
        public static boolean func_75250_a(Goal g) { return g.canUse(); }
        public static void func_75249_e(Goal g) { g.start(); }
        public static void func_75246_d(Goal g) { g.tick(); }
        public static void func_75251_c(Goal g) { g.stop(); }
        /** shouldContinueExecuting */
        public static boolean func_75253_b(Goal g) { return g.canContinueToUse(); }
        public static boolean func_75252_g(Goal g) { return g.isInterruptable(); }
        /** setMutexBits: 1 移動、2 視線、4 跳ぶ */
        public static void func_75248_a(Goal g, int bits) {
            var flags = java.util.EnumSet.noneOf(Goal.Flag.class);
            if ((bits & 1) != 0) flags.add(Goal.Flag.MOVE);
            if ((bits & 2) != 0) flags.add(Goal.Flag.LOOK);
            if ((bits & 4) != 0) flags.add(Goal.Flag.JUMP);
            g.setFlags(flags);
        }
        public static int func_75247_h(Goal g) { return (g.getFlags().contains(Goal.Flag.MOVE) ? 1 : 0) | (g.getFlags().contains(Goal.Flag.LOOK) ? 2 : 0) | (g.getFlags().contains(Goal.Flag.JUMP) ? 4 : 0); }
    }

    private static Holder<Attribute> attribute(Object value) {
        Object raw = LegacyValues.unwrap(value);
        return raw instanceof Attribute attribute ? BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute) : null;
    }

    public static final class AttributeStatics {
        public static Attribute field_111267_a() { return Attributes.MAX_HEALTH.value(); }
        public static Attribute field_111265_b() { return Attributes.FOLLOW_RANGE.value(); }
        public static Attribute field_111266_c() { return Attributes.KNOCKBACK_RESISTANCE.value(); }
        public static Attribute field_111263_d() { return Attributes.MOVEMENT_SPEED.value(); }
        public static Attribute field_193334_e() { return Attributes.FLYING_SPEED.value(); }
        public static Attribute field_111264_e() { return Attributes.ATTACK_DAMAGE.value(); }
        public static Attribute field_188790_f() { return Attributes.ATTACK_SPEED.value(); }
        public static Attribute field_188791_g() { return Attributes.ARMOR.value(); }
        public static Attribute field_189429_h() { return Attributes.ARMOR_TOUGHNESS.value(); }
        public static Attribute field_188792_h() { return Attributes.LUCK.value(); }
    }

    public static final class OfAttribute {
        public static double func_111110_b(Attribute a) { return a.getDefaultValue(); }
        public static double func_111109_a(Attribute a, double v) { return a.sanitizeValue(v); }
        public static String func_111108_a(Attribute a) { return a.getDescriptionId(); }
    }

    public static final class OfAttributeMap {
        public static AttributeInstance func_111151_a(AttributeMap m, Object attribute) { return m.getInstance(attribute(attribute)); }
        public static AttributeInstance func_111150_b(AttributeMap m, Object attribute) { return m.getInstance(attribute(attribute)); }
        public static Collection<AttributeInstance> func_111146_a(AttributeMap m) { return m.getSyncableAttributes(); }
    }

    public static final class OfAttributeInstance {
        /** getBaseValue, getAttributeValue */
        public static double func_111125_b(AttributeInstance a) { return a.getBaseValue(); }
        public static void func_111128_a(AttributeInstance a, double v) { a.setBaseValue(v); }
        public static double func_111126_e(AttributeInstance a) { return a.getValue(); }
        public static Attribute func_111123_a(AttributeInstance a) { return a.getAttribute().value(); }
        public static Collection<AttributeModifier> func_111122_c(AttributeInstance a) { return a.getModifiers(); }
        public static boolean func_180374_a(AttributeInstance a, AttributeModifier m) { return a.hasModifier(m.id()); }
        public static void func_111121_a(AttributeInstance a, AttributeModifier m) { a.addOrReplacePermanentModifier(m); }
        public static void func_111124_b(AttributeInstance a, AttributeModifier m) { a.removeModifier(m); }
        public static void func_142049_d(AttributeInstance a) { a.removeModifiers(); }
    }

    public static final class OfModifier {
        public static String func_111166_b(AttributeModifier m) { return m.id().toString(); }
        public static int func_111169_c(AttributeModifier m) { return m.operation().id(); }
        public static double func_111164_d(AttributeModifier m) { return m.amount(); }
    }

    public static final class OfPotion {
        /** id (1.7.10) */
        public static int field_76415_H(MobEffect p) { return PotionStatics.func_188409_a(p); }
        public static int func_76396_c(MobEffect p) { return PotionStatics.func_188409_a(p); }
        public static boolean func_76398_f(MobEffect p) { return !p.isBeneficial(); }
        public static boolean func_76403_b(MobEffect p) { return p.isInstantenous(); }
        public static boolean func_76400_d(MobEffect p) { return true; }
    }

    public static final class PotionStatics {
        /** getPotionById */
        public static MobEffect func_188412_a(int id) { return id < 1 ? null : BuiltInRegistries.MOB_EFFECT.byId(id - 1); }
        public static int func_188409_a(MobEffect p) { return BuiltInRegistries.MOB_EFFECT.getId(p) + 1; }
        public static MobEffect func_180142_b(String name) { return BuiltInRegistries.MOB_EFFECT.get(ResourceLocation.parse(name)); }
        /** getPotionDurationString */
        public static String func_188410_a(MobEffectInstance effect, float scale) { return time((int) (effect.getDuration() * scale)); }
        public static String func_76389_a(MobEffectInstance effect) { return time(effect.getDuration()); }
        private static String time(int ticks) { int s = ticks / 20; return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60; }
    }

    public static final class OfEffect {
        /** getPotionID */
        public static int func_76456_a(MobEffectInstance e) { return PotionStatics.func_188409_a(e.getEffect().value()); }
        public static MobEffect field_188420_b(MobEffectInstance e) { return e.getEffect().value(); }
        public static int field_76460_b(MobEffectInstance e) { return e.getDuration(); }
        public static int field_76461_c(MobEffectInstance e) { return e.getAmplifier(); }
        public static void func_76452_a(MobEffectInstance e, MobEffectInstance other) { e.update(other); }
        public static boolean func_100011_g(MobEffectInstance e) { return e.isInfiniteDuration(); }
        public static Object func_82719_a(MobEffectInstance e, net.minecraft.nbt.CompoundTag tag) { return e.save() instanceof net.minecraft.nbt.CompoundTag saved ? tag.merge(saved) : tag; }
    }

    /** 1.12.2 までの番号 */
    static final Map<Integer, String> ENCHANTMENTS = new HashMap<>();

    static {
        for (String line : ("0 protection,1 fire_protection,2 feather_falling,3 blast_protection,4 projectile_protection,5 respiration,6 aqua_affinity,7 thorns,"
            + "8 depth_strider,9 frost_walker,10 binding_curse,16 sharpness,17 smite,18 bane_of_arthropods,19 knockback,20 fire_aspect,21 looting,22 sweeping_edge,"
            + "32 efficiency,33 silk_touch,34 unbreaking,35 fortune,48 power,49 punch,50 flame,51 infinity,61 luck_of_the_sea,62 lure,70 mending,71 vanishing_curse").split(",")) {
            String[] part = line.split(" ");
            ENCHANTMENTS.put(Integer.parseInt(part[0]), part[1]);
        }
    }

    /** 番号・キー・名前・本体のどれでも。無ければ null */
    static Holder<Enchantment> enchantment(Object value) {
        Registry<Enchantment> registry = registries().registryOrThrow(Registries.ENCHANTMENT);
        Object raw = LegacyValues.unwrap(value);
        if (raw instanceof Enchantment enchantment) {
            return registry.wrapAsHolder(enchantment);
        }
        ResourceLocation id = raw instanceof ResourceKey<?> key ? key.location()
            : raw instanceof Number number ? ENCHANTMENTS.containsKey(number.intValue()) ? ResourceLocation.withDefaultNamespace(ENCHANTMENTS.get(number.intValue())) : null
            : raw instanceof ResourceLocation location ? location : raw == null ? null : ResourceLocation.tryParse(raw.toString());
        return id == null ? null : registry.getHolder(id).orElse(null);
    }

    static void enchant(ItemStack stack, Object enchantment, int level) {
        Holder<Enchantment> found = enchantment(enchantment);
        if (found != null) {
            stack.enchant(found, level);
        }
    }

    public static final class OfEnchantment {
        /** effectId (1.7.10) */
        public static int field_77352_x(Enchantment e) { return EnchantmentStatics.func_185258_b(e); }
        public static int func_77325_b(Enchantment e) { return e.getMaxLevel(); }
        public static int func_77319_d(Enchantment e) { return e.getMinLevel(); }
        public static String func_77316_c(Enchantment e, int level) { return Enchantment.getFullname(enchantment(e), level).getString(); }
        public static String func_77320_a(Enchantment e) { return "enchantment." + id(e).getNamespace() + "." + id(e).getPath(); }
        public static boolean func_92089_a(Enchantment e, ItemStack stack) { return e.canEnchant(stack); }
        public static boolean func_191560_c(Enchantment e, Object other) { return Enchantment.areCompatible(enchantment(e), enchantment(other)); }
        public static boolean func_185261_e(Enchantment e) { return enchantment(e).is(EnchantmentTags.TREASURE); }
        public static boolean func_190936_d(Enchantment e) { return enchantment(e).is(EnchantmentTags.CURSE); }

        private static ResourceLocation id(Enchantment e) { return registries().registryOrThrow(Registries.ENCHANTMENT).getKey(e); }
    }

    public static final class EnchantmentStatics {
        /** getEnchantmentByID */
        public static Object func_185262_c(int id) { return value(id); }
        public static Object func_180305_b(String name) { return value(name); }
        public static int func_185258_b(Object enchantment) {
            Holder<Enchantment> found = enchantment(enchantment);
            String path = found == null ? "" : found.unwrapKey().orElseThrow().location().getPath();
            return ENCHANTMENTS.entrySet().stream().filter(e -> e.getValue().equals(path)).map(Map.Entry::getKey).findFirst().orElse(-1);
        }

        private static Object value(Object key) { Holder<Enchantment> found = enchantment(key); return found == null ? null : found.value(); }
    }

    public static final class EnchantmentHelperStatics {
        /** getEnchantmentLevel */
        public static int func_77506_a(Object enchantment, ItemStack stack) { Holder<Enchantment> found = enchantment(enchantment); return found == null || stack == null ? 0 : EnchantmentHelper.getItemEnchantmentLevel(found, stack); }
        public static int func_185284_a(Object enchantment, LivingEntity entity) { Holder<Enchantment> found = enchantment(enchantment); return found == null ? 0 : EnchantmentHelper.getEnchantmentLevel(found, entity); }
        /** getEnchantments。1.7.10 は番号、1.12.2 は本体で引ける */
        public static Map<Object, Integer> func_82781_a(ItemStack stack) {
            Map<Object, Integer> result = new java.util.LinkedHashMap<>();
            stack.getEnchantments().entrySet().forEach(e -> result.put(e.getKey().value(), e.getIntValue()));
            return result;
        }
        public static void func_82782_a(Map<?, ?> levels, ItemStack stack) { levels.forEach((key, level) -> enchant(stack, key, ((Number) level).intValue())); }
        /** addRandomEnchantment */
        public static ItemStack func_77504_a(Object random, ItemStack stack, int level, boolean treasure) {
            return EnchantmentHelper.enchantItem(net.minecraft.util.RandomSource.create(), stack, level, registries(), java.util.Optional.empty());
        }
    }

    public static final class EntityListStatics {
        /** 1.7.10 の名前。ほかは今の名前を繋げた形 */
        private static final Map<String, String> OLD = pairs("XPOrb=experience_orb ThrownEnderpearl=ender_pearl EyeOfEnderSignal=eye_of_ender ThrownPotion=potion ThrownExpBottle=experience_bottle PrimedTnt=tnt "
            + "FallingSand=falling_block FireworksRocketEntity=firework_rocket MinecartRideable=minecart MinecartChest=chest_minecart MinecartFurnace=furnace_minecart MinecartTNT=tnt_minecart "
            + "MinecartHopper=hopper_minecart MinecartSpawner=spawner_minecart MinecartCommandBlock=command_block_minecart PigZombie=zombified_piglin LavaSlime=magma_cube WitherBoss=wither "
            + "MushroomCow=mooshroom SnowMan=snow_golem Ozelot=ocelot VillagerGolem=iron_golem EntityHorse=horse EnderCrystal=end_crystal");
        /** 1.12.2 の id */
        private static final Map<String, String> RENAMED = pairs("zombie_pigman=zombified_piglin villager_golem=iron_golem snowman=snow_golem xp_orb=experience_orb xp_bottle=experience_bottle "
            + "commandblock_minecart=command_block_minecart fireworks_rocket=firework_rocket eye_of_ender_signal=eye_of_ender ender_crystal=end_crystal illusion_illager=illusioner "
            + "evocation_illager=evoker vindication_illager=vindicator evocation_fangs=evoker_fangs");

        private static Map<String, String> pairs(String text) {
            return java.util.Arrays.stream(text.split(" ")).map(pair -> pair.split("=")).collect(java.util.stream.Collectors.toMap(pair -> pair[0], pair -> pair[1]));
        }

        static EntityType<?> type(String name) {
            String old = OLD.get(name);
            ResourceLocation id = ResourceLocation.tryParse(old != null ? old : name.indexOf(':') >= 0 ? name.toLowerCase(java.util.Locale.ROOT) : snake(name));
            if (id == null) {
                return null;
            }
            String renamed = "minecraft".equals(id.getNamespace()) ? RENAMED.get(id.getPath()) : null;
            return BuiltInRegistries.ENTITY_TYPE.getOptional(renamed == null ? id : ResourceLocation.withDefaultNamespace(renamed)).orElse(null);
        }

        /** 1.7.10 の呼び名 */
        static String name(EntityType<?> type) {
            ResourceLocation id = EntityType.getKey(type);
            if (!id.getNamespace().equals("minecraft")) {
                return id.toString();
            }
            return OLD.entrySet().stream().filter(entry -> entry.getValue().equals(id.getPath())).map(Map.Entry::getKey).findFirst()
                .orElseGet(() -> java.util.Arrays.stream(id.getPath().split("_")).map(org.apache.commons.lang3.StringUtils::capitalize).collect(java.util.stream.Collectors.joining()));
        }

        private static String snake(String name) { return name.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(java.util.Locale.ROOT); }

        /** createEntityByName */
        public static Entity func_75620_a(String name, Level w) { EntityType<?> type = type(name); return type == null ? null : type.create(w); }
        public static Entity func_188429_b(ResourceLocation name, Level w) { return func_75620_a(name.toString(), w); }
        /** createEntityFromNBT */
        public static Entity func_75615_a(net.minecraft.nbt.CompoundTag tag, Level w) {
            return EntityType.loadEntityRecursive(tag, w, e -> e);
        }
        /** getEntityString */
        public static String func_75621_b(Entity e) { return name(e.getType()); }
        public static ResourceLocation func_191301_a(Entity e) { return EntityType.getKey(e.getType()); }
        public static boolean func_180123_a(Entity e, ResourceLocation name) { return e.getType() == type(name.toString()); }
        public static boolean func_180125_b(ResourceLocation name) { return type(name.toString()) != null; }
        public static java.util.Set<ResourceLocation> func_180124_b() { return BuiltInRegistries.ENTITY_TYPE.keySet(); }
        public static String func_191302_a(ResourceLocation name) { EntityType<?> type = type(name.toString()); return type == null ? null : name(type); }
    }
}
