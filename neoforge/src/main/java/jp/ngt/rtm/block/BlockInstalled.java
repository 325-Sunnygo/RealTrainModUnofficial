package jp.ngt.rtm.block;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.item.InstalledObjectItem;
import jp.ngt.mccompat.init.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import java.util.EnumMap;
import java.util.Map;

/** 設置物を本家のブロックの型で見せる。置くと設置物になる */
public abstract class BlockInstalled extends Block implements LegacyForgeBlock {
    public static final IntegerProperty META = IntegerProperty.create("meta", 0, 15);
    private static final Map<InstalledObjectCategory, BlockInstalled> BY_CATEGORY = new EnumMap<>(InstalledObjectCategory.class);

    private final InstalledObjectCategory category;

    protected BlockInstalled(InstalledObjectCategory category, float hardness, float resistance) {
        super(Properties.of().strength(hardness, resistance).noOcclusion().noLootTable());
        this.category = category;
        BY_CATEGORY.putIfAbsent(category, this);
    }

    /** そこに見える BlockState。設置物でなければそのまま */
    public static BlockState view(BlockGetter level, BlockPos pos, BlockState state) {
        return state.getBlock() == RealTrainModUnofficialBlocks.INSTALLED_OBJECT.get()
            && level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity tile ? view(tile) : state;
    }

    public static BlockState view(InstalledObjectBlockEntity tile) {
        InstalledObjectCategory category = tile.getCategory();
        Block block = category == InstalledObjectCategory.OVERHEAD_LINE_POLE && tile.isFramework() ? RealTrainModUnofficialBlocks.FRAMEWORK.get()
            : of(category);
        return block == null ? tile.getBlockState() : block.defaultBlockState().setValue(META, meta(tile) & 15);
    }

    /** 本家のメタ値 */
    private static int meta(InstalledObjectBlockEntity tile) {
        int side = Math.max(tile.getMountFace(), 0);
        return switch (tile.getCategory()) {
            case INSULATOR, CONNECTOR_INPUT, LIGHT, SIGNBOARD, SPEAKER -> side;
            case CONNECTOR_OUTPUT -> side + 6;
            case TICKET_GATE -> Math.floorMod(-Math.round(tile.getYaw() / 90.0F), 4) + (tile.isTicketGateOpen() ? 4 : 0);
            case SIGNAL -> tile.getSignalOrigBlock() == null ? 0 : Blocks.metaOf(tile.getSignalOrigBlock());
            default -> 0;
        };
    }

    /** view: このクラスの BlockState */
    public static boolean place(Level level, BlockPos pos, BlockState view, int flags) {
        if (level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity old) {
            if (view(old) == view) return false;
            level.removeBlock(pos, false);
        }
        level.setBlock(pos, RealTrainModUnofficialBlocks.INSTALLED_OBJECT.get().defaultBlockState(), flags);
        if (!(level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity tile)) return false;
        ((BlockInstalled) view.getBlock()).setup(tile, view.getValue(META));
        return true;
    }

    /** 世界に置かない TileEntity */
    public static InstalledObjectBlockEntity createTile(BlockPos pos, BlockState view) {
        InstalledObjectBlockEntity tile = new InstalledObjectBlockEntity(pos, RealTrainModUnofficialBlocks.INSTALLED_OBJECT.get().defaultBlockState());
        ((BlockInstalled) view.getBlock()).setup(tile, view.getValue(META));
        return tile;
    }

    /** その種類を見せるブロック。無ければ null */
    public static BlockInstalled of(InstalledObjectCategory category) {
        return BY_CATEGORY.get(category == InstalledObjectCategory.CONNECTOR_OUTPUT ? InstalledObjectCategory.CONNECTOR_INPUT : category);
    }

    public InstalledObjectCategory category(int meta) {
        return this.category == InstalledObjectCategory.CONNECTOR_INPUT && meta >= 6 ? InstalledObjectCategory.CONNECTOR_OUTPUT : this.category;
    }

    private void setup(InstalledObjectBlockEntity tile, int meta) {
        InstalledObjectCategory kind = this.category(meta);
        InstalledObjectDefinition model = InstalledObjectItem.defaultDefinition(kind);
        tile.setDefinition(model == null ? "" : model.getId(), kind, kind == InstalledObjectCategory.TICKET_GATE ? (meta & 3) * -90.0F : 0.0F);
        switch (kind) {
            case INSULATOR, CONNECTOR_INPUT, CONNECTOR_OUTPUT, LIGHT, SIGNBOARD, SPEAKER -> tile.setMountFace(meta % 6);
            case OVERHEAD_LINE_POLE -> tile.setFramework(this == RealTrainModUnofficialBlocks.FRAMEWORK.get());
            default -> { }
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(META);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        place(level, pos, state, UPDATE_ALL);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }
}
