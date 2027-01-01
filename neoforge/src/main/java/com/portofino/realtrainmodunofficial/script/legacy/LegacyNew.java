package com.portofino.realtrainmodunofficial.script.legacy;

import jp.ngt.mccompat.LegacyBlockIds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.ThrownExperienceBottle;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** 旧版の引数での new */
final class LegacyNew {
    private static final Map<Class<?>, Block> TILES = new HashMap<>();

    private LegacyNew() {
    }

    /** 引数が昔と違う種類か */
    static boolean handles(Class<?> type) {
        return Entity.class.isAssignableFrom(type) || BlockEntity.class.isAssignableFrom(type) || Goal.class.isAssignableFrom(type)
            || type == AttributeModifier.class || type == SimpleContainer.class || type == Explosion.class || type == MerchantOffer.class;
    }

    /** 作れなければ null */
    static Object create(Class<?> type, Object[] a) {
        if (Entity.class.isAssignableFrom(type)) return a.length > 0 && LegacyValues.unwrap(a[0]) instanceof Level level ? entity(type, level, a) : null;
        if (BlockEntity.class.isAssignableFrom(type)) return a.length == 0 ? tile(type) : null;
        if (type == AttributeModifier.class && a.length >= 3) return modifier(a);
        // (名前, 名前を付けたか, 数)
        if (type == SimpleContainer.class && a.length == 3) return new SimpleContainer(whole(a[2]));
        if (type == Explosion.class && a.length >= 6) return new Explosion((Level) LegacyValues.unwrap(a[0]), a[1] == null ? null : (Entity) LegacyValues.unwrap(a[1]), real(a[2]), real(a[3]), real(a[4]), (float) real(a[5]),
            a.length > 6 && Boolean.TRUE.equals(a[6]), a.length > 7 && !Boolean.TRUE.equals(a[7]) ? Explosion.BlockInteraction.KEEP : Explosion.BlockInteraction.DESTROY);
        if (type == MerchantOffer.class && a.length >= 2) return offer(a);
        return Goal.class.isAssignableFrom(type) ? goal(type, a) : null;
    }

    private static double real(Object value) {
        return ((Number) value).doubleValue();
    }

    private static int whole(Object value) {
        return (int) Math.floor(real(value));
    }

    private static boolean number(Object[] a, int n) {
        return n < a.length && a[n] instanceof Number;
    }

    private static <T> T as(Object value, Class<T> type) {
        Object result = LegacyValues.convert(value, type);
        return result == LegacyValues.FAILED ? null : type.cast(result);
    }

    private static Object entity(Class<?> type, Level level, Object[] a) {
        boolean at = number(a, 1) && number(a, 2) && number(a, 3);
        if (type == ItemFrame.class || type == Painting.class || type == LeashFenceKnotEntity.class) return hanging(type, level, a, at);
        if (type == FallingBlockEntity.class && at && a.length > 4) {
            Object value = LegacyValues.unwrap(a[4]);
            BlockState state = value instanceof BlockState given ? given : LegacyBlockIds.state(LegacyBlockIds.id((Block) value), number(a, 5) ? whole(a[5]) : 0);
            return place(falling(level, state == null ? ((Block) value).defaultBlockState() : state), a);
        }
        EntityType<?> kind = type == AbstractArrow.class ? EntityType.ARROW : type == LightningBolt.class ? EntityType.LIGHTNING_BOLT : LegacyCreatureMembers.TypeStatics.type(type, level);
        if (kind == null || a.length > 1 && !at && !(LegacyValues.unwrap(a[1]) instanceof LivingEntity) && type != Villager.class && type != net.minecraft.world.entity.item.PrimedTnt.class) return null;
        if (at && a.length > 4 && !(ThrownPotion.class == type || type == LightningBolt.class || AbstractHurtingProjectile.class.isAssignableFrom(type))) return null;
        Entity entity = kind.create(level);
        if (at) place(entity, a);
        if (entity instanceof LightningBolt bolt) bolt.setVisualOnly(a.length > 4 && Boolean.TRUE.equals(a[4]));
        if (entity instanceof Villager villager && number(a, 1)) LegacyCreatureMembers.OfVillagerData.job(villager, whole(a[1]));
        LivingEntity shooter = a.length > 1 && LegacyValues.unwrap(a[1]) instanceof LivingEntity living ? living : null;
        if (entity instanceof Projectile projectile) shoot(projectile, shooter, a, at);
        return entity;
    }

