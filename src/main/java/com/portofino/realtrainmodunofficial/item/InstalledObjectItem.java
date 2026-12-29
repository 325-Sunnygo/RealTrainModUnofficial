package com.portofino.realtrainmodunofficial.item;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents;
import com.portofino.realtrainmodunofficial.ClientHooks;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

// jp.ngt.rtm.item.ItemInstalledObject inheritance NGTO Bui…
public class InstalledObjectItem extends jp.ngt.rtm.item.ItemInstalledObject implements ModelSelectableItem {
    private final InstalledObjectCategory category;

    public InstalledObjectItem(InstalledObjectCategory category) {
        super(new Properties());
        this.category = category;
    }

    /** KaizPatchX customIconTexture for rendering */
    @Override
    public void initializeClient(java.util.function.Consumer<
            net.neoforged.neoforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            private com.portofino.realtrainmodunofficial.client.renderer.CustomIconItemRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new com.portofino.realtrainmodunofficial.client.renderer.CustomIconItemRenderer();
                }
                return renderer;
            }
        });
    }

    public InstalledObjectCategory getCategory() {
        return category;
    }

    // --- NGTO Builder Wire compatibility (original ItemWithModel …

    /** model bare name ( ) */
    public String getModelName(Object stackLike) {
        InstalledObjectDefinition def = selectedDefinition(stackLike);
        return def == null ? "" : def.getBareName();
    }

    /** model connectorType ("Relay" ) */
    public String getSubType(Object stackLike) {
        InstalledObjectDefinition def = selectedDefinition(stackLike);
        return def == null ? "" : def.getSubType();
    }

    private InstalledObjectDefinition selectedDefinition(Object stackLike) {
        ItemStack stack = jp.ngt.mccompat.ItemStackCompat.unwrap(stackLike);
        if (stack == null) {
            return null;
        }
        String id = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedModelId(stack);
        return InstalledObjectRegistry.getById(id);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        // model (original Input01/Output01) —
        if (category == InstalledObjectCategory.CONNECTOR_INPUT
                || category == InstalledObjectCategory.CONNECTOR_OUTPUT) {
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        }
        if (level.isClientSide) {
            ClientHooks.openInstalledObjectSelectScreen(player, player.getItemInHand(hand), category);
        }
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    /** default (Input01/Output01 category ) */
    private static InstalledObjectDefinition findDefaultConnector(InstalledObjectCategory category) {
        String defaultName = switch (category) {
            case CONNECTOR_INPUT -> "input01";
            case SCAFFOLD -> "scaffold01";
            case STAIR -> "scaffoldstair01";
            default -> "output01";
        };
        InstalledObjectDefinition fallback = null;
        for (InstalledObjectDefinition def : InstalledObjectRegistry.getByCategory(category)) {
            if (fallback == null) {
                fallback = def;
            }
            // ID "category:pack:name" for check
            String id = def.getId().toLowerCase(java.util.Locale.ROOT);
            if (id.endsWith(":" + defaultName) || id.equals(defaultName)) {
                return def;
            }
        }
        return fallback;
    }

    /** rail (train ) */
    private record RailSnap(float yaw, float pitch, float roll, double offX, double offY, double offZ) {
    }

    /** ItemInstalledObject.setEntityOnRail */
    @javax.annotation.Nullable
    private static RailSnap computeRailSnap(Level level, BlockPos railPos, BlockPos placePos, Player player) {
        jp.ngt.rtm.rail.util.RailMap rm = jp.ngt.rtm.rail.TileEntityLargeRailBase.getRailMapFromCoordinates(
                level, null, railPos.getX(), railPos.getY(), railPos.getZ());
        if (rm == null) {
            return null;
        }
        final int split = 128;
        int index = rm.getNearlestPoint(split, railPos.getX() + 0.5D, railPos.getZ() + 0.5D);
        if (index < 0) {
            index = 0;
        }
        double[] rpos = rm.getRailPos(split, index);
        // Legacy behavior.
        double posX = rpos[1];
        double posZ = rpos[0];
        double posY = rm.getRailHeight(split, index) + 0.0625D;

        // Legacy behavior.
        float railYaw = rm.getRailYaw(split, index);
        float playerFacing = -player.getYRot() + 180.0F;
        boolean invert = Math.abs(net.minecraft.util.Mth.wrapDegrees(railYaw - playerFacing)) > 90.0F;
        float sign = invert ? -1.0F : 1.0F;
        if (invert) {
            railYaw += 180.0F;
        }

        // Legacy behavior.
        float yaw = railYaw;
        float pitch = -rm.getRailPitch(split, index) * sign;
        float roll = rm.getRailRoll(split, index) * sign;

        return new RailSnap(yaw, pitch, roll,
                posX - (placePos.getX() + 0.5D),
                posY - placePos.getY(),
                posZ - (placePos.getZ() + 0.5D));
    }

    /** TileEntityPlaceable.setRotation(player, interv */
    /** entityimplementation (ATC / train / ) entity */
    private static jp.ngt.rtm.entity.EntityInstalledObject createWiringEntity(
            InstalledObjectCategory category, net.minecraft.world.level.Level level) {
        var entities = com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.class;
        return switch (category) {
            case ATC -> new jp.ngt.rtm.entity.EntityATC(
                com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.ATC.get(), level);
            case TRAIN_DETECTOR -> new jp.ngt.rtm.entity.EntityTrainDetector(
                com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.TRAIN_DETECTOR.get(),
                level);
            case BUMPING_POST -> new jp.ngt.rtm.entity.EntityBumpingPost(
                com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities
                    .BUMPING_POST_ENTITY.get(),
                level);
            case TRANSPONDER -> new jp.ngt.rtm.entity.EntityTransponder(
                com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.TRANSPONDER.get(), level);
            default -> null;
        };
    }

    /** ItemWithModel.getModelState: item save DataMa */
    private static void applySelectedState(ItemStack stack, jp.ngt.rtm.modelpack.state.ResourceState state) {
        if (state == null) {
            return;
        }
        String dataMap = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedDataMap(stack);
        if (dataMap != null && !dataMap.isBlank()) {
            state.setArg(dataMap, true);
        }
        state.color = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedColor(stack);
        String customName = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedCustomName(stack);
        if (customName != null && !customName.isBlank()) {
            state.setName(customName);
        }
    }

    public static void applyDataMap(String dataMap,
                                    com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity blockEntity) {
        for (String[] entry : jp.ngt.rtm.modelpack.state.DataMap.convertArg(dataMap)) {
            if (entry != null && entry.length >= 3) {
                blockEntity.putScriptData(entry[0], entry[2]);
            }
        }
    }

    /** block : scriptData (DataMap) color */
    private static void applySelectedStateToBlock(ItemStack stack,
                                                  com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity blockEntity) {
        if (blockEntity == null) {
            return;
        }
        String dataMap = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedDataMap(stack);
        if (dataMap != null && !dataMap.isBlank()) {
            applyDataMap(dataMap, blockEntity);
        }
        blockEntity.setWireColor(
                com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedColor(stack));
    }

    private boolean isScaffold() {
        return category == InstalledObjectCategory.SCAFFOLD || category == InstalledObjectCategory.STAIR;
    }

    private static float honkeRotation(net.minecraft.world.entity.player.Player player) {
        float interval = player.isShiftKeyDown() ? 1.0F : 15.0F;
        return honkeRotation(player, interval);
    }

    /** setRotation(player, interval) ( */
    private static float honkeRotation(net.minecraft.world.entity.player.Player player, float interval) {
        double a = jp.ngt.ngtlib.math.NGTMath.normalizeAngle(
                -player.getYRot() + 180.0D + (interval / 2.0D));
        int steps = net.minecraft.util.Mth.floor(a / interval);
        return (float) steps * interval;
    }

    /** 本家 BlockScaffold / BlockScaffoldStairs.onBlockPlacedBy: 南向きが 2、足場は Z = 0 / X = 1 だけ */
    private static float scaffoldYaw(net.minecraft.world.entity.player.Player player, InstalledObjectCategory category) {
        int dir = net.minecraft.util.Mth.floor(
            jp.ngt.ngtlib.math.NGTMath.normalizeAngle(player.getYRot() + 180.0D) / 90.0D + 0.5D) & 3;
        return (category == InstalledObjectCategory.SCAFFOLD ? dir & 1 : dir) * 90.0F;
    }

    /** signal ItemSignal player */
    private static float signalYaw(net.minecraft.core.Direction clickedFace,
                                   net.minecraft.world.entity.player.Player player) {
        return switch (clickedFace) {
            case NORTH -> 180.0F;
            case SOUTH -> 0.0F;
            case WEST -> 270.0F;
            case EAST -> 90.0F;
            // updown : original support original 90
            default -> {
                double a = jp.ngt.ngtlib.math.NGTMath.normalizeAngle(-player.getYRot() + 180.0D + 45.0D);
                yield (float) (net.minecraft.util.Mth.floor(a / 90.0D) * 90);
            }
        };
    }

    /** ItemInstalledObject : floor(normalizeAngl */
    private static byte signDirectionOf(float yaw) {
        float a = (yaw + 180.0F) % 360.0F;
        if (a < 0.0F) {
            a += 360.0F;
        }
        return (byte) (net.minecraft.util.Mth.floor(a / 90.0F + 0.5F) & 3);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (player == null) {
            return InteractionResult.PASS;
        }
        // CUSTOM_DATA from ( world …
        String selectedId = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedModelId(stack);
        InstalledObjectDefinition definition = InstalledObjectRegistry.getById(selectedId);
        if (definition == null || definition.getCategory() != category) {
            // originaldefaultmodel (Input01/Output01) —
            if (category == InstalledObjectCategory.CONNECTOR_INPUT
                    || category == InstalledObjectCategory.CONNECTOR_OUTPUT) {
                definition = findDefaultConnector(category);
                if (definition == null) {
                    if (!level.isClientSide) {
                        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                                "コネクタのモデル (Input01/Output01) が見つかりません"), true);
                    }
                    return InteractionResult.FAIL;
                }
            } else if (isScaffold() && (definition = findDefaultConnector(category)) != null) {
                // 本家 getDefaultModelName: 選ばずに置くと Scaffold01 / ScaffoldStair01
                selectedId = definition.getId();
            } else {
                if (level.isClientSide) {
                    ClientHooks.openInstalledObjectSelectScreen(player, stack, category);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }

        net.minecraft.core.Direction clickedFace = context.getClickedFace();
        boolean signal = category == InstalledObjectCategory.SIGNAL;
        // ★original ItemSignal: block signal ( )
        if (signal && clickedFace.getAxis().isVertical()) {
            return InteractionResult.PASS;
        }
        // Legacy behavior.
        boolean topOnly = category == InstalledObjectCategory.CROSSING
                || category == InstalledObjectCategory.POINT
                || category == InstalledObjectCategory.TICKET_VENDOR;
        if (topOnly && clickedFace != net.minecraft.core.Direction.UP) {
            return InteractionResult.PASS;
        }
        BlockPos placePos = signal
                ? context.getClickedPos()
                : context.getClickedPos().relative(clickedFace);
        BlockState state = level.getBlockState(placePos);
        if (!signal && !state.canBeReplaced()) {
            return InteractionResult.FAIL;
        }
        // 本家は空気の所にだけ置ける
        if (isScaffold() && !state.isAir()) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        // Legacy behavior.
        if (signal
                && level.getBlockEntity(placePos) instanceof InstalledObjectBlockEntity existing
                && existing.getCategory() == InstalledObjectCategory.SIGNAL) {
            return InteractionResult.FAIL;
        }
        // (crossing etc. common)
        float placeYaw = player.getYRot();
        float placeMountPitch = 0.0F;
        // / : original ItemInstalledObject — (meta 0-…
        boolean honkeFaceMount = category == InstalledObjectCategory.INSULATOR
                || category == InstalledObjectCategory.SIGNBOARD
                || category == InstalledObjectCategory.CONNECTOR_INPUT
                || category == InstalledObjectCategory.CONNECTOR_OUTPUT;
        // Legacy behavior.
        boolean uprightOnly = category == InstalledObjectCategory.POINT
                || category == InstalledObjectCategory.TICKET_VENDOR
                || category == InstalledObjectCategory.RAILROAD_SIGN;
        // (original LIGHT + rotateByMetadata ): original Item…
        boolean rotateByMeta = definition.isRotateByMetadata();
        // : original ItemInstalledObject direction (0..7) …
        boolean fluorescent = category == InstalledObjectCategory.FLUORESCENT;
        // catenary : original ItemInstalledObject LINEPOLE setRotat…
        boolean gridAligned = category == InstalledObjectCategory.OVERHEAD_LINE_POLE
                || category == InstalledObjectCategory.PIPE;
        // train ATC up : original ItemInstalledObject.setEnti…
        boolean railMounted = category == InstalledObjectCategory.TRAIN_DETECTOR
                || category == InstalledObjectCategory.BUMPING_POST
                || category == InstalledObjectCategory.TRANSPONDER
                || category == InstalledObjectCategory.ATC;
        RailSnap railSnap = railMounted
                ? computeRailSnap(level, context.getClickedPos(), placePos, player)
                : null;
        // Legacy behavior.
        if (railMounted && (clickedFace != net.minecraft.core.Direction.UP || railSnap == null)) {
            return InteractionResult.PASS;
        }
        // ★original : /
        if (railSnap != null) {
            placeYaw = railSnap.yaw();
            placeMountPitch = railSnap.pitch();
        } else if (category == InstalledObjectCategory.SIGNAL) {
            // Legacy behavior.
            placeYaw = signalYaw(clickedFace, player);
        } else if (category == InstalledObjectCategory.WIRE || gridAligned || fluorescent) {
            placeYaw = 0.0F;
        } else if (category == InstalledObjectCategory.TICKET_GATE) {
            // Legacy behavior.
            placeYaw = honkeRotation(player, 90.0F);
        } else if (category == InstalledObjectCategory.SCAFFOLD
                || category == InstalledObjectCategory.STAIR) {
            // Legacy behavior.
            placeYaw = scaffoldYaw(player, category);
        } else {
            // Legacy behavior.
            placeYaw = honkeRotation(player);
        }
        // ★original: ATC / train / block entity (Entity…
        jp.ngt.rtm.entity.EntityInstalledObject wiringEntity = createWiringEntity(category, level);
        if (wiringEntity != null) {
            if (!level.isClientSide) {
                wiringEntity.setModelName(definition.getId());
                // ★original ItemInstalledObject.setEntityOnRail: double p…
                double offX = railSnap != null ? railSnap.offX() : 0.0D;
                double offY = railSnap != null ? railSnap.offY() : 0.0D;
                double offZ = railSnap != null ? railSnap.offZ() : 0.0D;
                float placePitch = railSnap != null ? railSnap.pitch() : 0.0F;
                float placeRoll = railSnap != null ? railSnap.roll() : 0.0F;
                wiringEntity.moveTo(placePos.getX() + 0.5D + offX, placePos.getY() + offY,
                    placePos.getZ() + 0.5D + offZ, placeYaw, placePitch);
                // Legacy behavior.
                wiringEntity.rotationRoll = placeRoll;
                applySelectedState(stack, wiringEntity.getResourceState());
                level.addFreshEntity(wiringEntity);
                jp.ngt.rtm.RTMSoundTypes.playPlace(level, placePos, net.minecraft.world.level.block.SoundType.STONE);
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            // Legacy behavior.
            net.minecraft.nbt.CompoundTag signalOrigTileNbt = null;
            if (signal && level.getBlockEntity(placePos)
                    instanceof net.minecraft.world.level.block.entity.BlockEntity old) {
                signalOrigTileNbt = old.saveWithFullMetadata(level.registryAccess());
            }
            level.setBlock(placePos, RealTrainModUnofficialBlocks.INSTALLED_OBJECT.get().defaultBlockState(), 3);
            if (level.getBlockEntity(placePos) instanceof InstalledObjectBlockEntity blockEntity) {
                blockEntity.setDefinition(definition.getId(), category, placeYaw);
                applySelectedStateToBlock(stack, blockEntity);
                blockEntity.setMountPitch(placeMountPitch);
                if (signal) {
                    // Legacy behavior.
                    blockEntity.setSignalOrigBlock(state);
                    if (signalOrigTileNbt != null) {
                        blockEntity.setSignalOrigTileNbt(signalOrigTileNbt);
                    }
                    // Legacy behavior.
                    blockEntity.setSignalBodyYaw(honkeRotation(player));
                }
                if (railSnap != null) {
                    // rail up model ( placePos + (0.5, 0, 0.…
                    blockEntity.setRenderOffset(railSnap.offX(), railSnap.offY(), railSnap.offZ());
                    blockEntity.setMountRoll(railSnap.roll());
                } else if (fluorescent) {
                    // Legacy behavior.
                    blockEntity.setFluorescentDir(fluorescentDir(clickedFace, player.getYRot()));
                    blockEntity.setRenderOffset(0.0D, 0.0D, 0.0D);
                } else if (rotateByMeta) {
                    // Legacy behavior.
                    blockEntity.setMountFace(clickedFace.ordinal());
                    blockEntity.setRenderOffset(0.0D, 0.0D, 0.0D);
                } else if (honkeFaceMount) {
                    // Legacy behavior.
                    blockEntity.setMountFace(clickedFace.ordinal());
                    blockEntity.setRenderOffset(0.0D, 0.0D, 0.0D);
                    // ★original ItemInstalledObject: block DIRECT…
                    if (category == InstalledObjectCategory.CONNECTOR_INPUT
                            || category == InstalledObjectCategory.CONNECTOR_OUTPUT) {
                        blockEntity.setDirectTarget(context.getClickedPos());
                    }
                    if (category == InstalledObjectCategory.SIGNBOARD) {
                        // Legacy behavior.
                        blockEntity.setSignDirection(signDirectionOf(player.getYRot()));
                    }
                } else if (category == InstalledObjectCategory.PIPE) {
                    // : (0-5) save
                    blockEntity.setMountFace(clickedFace.ordinal());
                    blockEntity.setRenderOffset(0.0D, 0.0D, 0.0D);
                } else {
                    blockEntity.setRenderOffset(0.0D, 0.0D, 0.0D);
                }
                level.sendBlockUpdated(placePos, blockEntity.getBlockState(), blockEntity.getBlockState(), 3);
            }
            jp.ngt.rtm.RTMSoundTypes.playPlace(level, placePos, jp.ngt.rtm.RTMSoundTypes.of(category));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** ItemInstalledObject direction (TileEntityFluor */
    private static byte fluorescentDir(net.minecraft.core.Direction clickedFace, float playerYaw) {
        // Legacy behavior.
        int quadrant = net.minecraft.util.Mth.floor(playerYaw * 4.0F / 360.0F + 0.5F) & 3;
        boolean alongZ = quadrant == 0 || quadrant == 2;
        return switch (clickedFace) {
            case DOWN -> (byte) (alongZ ? 0 : 4);   // 天井から吊る
            case UP -> (byte) (alongZ ? 2 : 6);     // 床に置く
            case NORTH -> (byte) 1;
            case SOUTH -> (byte) 3;
            case WEST -> (byte) 5;
            case EAST -> (byte) 7;
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        // Legacy behavior.
        if (category == InstalledObjectCategory.CONNECTOR_INPUT) {
            lines.add(Component.translatable("usage.realtrainmodunofficial.connector_in")
                .withStyle(ChatFormatting.GRAY));
        } else if (category == InstalledObjectCategory.CONNECTOR_OUTPUT) {
            lines.add(Component.translatable("usage.realtrainmodunofficial.connector_out")
                .withStyle(ChatFormatting.GRAY));
        }
        String selectedId = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedModelId(stack);
        if (selectedId != null && !selectedId.isBlank()) {
            InstalledObjectDefinition def = InstalledObjectRegistry.getById(selectedId);
            String name = def != null ? def.getDisplayName() : selectedId;
            lines.add(Component.translatable("tooltip.realtrainmodunofficial.model.selected", name).withStyle(ChatFormatting.GRAY));
        } else {
            lines.add(Component.translatable("tooltip.realtrainmodunofficial.model.none").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    @Override
    public List<SelectableModelInfo> getSelectableModels() {
        return InstalledObjectRegistry.getByCategory(category).stream()
            .map(def -> new SelectableModelInfo(def.getId(), def.getDisplayName(), def.getPackName(), def.getButtonTexture()))
            .toList();
    }
}
