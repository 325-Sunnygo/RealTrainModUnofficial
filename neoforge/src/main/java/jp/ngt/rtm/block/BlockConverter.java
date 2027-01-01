package jp.ngt.rtm.block;

import com.mojang.serialization.MapCodec;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import jp.ngt.ngtlib.block.BlockUtil;
import jp.ngt.rtm.block.tileentity.TileEntityConverter;
import jp.ngt.rtm.block.tileentity.TileEntityConverterCore;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 転炉 */
public class BlockConverter extends BaseEntityBlock implements LegacyForgeBlock {
    public static final MapCodec<BlockConverter> CODEC = simpleCodec(properties -> new BlockConverter(true));
    private static final int[][] IRON = {{-3, 0, -1}, {-3, 0, 0}, {-3, 0, 1}, {3, 0, -1}, {3, 0, 0}, {3, 0, 1},
        {-3, 1, -1}, {-3, 1, 0}, {-3, 1, 1}, {-1, 1, -1}, {-1, 1, 0}, {-1, 1, 1}, {0, 1, -1}, {0, 1, 0}, {0, 1, 1}, {1, 1, -1}, {1, 1, 0}, {1, 1, 1},
        {3, 1, -1}, {3, 1, 0}, {3, 1, 1},
        {-3, 2, -1}, {-3, 2, 0}, {-3, 2, 1}, {-2, 2, -1}, {-2, 2, 0}, {-2, 2, 1}, {-1, 2, -2}, {-1, 2, 2}, {0, 2, -2}, {0, 2, 2}, {1, 2, -2}, {1, 2, 2},
        {2, 2, -1}, {2, 2, 0}, {2, 2, 1}, {3, 2, -1}, {3, 2, 0}, {3, 2, 1},
        {-3, 3, -1}, {-3, 3, 0}, {-3, 3, 1}, {-2, 3, -1}, {-2, 3, 0}, {-2, 3, 1}, {-1, 3, -2}, {-1, 3, 2}, {0, 3, -2}, {0, 3, 2}, {1, 3, -2}, {1, 3, 2},
        {2, 3, -1}, {2, 3, 0}, {2, 3, 1}, {3, 3, -1}, {3, 3, 0}, {3, 3, 1},
        {-3, 4, 0}, {-2, 4, -1}, {-2, 4, 0}, {-2, 4, 1}, {-1, 4, -2}, {-1, 4, 2}, {0, 4, -2}, {0, 4, 2}, {1, 4, -2}, {1, 4, 2}, {2, 4, -1}, {2, 4, 0}, {2, 4, 1}, {3, 4, 0},
        {-2, 5, -1}, {-2, 5, 0}, {-2, 5, 1}, {-1, 5, -2}, {-1, 5, 2}, {0, 5, -2}, {0, 5, 2}, {0, 5, 3}, {1, 5, -2}, {1, 5, 2}, {2, 5, -1}, {2, 5, 0}, {2, 5, 1},
        {-2, 6, -1}, {-2, 6, 0}, {-2, 6, 1}, {-1, 6, -2}, {-1, 6, 2}, {0, 6, -2}, {0, 6, 2}, {1, 6, -2}, {1, 6, 2}, {2, 6, -1}, {2, 6, 0}, {2, 6, 1},
        {-1, 7, -1}, {-1, 7, 0}, {-1, 7, 1}, {0, 7, -1}, {0, 7, 1}, {1, 7, -1}, {1, 7, 0}, {1, 7, 1}};
    private static final int[][] BRICK = {{-1, 0, -1}, {-1, 0, 0}, {-1, 0, 1}, {0, 0, -1}, {0, 0, 1}, {1, 0, -1}, {1, 0, 0}, {1, 0, 1}};
    private static final VoxelShape CORE_SHAPE = Shapes.box(0.0D, 0.0D, 0.0D, 1.0D, 0.9375D, 1.0D);

    public final boolean isCore;

