package jp.ngt.mccompat.tileentity;

import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/** Forge が TileEntity に足していたメソッド */
public interface LegacyTile {
    /** INFINITE_EXTENT_AABB */
    AABB INFINITE = new AABB(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY,
        Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);

    /** 置く位置が決まった時。位置を覚えている物が直す */
    default void onPositionChanged() {
    }

    default void onDataPacket(Object net, Object packet) {
        if (packet instanceof ClientboundBlockEntityDataPacket data) {
            TileEntityCompat.read((BlockEntity) this, data.getTag());
        }
    }

    default void onChunkUnload() {
    }

    default boolean shouldRenderInPass(int pass) {
        return pass == 0;
    }

    default AABB getRenderBoundingBox() {
        return new AABB(((BlockEntity) this).getBlockPos());
    }

    /** getMaxRenderDistanceSquared */
    default double func_145833_n() {
        return jp.ngt.ngtlib.util.NGTUtil.getChunkLoadDistanceSq();
    }
}
