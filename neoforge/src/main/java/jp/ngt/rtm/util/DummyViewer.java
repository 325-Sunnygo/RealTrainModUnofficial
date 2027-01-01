package jp.ngt.rtm.util;

import jp.ngt.ngtlib.block.BlockUtil;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.EntityType;

/** 視点だけのエンティティ。ワールドには出さない */
public class DummyViewer extends ArmorStand {
    public DummyViewer(Object world, double x, double y, double z, float yaw, float pitch) {
        super(EntityType.ARMOR_STAND, BlockUtil.toLevel(world));
        this.moveTo(x, y, z, yaw, pitch);
    }
}