    private static Entity place(Entity entity, Object[] a) {
        entity.moveTo(real(a[1]), real(a[2]), real(a[3]), entity.getYRot(), entity.getXRot());
        entity.setOldPosAndRot();
        return entity;
    }

    private static FallingBlockEntity falling(Level level, BlockState state) {
        FallingBlockEntity entity = EntityType.FALLING_BLOCK.create(level);
        net.minecraft.nbt.CompoundTag tag = entity.saveWithoutId(new net.minecraft.nbt.CompoundTag());
        tag.put("BlockState", net.minecraft.nbt.NbtUtils.writeBlockState(state));
        entity.load(tag);
        return entity;
    }

    private static void shoot(Projectile projectile, LivingEntity shooter, Object[] a, boolean at) {
        if (projectile instanceof AbstractHurtingProjectile ball && a.length >= 5) {
            int n = at ? 4 : 2;
            double spread = shooter == null ? 0.0D : 0.4D;
            Vec3 way = new Vec3(real(a[n]) + ball.getRandom().nextGaussian() * spread, real(a[n + 1]) + ball.getRandom().nextGaussian() * spread, real(a[n + 2]) + ball.getRandom().nextGaussian() * spread);
            ball.accelerationPower = 0.1D;
            ball.setDeltaMovement(way.normalize().scale(0.1D));
            if (shooter != null) {
                ball.setOwner(shooter);
                ball.moveTo(shooter.getX(), shooter.getY(), shooter.getZ(), shooter.getYRot(), shooter.getXRot());
            }
            return;
        }
        if (projectile instanceof ThrownPotion potion && a.length > (at ? 4 : 2)) {
            Object item = LegacyValues.unwrap(a[at ? 4 : 2]);
            potion.setItem(item instanceof ItemStack stack ? stack : jp.ngt.mccompat.LegacyItemForms.stack(Items.SPLASH_POTION, 1, whole(item)));
        }
        if (shooter == null) return;
        projectile.setOwner(shooter);
        // 右手の前から
        double yaw = Math.toRadians(shooter.getYRot());
        projectile.setPos(shooter.getX() - Math.cos(yaw) * 0.16D, shooter.getEyeY() - 0.1D, shooter.getZ() - Math.sin(yaw) * 0.16D);
        if (projectile instanceof ThrowableItemProjectile) {
            boolean bottle = projectile instanceof ThrownExperienceBottle, potion = projectile instanceof ThrownPotion;
            projectile.shootFromRotation(shooter, shooter.getXRot(), shooter.getYRot(), bottle || potion ? -20.0F : 0.0F, bottle ? 0.7F : potion ? 0.5F : 1.5F, 1.0F);
        } else if (number(a, 2)) {
            // 1.7.10 の矢: (世界, 撃つ人, 速さ)
            projectile.shootFromRotation(shooter, shooter.getXRot(), shooter.getYRot(), 0.0F, (float) real(a[2]) * 1.5F, 1.0F);
            if (shooter instanceof net.minecraft.world.entity.player.Player && projectile instanceof AbstractArrow arrow) arrow.pickup = AbstractArrow.Pickup.ALLOWED;
        }
    }

    /** 1.7.10 は (x, y, z, 向き) で壁のブロック、1.12.2 は (位置, 向き) で手前 */
    private static Object hanging(Class<?> type, Level level, Object[] a, boolean at) {
        BlockPos pos = at ? BlockPos.containing(real(a[1]), real(a[2]), real(a[3])) : a.length > 1 ? as(a[1], BlockPos.class) : BlockPos.ZERO;
        if (type == LeashFenceKnotEntity.class) return new LeashFenceKnotEntity(level, pos);
        int n = at ? 4 : 2;
        if (a.length <= n) return type == ItemFrame.class ? EntityType.ITEM_FRAME.create(level) : EntityType.PAINTING.create(level);
        Direction side = at ? Direction.from2DDataValue(whole(a[n])) : as(a[n], Direction.class);
        if (at) pos = pos.relative(side);
        return type == ItemFrame.class ? new ItemFrame(level, pos, side) : Painting.create(level, pos, side).orElse(null);
    }

