package jp.ngt.rtm.block;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;

/** 改札機 */
public class BlockTurnstile extends BlockMachineBase {
    public BlockTurnstile() {
        super(InstalledObjectCategory.TICKET_GATE, 3.0F, 20.0F);
    }

    public void openGate(Object world, int x, int y, int z, Object player) {
        if (jp.ngt.ngtlib.block.BlockUtil.getTileEntity(world, x, y, z) instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity gate) {
            gate.openGate();
        }
    }

    /** 本家のメタ値 4 以上が開 */
    public static boolean isOpen(int meta) {
        return (meta & 4) != 0;
    }

    public static boolean canThrough(Object world, Object pos) {
        return jp.ngt.ngtlib.block.BlockUtil.toLevel(world).getBlockEntity((net.minecraft.core.BlockPos) pos)
            instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity gate && gate.canThrough();
    }

    /** 通る向きの横だけ */
    @Override
    public boolean isSideSolid(Object... args) {
        Place at = Place.of(args);
        if (at.side == null || at.side.getAxis().isVertical()) {
            return false;
        }
        int meta = view(at.level, at.pos, at.state()).getOptionalValue(META).orElse(0) & 1;
        return at.side.getAxis() == (meta == 1 ? net.minecraft.core.Direction.Axis.Z : net.minecraft.core.Direction.Axis.X);
    }

    public net.minecraft.world.level.pathfinder.PathType getAiPathNodeType(Object... args) {
        Place at = Place.of(args);
        return canThrough(at.level, at.pos) ? net.minecraft.world.level.pathfinder.PathType.OPEN : net.minecraft.world.level.pathfinder.PathType.BLOCKED;
    }
}
