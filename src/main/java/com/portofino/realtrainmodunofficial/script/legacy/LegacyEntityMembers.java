package com.portofino.realtrainmodunofficial.script.legacy;

import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.LegacySounds;
import jp.ngt.mccompat.MaterialCompat;
import jp.ngt.mccompat.MovingObjectPosition;
import jp.ngt.mccompat.PlayerCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

/** Entity 系。名前の横の注釈は 1.7.10 / 1.12.2 の MCP 名。 */
@SuppressWarnings({"unused", "deprecation"})
public final class LegacyEntityMembers {
    private LegacyEntityMembers() {
    }

    /** 1.7.10 と 1.12.2 で空の手を null と空のどちらで返すかが違う物は、両方にある名前だけ null */
    private static Object orNull(ItemStack stack) {
        return stack.isEmpty() ? null : new ItemStackCompat(stack);
    }

    private static EquipmentSlot slot(int index) {
        return switch (index) {
            case 1 -> EquipmentSlot.FEET;
            case 2 -> EquipmentSlot.LEGS;
            case 3 -> EquipmentSlot.CHEST;
            case 4 -> EquipmentSlot.HEAD;
            default -> EquipmentSlot.MAINHAND;
        };
    }

    public static final class OfEntity {
        // ---- 位置と動き
        /** posX */
        public static double field_70165_t(Entity e) { return e.getX(); }
        public static void field_70165_t(Entity e, double v) { e.setPos(v, e.getY(), e.getZ()); }
        /** posY */
        public static double field_70163_u(Entity e) { return e.getY(); }
        public static void field_70163_u(Entity e, double v) { e.setPos(e.getX(), v, e.getZ()); }
        /** posZ */
        public static double field_70161_v(Entity e) { return e.getZ(); }
        public static void field_70161_v(Entity e, double v) { e.setPos(e.getX(), e.getY(), v); }
        /** motionX */
        public static double field_70159_w(Entity e) { return e.getDeltaMovement().x; }
        public static void field_70159_w(Entity e, double v) { Vec3 m = e.getDeltaMovement(); e.setDeltaMovement(v, m.y, m.z); }
        /** motionY */
        public static double field_70181_x(Entity e) { return e.getDeltaMovement().y; }
        public static void field_70181_x(Entity e, double v) { Vec3 m = e.getDeltaMovement(); e.setDeltaMovement(m.x, v, m.z); }
        /** motionZ */
        public static double field_70179_y(Entity e) { return e.getDeltaMovement().z; }
        public static void field_70179_y(Entity e, double v) { Vec3 m = e.getDeltaMovement(); e.setDeltaMovement(m.x, m.y, v); }
        /** rotationYaw */
        public static float field_70177_z(Entity e) { return e.getYRot(); }
        public static void field_70177_z(Entity e, float v) { e.setYRot(v); }
        /** rotationPitch */
        public static float field_70125_A(Entity e) { return e.getXRot(); }
        public static void field_70125_A(Entity e, float v) { e.setXRot(v); }
        /** onGround */
        public static boolean field_70122_E(Entity e) { return e.onGround(); }
        public static void field_70122_E(Entity e, boolean v) { e.setOnGround(v); }
        /** isDead */
        public static boolean field_70128_L(Entity e) { return e.isRemoved(); }
        public static void field_70128_L(Entity e, boolean v) { if (v) e.discard(); }
        /** yOffset */
        public static float field_70129_M(Entity e) { return 0.0F; }
        /** width */
        public static float field_70130_N(Entity e) { return e.getBbWidth(); }
        /** height */
        public static float field_70131_O(Entity e) { return e.getBbHeight(); }
        /** isCollided */
        public static boolean field_70132_H(Entity e) { return e.horizontalCollision || e.verticalCollision; }
        /** isInWeb */
        public static boolean field_70134_J(Entity e) { return e.getInBlockState().is(net.minecraft.world.level.block.Blocks.COBWEB); }
        /** stepHeight */
        public static float field_70138_W(Entity e) { return e.maxUpStep(); }
        /** boundingBox */
        public static AABB field_70121_D(Entity e) { return e.getBoundingBox(); }
        public static void field_70121_D(Entity e, AABB box) { e.setBoundingBox(box); }
        /** serverPosX / Y / Z (1/32 マス単位) */
        public static int field_70118_ct(Entity e) { return net.minecraft.util.Mth.floor(e.getX() * 32.0D); }
        public static int field_70117_cu(Entity e) { return net.minecraft.util.Mth.floor(e.getY() * 32.0D); }
        public static int field_70116_cv(Entity e) { return net.minecraft.util.Mth.floor(e.getZ() * 32.0D); }
        /** chunkCoordX / Y / Z */
        public static int field_70176_ah(Entity e) { return e.chunkPosition().x; }
        public static int field_70162_ai(Entity e) { return net.minecraft.core.SectionPos.blockToSectionCoord(e.getBlockY()); }
        public static int field_70164_aj(Entity e) { return e.chunkPosition().z; }
        /** addedToChunk */
        public static boolean field_70175_ag(Entity e) { return e.isAlive(); }
        /** entityId */
        public static int field_145783_c(Entity e) { return e.getId(); }
        /** entityUniqueID */
        public static UUID field_96093_i(Entity e) { return e.getUUID(); }
        /** worldObj */
        public static Level field_70170_p(Entity e) { return e.level(); }
        /** dimension */
        public static int field_71093_bK(Entity e) { return LegacyWorldMembers.dimension(e.level()); }
        /** rand */
        public static RandomSource field_70146_Z(Entity e) { return e.getRandom(); }
        /** inWater */
        public static boolean field_70171_ac(Entity e) { return e.isInWater(); }
        /** firstUpdate */
        public static boolean field_70148_d(Entity e) { return e.tickCount <= 1; }
        /** fire */
        public static int field_70151_c(Entity e) { return e.getRemainingFireTicks(); }
        public static void field_70151_c(Entity e, int v) { e.setRemainingFireTicks(v); }
        public static int field_190534_ay(Entity e) { return e.getRemainingFireTicks(); }
        public static void field_190534_ay(Entity e, int v) { e.setRemainingFireTicks(v); }
        /** fireResistance */
        public static int field_70174_ab(Entity e) { return 1; }
        /** isImmuneToFire */
        public static boolean field_70178_ae(Entity e) { return e.fireImmune(); }
        /** timeUntilPortal */
        public static int field_71088_bW(Entity e) { return e.getPortalCooldown(); }
        public static void field_71088_bW(Entity e, int v) { e.setPortalCooldown(v); }
        /** invulnerable */
        public static boolean field_83001_bt(Entity e) { return e.isInvulnerable(); }
        /** glowing */
        public static boolean field_184238_ar(Entity e) { return e.isCurrentlyGlowing(); }
        /** entityCollisionReduction */
        public static float field_70144_Y(Entity e) { return 0.0F; }
        /** renderDistanceWeight */
        public static double field_70155_l(Entity e) { return Entity.getViewScale(); }
        public static void field_70155_l(Entity e, double v) { }

