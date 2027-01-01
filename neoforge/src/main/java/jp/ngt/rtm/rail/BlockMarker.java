package jp.ngt.rtm.rail;

import com.mojang.serialization.MapCodec;
import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.RTMConfig;
import jp.ngt.rtm.item.ItemRail;
import jp.ngt.rtm.rail.util.RailMaker;
import jp.ngt.rtm.rail.util.RailMap;
import jp.ngt.rtm.rail.util.RailMapBasic;
import jp.ngt.rtm.rail.util.RailMapCustom;
import jp.ngt.rtm.rail.util.RailMapSwitch;
import jp.ngt.rtm.rail.util.RailMapTurntable;
import jp.ngt.rtm.rail.util.RailPosition;
import jp.ngt.rtm.rail.util.RailProperty;
import jp.ngt.rtm.rail.util.SwitchType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** レールマーカー。レールを敷く */
public class BlockMarker extends BaseEntityBlock implements jp.ngt.rtm.block.LegacyForgeBlock {
    public static final MapCodec<BlockMarker> CODEC = simpleCodec(props -> new BlockMarker(0, props));

    /** 本家のメタ値 (0〜7) */
    public static final IntegerProperty META = IntegerProperty.create("facing", 0, 7);

    private static final VoxelShape SHAPE = Shapes.box(0.0D, 0.0D, 0.0D, 1.0D, 0.0625D, 1.0D);

    public final int markerType;

    public BlockMarker(int type, Properties props) {
        super(props
                .strength(0.0F)
                .sound(SoundType.GLASS)
                .lightLevel(state -> 15)
                .noOcclusion()
                .forceSolidOn());
        this.markerType = type;
        this.registerDefaultState(this.stateDefinition.any().setValue(META, 0));
    }

    public int getColor() {
        return switch (this.markerType) {
            case 1 -> MarkerType.SWITCH.color;
            case 10 -> 0xEC008C;
            case 11 -> 0xFFFFFF;
            default -> MarkerType.STANDARD.color;
        };
    }

    /** 1.12.2 の種類 */
    public enum MarkerType {
        STANDARD(0xFF0000),
        SWITCH(0x0000FF);

        public final int color;

        MarkerType(int color) {
            this.color = color;
        }
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(META);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityMarker(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (lvl, pos, st, be) -> {
            if (be instanceof TileEntityMarker marker) {
                marker.tick();
            }
        };
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(META, context.getPlayer() == null ? 0 : getFacing(context.getPlayer(), false));
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(world, pos, state, placer, stack);
        if (!world.isClientSide && stack.getItem() instanceof com.portofino.realtrainmodunofficial.item.MarkerItem
                && world.getBlockEntity(pos) instanceof TileEntityMarker placed) {
            placed.tick(); // rp を作る
            if (placed.getMarkerRP() != null) {
                placed.getMarkerRP().setHeight((byte) com.portofino.realtrainmodunofficial.item.MarkerItem.getMarkerHeight(stack));
                placed.setChanged();
                world.sendBlockUpdated(pos, state, state, 3);
            }
        }
    }

    public static byte getMarkerDir(BlockState state) {
        return getMarkerDir(state.getBlock(), state.getValue(META));
    }

