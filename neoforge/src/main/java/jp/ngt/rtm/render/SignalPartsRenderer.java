package jp.ngt.rtm.render;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 信号機の描画 */
public class SignalPartsRenderer extends TileEntityPartsRenderer {

    public SignalPartsRenderer(String... par1) {
        super(par1);
    }

    public int getTick(Object tile) {
        if (tile instanceof InstalledObjectBlockEntity be) {
            return be.getLevel() != null ? (int) (be.getLevel().getGameTime() & 0x7FFFFFFFL) : 0;
        }
        return 0;
    }

    public int getSignal(Object tile) {
        return tile instanceof InstalledObjectBlockEntity be ? be.getSignal() : 0;
    }

    public float getBlockDirection(Object tile) {
        return tile instanceof InstalledObjectBlockEntity be ? be.getBlockDirection() : 0.0F;
    }

    public float getRotation(Object tile) {
        return tile instanceof InstalledObjectBlockEntity be ? be.getRotation() : 0.0F;
    }

    public float getPitch(Object tile) {
        return tile instanceof InstalledObjectBlockEntity be ? be.getRotationPitch() : 0.0F;
    }

    public float getRoll(Object tile) {
        return tile instanceof InstalledObjectBlockEntity be ? be.getRotationRoll() : 0.0F;
    }

    /** 付ける前のブロック */
    public net.minecraft.world.level.block.Block getBlock(Object tile) {
        if (tile instanceof InstalledObjectBlockEntity signal && signal.getSignalOrigBlock() != null) {
            return signal.getSignalOrigBlock().getBlock();
        }
        if (tile instanceof BlockEntity be && be.getLevel() != null) {
            return be.getLevel().getBlockState(be.getBlockPos()).getBlock();
        }
        return net.minecraft.world.level.block.Blocks.AIR;
    }

    public boolean isOpaqueCube(Object tile) {
        if (tile instanceof InstalledObjectBlockEntity signal && signal.getSignalOrigBlock() != null) {
            return signal.getSignalOrigBlock().canOcclude();
        }
        if (tile instanceof BlockEntity be && be.getLevel() != null) {
            return be.getLevel().getBlockState(be.getBlockPos()).isSolidRender(be.getLevel(), be.getBlockPos());
        }
        return false;
    }
}
