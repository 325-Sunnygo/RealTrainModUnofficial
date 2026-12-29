package com.portofino.realtrainmodunofficial.block;

import com.mojang.serialization.MapCodec;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import com.portofino.realtrainmodunofficial.signal.SignalNetworkSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class InstalledObjectBlock extends BaseEntityBlock {
    public static final MapCodec<InstalledObjectBlock> CODEC = simpleCodec(InstalledObjectBlock::new);
    private static final VoxelShape RTM_SELECTION_SHAPE = box(0, 0, 0, 16, 16, 16);
    private static final VoxelShape EMPTY_SHAPE = Shapes.empty();

    public InstalledObjectBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public InstalledObjectBlock() {
        this(BlockBehaviour.Properties.of().sound(SoundType.STONE).strength(0.4F, 2.0F).noOcclusion()
            // 形は種類・向き・隣で変わる。固定扱いにすると「1 マス満杯」として覚えられ、窒息や柵のすり抜けが起きる。
            .dynamicShape()
            .isSuffocating((state, level, pos) -> false)
            .isViewBlocking((state, level, pos) -> false)
            .isRedstoneConductor((state, level, pos) -> false)
            .isValidSpawn((state, level, pos, type) -> false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    // 本家はどれも isOpaqueCube = false。光・描画の隠れ判定は種類によらず素通し。
    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 0;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    private static boolean isScaffold(@Nullable InstalledObjectCategory category) {
        return category == InstalledObjectCategory.SCAFFOLD || category == InstalledObjectCategory.STAIR;
    }

    private static final BlockState ROCK = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();

    /** 本家 BlockScaffold: Material.rock, setHardness(2.0F) */
    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be && isScaffold(be.getCategory())) {
            return player.getDestroySpeed(ROCK) / 2.0F / (player.hasCorrectToolForDrops(ROCK) ? 30.0F : 100.0F);
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    /** 本家 dropBlockAsItemWithChance: 必ず 1 個落とす。プレイヤーが壊す時は岩と同じくツルハシが要る。 */
    @Override
    protected java.util.List<ItemStack> getDrops(BlockState state,
                                                 net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        var entityParam = net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY;
        var tileParam = net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY;
        if (params.getOptionalParameter(tileParam) instanceof InstalledObjectBlockEntity be && isScaffold(be.getCategory())) {
            if (params.getOptionalParameter(entityParam) instanceof Player player && !player.hasCorrectToolForDrops(ROCK)) {
                return java.util.List.of();
            }
            return java.util.List.of(new ItemStack(RealTrainModUnofficialItems.getInstalledObjectItem(be.getCategory())));
        }
        return super.getDrops(state, params);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    /** ( block): /signal/ /catenary etc. model … */
    @Override
    public ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state) {
        if (level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be) {
            net.minecraft.world.item.Item item =
                RealTrainModUnofficialItems.getInstalledObjectItem(be.getCategory());
            if (item != null) {
                ItemStack stack = new ItemStack(item);
                String defId = be.getDefinitionId();
                if (defId != null && !defId.isBlank()) {
                    // model ( same )
                    com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.setSelectedModelData(stack, defId, "", "", be.getWireColor());
                }
                return stack;
            }
        }
        return super.getCloneItemStack(level, pos, state);
    }

    /** 本家は種類ごとに別ブロックで、setStepSound もそれぞれ違う */
    @Override
    public SoundType getSoundType(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos,
                                  @Nullable net.minecraft.world.entity.Entity entity) {
        return level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be
            ? jp.ngt.rtm.RTMSoundTypes.of(be.getCategory()) : SoundType.STONE;
    }

    // category blocklight source 15 return
    @Override
    public int getLightEmission(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be) {
            int emission = dynamicLightEmission(be);
            if (emission > 0) {
                return emission;
            }
        }
        return super.getLightEmission(state, level, pos);
    }

    /** brightness (0-15) NeoForge getLightEmission(st… */
    public static int dynamicLightEmission(InstalledObjectBlockEntity be) {
        if (be == null) {
            return 0;
        }
        if (be.getCategory() == InstalledObjectCategory.LIGHT && be.isPowered()) {
            return 15;
        }
        if (be.getCategory() == InstalledObjectCategory.SIGNBOARD) {
            return be.getSignboardLightEmission();
        }
        // Legacy behavior.
        if (be.getCategory() == InstalledObjectCategory.FLUORESCENT) {
            return be.getFluorescentLightValue();
        }
        return 0;
    }


    // ===== original check ===== original blockclass set…

    /** (BlockRailroadSign): 7/16 9/16 height 1.5 */
    private static final VoxelShape SIGN_SHAPE =
        Shapes.box(7.0D / 16.0D, 0.0D, 7.0D / 16.0D, 9.0D / 16.0D, 1.5D, 9.0D / 16.0D);
    private static final VoxelShape SIGN_SHAPE_UNDER =
        Shapes.box(7.0D / 16.0D, -0.5D, 7.0D / 16.0D, 9.0D / 16.0D, 1.0D, 9.0D / 16.0D);
    /** (BlockPoint): height 5/16 */
    private static final VoxelShape POINT_SHAPE = Shapes.box(0.0D, 0.0D, 0.0D, 1.0D, 0.3125D, 1.0D);
    /** (BlockCrossingGate): 2/16 14/16 height 3 */
    private static final VoxelShape CROSSING_SHAPE =
        Shapes.box(0.125D, 0.0D, 0.125D, 0.875D, 3.0D, 0.875D);
    /** (BlockConnector): 0.25 0.75 */
    private static final VoxelShape SCAFFOLD_FLOOR = Shapes.box(0.0D, 0.0D, 0.0D, 1.0D, 0.0625D, 1.0D);
    private static final VoxelShape SCAFFOLD_RAIL_XP = Shapes.box(0.9375D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D);
    private static final VoxelShape SCAFFOLD_RAIL_XN = Shapes.box(0.0D, 0.0D, 0.0D, 0.0625D, 1.5D, 1.0D);
    private static final VoxelShape SCAFFOLD_RAIL_ZP = Shapes.box(0.0D, 0.0D, 0.9375D, 1.0D, 1.5D, 1.0D);
    private static final VoxelShape SCAFFOLD_RAIL_ZN = Shapes.box(0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 0.0625D);
    private static final VoxelShape STAIR_WALL_XN = Shapes.box(0.0D, 0.0D, 0.0D, 0.0625D, 2.0D, 1.0D);
    private static final VoxelShape STAIR_WALL_XP = Shapes.box(0.9375D, 0.0D, 0.0D, 1.0D, 2.0D, 1.0D);
    private static final VoxelShape STAIR_WALL_ZN = Shapes.box(0.0D, 0.0D, 0.0D, 1.0D, 2.0D, 0.0625D);
    private static final VoxelShape STAIR_WALL_ZP = Shapes.box(0.0D, 0.0D, 0.9375D, 1.0D, 2.0D, 1.0D);

    /** 足場当たり判定 16パターン (bit0=XP, bit1=XN, bit2=ZP, bit3=ZN) を事前ベイク・最適化 */
    private static final VoxelShape[] SCAFFOLD_SHAPES = new VoxelShape[16];
    /** 階段当たり判定 4方向 x 4壁パターン (bit0=負側壁, bit1=正側壁) を事前ベイク・最適化 */
    private static final VoxelShape[][] STAIR_SHAPES = new VoxelShape[4][4];

    static {
        for (int mask = 0; mask < 16; mask++) {
            VoxelShape s = SCAFFOLD_FLOOR;
            if ((mask & 1) != 0) s = Shapes.or(s, SCAFFOLD_RAIL_XP);
            if ((mask & 2) != 0) s = Shapes.or(s, SCAFFOLD_RAIL_XN);
            if ((mask & 4) != 0) s = Shapes.or(s, SCAFFOLD_RAIL_ZP);
            if ((mask & 8) != 0) s = Shapes.or(s, SCAFFOLD_RAIL_ZN);
            SCAFFOLD_SHAPES[mask] = s.optimize();
        }
        for (int dir = 0; dir < 4; dir++) {
            VoxelShape steps = Shapes.empty();
            for (int i = 0; i < 4; i++) {
                double f = i * 0.25D;
                if (dir == 0 || dir == 2) {
                    double z = (dir == 2) ? f : 0.75D - f;
                    steps = Shapes.or(steps, Shapes.box(0.0D, f, z, 1.0D, 0.25D + f, 0.25D + z));
                } else {
                    double x = (dir == 1) ? f : 0.75D - f;
                    steps = Shapes.or(steps, Shapes.box(x, f, 0.0D, 0.25D + x, 0.25D + f, 1.0D));
                }
            }
            for (int wallMask = 0; wallMask < 4; wallMask++) {
                VoxelShape s = steps;
                if (dir == 0 || dir == 2) {
                    if ((wallMask & 1) != 0) s = Shapes.or(s, STAIR_WALL_XN);
                    if ((wallMask & 2) != 0) s = Shapes.or(s, STAIR_WALL_XP);
                } else {
                    if ((wallMask & 1) != 0) s = Shapes.or(s, STAIR_WALL_ZN);
                    if ((wallMask & 2) != 0) s = Shapes.or(s, STAIR_WALL_ZP);
                }
                STAIR_SHAPES[dir][wallMask] = s.optimize();
            }
        }
    }

    private static final VoxelShape CONNECTOR_SHAPE =
        Shapes.box(0.25D, 0.25D, 0.25D, 0.75D, 0.75D, 0.75D);
    /** (BlockFlag): 7/16 9/16 height 1 */
    private static final VoxelShape FLAG_SHAPE =
        Shapes.box(0.4375D, 0.0D, 0.4375D, 0.5625D, 1.0D, 0.5625D);
    /** (BlockTurnstile): 0.375 0.625 height 1.5 ( … */
    private static final VoxelShape TICKET_GATE_SHAPE_X =
        Shapes.box(0.375D, 0.0D, 0.0D, 0.625D, 1.5D, 1.0D);
    private static final VoxelShape TICKET_GATE_SHAPE_Z =
        Shapes.box(0.0D, 0.0D, 0.375D, 1.0D, 1.5D, 0.625D);

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity blockEntity) {
            if (blockEntity.getWireStart() != null && blockEntity.getWireEnd() != null) {
                return EMPTY_SHAPE;
            }
            return outlineShape(blockEntity.getCategory(), level, pos);
        }
        return RTM_SELECTION_SHAPE;
    }

    /** signal check model same */
    /** type ( ) setBlockBounds same */
    private static VoxelShape outlineShape(InstalledObjectCategory category, BlockGetter level, BlockPos pos) {
        if (category == null) {
            return RTM_SELECTION_SHAPE;
        }
        return switch (category) {
            case RAILROAD_SIGN -> level.getBlockState(pos.above()).isAir() ? SIGN_SHAPE : SIGN_SHAPE_UNDER;
            case POINT -> POINT_SHAPE;
            case CROSSING -> CROSSING_SHAPE;
            case INSULATOR, CONNECTOR_INPUT, CONNECTOR_OUTPUT -> connectorShape(level, pos);
            case FLAG -> FLAG_SHAPE;
            case TICKET_GATE -> ticketGateShape(level, pos);
            // 足場・階段の選択枠は 1 マス (本家 setBlockBoundsForItemRender)。柵や段は当たり判定だけ。
            // signal catenary etc. original BlockContainer 1…
            default -> RTM_SELECTION_SHAPE;
        };
    }

    /** BlockConnector.getBlockBounds: 0.25 0.75 */
    private static VoxelShape connectorShape(BlockGetter level, BlockPos pos) {
        int face = -1;
        if (level.getBlockEntity(pos) instanceof com.portofino.realtrainmodunofficial.blockentity
                .InstalledObjectBlockEntity be) {
            face = be.getMountFace();
        }
        double minX = 0.25D, minY = 0.25D, minZ = 0.25D, maxX = 0.75D, maxY = 0.75D, maxZ = 0.75D;
        switch (face) {
            case 0 -> maxY = 1.0D;   // 本家 case0: 上へ (1.7.10 の面番号)
            case 1 -> minY = 0.0D;
            case 2 -> maxZ = 1.0D;
            case 3 -> minZ = 0.0D;
            case 4 -> maxX = 1.0D;
            case 5 -> minX = 0.0D;
            default -> {
            }
        }
        return Shapes.box(minX, minY, minZ, maxX, maxY, maxZ);
    }

    /** BlockTurnstile.getSelectedBoundingBox: */
    private static VoxelShape ticketGateShape(BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof com.portofino.realtrainmodunofficial.blockentity
                .InstalledObjectBlockEntity be) {
            int dir = net.minecraft.util.Mth.floor(be.getYaw() / 90.0F + 0.5F) & 3;
            // Legacy behavior.
            return (dir == 0 || dir == 2) ? TICKET_GATE_SHAPE_Z : TICKET_GATE_SHAPE_X;
        }
        return TICKET_GATE_SHAPE_Z;
    }

    /** 本家 BlockScaffold.addCollisionBoxesToList */
    private static VoxelShape scaffoldShape(BlockGetter level, BlockPos pos) {
        boolean b0 = jp.ngt.rtm.block.BlockScaffold.dirAt(level, pos) == 0;
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        byte f0 = jp.ngt.rtm.block.BlockScaffold.getConnectionType(level, x + 1, y, z);
        byte f1 = jp.ngt.rtm.block.BlockScaffold.getConnectionType(level, x - 1, y, z);
        byte f2 = jp.ngt.rtm.block.BlockScaffold.getConnectionType(level, x, y, z + 1);
        byte f3 = jp.ngt.rtm.block.BlockScaffold.getConnectionType(level, x, y, z - 1);
        boolean alongZ = f2 == 1 || f3 == 1 || f2 == 3 || f3 == 3;
        boolean alongX = f0 == 2 || f1 == 2 || f0 == 3 || f1 == 3;

        int mask = 0;
        if (f0 == 0 && (b0 || alongZ)) mask |= 1;
        if (f1 == 0 && (b0 || alongZ)) mask |= 2;
        if (f2 == 0 && (!b0 || alongX)) mask |= 4;
        if (f3 == 0 && (!b0 || alongX)) mask |= 8;
        return SCAFFOLD_SHAPES[mask];
    }

    /** 本家 BlockScaffoldStairs.addCollisionBoxesToList */
    private static VoxelShape stairShape(BlockGetter level, BlockPos pos) {
        int dir = jp.ngt.rtm.block.BlockScaffold.dirAt(level, pos);
        boolean alongZ = dir == 0 || dir == 2;
        BlockPos negative = alongZ ? pos.west() : pos.north();
        BlockPos positive = alongZ ? pos.east() : pos.south();
        int walls = 0;
        if (stairConnection(level, negative, dir) != 3) walls |= 1;
        if (stairConnection(level, positive, dir) != 3) walls |= 2;
        return STAIR_SHAPES[dir][walls];
    }

    private static byte stairConnection(BlockGetter level, BlockPos pos, int dir) {
        return jp.ngt.rtm.block.BlockScaffoldStairs.getConnectionType(level, pos.getX(), pos.getY(), pos.getZ(), dir);
    }

    /**
     * 本家 BlockScaffoldStairs.onEntityWalking。1.7.10 では毎 tick ではなく、足音の鳴る 1 歩ごとに呼ばれる。
     * 1.21 の stepOn は接地中毎 tick 呼ばれるので、この tick の移動で歩数が進む時だけ動かす。
     */
    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!(level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be)
                || be.getCategory() != InstalledObjectCategory.STAIR
                || entity.isPassenger() || entity instanceof Player && entity.isShiftKeyDown()
                || !entity.isPushedByFluid()) {
            return;
        }
        var definition = be.getDefinition();
        float speed = definition == null ? 0.0F : definition.getConveyorSpeed();
        if (speed == 0.0F) {
            return;
        }
        double dx = entity.getX() - entity.xo;
        double dz = entity.getZ() - entity.zo;
        double walked = Math.sqrt(dx * dx + dz * dz) * 0.6D;
        if ((int) (entity.moveDist + walked) <= (int) entity.moveDist) {
            return;
        }
        // TileEntityScaffold.getMotionVec: (0, 0, speed) を 180 - dir * 90 度回す
        float rad = (float) Math.toRadians(180.0F - be.getDir() * 90.0F);
        entity.setDeltaMovement(entity.getDeltaMovement().add(
            net.minecraft.util.Mth.sin(rad) * speed, 0.0D, net.minecraft.util.Mth.cos(rad) * speed));
    }

    /** block for: category collision log */
    private static final java.util.Set<String> COLLISION_PROBED =
        java.util.concurrent.ConcurrentHashMap.newKeySet();

    private static VoxelShape probe(InstalledObjectCategory category, VoxelShape shape) {
        return shape;
    }

    private static boolean isFullBlockShape(VoxelShape shape) {
        net.minecraft.world.phys.AABB b = shape.bounds();
        return b.minX <= 0.0D && b.minY <= 0.0D && b.minZ <= 0.0D
            && b.maxX >= 1.0D && b.maxY >= 1.0D && b.maxZ >= 1.0D;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity blockEntity) {
            if (blockEntity.getWireStart() != null && blockEntity.getWireEnd() != null) {
                return EMPTY_SHAPE;
            }
            InstalledObjectCategory category = blockEntity.getCategory();
            if (category == InstalledObjectCategory.TICKET_GATE && blockEntity.isTicketGateOpen()) {
                return EMPTY_SHAPE;   // 本家 BlockTurnstile: 開いていれば null
            }
            if (category == InstalledObjectCategory.FLUORESCENT) {
                return EMPTY_SHAPE;   // 本家 BlockFluorescent: 当たり判定なし (壊せはする)
            }
            // ★ / collision original addCollisionBoxToList ( 1/16…
            if (category == InstalledObjectCategory.SCAFFOLD) {
                return probe(category, scaffoldShape(level, pos));
            }
            if (category == InstalledObjectCategory.STAIR) {
                return probe(category, stairShape(level, pos));
            }
            VoxelShape outline = outlineShape(category, level, pos);
            // block for: blockcollision category
            if (isFullBlockShape(outline)) {
                probe(category, outline);
            }
            return outline;
        }
        return RTM_SELECTION_SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, RealTrainModUnofficialBlockEntities.INSTALLED_OBJECT.get(), InstalledObjectBlockEntity::tick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(RealTrainModUnofficialItems.IC_CARD_ITEM.get())
            && level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be
            && be.getCategory() == InstalledObjectCategory.TICKET_GATE) {
            // 閉じているときだけ開き、操作した本人に sound_OnActivate が鳴る
            if (!be.isTicketGateOpen()) {
                be.onActivate();
            }
            if (!level.isClientSide) {
                be.activateTicketGate();
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        // pass (original BlockTurnstile.onEntityCollidedWithB…
        if (stack.getItem() instanceof com.portofino.realtrainmodunofficial.item.TicketItem ticket
            && level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be
            && be.getCategory() == InstalledObjectCategory.TICKET_GATE) {
            // 閉じているときだけ開き、操作した本人に sound_OnActivate が鳴る
            if (!be.isTicketGateOpen()) {
                be.onActivate();
            }
            if (!level.isClientSide) {
                ItemStack remainder = ticket.consume(stack);
                // Legacy behavior.
                player.setItemInHand(hand, remainder);
                be.activateTicketGate();
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        // Legacy behavior.
        if (stack.getItem() instanceof com.portofino.realtrainmodunofficial.item.CrowbarItem
            && level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity point
            && point.getCategory() == InstalledObjectCategory.POINT) {
            if (!level.isClientSide) {
                point.setPointMove(-point.getPointMove());
            }
            point.onActivate();
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        // Legacy behavior.
        boolean crowbar = stack.getItem() instanceof com.portofino.realtrainmodunofficial.item.CrowbarItem;
        boolean wrenchSneak = player.isShiftKeyDown()
            && stack.getItem() instanceof com.portofino.realtrainmodunofficial.item.RtmWrenchItem;
        if ((crowbar || wrenchSneak) && level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be) {
            if (level.isClientSide) {
                com.portofino.realtrainmodunofficial.ClientHooks.openChangeOffsetScreen(be);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        // Legacy behavior.
        if (!player.isShiftKeyDown()
            && level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be
            && be.getDefinition() != null && be.getDefinition().getCustomForm() != null) {
            if (level.isClientSide) {
                com.portofino.realtrainmodunofficial.ClientHooks.openMachineConfigScreen(pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.BlockHitResult hit) {
        // 本家 BlockOrnamentBase.onBlockActivated: 素手でスニーク+右クリックするとモデルを選び直せる
        if (player.isShiftKeyDown() && level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be
            && isScaffold(be.getCategory())) {
            if (level.isClientSide) {
                com.portofino.realtrainmodunofficial.ClientHooks.openPlacedModelSelectScreen(pos);
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
        }
        // Legacy behavior.
        if (level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be && be.isSpeaker()
            && !player.isShiftKeyDown()) {
            if (level.isClientSide) {
                com.portofino.realtrainmodunofficial.ClientHooks.openSpeakerScreen(pos);
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
        }
        // Legacy behavior.
        if (level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be
            && be.getCategory() == InstalledObjectCategory.SIGNBOARD) {
            if (level.isClientSide) {
                com.portofino.realtrainmodunofficial.ClientHooks.openSignboardScreen(pos);
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
        }
        // train : right → output coordinates ( / ) set GUI
        if (level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be
            && be.getCategory() == InstalledObjectCategory.TRAIN_DETECTOR) {
            if (level.isClientSide) {
                com.portofino.realtrainmodunofficial.ClientHooks.openDetectorConfigScreen(pos);
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
        }
        // Legacy behavior.
        if (level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be
            && be.getCategory() == InstalledObjectCategory.POINT) {
            if (!level.isClientSide) {
                be.setPointActivated(!be.isPointActivated());
                // Legacy behavior.
                level.updateNeighborsAt(pos, this);
                level.updateNeighborsAt(pos.below(), this);
            }
            be.onActivate();
            return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
        }
        // Legacy behavior.
        if (level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be
            && be.getCategory() == InstalledObjectCategory.TICKET_VENDOR) {
            if (!level.isClientSide) {
                player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                    (id, inv, p) -> new com.portofino.realtrainmodunofficial.menu.TicketVendorMenu(id, inv,
                        net.minecraft.world.inventory.ContainerLevelAccess.create(level, pos)),
                    net.minecraft.network.chat.Component.empty()));
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
        }
        // Legacy behavior.
        if (level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be
            && be.getCategory() == InstalledObjectCategory.RAILROAD_SIGN) {
            if (level.isClientSide) {
                com.portofino.realtrainmodunofficial.ClientHooks.openRailroadSignScreen(pos);
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
        }
        // Legacy behavior.
        if (!player.isShiftKeyDown()
            && level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity cfgBe
            && cfgBe.getDefinition() != null && cfgBe.getDefinition().getCustomForm() != null) {
            if (level.isClientSide) {
                com.portofino.realtrainmodunofficial.ClientHooks.openMachineConfigScreen(pos);
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide) {
            updatePoweredState(level, pos);
        }
        super.onPlace(state, level, pos, oldState, isMoving);
    }

    /** electric: output signal output */
    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, net.minecraft.world.level.BlockGetter getter, BlockPos pos,
                            net.minecraft.core.Direction direction) {
        if (getter.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be) {
            // ★original (RS signalconvert )
            if (be.getCategory() == InstalledObjectCategory.POINT) {
                return be.isPointActivated() ? 15 : 0;
            }
        }
        return 0;
    }

    /** BlockPoint.getStrongPower samevalue return */
    @Override
    protected int getDirectSignal(BlockState state, net.minecraft.world.level.BlockGetter getter, BlockPos pos,
                                  net.minecraft.core.Direction direction) {
        if (getter.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be
                && be.getCategory() == InstalledObjectCategory.POINT) {
            return be.isPointActivated() ? 15 : 0;
        }
        return super.getDirectSignal(state, getter, pos, direction);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, net.minecraft.world.level.block.Block block, BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide) {
            updatePoweredState(level, pos);
        }
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
    }

    private record SignalRestoration(Level level,BlockPos pos) {}
    private static final ThreadLocal<java.util.Set<SignalRestoration>> SIGNAL_RESTORATIONS=
            ThreadLocal.withInitial(java.util.HashSet::new);

    @Override
    public boolean onDestroyedByPlayer(BlockState state,Level level,BlockPos pos,Player player,
                                       boolean willHarvest,net.minecraft.world.level.material.FluidState fluid) {
        if (!(level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity signal)
                || !signal.isSignal() || signal.getSignalOrigBlock()==null) {
            return super.onDestroyedByPlayer(state,level,pos,player,willHarvest,fluid);
        }
        BlockState original=signal.getSignalOrigBlock();
        net.minecraft.nbt.CompoundTag saved=signal.getSignalOrigTileNbt();
        if(saved!=null) saved=saved.copy();
        if(!level.isClientSide) {
            removeSignalLink(level,pos);
            if(original.isAir()) removeAttachedWires(level,pos);
        }
        var restoring=SIGNAL_RESTORATIONS.get();
        var key=new SignalRestoration(level,pos.immutable()); restoring.add(key);
        try {
            // Signals and RTMU poles share one Block type.
            level.removeBlockEntity(pos);
            level.setBlock(pos,original,3);
            if(original.getBlock() instanceof net.minecraft.world.level.block.EntityBlock factory) {
                BlockEntity restored=level.getBlockEntity(pos);
                if(restored==null) {
                    restored=factory.newBlockEntity(pos,original);
                    if(restored!=null) level.setBlockEntity(restored);
                }
                if(restored!=null) {
                    if(saved!=null) restored.loadWithComponents(saved,level.registryAccess());
                    restored.setChanged();
                }
            }
            // An unchanged BlockState still needs a fresh block…
            level.sendBlockUpdated(pos,state,original,3);
            if(!level.isClientSide) level.updateNeighborsAt(pos,original.getBlock());
        } finally {
            restoring.remove(key); if(restoring.isEmpty()) SIGNAL_RESTORATIONS.remove();
        }
        if(!level.isClientSide && !player.getAbilities().instabuild) {
            popResource(level,pos,new ItemStack(RealTrainModUnofficialItems.SIGNAL_ITEM.get()));
        }
        return true;
    }

    @Override
    public void playerDestroy(Level level,Player player,BlockPos pos,BlockState state,
                              @Nullable BlockEntity blockEntity,ItemStack tool) {
        if(blockEntity instanceof InstalledObjectBlockEntity signal && signal.isSignal()
                && signal.getSignalOrigBlock()!=null) {
            // The attachment was removed and dropped in onDestr…
            player.awardStat(net.minecraft.stats.Stats.BLOCK_MINED.get(this));
            player.causeFoodExhaustion(0.005F);
            return;
        }
        super.playerDestroy(level,player,pos,state,blockEntity,tool);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!level.isClientSide && state.getBlock() != newState.getBlock()
                && !SIGNAL_RESTORATIONS.get().contains(new SignalRestoration(level,pos))) {
            removeSignalLink(level, pos);
            removeAttachedWires(level, pos);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    private static void removeSignalLink(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity blockEntity) || !blockEntity.isSignal()) {
            return;
        }
        SignalNetworkSavedData.get(serverLevel).removeSignal(serverLevel, pos, blockEntity.getSignalChannel());
    }

    private static void removeAttachedWires(Level level, BlockPos pos) {
        int radius = 64;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos checkPos = pos.offset(dx, dy, dz);
                    if (!(level.getBlockEntity(checkPos) instanceof InstalledObjectBlockEntity blockEntity)) {
                        continue;
                    }
                    BlockPos start = blockEntity.getWireStart();
                    BlockPos end = blockEntity.getWireEnd();
                    if (pos.equals(start) || pos.equals(end)) {
                        level.removeBlock(checkPos, false);
                    }
                }
            }
        }
    }

    private static void updatePoweredState(Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity blockEntity)) {
            return;
        }
        InstalledObjectCategory cat = blockEntity.getCategory();
        if (cat == InstalledObjectCategory.SPEAKER) {
            return;
        }
        // : signal / blocklight source update
        if (cat == InstalledObjectCategory.LIGHT) {
            boolean powered = level.hasNeighborSignal(pos);
            if (blockEntity.isPowered() != powered) {
                blockEntity.setPowered(powered);
                level.getLightEngine().checkBlock(pos);
                level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 3);
            }
            return;
        }
        if (cat != InstalledObjectCategory.CROSSING && !hasDefinitionRunningSound(blockEntity)) {
            return;
        }
        // hasNeighborSignal etc. getBestNei…
        boolean powered = level.getBestNeighborSignal(pos) > 0;
        blockEntity.setPowered(powered);
        level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 3);
    }

    private static boolean hasDefinitionRunningSound(InstalledObjectBlockEntity blockEntity) {
        var definition = InstalledObjectRegistry.getById(blockEntity.getDefinitionId());
        String sound = definition == null ? "" : definition.getRunningSound();
        return sound != null && !sound.isBlank();
    }
}