    /** 位置はまだ無い */
    private static synchronized Object tile(Class<?> type) {
        if (TILES.isEmpty()) {
            for (Block block : BuiltInRegistries.BLOCK) {
                if (block instanceof EntityBlock holder && BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals("minecraft")) {
                    BlockEntity tile = holder.newBlockEntity(BlockPos.ZERO, block.defaultBlockState());
                    if (tile != null) TILES.putIfAbsent(tile.getClass(), block);
                }
            }
        }
        Block block = TILES.get(type);
        return block == null ? null : ((EntityBlock) block).newBlockEntity(BlockPos.ZERO, block.defaultBlockState());
    }

    /** ([UUID], 名前, 量, 計算) */
    private static Object modifier(Object[] a) {
        int n = a.length - 3;
        UUID id = n > 0 ? as(a[0], UUID.class) : UUID.nameUUIDFromBytes(String.valueOf(a[0]).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return new AttributeModifier(LegacyGearMembers.id(id), real(a[n + 1]), AttributeModifier.Operation.BY_ID.apply(whole(a[n + 2])));
    }

    /** (買う物, [買う物2], 売る物, [使った回数, 上限]) */
    private static Object offer(Object[] a) {
        int items = 0;
        while (items < Math.min(3, a.length) && !(a[items] instanceof Number)) items++;
        ItemStack first = stack(a[0]), second = items > 2 ? stack(a[1]) : ItemStack.EMPTY, sell = stack(a[items - 1]);
        boolean limited = a.length > items + 1;
        return new MerchantOffer(new ItemCost(first.getItemHolder(), first.getCount(), net.minecraft.core.component.DataComponentPredicate.EMPTY),
            second.isEmpty() ? Optional.empty() : Optional.of(new ItemCost(second.getItemHolder(), second.getCount(), net.minecraft.core.component.DataComponentPredicate.EMPTY)),
            sell, limited ? whole(a[items]) : 0, limited ? whole(a[items + 1]) : 7, 1, 0.0F);
    }

    private static ItemStack stack(Object value) {
        if (LegacyValues.unwrap(value) instanceof ItemStack stack) return stack;
        Item item = as(value, Item.class);
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    private static Object goal(Class<?> type, Object[] a) {
        if (a.length == 0 || !(LegacyValues.unwrap(a[0]) instanceof PathfinderMob mob)) return null;
        boolean target = a.length > 1 && as(a[1], Class.class) != null;
        // (生き物, 相手の種類, 速さ, 見失っても追うか)
        if (type == MeleeAttackGoal.class && target && a.length == 4) return new MeleeAttackGoal(mob, real(a[2]), Boolean.TRUE.equals(a[3]));
        if (type == HurtByTargetGoal.class && a.length >= 2) return Boolean.TRUE.equals(a[1]) ? new HurtByTargetGoal(mob).setAlertOthers() : new HurtByTargetGoal(mob);
        if (type == TemptGoal.class && a.length == 4) {
            boolean item = LegacyValues.unwrap(a[2]) instanceof Item;
            Item food = item ? as(a[2], Item.class) : null;
            var foods = item ? java.util.Set.of(food) : java.util.Set.copyOf((java.util.Collection<?>) as(a[3], java.util.Collection.class));
            return new TemptGoal(mob, real(a[1]), stack -> foods.contains(stack.getItem()), Boolean.TRUE.equals(a[item ? 3 : 2]));
        }
        if (type == NearestAttackableTargetGoal.class && target && number(a, 2)) return attack(mob, as(a[1], Class.class), whole(a[2]), a.length > 3 && Boolean.TRUE.equals(a[3]), a.length > 4 && Boolean.TRUE.equals(a[4]));
        return null;
    }

    @SuppressWarnings("unchecked")
    private static Object attack(PathfinderMob mob, Class<?> target, int chance, boolean sight, boolean near) {
        return new NearestAttackableTargetGoal<>(mob, (Class<LivingEntity>) target, chance, sight, near, null);
    }
}