    public static byte getMarkerDir(@Nullable Block block, int meta) {
        int i0 = meta & 3;
        int i1 = ((6 - i0) & 3) * 2;
        if (meta >= 4) {
            i1 = (i1 + 7) & 7;
        }
        return (byte) i1;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack item, BlockState state, Level world, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        BlockEntity tile = world.getBlockEntity(pos);
        if (!(tile instanceof TileEntityMarker marker)) {
            return ItemInteractionResult.SUCCESS;
        }

        if (!item.isEmpty()) {
            if (item.getItem() instanceof com.portofino.realtrainmodunofficial.item.RtmWrenchItem wrench
                    && (this.markerType == 0 || this.markerType == 1)) {
                if (!world.isClientSide) {
                    this.makeRailMap(marker, pos.getX(), pos.getY(), pos.getZ(), player);
                }
                wrench.onRightClickMarker(item, world, player, marker);
                return ItemInteractionResult.SUCCESS;
            } else if (item.is(com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.PADDLE_ITEM.get())) {
                marker.displayDistance ^= true;
                return ItemInteractionResult.SUCCESS;
            } else if (Block.byItem(item.getItem()) instanceof BlockMarker && (this.markerType == 0 || this.markerType == 1)) {
                if (!world.isClientSide) {
                    this.makeRailMap(marker, pos.getX(), pos.getY(), pos.getZ(), player);
                }
                if (world.isClientSide) {
                    com.portofino.realtrainmodunofficial.ClientHooks.openRailMarkerScreen(marker);
                }
                return ItemInteractionResult.SUCCESS;
            }
        }

        if (!world.isClientSide) {
            if (this.onMarkerActivated(world, pos.getX(), pos.getY(), pos.getZ(), player, true)) {
                com.portofino.realtrainmodunofficial.registry.RtmAdvancements.grant(player, com.portofino.realtrainmodunofficial.registry.RtmAdvancements.LAY_RAIL);
                if (!player.getAbilities().instabuild) {
                    item.shrink(1);
                }
            }
        }

        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (!world.isClientSide) {
            this.onMarkerActivated(world, pos.getX(), pos.getY(), pos.getZ(), player, true);
        }
        return InteractionResult.SUCCESS;
    }

    public void makeRailMap(TileEntityMarker marker, int x, int y, int z, Player player) {
        if (marker.startY < 0) {
            this.onMarkerActivated(marker.getLevel(), x, y, z, player, false);
        } else {
            this.onMarkerActivated(marker.getLevel(), marker.startX, marker.startY, marker.startZ, player, false);
        }
    }

    public void makeRailMap(TileEntityMarker marker, int x, int y, int z) {
        this.makeRailMap(marker, x, y, z, null);
    }

    public boolean onMarkerActivated(Level world, int x, int y, int z, Player player, boolean makeRail) {
        RailProperty prop = this.hasRail(player, makeRail);
        if (prop != null) {
            int type = this.markerType;
            // 本家は固定値
            int dis1 = RTMConfig.railGeneratingDistance;
            int dis3 = dis1 * dis1;
            int hei1 = RTMConfig.railGeneratingHeight;
            boolean isCreative = player == null || player.getAbilities().instabuild;

            if (type == 0 || type == 10) {
                RailPosition rpS = this.getRailPosition(world, x, y, z);
                if (rpS != null && rpS.hasScript()) {
                    return createCustomRail(world, rpS, prop, makeRail, isCreative);
                }

                List<TileEntityMarker> markers = MarkerManager.getMarkers(world);
                if (!markers.isEmpty()) {
                    RailPosition rpE = markers.stream()
                            .filter(tile -> tile.getMarkerRP() != null && tile.getMarkerRP() != rpS)
                            .filter(tile -> tile.getBlockState().getBlock() == this)
                            .filter(tile -> tile.getDistanceFrom(x, tile.getBlockPos().getY(), z) < dis3)
                            .filter(tile -> Math.abs(tile.getBlockPos().getY() - y) < hei1)
                            .sorted(Comparator.comparingInt(o -> Math.abs(o.getBlockPos().getY() - y)))
                            .min(Comparator.comparingDouble(o -> o.getDistanceFrom(x, y, z)))
                            .map(TileEntityMarker::getMarkerRP)
                            .orElse(null);
                    if (rpS != null && rpE != null) {
                        if (type == 10) {
                            Vec3 eS = new Vec3(rpE.posX - rpS.posX, rpE.posY - rpS.posY, rpE.posZ - rpS.posZ);
                            Vec3 sE = new Vec3(rpS.posX - rpE.posX, rpS.posY - rpE.posY, rpS.posZ - rpE.posZ);
                            rpS.anchorYaw = eS.getYaw();
                            rpS.anchorPitch = eS.getPitch();
                            rpE.anchorYaw = sE.getYaw();
                            rpE.anchorPitch = sE.getPitch();
                        }
                        return createRail0(world, rpS, rpE, prop, makeRail, isCreative);
                    }
                }
            } else if (type == 1) {
                List<TileEntityMarker> markers = MarkerManager.getMarkers(world);
                List<RailPosition> list = markers.stream()
                        .filter(tile -> {
                            Block b = tile.getBlockState().getBlock();
                            return b == RTMRailBlocks.MARKER.get() || b == RTMRailBlocks.MARKER_SWITCH.get();
                        })
                        .filter(tile -> tile.getDistanceFrom(x, tile.getBlockPos().getY(), z) < dis3)
                        .filter(tile -> Math.abs(tile.getBlockPos().getY() - y) < hei1)
                        .sorted(Comparator.comparingInt(o -> Math.abs(o.getBlockPos().getY() - y)))
                        .map(TileEntityMarker::getMarkerRP)
                        .filter(java.util.Objects::nonNull)
                        .collect(Collectors.toList());

                if (list.size() == 2 && list.stream().allMatch(rp -> rp.switchType == 1)) {
                    return createTurntable(world, list.get(0), list.get(1), prop, makeRail, isCreative);
                }
                if (list.size() >= 3) {
                    return createRail1(world, x, y, z, player, list, prop, makeRail, isCreative);
                }
            }
        }
        return false;
    }