    public BlockConverter(boolean isCore) {
        super(Properties.of().strength(2.0F, 10.0F).noOcclusion().noLootTable().lightLevel(state -> isCore ? 15 : 0));
        this.isCore = isCore;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.isCore ? CORE_SHAPE : Shapes.block();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return this.isCore ? new TileEntityConverterCore(pos, state) : new TileEntityConverter(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (world, pos, current, tile) -> ((TileEntityConverter) tile).tick();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (this.isCore) {
            entity.hurt(level.damageSources().lava(), 1.0F);
            entity.igniteForSeconds(1.0F);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!level.isClientSide && !newState.is(this) && level.getBlockEntity(pos) instanceof TileEntityConverter tile) {
            TileEntityConverterCore core = tile.getCore();
            if (core != null && !core.isRemoved()) {
                BlockPos base = core.getBlockPos().below(4);
                core.setRemoved();
                createConverter(level, base.getX(), base.getY(), base.getZ(), core.getDirection(), true);
                for (int count : new int[]{64, 64, 64, 16}) {
                    popResource(level, base, new ItemStack(RealTrainModUnofficialItems.INGOT_STEEL_ITEM.get(), count));
                }
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return ItemStack.EMPTY;
    }

    /** 建てられる向き 0-3。無理なら -1 */
    public static byte shouldCreateConverter(Object world, int x, int y, int z) {
        Level level = BlockUtil.toLevel(world);
        Block brick = RealTrainModUnofficialBlocks.FIRE_BRICK.get(), steel = RealTrainModUnofficialBlocks.STEEL_MATERIAL.get();
        if (!is(level, x, y + 2, z, brick)) {
            return -1;
        }
        for (int i = 2; i < 7; ++i) {
            for (int[] p : BRICK) {
                if (!is(level, x + p[0], y + i, z + p[2], brick)) {
                    return -1;
                }
            }
        }
        for (byte dir = 0; dir < 4; ++dir) {
            boolean found = true;
            for (int[] p : IRON) {
                int[] q = BlockUtil.rotateBlockPos(dir, p[0], p[1], p[2]);
                found &= is(level, x + q[0], y + q[1], z + q[2], steel);
            }
            if (found) {
                return dir;
            }
        }
        return -1;
    }

    private static boolean is(Level level, int x, int y, int z, Block block) {
        return level.getBlockState(new BlockPos(x, y, z)).is(block);
    }

    public static void createConverter(Object world, int x, int y, int z, byte dir, boolean setAir) {
        Level level = BlockUtil.toLevel(world);
        BlockPos core = new BlockPos(x, y + 4, z);
        if (!setAir) {
            level.setBlock(core, RealTrainModUnofficialBlocks.CONVERTER_CORE.get().defaultBlockState(), UPDATE_CLIENTS);
            if (level.getBlockEntity(core) instanceof TileEntityConverterCore tile) {
                tile.setCorePos(x, y + 4, z);
                tile.setDirection(dir);
            }
        } else {
            level.setBlock(core, Blocks.AIR.defaultBlockState(), UPDATE_CLIENTS);
        }
        set(level, new BlockPos(x, y + 2, z), core, setAir);
        for (int i = 2; i < 7; ++i) {
            for (int[] p : BRICK) {
                set(level, new BlockPos(x + p[0], y + i, z + p[2]), core, setAir);
            }
        }
        for (int[] p : IRON) {
            int[] q = BlockUtil.rotateBlockPos(dir, p[0], p[1], p[2]);
            set(level, new BlockPos(x + q[0], y + q[1], z + q[2]), core, setAir);
        }
    }

    private static void set(Level level, BlockPos pos, BlockPos core, boolean setAir) {
        if (setAir) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), UPDATE_CLIENTS);
            return;
        }
        level.setBlock(pos, RealTrainModUnofficialBlocks.CONVERTER_BASE.get().defaultBlockState(), UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof TileEntityConverter tile) {
            tile.setCorePos(core.getX(), core.getY(), core.getZ());
        }
    }
}
