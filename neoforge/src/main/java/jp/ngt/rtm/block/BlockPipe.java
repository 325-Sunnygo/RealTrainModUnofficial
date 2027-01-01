package jp.ngt.rtm.block;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import jp.ngt.ngtlib.block.BlockSet;
import jp.ngt.ngtlib.block.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** パイプ */
public class BlockPipe extends BlockOrnamentBase implements IPipeConnectable {
    private static final int LIMIT = 256;

    public BlockPipe() {
        super(InstalledObjectCategory.PIPE, 2.0F, 10.0F);
    }

    static boolean isPipe(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity tile && tile.getCategory() == InstalledObjectCategory.PIPE;
    }

    /** 繋がったパイプの先のスロット。from は除く */
    static List<BlockPos> findSlots(Level level, BlockPos pipe, BlockPos from) {
        List<BlockPos> slots = new ArrayList<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>(List.of(pipe));
        Set<BlockPos> visited = new HashSet<>(Set.of(pipe, from));
        for (int i = 0; i < LIMIT && !queue.isEmpty(); i++) {
            BlockPos pos = queue.poll();
            for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                if (!visited.add(next)) {
                    continue;
                }
                if (level.getBlockState(next).getBlock() instanceof BlockSlot) {
                    slots.add(next);
                } else if (isPipe(level, next)) {
                    queue.add(next);
                }
            }
        }
        return slots;
    }

    /** list にスロットを足して返す */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Object setLiquid(Object world, int x, int y, int z, int fromX, int fromY, int fromZ, Object list, int count) {
        for (BlockPos pos : findSlots(BlockUtil.toLevel(world), new BlockPos(x, y, z), new BlockPos(fromX, fromY, fromZ))) {
            ((List) list).add(new BlockSet(pos.getX(), pos.getY(), pos.getZ(), BlockUtil.getBlock(world, pos), BlockUtil.getMetadata(world, pos)));
        }
        return list;
    }
}