    public static boolean createRail(Object world,int x,int y,int z,Object positions,RailProperty property,boolean makeRail,boolean creative) {
        var level=jp.ngt.ngtlib.block.BlockUtil.toLevel(world);if(level==null)return false;
        var list=new java.util.ArrayList<RailPosition>();
        if(positions instanceof Iterable<?> iterable)for(var value:iterable) {if(value instanceof RailPosition point)list.add(point);}
        else if(positions instanceof Object[] array)for(var value:array) {if(value instanceof RailPosition point)list.add(point);}
        else if(positions instanceof java.util.Map<?,?> map)for(var value:map.values()) {if(value instanceof RailPosition point)list.add(point);}
        return createRail(level,x,y,z,list,property,makeRail,creative);
    }

    public static boolean createRail(Level world, int x, int y, int z, List<RailPosition> rps, RailProperty prop, boolean makeRail, boolean isCreative) {
        return createRail(world, x, y, z, rps, prop, makeRail, isCreative, RailMapBasic.fixRTMRailMapVersionCurrent);
    }

    /** 版 1 以上は向きが違えば必ずベジェ */
    public static boolean createRail(Level world, int x, int y, int z, List<RailPosition> rps, RailProperty prop,
                                     boolean makeRail, boolean isCreative, int railMapVersion) {
        rps = rps.stream().sorted(Comparator.comparingInt(o -> o.blockY)).collect(Collectors.toList());
        if (rps.size() == 1) {
            return rps.getFirst().hasScript() && createCustomRail(world, rps.getFirst(), prop, makeRail, isCreative);
        } else if (rps.size() == 2) {
            if (rps.stream().allMatch(rp -> rp.switchType == 1)) {
                return createTurntable(world, rps.get(0), rps.get(1), prop, makeRail, isCreative);
            } else {
                return createRail0(world, rps.get(0), rps.get(1), prop, makeRail, isCreative, railMapVersion);
            }
        } else if (rps.size() > 2) {
            createRail1(world, x, y, z, null, rps, prop, makeRail, isCreative, railMapVersion);
        }
        return false; // 分岐は成功でも false (本家)
    }

    /** y0 <= y1 であること */
    private static boolean createRail0(Level world, RailPosition start, RailPosition end, RailProperty prop, boolean makeRail, boolean isCreative) {
        return createRail0(world, start, end, prop, makeRail, isCreative, RailMapBasic.fixRTMRailMapVersionCurrent);
    }

