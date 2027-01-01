package jp.ngt.rtm.entity.train;

import com.portofino.realtrainmodunofficial.item.TrainItem;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import jp.ngt.rtm.entity.train.parts.EntityCargo;
import jp.ngt.rtm.entity.train.parts.EntityCargoWithModel;
import jp.ngt.rtm.item.ItemCargo;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 列車・貨車 */
public class EntityTrain extends EntityTrainBase {
    private static final int CARGO_SLOTS = 5;

    public final SimpleContainer cargo = new SimpleContainer(CARGO_SLOTS) {
        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public boolean stillValid(Player player) {
            return EntityTrain.this.isAlive() && EntityTrain.this.distanceToSqr(player) < 64.0D;
        }
    };
    /** 見た目だけ。保存しない */
    public final EntityCargo[] cargoEntities = new EntityCargo[CARGO_SLOTS];

    public EntityTrain(EntityType<?> type, Level level) {
        super(type, level);
    }

    public EntityTrain(Object world) {
        this(jp.ngt.rtm.entity.RTMEntities.TRAIN.get(), jp.ngt.ngtlib.block.BlockUtil.toLevel(world));
    }

    public boolean isFreightCar() {
        return TrainItem.accepts(TrainItem.Category.FREIGHT, VehicleRegistry.getById(this.getModelName()));
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isShiftKeyDown() || !this.isFreightCar()) {
            return super.interact(player, hand);
        }
        if (!this.level().isClientSide) {
            player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new HopperMenu(id, inventory, this.cargo),
                Component.literal("Inventory_FreightCar")));
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public void onVehicleUpdate() {
        super.onVehicleUpdate();
        if (this.level().isClientSide) {
            return;
        }
        for (int i = 0; i < CARGO_SLOTS; i++) {
            ItemStack stack = this.cargo.getItem(i);
            EntityCargo entity = this.cargoEntities[i];
            if (entity != null && (entity.isRemoved() || entity.getCargoItem() != stack)) {
                entity.discard();
                this.cargoEntities[i] = entity = null;
            }
            if (entity == null && stack.getItem() instanceof ItemCargo) {
                this.cargoEntities[i] = this.spawnCargo(i, stack);
            }
        }
    }

    private EntityCargo spawnCargo(int slot, ItemStack stack) {
        EntityCargo entity = ItemCargo.createCargoEntity(this.level(), ItemCargo.getVariant(stack));
        entity.initLoaded(this, stack, 8.0F - slot * 4.0F, (byte) slot);
        entity.readCargoFromItem();
        if (entity instanceof EntityCargoWithModel withModel && withModel.getDefinition() == null) {
            withModel.setModelId("");
        }
        entity.updatePartPos(this);
        this.level().addFreshEntity(entity);
        return entity;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean broken = super.hurt(source, amount);
        if (broken && !this.level().isClientSide) {
            this.writeCargo();
            for (ItemStack stack : this.cargo.removeAllItems()) {
                this.spawnAtLocation(stack, 1.0F);
            }
        }
        return broken;
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        if (this.level().isClientSide) {
            return;
        }
        this.writeCargo();
        for (int i = 0; i < CARGO_SLOTS; i++) {
            if (this.cargoEntities[i] != null) {
                this.cargoEntities[i].discard();
                this.cargoEntities[i] = null;
            }
        }
    }

    private void writeCargo() {
        for (EntityCargo entity : this.cargoEntities) {
            if (entity != null) {
                entity.writeCargoToItem();
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        this.writeCargo();
        ListTag list = new ListTag();
        for (int i = 0; i < CARGO_SLOTS; i++) {
            ItemStack stack = this.cargo.getItem(i);
            if (!stack.isEmpty()) {
                CompoundTag tag = new CompoundTag();
                tag.putByte("Slot", (byte) i);
                list.add(stack.save(this.registryAccess(), tag));
            }
        }
        if (!list.isEmpty()) {
            nbt.put("Items", list);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        ListTag list = nbt.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            int slot = tag.getByte("Slot");
            if (slot >= 0 && slot < CARGO_SLOTS) {
                this.cargo.setItem(slot, ItemStack.parseOptional(this.registryAccess(), tag));
            }
        }
    }
}
