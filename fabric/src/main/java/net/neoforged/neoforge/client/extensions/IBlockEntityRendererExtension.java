package net.neoforged.neoforge.client.extensions;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/** NeoForge が BlockEntityRenderer に足しているメソッド。視錐台の外なら描かない。 */
public interface IBlockEntityRendererExtension<T extends BlockEntity> {
    AABB INFINITE = new AABB(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY,
            Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);

    /** 他の mod の描画には影響させないよう、指定がなければ常に描く。 */
    default AABB getRenderBoundingBox(T blockEntity) {
        return INFINITE;
    }
}
