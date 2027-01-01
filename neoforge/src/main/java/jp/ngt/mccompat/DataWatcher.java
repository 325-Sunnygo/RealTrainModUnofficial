package jp.ngt.mccompat;

import com.portofino.realtrainmodunofficial.entity.CarEntity;
import jp.ngt.ngtlib.NGTCore;
import jp.ngt.ngtlib.network.PacketWatcher;
import jp.ngt.rtm.entity.EntityBullet;
import jp.ngt.rtm.entity.EntityInstalledObject;
import jp.ngt.rtm.entity.npc.EntityMotorman;
import jp.ngt.rtm.entity.npc.EntityNPC;
import jp.ngt.rtm.entity.train.EntityBogie;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.parts.EntityArtillery;
import jp.ngt.rtm.entity.train.parts.EntityCargo;
import jp.ngt.rtm.entity.train.parts.EntityCargoWithModel;
import jp.ngt.rtm.entity.train.parts.EntityFloor;
import jp.ngt.rtm.entity.train.parts.EntityVehiclePart;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import java.util.function.Function;

/** 1.7.10: 番号で読み書きする同期の値 */
@SuppressWarnings("unused")
public final class DataWatcher {
    private record Slot<E>(Class<E> type, int id, Function<E, Object> read, BiConsumer<E, Object> write) {
    }

    private static final List<Slot<?>> SLOTS = new ArrayList<>();
    /** スクリプトが足した番号 */
    private static final Map<Entity, Map<Integer, Object>> ADDED = new WeakHashMap<>();

