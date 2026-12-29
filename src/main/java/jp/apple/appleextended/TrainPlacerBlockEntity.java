package jp.apple.appleextended;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** 編集中の編成を覚えておく。 */
public class TrainPlacerBlockEntity extends SyncedBlockEntity {
    private List<FormationCar> cars = List.of(FormationCar.EMPTY);

    public TrainPlacerBlockEntity(BlockPos pos, BlockState state) {
        super(AppleExtended.TRAIN_PLACER_ENTITY.get(), pos, state);
    }

    public List<FormationCar> getCars() {
        return this.cars;
    }

    void setCars(List<FormationCar> cars) {
        this.cars = cars.isEmpty() ? List.of(FormationCar.EMPTY) : List.copyOf(cars);
        this.changed();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("formations", FormationCar.save(this.cars));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        List<FormationCar> loaded = FormationCar.load(tag);
        this.cars = loaded.isEmpty() ? List.of(FormationCar.EMPTY) : List.copyOf(loaded);
    }
}
