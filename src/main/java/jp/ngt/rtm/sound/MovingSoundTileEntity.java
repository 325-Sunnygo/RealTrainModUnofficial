package jp.ngt.rtm.sound;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 本家 jp.ngt.rtm.sound.MovingSoundTileEntity */
public class MovingSoundTileEntity extends MovingSoundCustom<BlockEntity> {
    public MovingSoundTileEntity(BlockEntity tileEntity, ResourceLocation sound, boolean repeat) {
        this(tileEntity, sound, repeat, 16.0F);
    }

    public MovingSoundTileEntity(BlockEntity tileEntity, ResourceLocation sound, boolean repeat, float range) {
        super(tileEntity, sound, repeat, range);
        BlockPos pos = tileEntity.getBlockPos();
        this.x = pos.getX() + 0.5D;
        this.y = pos.getY() + 0.5D;
        this.z = pos.getZ() + 0.5D;
    }

    @Override
    public void func_73660_a() {
        if (this.entity.isRemoved() || (this.entity.getLevel() != null
                && this.entity.getLevel().getBlockEntity(this.entity.getBlockPos()) != this.entity)) {
            this.stop();
            return;
        }
        super.func_73660_a();
    }
}
