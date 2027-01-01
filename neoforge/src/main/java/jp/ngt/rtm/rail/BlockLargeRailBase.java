package jp.ngt.rtm.rail;

import com.mojang.serialization.MapCodec;
import jp.ngt.rtm.item.ItemRail;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/** レールブロック */
public class BlockLargeRailBase extends BaseEntityBlock implements jp.ngt.rtm.block.LegacyForgeBlock {
    public static final MapCodec<BlockLargeRailBase> CODEC = simpleCodec(props -> new BlockLargeRailBase(2, props));

    public static final float THICKNESS = 0.0625F;
    protected static final VoxelShape FLAT = Shapes.box(0.0D, 0.0D, 0.0D, 1.0D, THICKNESS, 1.0D);
    public final int railTextureType;

    public BlockLargeRailBase(int par1, Properties props) {
        super(props
                .mapColor(MapColor.COLOR_BLACK)
                .strength(1.0F, 9.0F)
                .requiresCorrectToolForDrops()
                .sound(par1 == 2 ? SoundType.GRAVEL : (par1 == 4 ? SoundType.SNOW : SoundType.STONE))
                .noOcclusion()
                .forceSolidOn()
                .isValidSpawn((state, level, pos, type) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false)
                .isRedstoneConductor((state, level, pos) -> false)
                .dynamicShape());
        this.railTextureType = par1;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        // 道床を描く
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityLargeRailBase(pos, state);
    }

    public boolean isCore() {
        return false;
    }

    /** モブ除けの壁の高さ */
    public static final float AABB_ADD_Y = 256.0F;

    @Nullable
    public static TileEntityLargeRailCore getCore(Object world, Object pos) {
        return jp.ngt.ngtlib.block.BlockUtil.toLevel(world).getBlockEntity((BlockPos) pos) instanceof TileEntityLargeRailBase rail ? rail.getRailCore() : null;
    }

    public boolean preventMobMovement(Object... args) {
        Place at = Place.of(args);
        return at.level.getBlockEntity(at.pos) instanceof TileEntityLargeRailBase rail && rail.preventMobMovement();
    }

    public boolean canCreatureSpawn(Object... args) {
        return false;
    }

    public net.minecraft.world.level.pathfinder.PathType getAiPathNodeType(Object... args) {
        return this.preventMobMovement(args) ? net.minecraft.world.level.pathfinder.PathType.BLOCKED : net.minecraft.world.level.pathfinder.PathType.RAIL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return level.getBlockEntity(pos) instanceof TileEntityLargeRailBase rail ? rail.getBox(false) : FLAT;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!(level.getBlockEntity(pos) instanceof TileEntityLargeRailBase rail)) {
            return FLAT;
        }
        return rail.getBox(isMob(context) && rail.preventMobMovement());
    }

    protected static boolean isMob(CollisionContext context) {
        return context instanceof EntityCollisionContext entity && entity.getEntity() instanceof Mob;
    }

    /** 横には何も付かない */
    @Override
    protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    /** 画面側は消さず、サーバーを待つ */
    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
                                       boolean willHarvest, FluidState fluid) {
        if (level.isClientSide || !jp.ngt.ngtlib.util.PermissionManager.INSTANCE.hasPermission(player, jp.ngt.rtm.RTMCore.EDIT_RAIL)) {
            return false;
        }
        if (!player.getAbilities().instabuild) {
            TileEntityLargeRailCore core = level.getBlockEntity(pos) instanceof TileEntityLargeRailBase rail
                    ? rail.getRailCore() : null;
            popResource(level, pos, ItemRail.getRailItem(core == null ? ItemRail.getDefaultProperty() : core.getProperty()));
        }
        return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
    }

    /** 線形つきのコピー */
    @Override
    public net.minecraft.world.item.ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state) {
        BlockEntity tileEntity = level.getBlockEntity(pos);
        if (tileEntity instanceof TileEntityLargeRailBase) {
            TileEntityLargeRailCore coreTile = ((TileEntityLargeRailBase) tileEntity).getRailCore();
            if (coreTile != null) {
                try {
                    return ItemRail.copyItemFromRail(coreTile);
                } catch (Throwable t) {
                    // 他の mod から毎 tick 呼ばれる
                    return net.minecraft.world.item.ItemStack.EMPTY;
                }
            }
        }
        return net.minecraft.world.item.ItemStack.EMPTY;
    }

    /** 1 つ壊すと全体が消える */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide && !state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof TileEntityLargeRailBase rail) {
            TileEntityLargeRailCore core = rail.getRailCore();
            if (core != null) {
                core.breakLogicalRail();
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        // 分岐が動くのでクライアントでも回す
        if (this.isCore()) {
            return (lvl, pos, st, be) -> {
                if (be instanceof TileEntityLargeRailCore core) {
                    core.tick();
                }
            };
        }
        return null;
    }
}
