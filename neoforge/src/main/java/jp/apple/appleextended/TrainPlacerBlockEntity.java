package jp.apple.appleextended;

import jp.ngt.rtm.modelpack.state.ResourceState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** 編集中の編成 */
public class TrainPlacerBlockEntity extends SyncedBlockEntity {
    public final List<String> trainModels = new ArrayList<>(List.of(""));
    /** 1 なら後ろ向き */
    public final List<Integer> trainDirs = new ArrayList<>(List.of(0));
    public int editingIndex;

    /** 先に作って後から置く */
    public TrainPlacerBlockEntity() {
        this(BlockPos.ZERO, AppleExtended.TRAIN_PLACER.get().defaultBlockState());
    }

    public TrainPlacerBlockEntity(BlockPos pos, BlockState state) {
        super(AppleExtended.TRAIN_PLACER_ENTITY.get(), pos, state);
    }

    public List<FormationCar> getCars() {
        List<FormationCar> cars = new ArrayList<>();
        for (int i = 0; i < Math.min(this.trainModels.size(), FormationCar.MAX_CARS); i++) {
            cars.add(new FormationCar(this.trainModels.get(i), i < this.trainDirs.size() && this.trainDirs.get(i) == 1));
        }
        return cars;
    }

    void setCars(List<FormationCar> cars) {
        this.fill(cars);
        this.changed();
    }

    private void fill(List<FormationCar> cars) {
        this.trainModels.clear();
        this.trainDirs.clear();
        for (FormationCar car : cars.isEmpty() ? List.of(FormationCar.EMPTY) : cars) {
            this.trainModels.add(car.model());
            this.trainDirs.add(car.reversed() ? 1 : 0);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("formations", FormationCar.save(this.getCars()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.fill(FormationCar.load(tag));
    }

    public void addEmptySlot() {
        if (this.trainModels.size() < FormationCar.MAX_CARS) {
            this.trainModels.add("");
            this.trainDirs.add(0);
            this.changed();
        }
    }

    /** 編集中の 1 両 */
    public ResourceState getResourceState() {
        return new ResourceState(this, () -> this.editingIndex < this.trainModels.size() ? this.trainModels.get(this.editingIndex) : "", null);
    }

    public void updateResourceState() {
        this.changed();
    }

    public int[] getSelectorPos() {
        return new int[]{this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ()};
    }

    public boolean closeGui(ResourceState state) {
        if (state != null && state.getResourceName() != null && this.editingIndex < this.trainModels.size()) {
            this.trainModels.set(this.editingIndex, state.getResourceName());
            this.setChanged();
        }
        return true;
    }
}