    static {
        slot(Entity.class, 0, e -> (byte) ((e.isOnFire() ? 1 : 0) | (e.isShiftKeyDown() ? 2 : 0) | (e.isPassenger() ? 4 : 0) | (e.isSprinting() ? 8 : 0) | (e instanceof LivingEntity living && living.isUsingItem() ? 16 : 0) | (e.isInvisible() ? 32 : 0)), (e, v) -> {
            int flags = integer(v);
            e.setSharedFlagOnFire((flags & 1) != 0);
            e.setShiftKeyDown((flags & 2) != 0);
            e.setSprinting((flags & 8) != 0);
            e.setInvisible((flags & 32) != 0);
        });
        slot(Entity.class, 1, e -> (short) e.getAirSupply(), (e, v) -> e.setAirSupply(integer(v)));
        slot(LivingEntity.class, 6, LivingEntity::getHealth, (e, v) -> e.setHealth(number(v).floatValue()));
        slot(LivingEntity.class, 7, e -> e.getActiveEffects().isEmpty() ? 0 : net.minecraft.world.item.alchemy.PotionContents.getColor(e.getActiveEffects()) & 0xFFFFFF, (e, v) -> { });
        slot(LivingEntity.class, 8, e -> flag(!e.getActiveEffects().isEmpty() && e.getActiveEffects().stream().allMatch(net.minecraft.world.effect.MobEffectInstance::isAmbient)), (e, v) -> { });
        slot(LivingEntity.class, 9, e -> (byte) e.getArrowCount(), (e, v) -> e.setArrowCount(integer(v)));
        slot(LivingEntity.class, 10, e -> e.hasCustomName() ? e.getCustomName().getString() : "", (e, v) -> e.setCustomName(v.toString().isEmpty() ? null : Component.literal(v.toString())));
        slot(LivingEntity.class, 11, e -> flag(e.isCustomNameVisible()), (e, v) -> e.setCustomNameVisible(integer(v) != 0));
        slot(Player.class, 17, Player::getAbsorptionAmount, (e, v) -> e.setAbsorptionAmount(number(v).floatValue()));
        slot(Player.class, 18, Player::getScore, (e, v) -> e.setScore(integer(v)));
        slot(AgeableMob.class, 12, AgeableMob::getAge, (e, v) -> e.setAge(integer(v)));
        slot(TamableAnimal.class, 16, e -> (byte) ((e.isInSittingPose() ? 1 : 0) | (e.isTame() ? 4 : 0)), (e, v) -> {
            e.setInSittingPose((integer(v) & 1) != 0);
            e.setTame((integer(v) & 4) != 0, false);
        });
        slot(Wolf.class, 18, Wolf::getHealth, (e, v) -> e.setHealth(number(v).floatValue()));
        slot(Wolf.class, 19, e -> flag(e.isInterested()), (e, v) -> e.setIsInterested(integer(v) != 0));
        slot(Wolf.class, 20, e -> (byte) e.getCollarColor().getId(), (e, v) -> { });
        slot(Sheep.class, 16, e -> (byte) (e.getColor().getId() | (e.isSheared() ? 16 : 0)), (e, v) -> {
            e.setColor(DyeColor.byId(integer(v) & 15));
            e.setSheared((integer(v) & 16) != 0);
        });
        slot(Creeper.class, 16, e -> (byte) e.getSwellDir(), (e, v) -> e.setSwellDir(integer(v)));
        slot(Creeper.class, 17, e -> flag(e.isPowered()), (e, v) -> { });
        slot(Creeper.class, 18, e -> flag(e.isIgnited()), (e, v) -> { if (integer(v) != 0) e.ignite(); });
        slot(Zombie.class, 12, e -> flag(e.isBaby()), (e, v) -> e.setBaby(integer(v) != 0));
        slot(Zombie.class, 13, e -> flag(e instanceof net.minecraft.world.entity.monster.ZombieVillager), (e, v) -> { });
        slot(Zombie.class, 14, e -> flag(e instanceof net.minecraft.world.entity.monster.ZombieVillager villager && villager.isConverting()), (e, v) -> { });
        slot(Slime.class, 16, e -> (byte) e.getSize(), (e, v) -> e.setSize(integer(v), true));
        slot(Ghast.class, 16, e -> flag(e.isCharging()), (e, v) -> e.setCharging(integer(v) != 0));
        slot(Spider.class, 16, e -> flag(e.isClimbing()), (e, v) -> e.setClimbing(integer(v) != 0));
        slot(Bat.class, 16, e -> flag(e.isResting()), (e, v) -> e.setResting(integer(v) != 0));
        slot(IronGolem.class, 16, e -> flag(e.isPlayerCreated()), (e, v) -> e.setPlayerCreated(integer(v) != 0));
        slot(EnderMan.class, 16, e -> e.getCarriedBlock() == null ? (short) 0 : (short) LegacyBlockIds.id(e.getCarriedBlock().getBlock()), (e, v) -> e.setCarriedBlock(integer(v) == 0 ? null : LegacyBlockIds.block(integer(v)).defaultBlockState()));
        slot(EnderMan.class, 17, e -> e.getCarriedBlock() == null ? (byte) 0 : (byte) LegacyBlockIds.meta(e.getCarriedBlock()), (e, v) -> { });
        slot(EnderMan.class, 18, e -> flag(e.isCreepy()), (e, v) -> { });
        slot(ItemEntity.class, 10, ItemEntity::getItem, (e, v) -> e.setItem((ItemStack) v));
        slot(ItemFrame.class, 2, ItemFrame::getItem, (e, v) -> e.setItem((ItemStack) v));
        slot(ItemFrame.class, 3, e -> (byte) e.getRotation(), (e, v) -> e.setRotation(integer(v)));
        slot(VehicleEntity.class, 17, VehicleEntity::getHurtTime, (e, v) -> e.setHurtTime(integer(v)));
        slot(VehicleEntity.class, 18, VehicleEntity::getHurtDir, (e, v) -> e.setHurtDir(integer(v)));
        slot(VehicleEntity.class, 19, VehicleEntity::getDamage, (e, v) -> e.setDamage(number(v).floatValue()));
        // RTM
        slot(EntityTrainBase.class, 20, EntityTrainBase.DATA_MODEL_NAME);
        slot(EntityTrainBase.class, 21, EntityTrainBase.DATA_BOGIE0);
        slot(EntityTrainBase.class, 22, EntityTrainBase.DATA_BOGIE1);
        slot(EntityTrainBase.class, 23, EntityTrainBase.DATA_FORMATION);
        slot(EntityTrainBase.class, 24, EntityTrainBase.DATA_BYTE_ARRAY);
        slot(EntityTrainBase.class, 25, EntityTrainBase.DATA_SPEED);
        slot(EntityTrainBase.class, 26, EntityTrainBase.DATA_CAB_DIR);
        slot(EntityBogie.class, 20, EntityBogie.TRAIN_ID);
        slot(EntityBogie.class, 21, e -> flag(e.isFront()), (e, v) -> e.setFront(integer(v) != 0));
        slot(EntityBogie.class, 22, EntityBogie::getBogieId, (e, v) -> e.setBogieId((byte) integer(v)));
        slot(CarEntity.class, 20, CarEntity.DATA_VEHICLE_ID);
        slot(CarEntity.class, 21, CarEntity.DATA_SPEED);
        slot(CarEntity.class, 22, e -> flag(e.onGround()), (e, v) -> e.setOnGround(integer(v) != 0));
        slot(CarEntity.class, 23, e -> e.rotationRoll, (e, v) -> e.rotationRoll = number(v).floatValue());
        slot(EntityInstalledObject.class, 20, EntityInstalledObject.DATA_MODEL_NAME);
        slot(EntityVehiclePart.class, 20, EntityVehiclePart.DATA_VEHICLE);
        slot(EntityVehiclePart.class, 21, EntityVehiclePart.DATA_VEC_X);
        slot(EntityVehiclePart.class, 22, EntityVehiclePart.DATA_VEC_Y);
        slot(EntityVehiclePart.class, 23, EntityVehiclePart.DATA_VEC_Z);
        slot(EntityFloor.class, 24, EntityFloor.DATA_SEAT_TYPE);
        slot(EntityCargo.class, 24, EntityCargo.CARGO_ID);
        slot(EntityCargoWithModel.class, 27, EntityCargoWithModel.MODEL_ID);
        slot(EntityArtillery.class, 28, EntityArtillery.AMMO);
        slot(EntityNPC.class, 20, EntityNPC.MODEL_ID);
        slot(EntityNPC.class, 21, e -> flag(e.getEntityData().get(EntityNPC.USE_ITEM)), (e, v) -> e.getEntityData().set(EntityNPC.USE_ITEM, integer(v) != 0));
        slot(EntityNPC.class, 22, EntityNPC.MENU);
        slot(EntityMotorman.class, 30, EntityMotorman.DIAGRAM);
        slot(EntityBullet.class, 16, EntityBullet.BREAKABLE);
        slot(EntityBullet.class, 17, EntityBullet.AMMO_TYPE);
    }

