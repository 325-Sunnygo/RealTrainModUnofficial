package net.neoforged.neoforge.client.extensions;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/** BlockEntityRenderer に足すメソッド */
public interface IBlockEntityRendererExtension<T extends BlockEntity> {
    AABB INFINITE = new AABB(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY,
            Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);

    /** 指定が無ければ常に描く */
    default AABB getRenderBoundingBox(T blockEntity) {
        return INFINITE;
    }
}
