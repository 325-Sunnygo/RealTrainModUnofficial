package com.portofino.realtrainmodunofficial.script.legacy;

import jp.ngt.mccompat.EnumParticleTypes;
import jp.ngt.mccompat.LegacyItemForms;
import jp.ngt.mccompat.MovingObjectPosition;
import jp.ngt.mccompat.entity.EnumCreatureAttribute;
import jp.ngt.mccompat.init.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LockCode;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.CombatEntry;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.animal.horse.*;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerDataHolder;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.AbstractMinecartContainer;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Team;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** 生き物・飛び道具・乗り物の種類ごとの残り */
public final class LegacyCreatureMembers {
    private LegacyCreatureMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(Entity.class, OfEntity.class, null);
        registry.add(LivingEntity.class, OfLiving.class, null);
        registry.add(Mob.class, OfMob.class, MobStatics.class);
        registry.add(PathfinderMob.class, OfCreature.class, CreatureStatics.class);
        registry.add(MobCategory.class, OfCategory.class, null);
        registry.add(EntityType.class, null, TypeStatics.class);
        registry.add(EntitySelector.class, null, SelectorStatics.class);
        registry.add(OwnableEntity.class, OfOwnable.class, null);
        registry.add(TamableAnimal.class, OfTameable.class, null);
        registry.add(Attribute.class, OfAttribute.class, null);
        registry.add(AttributeInstance.class, OfAttributeInstance.class, null);
        registry.add(AttributeModifier.class, OfModifier.class, null);
        registry.add(AttributeMap.class, OfAttributeMap.class, null);
        registry.add(Attributes.class, null, AttributeStatics.class);
        registry.add(MoveControl.class, OfMove.class, null);
        registry.add(GoalSelector.class, OfTasks.class, null);
        registry.add(RandomStrollGoal.class, OfWander.class, null);
        registry.add(PathNavigation.class, OfNavigator.class, null);
        registry.add(GroundPathNavigation.class, OfGround.class, null);
        registry.add(Animal.class, OfAnimal.class, null);
        registry.add(AgeableMob.class, OfAgeable.class, null);
        registry.add(Parrot.class, OfParrot.class, ParrotStatics.class);
        registry.add(Pig.class, OfPig.class, null);
        registry.add(Rabbit.class, OfRabbit.class, null);
        registry.add(Sheep.class, OfSheep.class, SheepStatics.class);
        registry.add(ShoulderRidingEntity.class, OfShoulder.class, null);
        registry.add(Wolf.class, OfWolf.class, null);
        registry.add(AbstractHorse.class, OfHorse.class, HorseStatics.class);
        registry.add(Llama.class, OfLlama.class, null);
        registry.add(EnderDragonPart.class, OfPart.class, null);
        registry.add(EnderDragon.class, OfDragon.class, null);
        registry.add(DragonPhaseInstance.class, OfPhase.class, null);
        registry.add(WitherBoss.class, OfWither.class, null);
        registry.add(HangingEntity.class, OfHanging.class, null);
        registry.add(ItemFrame.class, OfFrame.class, null);
        registry.add(LeashFenceKnotEntity.class, null, KnotStatics.class);
        registry.add(Painting.class, OfPainting.class, null);
        registry.add(FishingHook.class, OfHook.class, null);
        registry.add(FallingBlockEntity.class, OfFalling.class, null);
        registry.add(ItemEntity.class, OfItem.class, null);
        registry.add(PrimedTnt.class, OfTnt.class, null);
        registry.add(ExperienceOrb.class, OfOrb.class, null);
        registry.add(AreaEffectCloud.class, OfCloud.class, null);
        registry.add(Enemy.class, null, EnemyStatics.class);
        registry.add(Blaze.class, OfBlaze.class, null);
        registry.add(Creeper.class, OfCreeper.class, null);
        registry.add(EnderMan.class, OfEnderman.class, null);
        registry.add(Ghast.class, OfGhast.class, null);
        registry.add(Monster.class, OfMonster.class, null);
        registry.add(ZombifiedPiglin.class, OfPigman.class, null);
        registry.add(Shulker.class, OfShulker.class, ShulkerStatics.class);
        registry.add(AbstractSkeleton.class, OfSkeleton.class, null);
        registry.add(Witch.class, OfWitch.class, null);
        registry.add(Zombie.class, OfZombie.class, null);
        registry.add(Merchant.class, OfMerchant.class, null);
        registry.add(Villager.class, OfVillager.class, null);
        registry.add(ZombieVillager.class, OfVillagerData.class, null);
        registry.add(Inventory.class, OfInventory.class, null);
        registry.add(Player.class, OfPlayer.class, PlayerStatics.class);
        registry.add(ServerPlayer.class, OfServerPlayer.class, null);
        registry.add(PlayerModelPart.class, OfModelPart.class, null);
        registry.add(Projectile.class, OfProjectile.class, null);
        registry.add(AbstractArrow.class, OfArrow.class, null);
        registry.add(Arrow.class, OfTipped.class, TippedStatics.class);
        registry.add(AbstractHurtingProjectile.class, OfFireball.class, null);
        registry.add(LargeFireball.class, OfLargeFireball.class, null);
        registry.add(LlamaSpit.class, OfSpit.class, null);
        registry.add(ProjectileUtil.class, null, ProjectileStatics.class);
        registry.add(ThrownPotion.class, OfPotion.class, PotionStatics.class);
        registry.add(EyeOfEnder.class, OfEye.class, null);
        registry.add(VehicleEntity.class, OfVehicle.class, null);
        registry.add(Boat.class, OfBoat.class, null);
        registry.add(AbstractMinecart.class, OfMinecart.class, MinecartStatics.class);
        registry.add(AbstractMinecartContainer.class, OfChestCart.class, null);
        registry.add(FoodData.class, OfFood.class, null);
        registry.add(CombatEntry.class, OfCombat.class, null);
        registry.add(CombatTracker.class, OfTracker.class, null);
        registry.add(CombatRules.class, null, CombatStatics.class);
        registry.add(DamageSource.class, OfDamage.class, DamageStatics.class);
    }

    /** 直接さわれない値は保存データを通して変える */
    private static void change(Entity e, Consumer<CompoundTag> change) {
        CompoundTag tag = read(e);
        change.accept(tag);
        e.load(tag);
    }

    private static CompoundTag read(Entity e) {
        return e.saveWithoutId(new CompoundTag());
    }

    private static boolean creative(Player p) {
        return p.getAbilities().instabuild;
    }

    /** 旧 0〜4: 手・足・脚・胴・頭 */
    private static EquipmentSlot slot(int index) {
        return new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD}[Math.clamp(index, 0, 4)];
    }

    /** ワールドに居る物を別の種類に置き換える */
    private static void swap(Entity e, EntityType<?> type) {
        Entity next = e.getType() == type || e.level().getEntity(e.getId()) != e ? null : type.create(e.level());
        if (next != null) {
            next.load(read(e));
            next.setUUID(UUID.randomUUID());
            e.discard();
            e.level().addFreshEntity(next);
        }
    }

    public static final class OfEntity {
        public static void func_180430_e(Entity e, float distance, float multiplier) { e.causeFallDamage(distance, multiplier, e.damageSources().fall()); }
        public static void func_174830_Y(Entity e) {
            BlockState ground = e.level().getBlockState(e.getOnPos());
            Vec3 v = e.getDeltaMovement();
            if (!ground.isAir()) e.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground), e.getRandomX(0.5D), e.getY() + 0.1D, e.getRandomZ(0.5D), v.x * -4.0D, 1.5D, v.z * -4.0D);
        }
        private static void portal(Entity e, BlockPos p) { e.setAsInsidePortal((net.minecraft.world.level.block.Portal) net.minecraft.world.level.block.Blocks.NETHER_PORTAL, p); }
        public static void func_181015_d(Entity e, BlockPos p) { portal(e, p); }
        public static void func_70063_aa(Entity e) { portal(e, e.blockPosition()); }
        public static void func_70074_a(Entity e, LivingEntity killed) { if (e.level() instanceof ServerLevel w) e.killedEntity(w, killed); }
        public static Vec3 func_181014_aG(Entity e) { return e.portalProcess == null ? null : e.position().subtract(Vec3.atLowerCornerOf(e.portalProcess.getEntryPosition())); }
        public static Direction func_181012_aH(Entity e) { return e.getDirection(); }
        public static boolean func_180427_aV(Entity e) { return e instanceof ArmorStand && e.isInvisible(); }
        public static void func_70084_c(Entity e, Entity killed, int score) { e.awardKillScore(killed, score, e.damageSources().generic()); }
        public static boolean func_130002_c(Entity e, Player p) { return e.interact(p, InteractionHand.MAIN_HAND).consumesAction(); }
        public static void func_70019_c(Entity e, boolean v) { if (e instanceof AbstractHorse horse) horse.setEating(v); }
        public static float func_145772_a(Entity e, Explosion explosion, Level w, int x, int y, int z, Block block) { BlockPos p = new BlockPos(x, y, z); return e.getBlockExplosionResistance(explosion, w, p, block.defaultBlockState(), w.getFluidState(p), block.getExplosionResistance()); }
        public static boolean func_145774_a(Entity e, Explosion explosion, Level w, int x, int y, int z, Block block, float power) { return e.shouldBlockExplode(explosion, w, new BlockPos(x, y, z), block.defaultBlockState(), power); }
    }

    public static final class OfLiving {
        public static float field_70739_aP(LivingEntity e) { return e.getHurtDir(); }
        public static void field_70739_aP(LivingEntity e, float v) { e.animateHurt(v); }
        public static EnumCreatureAttribute func_70668_bt(LivingEntity e) { return EnumCreatureAttribute.of(e); }
        public static boolean func_142012_a(LivingEntity e, Team team) { return e.isAlliedTo(team); }
    }

    public static final class OfMob {
        public static float func_184643_a(Mob e, PathType type) { return e.getPathfindingMalus(type); }
        public static void func_184644_a(Mob e, PathType type, float v) { e.setPathfindingMalus(type, v); }
        public static float func_70603_bj(Mob e) { return e instanceof Giant ? 6.0F : e instanceof CaveSpider ? 0.7F : e.getScale(); }
        public static ItemStack func_130225_q(Mob e, int slot) { return e.getItemBySlot(slot(slot + 1)); }
        public static Object func_110161_a(Mob e, Object data) { return LegacyMobMembers.OfMob.func_180482_a(e, null, data); }
        public static void func_94058_c(Mob e, String name) { e.setCustomName(name == null || name.isEmpty() ? null : Component.literal(name)); }
        public static String func_94057_bL(Mob e) { return e.hasCustomName() ? e.getCustomName().getString() : ""; }
        public static boolean func_94056_bM(Mob e) { return e.hasCustomName(); }
        public static boolean func_94062_bN(Mob e) { return e.isCustomNameVisible(); }
        public static void func_96120_a(Mob e, int slot, float chance) { e.setDropChance(slot(slot), chance); }
        public static boolean func_110164_bC(Mob e) { return e.canBeLeashed(); }
        public static void func_184724_a(Mob e, boolean v) { e.setAggressive(v); }
        public static boolean func_193096_dj(Mob e) { return e.isAggressive(); }
        public static boolean func_190639_o(Mob e) { return e.isAggressive(); }
        public static void func_190636_a(Mob e, boolean v) { e.setAggressive(v); }
    }

    public static final class MobStatics {
        public static EquipmentSlot func_184640_d(ItemStack stack) { Equipable wear = Equipable.get(stack); return wear == null ? EquipmentSlot.MAINHAND : wear.getEquipmentSlot(); }
        public static boolean func_184648_b(EquipmentSlot slot, ItemStack stack) { return func_184640_d(stack) == slot; }
        public static int func_82159_b(ItemStack stack) { EquipmentSlot slot = func_184640_d(stack); return slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR ? slot.getIndex() + 1 : 0; }
        public static Item func_82161_a(int slot, int tier) { return Mob.getEquipmentForSlot(slot(slot), tier); }
    }

    public static final class OfCreature {
        public static float func_70783_a(PathfinderMob e, int x, int y, int z) { return e.getWalkTargetValue(new BlockPos(x, y, z)); }
        public static void func_70778_a(PathfinderMob e, Path path) { e.getNavigation().moveTo(path, 1.0D); }
        public static Entity func_70777_m(PathfinderMob e) { return e.getTarget(); }
        public static void func_70784_b(PathfinderMob e, Entity target) { e.setTarget(target instanceof LivingEntity living ? living : null); }
        public static boolean func_110176_b(PathfinderMob e, int x, int y, int z) { return e.isWithinRestriction(new BlockPos(x, y, z)); }
        public static Object func_110172_bL(PathfinderMob e) { BlockPos p = e.getRestrictCenter(); return new jp.ngt.mccompat.ChunkCoordinates(p.getX(), p.getY(), p.getZ()); }
    }

    public static final class CreatureStatics {
        private static final UUID FLEEING = UUID.fromString("E199AD21-BA8A-4C53-8D13-6182D5C69D3A");
        public static UUID field_110179_h() { return FLEEING; }
        public static AttributeModifier field_110181_i() { return new AttributeModifier(LegacyGearMembers.id(FLEEING), 2.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL); }
    }

    public static final class OfCategory {
        public static Class<?> func_75598_a(MobCategory c) {
            return switch (c) {
                case MONSTER -> Enemy.class;
                case AMBIENT -> net.minecraft.world.entity.ambient.AmbientCreature.class;
                case CREATURE, MISC -> Animal.class;
                default -> WaterAnimal.class;
            };
        }
        public static Object func_75600_c(MobCategory c) { return jp.ngt.mccompat.MaterialCompat.of((func_75598_a(c) == WaterAnimal.class ? net.minecraft.world.level.block.Blocks.WATER : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState()); }
    }

    public static final class TypeStatics {
        /** 旧番号 */
        private static final Map<Integer, String> IDS = new HashMap<>();
        private static final Map<Class<?>, EntityType<?>> TYPES = new HashMap<>();

        static {
            for (String pair : ("1=item 2=xp_orb 3=area_effect_cloud 4=elder_guardian 5=wither_skeleton 6=stray 7=egg 8=leash_knot 9=painting 10=arrow 11=snowball 12=fireball 13=small_fireball "
                + "14=ender_pearl 15=eye_of_ender 16=potion 17=experience_bottle 18=item_frame 19=wither_skull 20=tnt 21=falling_block 22=firework_rocket 23=husk 24=spectral_arrow 25=shulker_bullet "
                + "26=dragon_fireball 27=zombie_villager 28=skeleton_horse 29=zombie_horse 30=armor_stand 31=donkey 32=mule 33=evoker_fangs 34=evoker 35=vex 36=vindicator 37=illusioner "
                + "40=command_block_minecart 41=boat 42=minecart 43=chest_minecart 44=furnace_minecart 45=tnt_minecart 46=hopper_minecart 47=spawner_minecart 50=creeper 51=skeleton 52=spider "
                + "53=giant 54=zombie 55=slime 56=ghast 57=zombified_piglin 58=enderman 59=cave_spider 60=silverfish 61=blaze 62=magma_cube 63=ender_dragon 64=wither 65=bat 66=witch 67=endermite "
                + "68=guardian 69=shulker 90=pig 91=sheep 92=cow 93=chicken 94=squid 95=wolf 96=mooshroom 97=snow_golem 98=ocelot 99=iron_golem 100=horse 101=rabbit 102=polar_bear 103=llama "
                + "104=llama_spit 105=parrot 120=villager 200=end_crystal").split(" ")) {
                int split = pair.indexOf('=');
                IDS.put(Integer.parseInt(pair.substring(0, split)), pair.substring(split + 1));
            }
        }

        private static EntityType<?> type(int id) { return IDS.containsKey(id) ? LegacyMobMembers.EntityListStatics.type(IDS.get(id)) : null; }

        /** 作ってみて調べる */
        static synchronized EntityType<?> type(Class<?> type, Level w) {
            if (TYPES.isEmpty()) {
                for (EntityType<?> each : BuiltInRegistries.ENTITY_TYPE) {
                    Entity sample = each == EntityType.PLAYER || each == EntityType.FISHING_BOBBER ? null : each.create(w);
                    if (sample != null) TYPES.putIfAbsent(sample.getClass(), each);
                }
            }
            return TYPES.get(type);
        }

        private static Level level() { return net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer().overworld(); }
        private static Class<?> actual(EntityType<?> type) { type(Entity.class, level()); return TYPES.entrySet().stream().filter(entry -> entry.getValue() == type).map(Map.Entry::getKey).findFirst().orElse(null); }
        public static ResourceLocation field_191307_a() { return ResourceLocation.withDefaultNamespace("lightning_bolt"); }
        public static Object field_191308_b() { return BuiltInRegistries.ENTITY_TYPE; }
        /** 番号順の卵の一覧 */
        public static Map<Integer, Object> field_75627_a() { Map<Integer, Object> eggs = new java.util.LinkedHashMap<>(); IDS.keySet().stream().sorted().forEach(id -> { Item egg = net.minecraft.world.item.SpawnEggItem.byId(type(id)); if (egg != null) eggs.put(id, new jp.ngt.mccompat.item.LegacyItemKinds.EggInfo(id, type(id))); }); return eggs; }
        public static Set<ResourceLocation> field_191309_d() { return BuiltInRegistries.ENTITY_TYPE.keySet(); }
        public static ResourceLocation func_191306_a(Class<?> type) { EntityType<?> found = type(type, level()); return found == null ? null : EntityType.getKey(found); }
        public static Class<?> func_90035_a(int id) { return type(id) == null ? null : actual(type(id)); }
        public static Class<?> func_192839_a(String name) { EntityType<?> type = LegacyMobMembers.EntityListStatics.type(name); return type == null ? null : actual(type); }
        public static Entity func_191304_a(Class<?> type, Level w) { EntityType<?> found = type(type, w); return found == null ? null : found.create(w); }
        public static Entity func_75616_a(int id, Level w) { return type(id) == null ? null : type(id).create(w); }
        public static String func_192840_b() { return String.join(", ", BuiltInRegistries.ENTITY_TYPE.keySet().stream().map(ResourceLocation::toString).sorted().toList()); }
        public static void func_151514_a() { }
        public static int func_75619_a(Entity e) { return IDS.keySet().stream().filter(id -> type(id) == e.getType()).findFirst().orElse(0); }
        public static String func_75617_a(int id) { return IDS.get(id); }
        public static Set<String> func_151515_b() { return new java.util.TreeSet<>(IDS.values()); }
    }

    public static final class SelectorStatics {
        public static Predicate<Entity> func_188442_a(Entity e) { return EntitySelector.pushableBy(e); }
        public static Predicate<Entity> func_191324_b(Entity e) { return EntitySelector.notRiding(e); }
    }

    public static final class OfOwnable {
        public static Entity func_70902_q(OwnableEntity e) { return e.getOwner(); }
        public static String func_152113_b(OwnableEntity e) { return e.getOwnerUUID() == null ? "" : e.getOwnerUUID().toString(); }
    }

    public static final class OfTameable {
        public static void func_70903_f(TamableAnimal e, boolean v) { e.setTame(v, true); }
        public static boolean func_70906_o(TamableAnimal e) { return e.isInSittingPose(); }
        public static void func_70904_g(TamableAnimal e, boolean v) { e.setOrderedToSit(v); e.setInSittingPose(v); }
        public static Goal func_70907_r(TamableAnimal e) { return e.goalSelector.getAvailableGoals().stream().map(WrappedGoal::getGoal).filter(SitWhenOrderedToGoal.class::isInstance).findFirst().orElse(null); }
        public static void func_152115_b(TamableAnimal e, String owner) { e.setOwnerUUID(owner == null || owner.isEmpty() ? null : UUID.fromString(owner)); }
    }

    public static final class OfAttribute {
        public static boolean func_111111_c(Attribute a) { return a.isClientSyncable(); }
        public static Attribute func_111112_a(Attribute a, boolean v) { return a.setSyncable(v); }
        public static Attribute func_111117_a(Attribute a, String name) { return a; }
        public static String func_111116_f(Attribute a) { return a.getDescriptionId(); }
    }

    public static final class OfAttributeInstance {
        public static Collection<AttributeModifier> func_111130_a(AttributeInstance a, int operation) { return a.getModifiers().stream().filter(m -> m.operation().id() == operation).toList(); }
        public static AttributeModifier func_111127_a(AttributeInstance a, UUID id) { return a.getModifier(LegacyGearMembers.id(id)); }
        public static void func_188479_b(AttributeInstance a, UUID id) { a.removeModifier(LegacyGearMembers.id(id)); }
    }

    public static final class OfModifier {
        public static UUID func_111167_a(AttributeModifier m) { return LegacyGearMembers.uuid(m.id()); }
        public static AttributeModifier func_111168_a(AttributeModifier m, boolean v) { return m; }
    }

    public static final class OfAttributeMap {
        /** generic.maxHealth → generic.max_health */
        private static Holder<Attribute> named(String name) { return BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(name.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase(java.util.Locale.ROOT))).orElse(null); }
        public static AttributeInstance func_111152_a(AttributeMap m, String name) { Holder<Attribute> found = named(name); return found == null ? null : m.getInstance(found); }
        private static com.google.common.collect.Multimap<Holder<Attribute>, AttributeModifier> convert(com.google.common.collect.Multimap<?, ?> old) {
            com.google.common.collect.Multimap<Holder<Attribute>, AttributeModifier> result = com.google.common.collect.HashMultimap.create();
            old.forEach((key, value) -> {
                @SuppressWarnings("unchecked")
                Holder<Attribute> attribute = key instanceof Holder<?> holder ? (Holder<Attribute>) holder : named(key.toString());
                if (attribute != null) result.put(attribute, (AttributeModifier) value);
            });
            return result;
        }
        public static void func_111148_a(AttributeMap m, com.google.common.collect.Multimap<?, ?> old) { m.removeAttributeModifiers(convert(old)); }
        public static void func_111147_b(AttributeMap m, com.google.common.collect.Multimap<?, ?> old) { m.addTransientAttributeModifiers(convert(old)); }
        public static Set<AttributeInstance> func_111161_b(AttributeMap m) { return m.getAttributesToSync(); }
        public static Collection<AttributeInstance> func_111160_c(AttributeMap m) { return m.getSyncableAttributes(); }
    }

    public static final class AttributeStatics {
        public static ListTag func_111257_a(AttributeMap m) { return m.save(); }
        public static CompoundTag func_111262_a(AttributeModifier m) { return m.save(); }
        public static void func_151475_a(AttributeMap m, ListTag list) { m.load(list); }
        public static AttributeModifier func_111259_a(CompoundTag tag) { return AttributeModifier.load(tag); }
    }

    public static final class OfMove {
        public static String field_188491_h(MoveControl c) { return c.hasWanted() ? "MOVE_TO" : "WAIT"; }
    }

    public static final class OfTasks {
        private static final Map<GoalSelector, Integer> DISABLED = new WeakHashMap<>();
        public static boolean func_188528_b(GoalSelector s, int flag) { return (DISABLED.getOrDefault(s, 0) & flag) > 0; }
        public static void func_188526_c(GoalSelector s, int flag) { func_188527_a(s, flag, false); }
        public static void func_188525_d(GoalSelector s, int flag) { func_188527_a(s, flag, true); }
        public static void func_188527_a(GoalSelector s, int flag, boolean enabled) {
            DISABLED.merge(s, enabled ? 0 : flag, (old, v) -> enabled ? old & ~flag : old | flag);
            Goal.Flag[] flags = {Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP};
            for (int i = 0; i < 3; i++) if ((flag & 1 << i) != 0) s.setControlFlag(flags[i], enabled);
        }
    }

    public static final class OfWander {
        public static void func_179480_f(RandomStrollGoal g) { g.trigger(); }
        public static void func_179479_b(RandomStrollGoal g, int v) { g.setInterval(v); }
    }

    public static final class OfNavigator {
        public static void func_188554_j(PathNavigation n) { n.recomputePath(); }
        public static NodeEvaluator func_189566_q(PathNavigation n) { return n.getNodeEvaluator(); }
        public static void func_75491_a(PathNavigation n, boolean v) { n.setCanFloat(!v); }
        public static boolean func_75486_a(PathNavigation n) { return !n.getNodeEvaluator().canFloat(); }
        public static void func_75498_b(PathNavigation n, boolean v) { n.getNodeEvaluator().setCanOpenDoors(v); }
        public static boolean func_75507_c(PathNavigation n) { return n.getNodeEvaluator().canOpenDoors(); }
        public static void func_75504_d(PathNavigation n, boolean v) { if (n instanceof GroundPathNavigation ground) ground.setAvoidSun(v); }
    }

    public static final class OfGround {
        public static void func_179688_b(GroundPathNavigation n, boolean v) { n.setCanOpenDoors(v); }
        public static void func_179691_c(GroundPathNavigation n, boolean v) { n.getNodeEvaluator().setCanPassDoors(v); }
        public static boolean func_179686_g(GroundPathNavigation n) { return n.getNodeEvaluator().canPassDoors(); }
        public static void func_179693_d(GroundPathNavigation n, boolean v) { n.setCanFloat(v); }
        public static boolean func_179684_h(GroundPathNavigation n) { return n.getNodeEvaluator().canFloat(); }
        public static void func_179685_e(GroundPathNavigation n, boolean v) { n.setAvoidSun(v); }
    }

    public static final class OfAnimal {
        public static Player func_146083_cb(Animal e) { return e.getLoveCause(); }
    }

    public static final class OfAgeable {
        public static void func_98054_a(AgeableMob e, boolean baby) { e.refreshDimensions(); }
    }

    public static final class OfParrot {
        public static float field_192012_bF(Parrot e) { return e.flapSpeed; }
        public static void func_191997_m(Parrot e, int v) { e.setVariant(Parrot.Variant.byId(v)); }
    }

    public static final class ParrotStatics {
        public static boolean func_192005_a(Level w, Entity e) { return Parrot.imitateNearbyMobs(w, e); }
        public static Object func_191999_g(int id) { return net.minecraft.sounds.SoundEvents.PARROT_AMBIENT; }
    }

    public static final class OfPig {
        public static boolean func_70901_n(Pig e) { return e.isSaddled(); }
        /** getAIControlledByPlayer */
        public static Object func_82183_n(Pig e) { return new jp.ngt.mccompat.entity.PigControl(e); }
        public static void func_70900_e(Pig e, boolean v) { change(e, tag -> tag.putBoolean("Saddle", v)); }
    }

    public static final class OfRabbit {
        public static int func_175531_cl(Rabbit e) { return e.getVariant().id(); }
        public static void func_175529_r(Rabbit e, int v) { e.setVariant(Rabbit.Variant.byId(v)); }
    }

    public static final class OfSheep {
        public static int func_70896_n(Sheep e) { return e.getColor().getId(); }
        public static void func_70891_b(Sheep e, int v) { e.setColor(DyeColor.byId(v)); }
    }

    public static final class SheepStatics {
        public static float[] func_175513_a(DyeColor color) { int rgb = Sheep.getColor(color); return new float[]{(rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F}; }
        public static DyeColor func_175510_a(Random random) { return Sheep.getRandomSheepColor(RandomSource.create(random.nextLong())); }
        public static int func_70895_a(Random random) { return func_175510_a(random).getId(); }
        public static float[][] field_70898_d() { return java.util.Arrays.stream(DyeColor.values()).map(SheepStatics::func_175513_a).toArray(float[][]::new); }
    }

    public static final class OfShoulder {
        public static boolean func_191994_f(ShoulderRidingEntity e, Player p) { return p instanceof ServerPlayer player && e.setEntityOnShoulder(player); }
    }

    public static final class OfWolf {
        public static boolean func_70919_bu(Wolf e) { return e.isAngry(); }
        public static void func_70916_h(Wolf e, boolean v) { if (v) e.startPersistentAngerTimer(); else e.stopBeingAngry(); }
        public static void func_175547_a(Wolf e, DyeColor color) { change(e, tag -> tag.putByte("CollarColor", (byte) color.getId())); }
        public static int func_82186_bH(Wolf e) { return e.getCollarColor().getId(); }
        public static void func_82185_r(Wolf e, int color) { func_175547_a(e, DyeColor.byId(color)); }
    }

    /** 1.7.10 ではロバ・ラバ・骨・ゾンビも同じクラス */
    public static final class OfHorse {
        private static final String[] COATS = {"white", "creamy", "chestnut", "brown", "black", "gray", "darkbrown"};
        private static final String[] MARKS = {"", "white", "whitefield", "whitedots", "blackdots"};
        private static boolean undead(AbstractHorse e) { return e instanceof SkeletonHorse || e instanceof ZombieHorse; }
        public static float func_110254_bY(AbstractHorse e) { return e.isBaby() ? 0.5F : 1.0F; }
        public static void func_110251_o(AbstractHorse e, boolean v) { e.getSlot(400).set(v ? new ItemStack(Items.SADDLE) : ItemStack.EMPTY); }
        public static double func_110215_cj(AbstractHorse e) { return e.getAttributeValue(Attributes.JUMP_STRENGTH); }
        public static boolean func_190685_dA(AbstractHorse e) { return e.isSaddleable(); }
        public static void func_110199_f(AbstractHorse e, Player p) { e.openCustomInventoryScreen(p); }
        public static boolean func_190677_dK(AbstractHorse e) { return e.canUseSlot(EquipmentSlot.BODY); }
        public static boolean func_190682_f(AbstractHorse e, ItemStack stack) { return e.isBodyArmorItem(stack); }
        public static void func_110235_q(AbstractHorse e, int v) { change(e, tag -> tag.putInt("Variant", v)); }
        public static int func_110202_bQ(AbstractHorse e) { return read(e).getInt("Variant"); }
        public static String[] func_110212_cp(AbstractHorse e) {
            int variant = func_110202_bQ(e), mark = (variant >> 8 & 255) % 5;
            return new String[]{"textures/entity/horse/horse_" + COATS[(variant & 255) % 7] + ".png", mark == 0 ? null : "textures/entity/horse/horse_markings_" + MARKS[mark] + ".png", null};
        }
        public static String func_110264_co(AbstractHorse e) { int variant = func_110202_bQ(e); return "horse/" + COATS[(variant & 255) % 7] + MARKS[(variant >> 8 & 255) % 5]; }
        public static void func_146086_d(AbstractHorse e, ItemStack stack) { e.setBodyArmorItem(stack); }
        public static int func_110241_cb(AbstractHorse e) { Item armor = e.getBodyArmorItem().getItem(); return armor == Items.IRON_HORSE_ARMOR ? 1 : armor == Items.GOLDEN_HORSE_ARMOR ? 2 : armor == Items.DIAMOND_HORSE_ARMOR ? 3 : 0; }
        public static String func_184783_dl(AbstractHorse e) { return new String[]{"NONE", "IRON", "GOLD", "DIAMOND"}[func_110241_cb(e)]; }
        public static int func_110265_bP(AbstractHorse e) { return e instanceof Donkey ? 1 : e instanceof Mule ? 2 : e instanceof ZombieHorse ? 3 : e instanceof SkeletonHorse ? 4 : 0; }
        public static void func_110214_p(AbstractHorse e, int type) { swap(e, List.of(EntityType.HORSE, EntityType.DONKEY, EntityType.MULE, EntityType.ZOMBIE_HORSE, EntityType.SKELETON_HORSE).get(Math.clamp(type, 0, 4))); }
        public static boolean func_110228_bR(AbstractHorse e) { return !e.isBaby(); }
        public static boolean func_110253_bW(AbstractHorse e) { return !e.isBaby(); }
        public static String func_152119_ch(AbstractHorse e) { return e.getOwnerUUID() == null ? "" : e.getOwnerUUID().toString(); }
        public static void func_152120_b(AbstractHorse e, String owner) { e.setOwnerUUID(owner == null || owner.isEmpty() ? null : UUID.fromString(owner)); }
        public static boolean func_110261_ca(AbstractHorse e) { return e instanceof AbstractChestedHorse chested && chested.hasChest(); }
        public static boolean func_110243_cf(AbstractHorse e) { return e.isBred(); }
        public static void func_110221_n(AbstractHorse e, boolean v) { e.setBred(v); }
        /** 荷物を落とす */
        public static void func_110244_cA(AbstractHorse e) {
            for (int i = 500; e.getSlot(i) != SlotAccess.NULL; i++) {
                e.spawnAtLocation(e.getSlot(i).get());
                e.getSlot(i).set(ItemStack.EMPTY);
            }
        }
        public static void func_110224_ci(AbstractHorse e) { func_110244_cA(e); if (e instanceof AbstractChestedHorse chested && chested.hasChest()) { e.spawnAtLocation(Items.CHEST); chested.getSlot(499).set(ItemStack.EMPTY); } }
        public static int func_110218_cm(AbstractHorse e) { return e.getMaxTemper(); }
        public static boolean func_110239_cn(AbstractHorse e) { return func_110241_cb(e) > 0; }
        public static boolean func_110259_cr(AbstractHorse e) { return e instanceof Horse; }
        public static boolean func_110229_cs(AbstractHorse e) { return e instanceof AbstractChestedHorse; }
        public static boolean func_110256_cu(AbstractHorse e) { return undead(e); }
        public static boolean func_110222_cv(AbstractHorse e) { return undead(e) || e instanceof Mule; }
        public static void func_110231_cz(AbstractHorse e) { e.makeMad(); }
    }

    public static final class HorseStatics {
        public static boolean func_146085_a(Item item) { return item instanceof net.minecraft.world.item.AnimalArmorItem; }
    }

    public static final class OfLlama {
        public static void func_190710_o(Llama e, int v) { e.setVariant(Llama.Variant.byId(v)); }
        public static boolean func_190717_dN(Llama e) { return e.getSwag() != null; }
    }

    public static final class OfPart {
        public static Object field_70259_a(EnderDragonPart p) { return p.parentMob; }
        public static String field_146032_b(EnderDragonPart p) { return p.name; }
    }

    public static final class OfDragon {
        private static EnderDragonPart part(EnderDragon e, String name, int index) { return java.util.Arrays.stream(e.getSubEntities()).filter(p -> p.name.equals(name)).skip(index).findFirst().orElse(null); }
        private static Vec3 target(EnderDragon e) { Vec3 to = e.getPhaseManager().getCurrentPhase().getFlyTargetLocation(); return to == null ? e.position() : to; }
        public static EnderDragonPart[] field_70977_g(EnderDragon e) { return e.getSubEntities(); }
        public static EnderDragonPart field_184673_bv(EnderDragon e) { return part(e, "neck", 0); }
        public static EnderDragonPart field_70987_i(EnderDragon e) { return part(e, "body", 0); }
        public static EnderDragonPart field_70985_j(EnderDragon e) { return part(e, "tail", 0); }
        public static EnderDragonPart field_70984_by(EnderDragon e) { return part(e, "tail", 1); }
        public static EnderDragonPart field_70982_bz(EnderDragon e) { return part(e, "tail", 2); }
        public static EnderDragonPart field_70983_bA(EnderDragon e) { return part(e, "wing", 0); }
        public static EnderDragonPart field_70990_bB(EnderDragon e) { return part(e, "wing", 1); }
        public static boolean func_70965_a(EnderDragon e, EnderDragonPart part, DamageSource source, float v) { return e.hurt(part, source, v); }
        public static Level func_82194_d(EnderDragon e) { return e.level(); }
        public static double field_70980_b(EnderDragon e) { return target(e).x; }
        public static double field_70981_c(EnderDragon e) { return target(e).y; }
        public static double field_70978_d(EnderDragon e) { return target(e).z; }
    }

    public static final class OfPhase {
        public static float func_188656_a(DragonPhaseInstance p, EnderDragonPart part, DamageSource source, float v) { return p.onHurt(source, v); }
    }

    public static final class OfWither {
        public static boolean func_82205_o(WitherBoss e) { return e.isPowered(); }
    }

    public static final class OfHanging {
        public static Direction field_174860_b(HangingEntity e) { return e.getDirection(); }
        public static int func_82329_d(HangingEntity e) { AABB box = e.getBoundingBox(); return (int) Math.round(Math.max(box.getXsize(), box.getZsize()) * 16.0D); }
        public static int func_82330_g(HangingEntity e) { return (int) Math.round(e.getBoundingBox().getYsize() * 16.0D); }
        public static BlockPos func_174857_n(HangingEntity e) { return e.getPos(); }
        public static int field_82332_a(HangingEntity e) { return Math.max(0, e.getDirection().get2DDataValue()); }
        public static int field_146063_b(HangingEntity e) { return e.getPos().getX(); }
        public static int field_146064_c(HangingEntity e) { return e.getPos().getY(); }
        public static int field_146062_d(HangingEntity e) { return e.getPos().getZ(); }
        public static void func_82328_a(HangingEntity e, int side) { change(e, tag -> { if (e instanceof Painting) tag.putByte("facing", (byte) side); else tag.putByte("Facing", (byte) Direction.from2DDataValue(side).get3DDataValue()); }); }
    }

    public static final class OfFrame {
        public static void func_146065_b(ItemFrame e, Entity by, boolean frame) {
            if (frame) { e.dropItem(by); return; }
            e.spawnAtLocation(e.getItem().copy());
            e.setItem(ItemStack.EMPTY);
        }
    }

    public static final class KnotStatics {
        public static LeashFenceKnotEntity func_174862_a(Level w, BlockPos p) { return LeashFenceKnotEntity.getOrCreateKnot(w, p); }
        public static LeashFenceKnotEntity func_174863_b(Level w, BlockPos p) { return w.getEntitiesOfClass(LeashFenceKnotEntity.class, new AABB(p).inflate(1.0D), knot -> knot.getPos().equals(p)).stream().findFirst().orElse(null); }
        public static LeashFenceKnotEntity func_110129_a(Level w, int x, int y, int z) { return func_174862_a(w, new BlockPos(x, y, z)); }
        public static LeashFenceKnotEntity func_110130_b(Level w, int x, int y, int z) { return func_174863_b(w, new BlockPos(x, y, z)); }
    }

    public static final class OfPainting {
        public static Object field_70522_e(Painting e) { return e.getVariant().value(); }
    }

    public static final class OfHook {
        public static Entity field_146043_c(FishingHook e) { return e.getHookedIn(); }
        public static Player func_190619_l(FishingHook e) { return e.getPlayerOwner(); }
        public static Player field_146042_b(FishingHook e) { return e.getPlayerOwner(); }
        public static void func_146035_c(FishingHook e, double x, double y, double z, float speed, float spread) { e.shoot(x, y, z, speed, spread); }
    }

    public static final class OfFalling {
        public static Level func_145807_e(FallingBlockEntity e) { return e.level(); }
        public static void func_145806_a(FallingBlockEntity e, boolean v) { change(e, tag -> tag.putBoolean("HurtEntities", v)); }
        public static int field_145814_a(FallingBlockEntity e) { return Blocks.metaOf(e.getBlockState()); }
    }

    public static final class OfItem {
        private static Player player(ItemEntity e, String name) { return name == null ? null : e.level().players().stream().filter(p -> p.getGameProfile().getName().equals(name)).findFirst().orElse(null); }
        public static void func_70288_d(ItemEntity e) { change(e, tag -> tag.putShort("Age", (short) 4800)); }
        public static String func_145798_i(ItemEntity e) { CompoundTag tag = read(e); Player owner = tag.hasUUID("Owner") ? e.level().getPlayerByUUID(tag.getUUID("Owner")) : null; return owner == null ? null : owner.getGameProfile().getName(); }
        public static void func_145797_a(ItemEntity e, String name) { Player p = player(e, name); e.setTarget(p == null ? null : p.getUUID()); }
        public static void func_145799_b(ItemEntity e, String name) { Player p = player(e, name); if (p != null) e.setThrower(p); }
    }

    public static final class OfTnt {
        public static int func_184536_l(PrimedTnt e) { return e.getFuse(); }
        public static int field_70516_a(PrimedTnt e) { return e.getFuse(); }
        public static void field_70516_a(PrimedTnt e, int v) { e.setFuse(v); }
    }

    public static final class OfOrb {
        public static int field_70533_a(ExperienceOrb e) { return e.tickCount; }
        public static int field_70531_b(ExperienceOrb e) { return read(e).getShort("Age"); }
        public static void field_70531_b(ExperienceOrb e, int v) { change(e, tag -> tag.putShort("Age", (short) v)); }
    }

    public static final class OfCloud {
        public static void func_184484_a(AreaEffectCloud e, Potion potion) { e.setPotionContents(new PotionContents(BuiltInRegistries.POTION.wrapAsHolder(potion))); }
        public static int func_184492_k(AreaEffectCloud e) { return e.getParticle() instanceof net.minecraft.core.particles.ColorParticleOption color ? (int) (color.getRed() * 255.0F) << 16 | (int) (color.getGreen() * 255.0F) << 8 | (int) (color.getBlue() * 255.0F) : 0; }
        public static EnumParticleTypes func_184493_l(AreaEffectCloud e) { return java.util.Arrays.stream(EnumParticleTypes.values()).filter(p -> p.particle.getType() == e.getParticle().getType()).findFirst().orElse(EnumParticleTypes.SPELL_MOB); }
        public static void func_184491_a(AreaEffectCloud e, EnumParticleTypes p) { e.setParticle(p.particle); }
    }

    public static final class EnemyStatics {
        public static Predicate<Entity> field_82192_a() { return Enemy.class::isInstance; }
        public static Predicate<Entity> field_175450_e() { return e -> e instanceof Enemy && !e.isInvisible(); }
    }

    public static final class OfBlaze {
        public static boolean func_70845_n(Blaze e) { return e.isOnFire(); }
        public static void func_70844_e(Blaze e, boolean v) { e.setSharedFlagOnFire(v); }
    }

    public static final class OfCreeper {
        public static boolean func_70830_n(Creeper e) { return e.isPowered(); }
    }

    public static final class OfEnderman {
        public static void func_184716_o(EnderMan e) { e.playStareSound(); }
        public static void func_175490_a(EnderMan e, BlockState state) { e.setCarriedBlock(state == null || state.isAir() ? null : state); }
        public static BlockState func_175489_ck(EnderMan e) { return e.getCarriedBlock(); }
        public static void func_146081_a(EnderMan e, Block block) { func_175490_a(e, block == null ? null : block.defaultBlockState()); }
        public static Block func_146080_bZ(EnderMan e) { return e.getCarriedBlock() == null ? net.minecraft.world.level.block.Blocks.AIR : e.getCarriedBlock().getBlock(); }
        public static void func_70817_b(EnderMan e, int meta) { if (e.getCarriedBlock() != null) e.setCarriedBlock(Blocks.stateFor(e.getCarriedBlock().getBlock(), meta)); }
        public static int func_70824_q(EnderMan e) { return e.getCarriedBlock() == null ? 0 : Blocks.metaOf(e.getCarriedBlock()); }
        public static void func_70819_e(EnderMan e, boolean v) { if (v) e.setBeingStaredAt(); }
    }

    public static final class OfGhast {
        public static double field_70795_b(Ghast e) { return e.getMoveControl().getWantedX(); }
        public static double field_70796_c(Ghast e) { return e.getMoveControl().getWantedY(); }
        public static double field_70793_d(Ghast e) { return e.getMoveControl().getWantedZ(); }
        public static int field_70791_f(Ghast e) { return e.isCharging() ? 10 : 0; }
    }

    public static final class OfMonster {
        public static boolean func_191990_c(Monster e, Player p) { return e.isPreventingPlayerRest(p); }
    }

    public static final class OfPigman {
        public static boolean func_175457_ck(ZombifiedPiglin e) { return e.isAngry(); }
    }

    public static final class OfShulker {
        public static BlockPos func_184699_da(Shulker e) { return e.blockPosition(); }
        public static void func_184694_g(Shulker e, BlockPos p) { e.moveTo(p, e.getYRot(), e.getXRot()); }
        public static BlockPos func_184692_dd(Shulker e) { return e.blockPosition(); }
        public static int func_184684_db(Shulker e) { return read(e).getByte("Peek"); }
        public static void func_184691_a(Shulker e, int v) { change(e, tag -> tag.putByte("Peek", (byte) v)); }
    }

    public static final class ShulkerStatics {
        public static DyeColor field_190771_bx() { return DyeColor.PURPLE; }
    }

    public static final class OfSkeleton {
        public static boolean func_184725_db(AbstractSkeleton e) { return e.isAggressive(); }
        public static int func_82202_m(AbstractSkeleton e) { return e instanceof WitherSkeleton ? 1 : 0; }
        public static void func_82201_a(AbstractSkeleton e, int type) { swap(e, type == 1 ? EntityType.WITHER_SKELETON : EntityType.SKELETON); }
    }

    public static final class OfWitch {
        public static boolean func_82198_m(Witch e) { return e.isDrinkingPotion(); }
    }

    public static final class OfZombie {
        public static void func_184733_a(Zombie e, boolean v) { e.setAggressive(v); }
        public static boolean func_184734_db(Zombie e) { return e.isAggressive(); }
        public static boolean func_82231_m(Zombie e) { return e instanceof ZombieVillager; }
        public static void func_82229_g(Zombie e, boolean v) { swap(e, v ? EntityType.ZOMBIE_VILLAGER : EntityType.ZOMBIE); }
        public static void func_146071_k(Zombie e, boolean v) { e.setBaby(v); }
    }

    public static final class OfMerchant {
        public static MerchantOffers func_70934_b(Merchant m, Player p) { return m.getOffers(); }
        public static void func_70930_a(Merchant m, MerchantOffers offers) { m.overrideOffers(offers); }
        public static void func_70933_a(Merchant m, MerchantOffer offer) { m.notifyTrade(offer); }
        public static Level func_190670_t_(Merchant m) { return m instanceof Entity e ? e.level() : m.getTradingPlayer() == null ? null : m.getTradingPlayer().level(); }
        public static BlockPos func_190671_u_(Merchant m) { return m instanceof Entity e ? e.blockPosition() : m.getTradingPlayer() == null ? BlockPos.ZERO : m.getTradingPlayer().blockPosition(); }
    }

    /** 職業の番号: 農民・司書・聖職者・鍛冶・肉屋・無職 */
    public static final class OfVillagerData {
        private static final List<VillagerProfession> JOBS = List.of(VillagerProfession.FARMER, VillagerProfession.LIBRARIAN, VillagerProfession.CLERIC, VillagerProfession.ARMORER, VillagerProfession.BUTCHER, VillagerProfession.NITWIT);
        static int job(VillagerDataHolder e) {
            VillagerProfession job = e.getVillagerData().getProfession();
            return job == VillagerProfession.CARTOGRAPHER ? 1 : job == VillagerProfession.TOOLSMITH || job == VillagerProfession.WEAPONSMITH ? 3 : job == VillagerProfession.LEATHERWORKER ? 4 : Math.max(0, JOBS.indexOf(job));
        }
        static void job(VillagerDataHolder e, int job) { e.setVillagerData(e.getVillagerData().setProfession(JOBS.get(Math.clamp(job, 0, 5)))); }
        public static int func_190736_dl(ZombieVillager e) { return job(e); }
        public static void func_190733_a(ZombieVillager e, int v) { job(e, v); }
    }

    public static final class OfVillager {
        public static int func_70946_n(Villager e) { return OfVillagerData.job(e); }
        public static void func_70938_b(Villager e, int v) { OfVillagerData.job(e, v); }
        public static boolean func_70940_q(Villager e) { return e.isTrading(); }
        public static boolean func_175550_n(Villager e, boolean update) { return e.canBreed(); }
        public static Object func_190672_a(Villager e, Object difficulty, Object data, boolean job) { return LegacyMobMembers.OfMob.func_180482_a(e, difficulty, data); }
        public static Container func_175551_co(Villager e) { return e.getInventory(); }
        public static boolean func_175553_cp(Villager e) { return e.hasExcessFood(); }
    }

    public static final class OfInventory {
        public static int func_174925_a(Inventory inv, Item item, int meta, int count, CompoundTag tag) {
            return inv.clearOrCountMatchingItems(stack -> (item == null || stack.is(item)) && (meta < 0 || LegacyItemForms.damage(stack) == meta)
                && (tag == null || NbtUtils.compareNbt(tag, stack.getOrDefault(DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag(), true)), count, inv.player.inventoryMenu.getCraftSlots());
        }
        public static void func_191975_a(Inventory inv, Level w, ItemStack stack) { inv.placeItemBackInInventory(stack); }
        public static boolean func_184432_b(Inventory inv, BlockState state) { return inv.player.hasCorrectToolForDrops(state); }
        public static boolean func_146025_b(Inventory inv, Block block) { return inv.player.hasCorrectToolForDrops(block.defaultBlockState()); }
        public static void func_70449_g(Inventory inv, float damage) {
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) inv.player.getItemBySlot(slot).hurtAndBreak(Math.max(1, (int) (damage / 4.0F)), inv.player, slot);
            }
        }
        public static void func_194016_a(Inventory inv, StackedContents contents, boolean offhand) { inv.fillStackedContents(contents); }
        public static void func_146030_a(Inventory inv, Item item, int meta, boolean useMeta, boolean create) {
            ItemStack wanted = LegacyItemForms.stack(item, 1, useMeta ? meta : 0);
            int found = inv.findSlotMatchingItem(wanted);
            if (found >= 0 && found < 9) inv.selected = found;
            else if (create && item != null) func_70439_a(inv, item, meta);
        }
        public static void func_70439_a(Inventory inv, Item item, int meta) { inv.setPickedItem(LegacyItemForms.stack(item, 1, meta)); }
    }

    public static final class OfPlayer {
        private static void open(Player p, Object provider) { if (provider instanceof MenuProvider menu) p.openMenu(menu); }
        private static void open(Player p, int x, int y, int z, Block fallback) {
            BlockPos pos = new BlockPos(x, y, z);
            BlockState state = p.level().getBlockState(pos);
            MenuProvider menu = state.getMenuProvider(p.level(), pos);
            p.openMenu(menu != null ? menu : fallback.defaultBlockState().getMenuProvider(p.level(), pos));
        }
        public static void func_180472_a(Player p, Merchant m) { m.openTradingScreen(p, m instanceof Entity e ? e.getDisplayName() : Component.empty(), 1); }
        public static void func_71030_a(Player p, Merchant m, String name) { m.openTradingScreen(p, name == null ? Component.empty() : Component.literal(name), 1); }
        public static void func_190777_m(Player p, boolean sure) { if (sure || p.getRandom().nextFloat() < 0.25F) p.disableShield(); }
        private static List<net.minecraft.world.item.crafting.RecipeHolder<?>> recipes(Player p, Iterable<?> recipes) {
            List<net.minecraft.world.item.crafting.RecipeHolder<?>> result = new java.util.ArrayList<>();
            for (Object each : recipes) {
                if (each instanceof net.minecraft.world.item.crafting.RecipeHolder<?> holder) result.add(holder);
                else p.level().getRecipeManager().getRecipes().stream().filter(holder -> holder.value() == each || holder.id().equals(each)).forEach(result::add);
            }
            return result;
        }
        public static void func_192021_a(Player p, List<?> recipes) { p.awardRecipes(recipes(p, recipes)); }
        public static void func_193102_a(Player p, ResourceLocation[] ids) { p.awardRecipesByKey(List.of(ids)); }
        public static void func_192022_b(Player p, List<?> recipes) { p.resetRecipes(recipes(p, recipes)); }
        public static boolean func_175146_a(Player p, LockCode code) { return code.unlocksWith(p.getMainHandItem()) || p.isSpectator(); }
        public static float func_146096_a(Player p, Block block, boolean noTool) { return p.getDestroySpeed(block.defaultBlockState()); }
        public static void func_146093_a(Player p, BlockEntity t) { open(p, t); }
        public static void func_146101_a(Player p, BlockEntity t) { open(p, t); }
        public static void func_146102_a(Player p, BlockEntity t) { open(p, t); }
        public static void func_146098_a(Player p, BlockEntity t) { open(p, t); }
        public static void func_146104_a(Player p, BlockEntity t) { open(p, t); }
        public static void func_96125_a(Player p, Entity cart) { open(p, cart); }
        public static void func_110298_a(Player p, AbstractHorse horse, Container inventory) { horse.openCustomInventoryScreen(p); }
        public static void func_71002_c(Player p, int x, int y, int z, String name) { open(p, x, y, z, net.minecraft.world.level.block.Blocks.ENCHANTING_TABLE); }
        public static void func_82244_d(Player p, int x, int y, int z) { open(p, x, y, z, net.minecraft.world.level.block.Blocks.ANVIL); }
        public static void func_71058_b(Player p, int x, int y, int z) { open(p, x, y, z, net.minecraft.world.level.block.Blocks.CRAFTING_TABLE); }
        public static void func_146100_a(Player p, BlockEntity t) { if (t instanceof SignBlockEntity sign) p.openTextEdit(sign, true); }
        public static void func_146095_a(Player p, net.minecraft.world.level.BaseCommandBlock logic) {
            if (p.level().getBlockEntity(BlockPos.containing(logic.getPosition())) instanceof net.minecraft.world.level.block.entity.CommandBlockEntity block) p.openCommandBlock(block);
        }
        public static void func_71048_c(Player p, ItemStack book) { p.openItemGui(book, InteractionHand.MAIN_HAND); }
        public static String func_71018_a(Player p, int x, int y, int z) { return p.startSleepInBed(new BlockPos(x, y, z)).left().map(Enum::name).orElse("OK"); }
        public static boolean func_82246_f(Player p, int x, int y, int z) { return creative(p) || p.mayBuild(); }
        public static void func_71049_a(Player p, Player other, boolean all) { if (p instanceof ServerPlayer to && other instanceof ServerPlayer from) to.restoreFrom(from, all); }
    }

    public static final class PlayerStatics {
        public static Object func_71056_a(Level w, Object at, boolean forced) {
            if (!(LegacyValues.convert(at, BlockPos.class) instanceof BlockPos p)) return null;
            BlockPos to = w.getBlockState(p).getBlock() instanceof net.minecraft.world.level.block.BedBlock ? LegacyKindMembers.BlockStatics.func_176468_a(w, p, 0) : forced ? p : null;
            return to == null ? null : new jp.ngt.mccompat.ChunkCoordinates(to.getX(), to.getY(), to.getZ());
        }
    }

    public static final class OfServerPlayer {
        public static void func_71000_j(ServerPlayer p, double x, double y, double z) { p.checkMovementStatistics(x, y, z); }
    }

    public static final class OfModelPart {
        public static int func_179328_b(PlayerModelPart p) { return p.getBit(); }
    }

    public static final class OfProjectile {
        private static LivingEntity owner(Projectile e) { return e.getOwner() instanceof LivingEntity living ? living : null; }
        public static void func_184547_a(Projectile e, Entity by, float pitch, float yaw, float offset, float speed, float spread) { e.shootFromRotation(by, pitch, yaw, offset, speed, spread); }
        public static void func_184538_a(Projectile e, Entity by, float pitch, float yaw, float offset, float speed, float spread) { e.shootFromRotation(by, pitch, yaw, offset, speed, spread); }
        public static LivingEntity func_85052_h(Projectile e) { return owner(e); }
    }

    public static final class OfArrow {
        public static Entity field_70250_c(AbstractArrow e) { return e.getOwner(); }
        public static void field_70250_c(AbstractArrow e, Entity by) { e.setOwner(by); }
        public static void func_190547_a(AbstractArrow e, LivingEntity by, float power) { e.setBaseDamageFromMob(power); }
    }

    public static final class OfTipped {
        public static void func_184555_a(Arrow e, ItemStack stack) { change(e, tag -> tag.put("item", stack.save(e.registryAccess()))); }
    }

    public static final class TippedStatics {
        public static int func_191508_b(ItemStack stack) { return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).customColor().orElse(-1); }
    }

    /** 加速は今は「向き × 強さ」 */
    public static final class OfFireball {
        private static Vec3 acceleration(AbstractHurtingProjectile e) { return e.getDeltaMovement().normalize().scale(e.accelerationPower); }
        private static void accelerate(AbstractHurtingProjectile e, Vec3 v) { e.accelerationPower = v.length(); if (e.accelerationPower > 0.0D) e.setDeltaMovement(v.normalize().scale(Math.max(e.getDeltaMovement().length(), e.accelerationPower))); }
        public static LivingEntity field_70235_a(AbstractHurtingProjectile e) { return OfProjectile.owner(e); }
        public static void field_70235_a(AbstractHurtingProjectile e, LivingEntity by) { e.setOwner(by); }
        public static double field_70232_b(AbstractHurtingProjectile e) { return acceleration(e).x; }
        public static void field_70232_b(AbstractHurtingProjectile e, double v) { Vec3 a = acceleration(e); accelerate(e, new Vec3(v, a.y, a.z)); }
        public static double field_70233_c(AbstractHurtingProjectile e) { return acceleration(e).y; }
        public static void field_70233_c(AbstractHurtingProjectile e, double v) { Vec3 a = acceleration(e); accelerate(e, new Vec3(a.x, v, a.z)); }
        public static double field_70230_d(AbstractHurtingProjectile e) { return acceleration(e).z; }
        public static void field_70230_d(AbstractHurtingProjectile e, double v) { Vec3 a = acceleration(e); accelerate(e, new Vec3(a.x, a.y, v)); }
    }

    public static final class OfLargeFireball {
        public static int field_92057_e(LargeFireball e) { return read(e).getByte("ExplosionPower"); }
        public static void field_92057_e(LargeFireball e, int v) { change(e, tag -> tag.putByte("ExplosionPower", (byte) v)); }
    }

    public static final class OfSpit {
        public static Entity field_190539_a(LlamaSpit e) { return e.getOwner(); }
        public static void field_190539_a(LlamaSpit e, Entity by) { e.setOwner(by); }
        public static void func_190536_a(LlamaSpit e, HitResult hit) { if (hit instanceof net.minecraft.world.phys.EntityHitResult to && e.getOwner() instanceof LivingEntity by) to.getEntity().hurt(e.damageSources().spit(e, by), 1.0F); e.discard(); }
    }

    public static final class ProjectileStatics {
        public static MovingObjectPosition func_188802_a(Entity e, boolean entities, boolean self, Entity excluded) { return MovingObjectPosition.of(ProjectileUtil.getHitResultOnMoveVector(e, other -> entities && other.canBeHitByProjectile() && (self || !other.is(excluded)))); }
    }

    public static final class OfPotion {
        public static void func_184541_a(ThrownPotion e, ItemStack stack) { e.setItem(stack); }
        public static int func_70196_i(ThrownPotion e) { return LegacyItemForms.damage(e.getItem()); }
        public static void func_82340_a(ThrownPotion e, int meta) { e.setItem(LegacyItemForms.stack(Items.SPLASH_POTION, 1, meta)); }
    }

    public static final class PotionStatics {
        public static Predicate<LivingEntity> field_190546_d() { return LivingEntity::isSensitiveToWater; }
    }

    public static final class OfEye {
        public static void func_70220_a(EyeOfEnder e, double x, int y, double z) { e.signalTo(BlockPos.containing(x, y, z)); }
    }

    public static final class OfVehicle {
        public static void func_70266_a(VehicleEntity e, float v) { e.setDamage(v); }
        public static float func_70271_g(VehicleEntity e) { return e.getDamage(); }
        public static void func_70265_b(VehicleEntity e, int v) { e.setHurtTime(v); }
        public static int func_70268_h(VehicleEntity e) { return e.getHurtTime(); }
        public static void func_70269_c(VehicleEntity e, int v) { e.setHurtDir(v); }
        public static int func_70267_i(VehicleEntity e) { return e.getHurtDir(); }
        public static void func_70492_c(VehicleEntity e, float v) { e.setDamage(v); }
        public static float func_70491_i(VehicleEntity e) { return e.getDamage(); }
        public static void func_70497_h(VehicleEntity e, int v) { e.setHurtTime(v); }
        public static int func_70496_j(VehicleEntity e) { return e.getHurtTime(); }
        public static void func_70494_i(VehicleEntity e, int v) { e.setHurtDir(v); }
        public static int func_70493_k(VehicleEntity e) { return e.getHurtDir(); }
    }

    public static final class OfBoat {
        public static void func_184458_a(Boat e, Boat.Type type) { e.setVariant(type); }
        public static Boat.Type func_184453_r(Boat e) { return e.getVariant(); }
    }

    public static final class OfMinecart {
        public static int func_94087_l(AbstractMinecart e) { return e.getMinecartType().ordinal(); }
        public static Block func_145820_n(AbstractMinecart e) { return e.getDisplayBlockState().getBlock(); }
        public static Block func_145817_o(AbstractMinecart e) { return e.getDefaultDisplayBlockState().getBlock(); }
        public static int func_94098_o(AbstractMinecart e) { return Blocks.metaOf(e.getDisplayBlockState()); }
        public static int func_94097_p(AbstractMinecart e) { return Blocks.metaOf(e.getDefaultDisplayBlockState()); }
        public static void func_145819_k(AbstractMinecart e, int id) { e.setDisplayBlockState(LegacyBlockMembers.BlockStatics.func_149729_e(id).defaultBlockState()); }
        public static void func_94092_k(AbstractMinecart e, int meta) { e.setDisplayBlockState(Blocks.stateFor(e.getDisplayBlockState().getBlock(), meta)); }
    }

    public static final class MinecartStatics {
        public static AbstractMinecart func_94090_a(Level w, double x, double y, double z, int type) {
            return w instanceof ServerLevel level ? AbstractMinecart.createMinecart(level, x, y, z, AbstractMinecart.Type.values()[Math.clamp(type, 0, 6)], ItemStack.EMPTY, null) : null;
        }
    }

    public static final class OfChestCart {
        public static void func_184288_f(AbstractMinecartContainer e, Player p) { e.unpackChestVehicleLootTable(p); }
        public static void func_184289_a(AbstractMinecartContainer e, ResourceLocation id, long seed) { e.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, id), seed); }
        public static ResourceLocation func_184276_b(AbstractMinecartContainer e) { return e.getLootTable() == null ? null : e.getLootTable().location(); }
    }

    public static final class OfFood {
        public static int func_75120_b(FoodData f) { return f.getLastFoodLevel(); }
    }

    public static final class OfCombat {
        public static DamageSource func_94560_a(CombatEntry c) { return c.source(); }
        public static float func_94563_c(CombatEntry c) { return c.damage(); }
        public static float func_94561_i(CombatEntry c) { return c.source().is(net.minecraft.world.damagesource.DamageTypes.FELL_OUT_OF_WORLD) ? Float.MAX_VALUE : c.fallDistance(); }
        public static boolean func_94559_f(CombatEntry c) { return c.source().getEntity() instanceof LivingEntity; }
        public static String func_94562_g(CombatEntry c) { return c.fallLocation() == null ? null : c.fallLocation().id(); }
        public static Component func_151522_h(CombatEntry c) { return c.source().getEntity() == null ? null : c.source().getEntity().getDisplayName(); }
    }

    public static final class OfTracker {
        public static void func_94547_a(CombatTracker c, DamageSource source, float health, float damage) { c.recordDamage(source, damage); }
    }

    public static final class CombatStatics {
        public static float func_189427_a(float damage, float armor, float toughness) { return damage * (1.0F - Math.clamp(armor - damage / (2.0F + toughness / 4.0F), armor * 0.2F, 20.0F) / 25.0F); }
    }

    public static final class OfDamage {
        public static DamageSource func_180138_v(DamageSource s) { return s.getEntity() == null ? s : s.getEntity().damageSources().thorns(s.getEntity()); }
        public static boolean func_180139_w(DamageSource s) { return s.is(net.minecraft.world.damagesource.DamageTypes.THORNS); }
    }

    public static final class DamageStatics {
        public static DamageSource field_191552_t() { return LegacyMobMembers.DamageStatics.sources().fireworks(null, null); }
        public static DamageSource func_188403_a(Entity source, LivingEntity owner) { return LegacyMobMembers.DamageStatics.sources().mobProjectile(source, owner); }
        public static DamageSource func_76362_a(Entity ball, Entity owner) { return ball instanceof Fireball fireball ? LegacyMobMembers.DamageStatics.sources().fireball(fireball, owner) : LegacyMobMembers.DamageStatics.sources().mobProjectile(ball, owner instanceof LivingEntity living ? living : null); }
    }
}
