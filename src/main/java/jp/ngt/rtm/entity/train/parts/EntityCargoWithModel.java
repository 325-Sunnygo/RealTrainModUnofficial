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
    }

    @Override
    protected void writeCargoToNBT(CompoundTag nbt) {
        nbt.putString("ModelId", this.getModelId());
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
}