    private static <E> void slot(Class<E> type, int id, Function<E, Object> read, BiConsumer<E, Object> write) {
        SLOTS.addFirst(new Slot<>(type, id, read, write));
    }

    private static <E extends Entity, T> void slot(Class<E> type, int id, EntityDataAccessor<T> accessor) {
        slot(type, id, e -> e.getEntityData().get(accessor), (e, v) -> e.getEntityData().set(accessor, fit(e.getEntityData().get(accessor), v)));
    }

    /** 今の値と同じ数の型へ */
    @SuppressWarnings("unchecked")
    private static <T> T fit(T now, Object value) {
        if (now instanceof Byte) return (T) (Object) number(value).byteValue();
        if (now instanceof Integer) return (T) (Object) number(value).intValue();
        if (now instanceof Float) return (T) (Object) number(value).floatValue();
        return (T) (now instanceof String ? value.toString() : value);
    }

    private static Number number(Object value) { return value instanceof Number number ? number : value instanceof Boolean flag ? flag ? 1 : 0 : 0; }
    private static int integer(Object value) { return number(value).intValue(); }
    private static byte flag(boolean value) { return (byte) (value ? 1 : 0); }

    private final Entity entity;

    public DataWatcher(Object entity) { this.entity = EntityCompatUtil.unwrapEntity(entity); }

    private Map<Integer, Object> added() {
        synchronized (ADDED) {
            return ADDED.computeIfAbsent(this.entity, key -> new TreeMap<>());
        }
    }

    @SuppressWarnings("unchecked")
    private Slot<Entity> slot(int id) {
        for (Slot<?> slot : SLOTS) if (slot.id == id && slot.type.isInstance(this.entity)) return (Slot<Entity>) slot;
        return null;
    }

    private Object value(int id) {
        Slot<Entity> slot = this.slot(id);
        return slot != null ? slot.read.apply(this.entity) : this.added().get(id);
    }

    private static Object plain(Object value) {
        Object found = value instanceof ItemStackCompat ? ItemStackCompat.unwrap(value) : value;
        return found instanceof Double number && number == Math.rint(number) ? (Object) number.intValue() : found;
    }

