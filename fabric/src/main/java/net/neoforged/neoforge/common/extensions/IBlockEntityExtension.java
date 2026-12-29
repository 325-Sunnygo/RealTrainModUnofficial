package net.neoforged.neoforge.common.extensions;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.model.data.ModelData;

/** NeoForge が BlockEntity に足しているメソッド。 */
public interface IBlockEntityExtension {
    /** ワールドに読み込まれたとき。Fabric の BLOCK_ENTITY_LOAD から呼ぶ。 */
    default void onLoad() {
    }

    /** チャンクの形に使うデータ。getRenderData 経由で主スレッドから取られる。 */
    default ModelData getModelData() {
        return ModelData.EMPTY;
    }

    default void requestModelDataUpdate() {
        BlockEntity self = (BlockEntity) (Object) this;
        if (self.getLevel() != null && self.getLevel().isClientSide()) {
            self.getLevel().sendBlockUpdated(self.getBlockPos(), self.getBlockState(), self.getBlockState(), 8);
        }
    }
}
