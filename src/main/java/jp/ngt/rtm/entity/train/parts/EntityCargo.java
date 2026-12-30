package jp.ngt.rtm.entity.train.parts;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents;
import jp.ngt.rtm.entity.vehicle.EntityVehicleBase;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** jp.ngt.rtm.entity.train.parts.EntityCarg */
public abstract class EntityCargo extends EntityVehiclePart {
    private static final EntityDataAccessor<Byte> CARGO_ID =
        SynchedEntityData.defineId(EntityCargo.class, EntityDataSerializers.BYTE);

    protected ItemStack itemCargo = ItemStack.EMPTY;

    public EntityCargo(EntityType<?> type, Level level) {
        super(type, level);
    }

    protected void setItem(ItemStack stack) {
        if (stack.getCount() > 1) {
            stack.setCount(1);
        }
        this.itemCargo = stack;
    }

    public ItemStack getCargoItem() {
        return this.itemCargo;
    }

    /** initialization constructor */
    public void initPlaced(ItemStack stack) {
        this.setItem(stack);
        this.isIndependent = true;
    }

    /** 貨車に積む。stack は荷台の枠と同じ実体で、中身の変更がそのまま枠に反映される。 */
    public void initLoaded(EntityVehicleBase<?> vehicle, ItemStack stack, float z, byte slot) {
        this.setItem(stack);
        this.setVehicle(vehicle);
        this.setPartPos(0.0F, 0.0F, z);
        this.setCargoId(slot);
    }

    @Override
    public void updatePartPos(EntityVehicleBase<?> vehicle) {
        super.updatePartPos(vehicle);
        this.setYRot(vehicle.getYRot());
        this.setXRot(vehicle.getXRot());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CARGO_ID, (byte) 0);
    }

    public byte getCargoId() {
        return this.entityData.get(CARGO_ID);
    }

    public void setCargoId(byte id) {
        this.entityData.set(CARGO_ID, id);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        if (nbt.contains("ContainerItem")) {
            this.itemCargo = ItemStack.parseOptional(this.registryAccess(), nbt.getCompound("ContainerItem"));
        }
        this.setCargoId(nbt.getByte("cargoId"));
        this.readCargoFromItem();
        super.readAdditionalSaveData(nbt);
    }

    protected abstract void readCargoFromNBT(CompoundTag nbt);

    public void readCargoFromItem() {
        CompoundTag nbt = this.itemCargo.get(RealTrainModUnofficialComponents.CARGO_DATA.get());
        if (nbt != null) {
            this.readCargoFromNBT(nbt);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        this.writeCargoToItem();
        if (!this.itemCargo.isEmpty()) {
            nbt.put("ContainerItem", this.itemCargo.save(this.registryAccess()));
        }
        nbt.putByte("cargoId", this.getCargoId());
        super.addAdditionalSaveData(nbt);
    }

    protected abstract void writeCargoToNBT(CompoundTag nbt);

    public void writeCargoToItem() {
        if (this.itemCargo.isEmpty()) {
            return;
        }
        CompoundTag nbt = this.itemCargo.getOrDefault(
            RealTrainModUnofficialComponents.CARGO_DATA.get(), new CompoundTag()).copy();
        this.writeCargoToNBT(nbt);
        this.itemCargo.set(RealTrainModUnofficialComponents.CARGO_DATA.get(), nbt);
    }

    @Override
    public void onLoadVehicle() {
    }

    /** attackEntityFrom: outer player item */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source) || !this.isAlive()) {
            return false;
        }
        if (!source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) && source.getEntity() instanceof Player player) {
            if (!this.level().isClientSide() && (this.isIndependent || this.getVehicle() == null)) {
                this.discard();
                if (!player.getAbilities().instabuild) {
                    this.dropCargoItem();
                }
            }
            return true;
        }
        return false;
    }

    /** ★ world save class EntityVehiclePart / … */
    @Override
    public boolean shouldBeSaved() {
        return this.isIndependent || super.shouldBeSaved();
    }

    /** check */
    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isRemoved();
    }

    @Override
    public boolean isAttackable() {
        return true;
    }

    protected void dropCargoItem() {
        this.writeCargoToItem();
        if (!this.itemCargo.isEmpty()) {
            this.spawnAtLocation(this.itemCargo, 1.0F);
        }
    }
}