    private static boolean createRail0(Level world, RailPosition start, RailPosition end, RailProperty prop,
                                       boolean makeRail, boolean isCreative, int railMapVersion) {
        RailMapBasic railMap = new RailMapBasic(start, end, railMapVersion);

        if (makeRail && railMap.canPlaceRail(world, isCreative, prop)) {
            if(prop.autoSplit) {
                var sections=jp.kaiz.kaizpatch.rtm.rail.util.RailChunkSectioner.split(railMap);
                if(sections.size()>1)return createSectionedRail(world,railMap,sections,prop,isCreative);
            }
            railMap.setRail(world, RTMRailBlocks.LARGE_RAIL_BASE.get(), start.blockX, start.blockY, start.blockZ, prop);

            BlockPos corePos = new BlockPos(start.blockX, start.blockY, start.blockZ);
            world.setBlock(corePos, RTMRailBlocks.LARGE_RAIL_NORMAL_CORE.get().defaultBlockState(), 2);
            TileEntityLargeRailCore tile = (TileEntityLargeRailCore) world.getBlockEntity(corePos);
            tile.setRailPositions(new RailPosition[]{start, end});
            tile.setProperty(prop);
            tile.setStartPoint(start.blockX, start.blockY, start.blockZ);
            tile.setFixRTMRailMapVersion(railMap.fixRTMRailMapVersion);

            tile.createRailMap();
            tile.setChanged();
            BlockState st = world.getBlockState(corePos);
            world.sendBlockUpdated(corePos, st, st, 3);

            BlockPos endPos = new BlockPos(end.blockX, end.blockY, end.blockZ);
            if (world.getBlockState(endPos).getBlock() instanceof BlockMarker) {
                world.setBlock(endPos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            }

            return true;
        } else {
            BlockEntity tile = world.getBlockEntity(new BlockPos(start.blockX, start.blockY, start.blockZ));
            if (tile instanceof TileEntityMarker) {
                List<int[]> list = new ArrayList<>();
                list.add(new int[]{start.blockX, start.blockY, start.blockZ});
                list.add(new int[]{end.blockX, end.blockY, end.blockZ});
                ((TileEntityMarker) tile).setMarkersPos(list);
            }
            return false;
        }
    }

    /** スクリプトの線形。点は 1 つ */
    private static boolean createCustomRail(Level world, RailPosition start, RailProperty prop, boolean makeRail, boolean isCreative) {
        BlockPos corePos = new BlockPos(start.blockX, start.blockY, start.blockZ);
        RailMap railMap = RailMapCustom.between(start, null, RailMapBasic.fixRTMRailMapVersionCurrent);
        if (railMap == null || !makeRail || !railMap.canPlaceRail(world, isCreative, prop)) {
            if (world.getBlockEntity(corePos) instanceof TileEntityMarker marker) {
                marker.setMarkersPos(List.of(new int[]{start.blockX, start.blockY, start.blockZ}));
            }
            return false;
        }
        railMap.setRail(world, RTMRailBlocks.LARGE_RAIL_BASE.get(), start.blockX, start.blockY, start.blockZ, prop);
        world.setBlock(corePos, RTMRailBlocks.LARGE_RAIL_NORMAL_CORE.get().defaultBlockState(), 2);
        TileEntityLargeRailCore tile = (TileEntityLargeRailCore) world.getBlockEntity(corePos);
        tile.setRailPositions(new RailPosition[]{start, railMap.getEndRP()});
        tile.setProperty(prop);
        tile.setStartPoint(start.blockX, start.blockY, start.blockZ);
        tile.createRailMap();
        tile.setChanged();
        BlockState state = world.getBlockState(corePos);
        world.sendBlockUpdated(corePos, state, state, 3);
        return true;
    }

    private static boolean createSectionedRail(Level world,RailMapBasic source,java.util.List<jp.kaiz.kaizpatch.rtm.rail.util.RailChunkSectioner.RailSection> sections,RailProperty prop,boolean creative) {
        var id=java.util.UUID.randomUUID();var logical=new RailPosition[]{source.getStartRP(),source.getEndRP()};
        var cores=sections.stream().map(section -> new BlockPos(section.startRP().blockX,section.startRP().blockY,section.startRP().blockZ)).toList();
        for(var section:sections) {
            var map=new jp.kaiz.kaizpatch.rtm.rail.util.RailMapSection(source,section.startRP(),section.endRP(),section.startRatio(),section.endRatio());
            if(!map.canPlaceRail(world,creative,prop))return false;
        }
        source.prepareBaseBlocks(world,logical[0].blockX,logical[0].blockY,logical[0].blockZ);
        for(int i=0;i<sections.size();i++) {
            var section=sections.get(i);var core=cores.get(i);
            world.setBlock(core,RTMRailBlocks.LARGE_RAIL_NORMAL_CORE.get().defaultBlockState().setValue(BlockLargeRailCore.SECTIONED,true),2);
            if(!(world.getBlockEntity(core) instanceof TileEntityLargeRailNormalCore tile))throw new IllegalStateException("Missing section rail core at "+core);
            tile.configureRailSection(id,logical,new RailPosition[]{section.startRP(),section.endRP()},section.startRatio(),section.endRatio(),cores);
            tile.setProperty(prop);tile.setStartPoint(core.getX(),core.getY(),core.getZ());tile.setFixRTMRailMapVersion(source.fixRTMRailMapVersion);tile.createRailMap();tile.setChanged();
            var state=world.getBlockState(core);world.sendBlockUpdated(core,state,state,3);
        }
        for(int i=0;i<sections.size();i++) {
            var section=sections.get(i);var core=cores.get(i);
            new jp.kaiz.kaizpatch.rtm.rail.util.RailMapSection(source,section.startRP(),section.endRP(),section.startRatio(),section.endRatio()).setRail(world,RTMRailBlocks.LARGE_RAIL_BASE.get(),core.getX(),core.getY(),core.getZ(),prop);
        }
        var end=logical[1];var endPos=new BlockPos(end.blockX,end.blockY,end.blockZ);
        if(world.getBlockState(endPos).getBlock() instanceof BlockMarker)world.removeBlock(endPos,false);
        return true;
    }

    private static boolean createRail1(Level world, int x, int y, int z, Player player, List<RailPosition> list, RailProperty prop, boolean makeRail, boolean isCreative) {
        return createRail1(world, x, y, z, player, list, prop, makeRail, isCreative, RailMapBasic.fixRTMRailMapVersionCurrent);
    }

    private static boolean createRail1(Level world, int x, int y, int z, Player player, List<RailPosition> list,
                                       RailProperty prop, boolean makeRail, boolean isCreative, int railMapVersion) {
        RailMaker railMaker = new RailMaker(world, list, railMapVersion);
        SwitchType st = railMaker.getSwitch();
        if (st == null) {
            if (player != null) {
                NGTLog.sendChatMessage(player, "message.rail.switch_type");
            }
            return false;
        }
        RailMapSwitch[] arrayOfRailMapSwitch = st.getAllRailMap();
        if (arrayOfRailMapSwitch == null) {
            return false;
        }
        boolean flag = false;
        for (RailMapSwitch railMapSwitch : arrayOfRailMapSwitch) {
            flag = !railMapSwitch.canPlaceRail(world, isCreative, prop);
        }
        if (!makeRail || flag) {
            BlockEntity tileEntity = world.getBlockEntity(new BlockPos(x, y, z));
            if (tileEntity instanceof TileEntityMarker) {
                List<int[]> posList = new ArrayList<>();
                for (RailPosition rp : list) {
                    posList.add(new int[]{rp.blockX, rp.blockY, rp.blockZ});
                }
                ((TileEntityMarker) tileEntity).setMarkersPos(posList);
            }
            return false;
        }
        for (RailMapSwitch railMapSwitch : arrayOfRailMapSwitch) {
            railMapSwitch.setRail(world, RTMRailBlocks.LARGE_RAIL_BASE.get(), x, y, z, prop);
        }
        for (RailPosition rp : list) {
            BlockPos rpPos = new BlockPos(rp.blockX, rp.blockY, rp.blockZ);
            world.setBlock(rpPos, RTMRailBlocks.LARGE_RAIL_SWITCH_BASE.get().defaultBlockState(), 3);
            TileEntityLargeRailSwitchBase switchBase = (TileEntityLargeRailSwitchBase) world.getBlockEntity(rpPos);
            switchBase.setStartPoint(x, y, z);
        }
        BlockPos corePos = new BlockPos(x, y, z);
        world.setBlock(corePos, RTMRailBlocks.LARGE_RAIL_SWITCH_CORE.get().defaultBlockState(), 3);
        TileEntityLargeRailSwitchCore tile = (TileEntityLargeRailSwitchCore) world.getBlockEntity(corePos);
        tile.setRailPositions(list.toArray(new RailPosition[0]));
        tile.setProperty(prop);
        tile.setStartPoint(x, y, z);
        tile.setFixRTMRailMapVersion(railMaker.fixRTMRailMapVersion);
        tile.createRailMap();
        tile.setChanged();
        BlockState state = world.getBlockState(corePos);
        world.sendBlockUpdated(corePos, state, state, 3);
        return true;
    }

    private static boolean createTurntable(Level world, RailPosition start, RailPosition end, RailProperty prop, boolean makeRail, boolean isCreative) {
        int cx = 0;
        int cy = start.blockY;
        int cz = 0;
        int r = 0;

        if (start.blockX == end.blockX && (start.blockZ - end.blockZ) % 2 == 0) {
            cx = start.blockX;
            cz = (start.blockZ + end.blockZ) / 2;
            r = Math.abs(start.blockZ - end.blockZ) / 2;
        }

        if (start.blockZ == end.blockZ && (start.blockX - end.blockX) % 2 == 0) {
            cx = (start.blockX + end.blockX) / 2;
            cz = start.blockZ;
            r = Math.abs(start.blockX - end.blockX) / 2;
        }

        if (r == 0) {
            return false;
        }

        RailMapTurntable railMap = new RailMapTurntable(start, end, cx, cy, cz, r, RailMapBasic.fixRTMRailMapVersionCurrent);
        if (makeRail && railMap.canPlaceRail(world, isCreative, prop)) {
            railMap.setRail(world, RTMRailBlocks.LARGE_RAIL_BASE.get(), cx, cy, cz, prop);

            BlockPos corePos = new BlockPos(cx, cy, cz);
            world.setBlock(corePos, RTMRailBlocks.TURNTABLE_CORE.get().defaultBlockState(), 3);
            TileEntityTurnTableCore tile = (TileEntityTurnTableCore) world.getBlockEntity(corePos);
            tile.setRailPositions(new RailPosition[]{start, end});
            tile.setProperty(prop);
            tile.setStartPoint(cx, cy, cz);
            tile.setFixRTMRailMapVersion(railMap.fixRTMRailMapVersion);

            tile.createRailMap();
            tile.setChanged();
            BlockState state = world.getBlockState(corePos);
            world.sendBlockUpdated(corePos, state, state, 3);

            return true;
        }

        return false;
    }

    private RailPosition getRailPosition(Level world, int x, int y, int z) {
        BlockEntity tile = world.getBlockEntity(new BlockPos(x, y, z));
        if (tile instanceof TileEntityMarker) {
            return ((TileEntityMarker) tile).getMarkerRP();
        }
        return null;
    }

    /** 手のレールの設定 */
    public RailProperty hasRail(Player player, boolean par2) {
        if (player == null) {
            return ItemRail.getDefaultProperty();
        }

        if (!jp.ngt.ngtlib.util.PermissionManager.INSTANCE.hasPermission(player, jp.ngt.rtm.RTMCore.EDIT_RAIL)) {
            return null;
        }
        ItemStack item = player.getInventory().getSelected();
        if (item.getItem() instanceof ItemRail) {
            return ItemRail.getProperty(item);
        }
        return player.getAbilities().instabuild || !par2 ? ItemRail.getDefaultProperty() : null;
    }

    /** 向き → 0〜7 */
    public static int getFacing(LivingEntity placer, boolean isDiagonal) {
        int facing = Mth.floor(NGTMath.normalizeAngle(placer.getYRot() + 180.0D) / 45.0D + 0.5D) & 7;
        return facing / 2 + (facing % 2 == 0 ? 0 : 4);
    }
}
