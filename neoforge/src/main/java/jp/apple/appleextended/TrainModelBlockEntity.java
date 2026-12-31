package jp.apple.appleextended;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

/** 車両の置物の値 */
public class TrainModelBlockEntity extends SyncedBlockEntity {
    /** 位置 (ブロック)・回転 (度)・拡大率 */
    public record Placement(float x, float y, float z, float pitch, float yaw, float roll, float scale) {
        static final Placement DEFAULT = new Placement(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F);

        boolean isValid() {
            return Float.isFinite(this.x) && Float.isFinite(this.y) && Float.isFinite(this.z) && Float.isFinite(this.pitch)
                && Float.isFinite(this.yaw) && Float.isFinite(this.roll) && Float.isFinite(this.scale);
        }
    }

    private String model = "";
    private Placement placement = Placement.DEFAULT;

    public TrainModelBlockEntity(BlockPos pos, BlockState state) {
        super(AppleExtended.TRAIN_MODEL_ENTITY.get(), pos, state);
    }

    public String getModel() {
        return this.model;
    }

    public Placement getPlacement() {
        return this.placement;
    }

    void configure(String model, Placement placement) {
        this.model = model;
        this.placement = placement;
        this.changed();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("Model", this.model);
        tag.putFloat("offsetX", this.placement.x);
        tag.putFloat("offsetY", this.placement.y);
        tag.putFloat("offsetZ", this.placement.z);
        tag.putFloat("rotationX", this.placement.pitch);
        tag.putFloat("rotationY", this.placement.yaw);
        tag.putFloat("rotationZ", this.placement.roll);
        tag.putFloat("scale", this.placement.scale);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.model = tag.getString("Model");
        this.placement = new Placement(tag.getFloat("offsetX"), tag.getFloat("offsetY"), tag.getFloat("offsetZ"),
            tag.getFloat("rotationX"), tag.getFloat("rotationY"), tag.getFloat("rotationZ"),
            tag.contains("scale") ? tag.getFloat("scale") : 1.0F);
    }
}