        // ---- 乗り降り
        /** riddenByEntity (1.7.10) */
        public static Entity field_70153_n(Entity e) { return e.getFirstPassenger(); }
        /** ridingEntity (1.7.10) */
        public static Entity field_70154_o(Entity e) { return e.getVehicle(); }
        /** ridingEntity (1.12.2) */
        public static Entity field_184239_as(Entity e) { return e.getVehicle(); }
        /** riddenByEntities (1.12.2) */
        public static List<Entity> field_184244_h(Entity e) { return e.getPassengers(); }
        /** mountEntity */
        public static void func_70078_a(Entity e, Entity vehicle) { if (vehicle == null) e.stopRiding(); else e.startRiding(vehicle, true); }
        /** isRiding */
        public static boolean func_70115_ae(Entity e) { return e.isPassenger(); }
        /** updateRiderPosition */
        public static void func_70043_V(Entity e) { for (Entity rider : e.getPassengers()) e.positionRider(rider); }
        /** getMountedYOffset */
        public static double func_70042_X(Entity e) { return e.getBbHeight() * 0.75D; }
        /** getYOffset */
        public static double func_70033_W(Entity e) { return 0.0D; }
        /** canBeRidden */
        public static boolean func_184228_n(Entity e, Entity vehicle) { return !e.isShiftKeyDown(); }