    /** addObject, updateObject */
    public void func_75682_a(int id, Object value) {
        if (this.slot(id) == null) this.added().putIfAbsent(id, plain(value));
    }
    public void func_75692_b(int id, Object value) {
        Slot<Entity> slot = this.slot(id);
        Object given = plain(value);
        if (slot != null) {
            slot.write.accept(this.entity, given);
            return;
        }
        Object now = this.added().get(id);
        Object next = now == null ? given : fit(now, given);
        this.added().put(id, next);
        if (!next.equals(now) && !this.entity.level().isClientSide()) NGTCore.NETWORK_WRAPPER.sendToAll(new PacketWatcher(this.entity, id, next));
    }
    /** 見え始めた人へ */
    public static void sendAdded(Entity entity, net.minecraft.server.level.ServerPlayer player) {
        Map<Integer, Object> added;
        synchronized (ADDED) {
            added = ADDED.get(entity);
        }
        if (added != null) added.forEach((id, value) -> NGTCore.NETWORK_WRAPPER.sendTo(new PacketWatcher(entity, id, value), player));
    }
    /** サーバーから届いた値 */
    public void receive(int id, Object value) { this.added().put(id, value); }
    /** addObjectByDataType: 0 byte ～ 6 座標 */
    public void func_82709_a(int id, int type) {
        this.func_75682_a(id, switch (type) {
            case 0 -> (byte) 0;
            case 1 -> (short) 0;
            case 3 -> 0.0F;
            case 4 -> "";
            case 5 -> ItemStack.EMPTY;
            case 6 -> BlockPos.ZERO;
            default -> 0;
        });
    }
    public byte func_75683_a(int id) { return number(this.value(id)).byteValue(); }
    public short func_75693_b(int id) { return number(this.value(id)).shortValue(); }
    public int func_75679_c(int id) { return integer(this.value(id)); }
    public float func_111145_d(int id) { return number(this.value(id)).floatValue(); }
    public String func_75681_e(int id) { Object value = this.value(id); return value == null ? "" : value.toString(); }
    public Object func_82710_f(int id) { return this.value(id) instanceof ItemStack stack && !stack.isEmpty() ? new ItemStackCompat(stack) : null; }
    /** setObjectWatched, hasChanges, getIsBlank */
    public void func_82708_h(int id) { Object value = this.added().get(id); if (value != null && !this.entity.level().isClientSide()) NGTCore.NETWORK_WRAPPER.sendToAll(new PacketWatcher(this.entity, id, value)); }
    public boolean func_75684_a() { return this.entity.getEntityData().isDirty(); }
    public boolean func_92085_d() { return false; }
    public void func_111144_e() { }
    public List<Watchable> func_75688_b() { return this.func_75685_c(); }
    public List<Watchable> func_75685_c() {
        Map<Integer, Watchable> result = new LinkedHashMap<>();
        for (int id = 0; id < 32; id++) { Object value = this.value(id); if (value != null) result.put(id, new Watchable(type(value), id, value)); }
        return new ArrayList<>(result.values());
    }
    public void func_75687_a(List<?> values) { values.forEach(each -> { if (each instanceof Watchable watch) this.func_75692_b(watch.func_75672_a(), watch.func_75669_b()); }); }
    public void func_151509_a(Object buffer) { func_151507_a(this.func_75685_c(), buffer); }

    public static void func_151507_a(List<?> values, Object buffer) { PacketWatcher.write(values, (io.netty.buffer.ByteBuf) buffer); }
    public static List<Watchable> func_151508_b(Object buffer) { return PacketWatcher.read((io.netty.buffer.ByteBuf) buffer); }

    public static int type(Object value) {
        return switch (value) {
            case Byte ignored -> 0;
            case Short ignored -> 1;
            case Integer ignored -> 2;
            case Float ignored -> 3;
            case ItemStack ignored -> 5;
            case BlockPos ignored -> 6;
            default -> 4;
        };
    }

    /** WatchableObject */
    public static final class Watchable {
        private final int type, id;
        private Object value;
        private boolean watched = true;
        public Watchable(int type, int id, Object value) { this.type = type; this.id = id; this.value = value; }
        public int func_75672_a() { return this.id; }
        public void func_75673_a(Object value) { this.value = value; }
        public Object func_75669_b() { return this.value; }
        public int func_75674_c() { return this.type; }
        public boolean func_75670_d() { return this.watched; }
        public void func_75671_a(boolean watched) { this.watched = watched; }
    }
}
