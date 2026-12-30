package jp.ngt.rtm.entity.train.parts;

import com.portofino.realtrainmodunofficial.cargo.CargoDefinition;
import com.portofino.realtrainmodunofficial.cargo.CargoRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** model EntityCargoWithModel */
public abstract class EntityCargoWithModel extends EntityCargo {
    private static final EntityDataAccessor<String> MODEL_ID =
        SynchedEntityData.defineId(EntityCargoWithModel.class, EntityDataSerializers.STRING);

    public EntityCargoWithModel(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MODEL_ID, "");
    }

    public String getModelId() {
        return this.entityData.get(MODEL_ID);
    }

    public void setModelId(String id) {
        this.entityData.set(MODEL_ID, id == null ? "" : id);
    }

    /** model set ( return) */
    public CargoDefinition getDefinition() {
        String id = this.getModelId();
        // パックが無いモデルは null (本家のダミー)。未設定のときだけ既定のモデルにする
        return id.isEmpty() ? CargoRegistry.getDefault(this.getKind()) : CargoRegistry.getById(id);
    }

    protected abstract CargoDefinition.Kind getKind();

    @Override
    protected void readCargoFromNBT(CompoundTag nbt) {
        this.setModelId(nbt.getString("ModelId"));
        this.resourceState.readFromNBT(nbt.getCompound("State"));
    }

    @Override
    protected void writeCargoToNBT(CompoundTag nbt) {
        nbt.putString("ModelId", this.getModelId());
        nbt.put("State", this.resourceState.writeToNBT());
    }

    /** right model */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isShiftKeyDown()) {
            if (this.level().isClientSide()) {
                com.portofino.realtrainmodunofficial.ClientHooks.openCargoModelScreen(this.getId());
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        return InteractionResult.PASS;
    }

    /** 中クリック: 同じモデル・色・DataMap のアイテム (中身は入らない) */
    @Override
    public net.minecraft.world.item.ItemStack getPickResult() {
        net.minecraft.world.item.ItemStack stack = jp.ngt.rtm.item.ItemCargo.create(
            com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.ITEM_CARGO.get(),
            this.getKind() == CargoDefinition.Kind.FIREARM ? 1 : 0);
        CompoundTag nbt = new CompoundTag();
        nbt.putString("ModelId", this.getModelId());
        nbt.put("State", this.resourceState.writeToNBT());
        stack.set(com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents.CARGO_DATA.get(), nbt);
        return stack;
    }

    // ---- 本家 EntityCargoWithModel のメソッド ----

    private final jp.ngt.rtm.modelpack.state.ResourceState resourceState =
            new jp.ngt.rtm.modelpack.state.ResourceState(this, this::getModelName, () -> null);

    public jp.ngt.rtm.modelpack.state.ResourceState getResourceState() {
        return this.resourceState;
    }

    /** 今の色と DataMap を、この貨物を見始めたプレイヤーへ渡す */
    @Override
    public void startSeenByPlayer(net.minecraft.server.level.ServerPlayer player) {
        super.startSeenByPlayer(player);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
            new com.portofino.realtrainmodunofficial.network.VehicleStatePayload(this.getId(), this.resourceState.writeToNBT(true)));
    }

    /** パック名を含まないモデル名 */
    public String getModelName() {
        String id = this.getModelId();
        return id.substring(id.lastIndexOf(':') + 1);
    }

    public int[] getPos() {
        return new int[]{this.getId(), -1, 0};
    }

    public int[] getSelectorPos() {
        return this.getPos();
    }
}