        // ---- 動かす
        /** setSize */
        public static void func_70105_a(Entity e, float width, float height) { }
        /** setRotation */
        public static void func_70101_b(Entity e, float yaw, float pitch) { e.setYRot(yaw % 360.0F); e.setXRot(pitch % 360.0F); }
        /** setAngles */
        public static void func_70082_c(Entity e, float yaw, float pitch) { e.turn(yaw, -pitch); }
        /** moveEntity */
        public static void func_70091_d(Entity e, double x, double y, double z) { e.move(MoverType.SELF, new Vec3(x, y, z)); }
        public static void func_70091_d(Entity e, MoverType type, double x, double y, double z) { e.move(type, new Vec3(x, y, z)); }
        /** moveFlying */
        public static void func_70060_a(Entity e, float strafe, float forward, float friction) { e.moveRelative(friction, new Vec3(strafe, 0.0D, forward)); }
        /** moveRelative */
        public static void func_191958_b(Entity e, float strafe, float up, float forward, float friction) { e.moveRelative(friction, new Vec3(strafe, up, forward)); }
        /** setPositionAndRotation2 */
        public static void func_70056_a(Entity e, double x, double y, double z, float yaw, float pitch, int steps) { e.lerpTo(x, y, z, yaw, pitch, steps); }
        /** resetPositionToBB */
        public static void func_174829_m(Entity e) { Vec3 c = e.getBoundingBox().getBottomCenter(); e.setPosRaw(c.x, c.y, c.z); }
        /** setInWeb */
        public static void func_70110_aj(Entity e) { }
        /** setBeenAttacked */
        public static void func_70018_K(Entity e) { e.hurtMarked = true; }
        /** kill */
        public static void func_70076_C(Entity e) { e.kill(); }
        /** setFire */
        public static void func_70015_d(Entity e, int seconds) { e.igniteForSeconds(seconds); }
        /** setSneaking / isSneaking */
        public static void func_70095_a(Entity e, boolean v) { e.setShiftKeyDown(v); }
        public static boolean func_70093_af(Entity e) { return e.isShiftKeyDown(); }
        /** setGlowing / isGlowing */
        public static void func_184195_f(Entity e, boolean v) { e.setGlowingTag(v); }
        public static boolean func_184202_aL(Entity e) { return e.isCurrentlyGlowing(); }
        /** setWorld */
        public static void func_70029_a(Entity e, Level level) { }
        /** changeDimension */
        public static void func_71027_c(Entity e, int dimension) { func_184204_a(e, dimension); }
        public static Entity func_184204_a(Entity e, int dimension) {
            if (!(e.level() instanceof ServerLevel level)) return e;
            ServerLevel target = LegacyWorldMembers.level(level.getServer(), dimension);
            return target == null ? e : e.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(
                target, e.position(), e.getDeltaMovement(), e.getYRot(), e.getXRot(), net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING));
        }

        // ---- 調べる
        /** getCommandSenderName / getName */
        public static String func_70005_c_(Entity e) { return e.getName().getString(); }
        /** getCustomNameTag */
        public static String func_95999_t(Entity e) { return e.hasCustomName() ? e.getCustomName().getString() : ""; }
        /** setCustomNameTag */
        public static void func_96094_a(Entity e, String name) { e.setCustomName(name == null || name.isEmpty() ? null : Component.literal(name)); }
        /** getEntityString */
        public static String func_70022_Q(Entity e) { return BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(); }
        /** getDistance */
        public static double func_70011_f(Entity e, double x, double y, double z) { return Math.sqrt(e.distanceToSqr(x, y, z)); }
        /** getDistanceSq */
        public static double func_174818_b(Entity e, BlockPos pos) { return pos.distToLowCornerSqr(e.getX(), e.getY(), e.getZ()); }
        /** getDistanceSqToCenter */
        public static double func_174831_c(Entity e, BlockPos pos) { return e.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D); }
        /** getPosition */
        public static BlockPos func_180425_c(Entity e) { return e.blockPosition(); }
        /** getPositionVector */
        public static Vec3 func_174791_d(Entity e) { return e.position(); }
        /** getCollisionBox */
        public static AABB func_70114_g(Entity e, Entity other) { return other != null && other.canBeCollidedWith() ? other.getBoundingBox() : null; }
        /** getBoundingBox (1.7.10) / getCollisionBoundingBox */
        public static AABB func_70046_E(Entity e) { return e.canBeCollidedWith() ? e.getBoundingBox() : null; }
        /** getShadowSize */
        public static float func_70053_R(Entity e) { return e.getBbHeight() / 2.0F; }
        /** getBrightnessForRender */
        public static int func_70070_b(Entity e, float partialTicks) { return LegacyWorldMembers.packedLight(e.level(), BlockPos.containing(e.getX(), e.getEyeY(), e.getZ()), 0); }
        public static int func_70070_b(Entity e) { return func_70070_b(e, 1.0F); }
        /** getBrightness */
        public static float func_70013_c(Entity e, float partialTicks) { return e.getLightLevelDependentMagicValue(); }
        public static float func_70013_c(Entity e) { return e.getLightLevelDependentMagicValue(); }
        /** isImmuneToFire */
        public static boolean func_70045_F(Entity e) { return e.fireImmune(); }
        /** isEntityInvulnerable */
        public static boolean func_85032_ar(Entity e) { return e.isInvulnerable(); }
        /** handleWaterMovement */
        public static boolean func_70072_I(Entity e) { return e.isInWater(); }
        /** handleLavaMovement */
        public static boolean func_70058_J(Entity e) { return e.isInLava(); }
        /** isOverWater */
        public static boolean func_191953_am(Entity e) { return e.level().getFluidState(e.blockPosition().below()).is(net.minecraft.tags.FluidTags.WATER); }
        /** isInsideOfMaterial */
        public static boolean func_70055_a(Entity e, MaterialCompat material) {
            return MaterialCompat.of(e.level().getBlockState(BlockPos.containing(e.getX(), e.getEyeY(), e.getZ()))) == material;
        }
        /** isEating / setEating */
        public static boolean func_70113_ah(Entity e) { return e instanceof LivingEntity living && living.isUsingItem(); }
        /** canUseCommand */
        public static boolean func_70003_b(Entity e, int level, String command) { return e.hasPermissions(level); }
        /** getCommandSenderEntity */
        public static Entity func_174793_f(Entity e) { return e; }
        /** getTeleportDirection */
        public static int func_82148_at(Entity e) { return 0; }
        /** getParts */
        public static Entity[] func_70021_al(Entity e) { return null; }
        /** getInventory */
        public static Object[] func_70035_c(Entity e) {
            if (!(e instanceof LivingEntity living)) return null;
            return new Object[]{orNull(living.getMainHandItem()), orNull(living.getItemBySlot(EquipmentSlot.FEET)), orNull(living.getItemBySlot(EquipmentSlot.LEGS)),
                orNull(living.getItemBySlot(EquipmentSlot.CHEST)), orNull(living.getItemBySlot(EquipmentSlot.HEAD))};
        }
        /** setCurrentItemOrArmor */
        public static void func_70062_b(Entity e, int slot, ItemStack stack) { func_184201_a(e, slot(slot), stack); }
        /** setItemStackToSlot */
        public static void func_184201_a(Entity e, EquipmentSlot slot, ItemStack stack) { if (e instanceof LivingEntity living) living.setItemSlot(slot, stack == null ? ItemStack.EMPTY : stack); }
        /** rayTrace */
        public static MovingObjectPosition func_174822_a(Entity e, double distance, float partialTicks) { return trace(e, distance, partialTicks); }
        /** getRecursivePassengersByType */
        public static java.util.Collection<Entity> func_184180_b(Entity e, Class<?> type) {
            List<Entity> result = new java.util.ArrayList<>();
            e.getIndirectPassengers().forEach(rider -> { if (type.isInstance(rider)) result.add(rider); });
            return result;
        }

        // ---- 音・落とす・保存・メッセージ
        /** playSound */
        public static void func_85030_a(Entity e, String name, float volume, float pitch) { SoundEvent sound = LegacySounds.find(name); if (sound != null) e.playSound(sound, volume, pitch); }
        /** dropItem */
        public static ItemEntity func_145779_a(Entity e, Item item, int count) { return e.spawnAtLocation(new ItemStack(item, count)); }
        /** dropItemWithOffset */
        public static ItemEntity func_145778_a(Entity e, Item item, int count, float offset) { return e.spawnAtLocation(new ItemStack(item, count), offset); }
        /** writeToNBT (1.7.10) */
        public static CompoundTag func_70109_d(Entity e, CompoundTag tag) { return e.saveWithoutId(tag); }
        /** writeMountToNBT */
        public static boolean func_98035_c(Entity e, CompoundTag tag) { return e.saveAsPassenger(tag); }
        /** copyDataFrom */
        public static void func_82141_a(Entity e, Entity from, boolean flag) { e.restoreFrom(from); }
        /** sendMessage */
        public static void func_145747_a(Entity e, Component text) { e.sendSystemMessage(text); }
        /** getDataWatcher */
        public static Object func_70096_w(Entity e) { return e.getEntityData(); }
        /** dataWatcher */
        public static Object field_70180_af(Entity e) { return e.getEntityData(); }
        /** getHeldEquipment / getArmorInventoryList / getEquipmentAndArmor */
        public static Iterable<ItemStack> func_184214_aD(Entity e) { return e instanceof LivingEntity living ? living.getHandSlots() : List.of(); }
        public static Iterable<ItemStack> func_184193_aE(Entity e) { return e instanceof LivingEntity living ? living.getArmorSlots() : List.of(); }
        public static Iterable<ItemStack> func_184209_aF(Entity e) { return e instanceof LivingEntity living ? living.getAllSlots() : List.of(); }
    }

    static MovingObjectPosition trace(Entity e, double distance, float partialTicks) {
        Vec3 from = e.getEyePosition(partialTicks);
        HitResult hit = e.level().clip(new ClipContext(from, from.add(e.getViewVector(partialTicks).scale(distance)),
            ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, e));
        return MovingObjectPosition.of(hit);
    }

    public static final class OfLiving {
        /** getHeldItem (1.7.10) */
        public static Object func_70694_bm(LivingEntity e) { return orNull(e.getMainHandItem()); }
        /** getEquipmentInSlot (1.7.10) */
        public static Object func_71124_b(LivingEntity e, int slot) { return orNull(e.getItemBySlot(slot(slot))); }
        /** swingItem (1.7.10) */
        public static void func_71038_i(LivingEntity e) { e.swing(InteractionHand.MAIN_HAND); }
        /** canEntityBeSeen */
        public static boolean func_70685_l(LivingEntity e, Entity target) { return e.hasLineOfSight(target); }
        /** getRNG */
        public static RandomSource func_70681_au(LivingEntity e) { return e.getRandom(); }
        /** isPlayer */
        public static boolean func_70684_aJ(LivingEntity e) { return e instanceof Player; }
        /** isServerWorld */
        public static boolean func_70613_aW(LivingEntity e) { return e.isEffectiveAi(); }
        /** getPosition(partialTicks) (1.7.10) */
        public static Vec3 func_70666_h(LivingEntity e, float partialTicks) { return e.getPosition(partialTicks); }
        /** rayTrace (1.7.10) */
        public static MovingObjectPosition func_70614_a(LivingEntity e, double distance, float partialTicks) { return trace(e, distance, partialTicks); }
        /** isPotionActive / removePotionEffect (番号) */
        public static boolean func_82165_m(LivingEntity e, int id) { return effect(id).map(e::hasEffect).orElse(false); }
        public static void func_82170_o(LivingEntity e, int id) { effect(id).ifPresent(e::removeEffect); }
        public static void func_70618_n(LivingEntity e, int id) { effect(id).ifPresent(e::removeEffect); }
        /** isPotionActive / getActivePotionEffect / removePotionEffect */
        public static boolean func_70644_a(LivingEntity e, net.minecraft.world.effect.MobEffect effect) { return e.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect)); }
        public static Object func_70660_b(LivingEntity e, net.minecraft.world.effect.MobEffect effect) { return e.getEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect)); }
        public static void func_184589_d(LivingEntity e, net.minecraft.world.effect.MobEffect effect) { e.removeEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect)); }
        /** addPotionEffect */
        public static void func_70690_d(LivingEntity e, net.minecraft.world.effect.MobEffectInstance effect) { e.addEffect(effect); }
        /** clearActivePotions */
        public static void func_70674_bp(LivingEntity e) { e.removeAllEffects(); }
        /** moveEntityWithHeading / travel */
        public static void func_70612_e(LivingEntity e, float strafe, float forward) { e.travel(new Vec3(strafe, 0.0D, forward)); }
        public static void func_191986_a(LivingEntity e, float strafe, float up, float forward) { e.travel(new Vec3(strafe, up, forward)); }
        /** attemptTeleport */
        public static boolean func_184595_k(LivingEntity e, double x, double y, double z) { return e.randomTeleport(x, y, z, true); }
        /** knockBack */
        public static void func_70653_a(LivingEntity e, Entity from, float strength, double x, double z) { e.knockback(strength, x, z); }
        /** dismountEntity */
        public static void func_110145_l(LivingEntity e, Entity vehicle) { e.stopRiding(); }
        /** getAttributeMap */
        public static Object func_110140_aT(LivingEntity e) { return e.getAttributes(); }
        /** isOnTeam / isOnSameTeam */
        public static boolean func_142014_c(LivingEntity e, LivingEntity other) { return e.isAlliedTo(other); }
        /** limbSwing / limbSwingAmount / prevLimbSwingAmount */
        public static float field_70754_ba(LivingEntity e) { return e.walkAnimation.position(); }
        public static float field_184619_aG(LivingEntity e) { return e.walkAnimation.position(); }
        public static float field_70721_aZ(LivingEntity e) { return e.walkAnimation.speed(); }
        public static void field_70721_aZ(LivingEntity e, float v) { e.walkAnimation.setSpeed(v); }
        public static float field_70722_aY(LivingEntity e) { return e.walkAnimation.speed(0.0F); }
        public static float field_184618_aE(LivingEntity e) { return e.walkAnimation.speed(0.0F); }
        /** cameraPitch / prevCameraPitch */
        public static float field_70726_aT(LivingEntity e) { return 0.0F; }
        public static float field_70727_aS(LivingEntity e) { return 0.0F; }
        /** isJumping */
        public static boolean field_70703_bu(LivingEntity e) { return !e.onGround() && e.getDeltaMovement().y > 0.0D; }
        public static void field_70703_bu(LivingEntity e, boolean v) { e.setJumping(v); }
        /** dead */
        public static boolean field_70729_aU(LivingEntity e) { return e.isDeadOrDying(); }
        /** prevHealth */
        public static float field_70735_aL(LivingEntity e) { return e.getHealth(); }
        /** moveSpeed */
        public static float field_70746_aG(LivingEntity e) { return e.getSpeed(); }
        public static void field_70746_aG(LivingEntity e, float v) { e.setSpeed(v); }
        /** activeItemStack / activeItemStackUseCount */
        public static ItemStack field_184627_bm(LivingEntity e) { return e.getUseItem(); }
        public static int field_184628_bn(LivingEntity e) { return e.getUseItemRemainingTicks(); }
        /** ticksElytraFlying */
        public static int field_184629_bo(LivingEntity e) { return e.getFallFlyingTicks(); }
    }

    private static java.util.Optional<net.minecraft.core.Holder.Reference<net.minecraft.world.effect.MobEffect>> effect(int id) {
        // 昔の番号は 1 から、今は 0 から
        return BuiltInRegistries.MOB_EFFECT.getHolder(id - 1);
    }

    public static final class OfPlayer {
        /** inventory */
        public static Object field_71071_by(Player e) { return e.getInventory(); }
        /** capabilities */
        public static Abilities field_71075_bZ(Player e) { return e.getAbilities(); }
        /** foodStats */
        public static Object field_71100_bB(Player e) { return e.getFoodData(); }
        /** theInventoryEnderChest */
        public static Object field_71078_a(Player e) { return e.getEnderChestInventory(); }
        /** gameProfile */
        public static Object field_146106_i(Player e) { return e.getGameProfile(); }
        /** cooldownTracker */
        public static Object field_184832_bU(Player e) { return e.getCooldowns(); }
        /** sleeping / playerLocation / sleepTimer */
        public static boolean field_71083_bS(Player e) { return e.isSleeping(); }
        public static BlockPos field_71081_bT(Player e) { return e.getSleepingPos().orElse(null); }
        public static int field_71076_b(Player e) { return e.getSleepTimer(); }
        /** getUUID */
        public static String func_70005_c_(Player e) { return e.getGameProfile().getName(); }
        /** getCurrentEquippedItem (1.7.10) */
        public static Object func_71045_bC(Player e) { return orNull(e.getMainHandItem()); }
        /** getItemInUse / isUsingItem / getItemInUseCount / getItemInUseDuration */
        public static Object func_71011_bu(Player e) { return orNull(e.getUseItem()); }
        public static boolean func_71039_bw(Player e) { return e.isUsingItem(); }
        public static int func_71052_bv(Player e) { return e.getUseItemRemainingTicks(); }
        public static int func_71057_bx(Player e) { return e.getTicksUsingItem(); }
        /** stopUsingItem / clearItemInUse / setItemInUse */
        public static void func_71034_by(Player e) { e.releaseUsingItem(); }
        public static void func_71041_bz(Player e) { e.stopUsingItem(); }
        public static void func_71008_a(Player e, ItemStack stack, int duration) { e.startUsingItem(InteractionHand.MAIN_HAND); }
        /** isBlocking */
        public static boolean func_70632_aY(Player e) { return e.isBlocking(); }
        /** getCurrentArmor (0 = 靴) */
        public static Object func_82169_q(Player e, int slot) { return orNull(e.getInventory().getArmor(slot)); }
        /** destroyCurrentEquippedItem */
        public static void func_71028_bD(Player e) { e.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); }
        /** dropOneItem */
        public static Object func_71040_bB(Player e, boolean all) { return e.drop(e.getInventory().removeFromSelected(all), false, true); }
        /** closeScreen */
        public static void func_71053_j(Player e) { e.closeContainer(); }
        /** addExperience */
        public static void func_71023_q(Player e, int amount) { e.giveExperiencePoints(amount); }
        /** interactWith */
        public static boolean func_70998_m(Player e, Entity target) { return e.interactOn(target, InteractionHand.MAIN_HAND).consumesAction(); }
        /** displayGUIChest */
        public static void func_71007_a(Player e, Object inventory) { if (inventory instanceof net.minecraft.world.MenuProvider menu) e.openMenu(menu); }
        public static void func_180468_a(Player e, Object menu) { func_71007_a(e, menu); }
        /** canPlayerEdit */
        public static boolean func_82247_a(Player e, int x, int y, int z, int side, ItemStack stack) {
            return e.mayUseItemAt(new BlockPos(x, y, z), net.minecraft.core.Direction.from3DDataValue(side), stack == null ? ItemStack.EMPTY : stack);
        }
        /** canHarvestBlock */
        public static boolean func_146099_a(Player e, net.minecraft.world.level.block.Block block) { return e.hasCorrectToolForDrops(block.defaultBlockState()); }
        public static boolean func_184823_b(Player e, BlockState state) { return e.hasCorrectToolForDrops(state); }
        /** isInBed */
        public static boolean func_71065_l(Player e) { return e.isSleeping(); }
        public static boolean func_175143_p(Player e) { return e.isSleeping(); }
        /** getBedLocation */
        public static Object func_70997_bJ(Player e) {
            BlockPos pos = e instanceof ServerPlayer player ? player.getRespawnPosition() : null;
            return pos == null ? null : new jp.ngt.mccompat.ChunkCoordinates(pos.getX(), pos.getY(), pos.getZ());
        }
        public static BlockPos func_180470_cg(Player e) { return e instanceof ServerPlayer player ? player.getRespawnPosition() : null; }
        /** wakeUpPlayer */
        public static void func_70999_a(Player e, boolean immediately, boolean update, boolean spawn) { e.stopSleepInBed(immediately, update); }
        /** canUseCommandBlock */
        public static boolean func_189808_dh(Player e) { return e.canUseGameMasterBlocks(); }
        /** setGameType */
        public static void func_71033_a(Player e, GameType type) { if (e instanceof ServerPlayer player) player.setGameMode(type); }
        /** getHideCape */
        public static boolean func_82238_cc(Player e) { return !e.isModelPartShown(net.minecraft.world.entity.player.PlayerModelPart.CAPE); }
        /** getArmorVisibility */
        public static float func_82243_bO(Player e) { return e.getArmorCoverPercentage(); }
        /** getCommandSenderPosition */
        public static Object func_82114_b(Player e) { return new jp.ngt.mccompat.ChunkCoordinates(e.getBlockX(), net.minecraft.util.Mth.floor(e.getY() + 0.5D), e.getBlockZ()); }
        /** getBedOrientationInDegrees */
        public static float func_71051_bG(Player e) { return e.getBedOrientation() == null ? 0.0F : e.getBedOrientation().toYRot(); }
        /** speedInAir / speedOnGround */
        public static float field_71102_ce(Player e) { return 0.02F; }
        public static float field_71108_cd(Player e) { return (float) e.getAttributeValue(Attributes.MOVEMENT_SPEED); }
        /** playSound (1.7.10): 自分にも聞こえる */
        public static void func_85030_a(Player e, String name, float volume, float pitch) { SoundEvent sound = LegacySounds.find(name); if (sound != null) e.playNotifySound(sound, e.getSoundSource(), volume, pitch); }
        /** sendMessage (クライアントのプレイヤーも含む) */
        public static void func_145747_a(Player e, Component text) { e.sendSystemMessage(text); }
        /** sendStatusMessage */
        public static void func_146105_b(Player e, Component text) { e.sendSystemMessage(text); }
        public static void func_146105_b(Player e, Component text, boolean actionBar) { e.displayClientMessage(text, actionBar); }
        /** openGui (Forge) */
        public static void openGui(Player e, Object mod, int id, Level level, int x, int y, int z) { }
    }

    public static final class OfServerPlayer {
        /** theItemInWorldManager / interactionManager */
        public static Object field_71134_c(ServerPlayer e) { return e.gameMode; }
        /** mcServer */
        public static Object field_71133_b(ServerPlayer e) { return e.getServer(); }
        /** ping */
        public static int field_71138_i(ServerPlayer e) { return e.connection.latency(); }
        /** getServerForPlayer */
        public static Level func_71121_q(ServerPlayer e) { return e.serverLevel(); }
        /** sendContainerToPlayer */
        public static void func_71120_a(ServerPlayer e, net.minecraft.world.inventory.AbstractContainerMenu menu) { menu.sendAllDataToRemote(); }
        /** loadResourcePack */
        public static void func_147095_a(ServerPlayer e, String url) { }
    }

    public static final class OfItemEntity {
        /** health */
        public static int field_70291_e(ItemEntity e) { return 5; }
        /** age */
        public static int field_70292_b(ItemEntity e) { return e.getAge(); }
        /** delayBeforeCanPickup */
        public static int field_145804_b(ItemEntity e) { return e.hasPickUpDelay() ? 1 : 0; }
        public static void field_145804_b(ItemEntity e, int v) { e.setPickUpDelay(v); }
        /** getThrower */
        public static String func_145800_j(ItemEntity e) { return e.getOwner() == null ? null : e.getOwner().getName().getString(); }
        /** combineItems */
        public static boolean func_70289_a(ItemEntity e, ItemEntity other) { return false; }
    }

    public static final class OfAbilities {
        /** flySpeed / walkSpeed */
        public static float field_75096_f(Abilities a) { return a.getFlyingSpeed(); }
        public static void field_75096_f(Abilities a, float v) { a.setFlyingSpeed(v); }
        public static float field_75097_g(Abilities a) { return a.getWalkingSpeed(); }
        public static void field_75097_g(Abilities a, float v) { a.setWalkingSpeed(v); }
        public static void func_75092_a(Abilities a, float v) { a.setFlyingSpeed(v); }
    }

    public static final class OfInventory {
        /** currentItem */
        public static int field_70461_c(Inventory i) { return i.selected; }
        public static void field_70461_c(Inventory i, int v) { i.selected = v; }
        /** mainInventory。1.7.10 は配列、1.12.2 は get() も使う */
        public static Object field_70462_a(Inventory i) { return new Stacks(i.items); }
        /** armorInventory */
        public static Object field_70460_b(Inventory i) { return new Stacks(i.armor); }
        /** offHandInventory */
        public static Object field_184439_c(Inventory i) { return new Stacks(i.offhand); }
        /** getCurrentItem */
        public static Object func_70448_g(Inventory i) { return orNull(i.getSelected()); }
        /** getStackInSlot */
        public static Object func_70301_a(Inventory i, int slot) { return orNull(i.getItem(slot)); }
        /** setInventorySlotContents */
        public static void func_70299_a(Inventory i, int slot, ItemStack stack) { i.setItem(slot, stack == null ? ItemStack.EMPTY : stack); }
        /** decrStackSize */
        public static Object func_70298_a(Inventory i, int slot, int count) { return orNull(i.removeItem(slot, count)); }
        /** getInventoryName / getName */
        public static String func_145825_b(Inventory i) { return "container.inventory"; }
        public static String func_70005_c_(Inventory i) { return "container.inventory"; }
        /** openChest / closeChest */
        public static void func_70295_k_(Inventory i) { }
        public static void func_70305_f(Inventory i) { }
        /** hasItem */
        public static boolean func_146028_b(Inventory i, Item item) { return func_146029_c(i, item) >= 0; }
        /** getInventorySlotContainItem */
        public static int func_146029_c(Inventory i, Item item) {
            for (int slot = 0; slot < i.items.size(); slot++) {
                if (i.items.get(slot).is(item)) return slot;
            }
            return -1;
        }
        /** consumeInventoryItem */
        public static boolean func_146026_a(Inventory i, Item item) {
            int slot = func_146029_c(i, item);
            if (slot < 0) return false;
            i.items.get(slot).shrink(1);
            return true;
        }
        /** clearInventory (null = 全部) */
        public static int func_146027_a(Inventory i, Item item, int meta) {
            return i.clearOrCountMatchingItems(stack -> item == null || stack.is(item), -1, i.player.inventoryMenu.getCraftSlots());
        }
        /** getStrVsBlock */
        public static float func_146023_a(Inventory i, net.minecraft.world.level.block.Block block) { return i.getDestroySpeed(block.defaultBlockState()); }
        /** getTotalArmorValue */
        public static int func_70430_l(Inventory i) { return i.player.getArmorValue(); }
        /** getItemStack / setItemStack (カーソル) */
        public static Object func_70445_o(Inventory i) { return orNull(i.player.containerMenu.getCarried()); }
        public static void func_70437_b(Inventory i, ItemStack stack) { i.player.containerMenu.setCarried(stack == null ? ItemStack.EMPTY : stack); }
        /** changeCurrentItem */
        public static void func_70453_c(Inventory i, int direction) { i.swapPaint(direction); }
    }

    /** 配列としても一覧としても読める持ち物。空は null (1.7.10) */
    public static final class Stacks extends java.util.AbstractList<Object> {
        private final NonNullList<ItemStack> items;

        Stacks(NonNullList<ItemStack> items) {
            this.items = items;
        }

        @Override
        public Object get(int index) {
            return orNull(this.items.get(index));
        }

        @Override
        public Object set(int index, Object value) {
            ItemStack stack = ItemStackCompat.unwrap(value);
            ItemStack old = this.items.set(index, stack == null ? ItemStack.EMPTY : stack);
            return orNull(old);
        }

        @Override
        public int size() {
            return this.items.size();
        }
    }

    /** PlayerCompat (前からある包み) を受け取る側のため */
    static PlayerCompat compat(Player player) {
        return PlayerCompat.of(player);
    }
}
