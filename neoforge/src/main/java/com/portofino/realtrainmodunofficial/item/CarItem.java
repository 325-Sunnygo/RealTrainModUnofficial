package com.portofino.realtrainmodunofficial.item;

import com.portofino.realtrainmodunofficial.ClientHooks;
import com.portofino.realtrainmodunofficial.entity.CarEntity;
import com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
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
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** 自動車 */
public class CarItem extends jp.ngt.rtm.item.ItemVehicle implements ModelSelectableItem {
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

    public static final int CAR = 0, SHIP = 1, PLANE = 2, TROLLEY = 3, LIFT = 4;
    /** AE のリフトの既定名は実物が無いので、ある物にする */
    public static final String[] DEFAULT_MODELS = {"CV33", "WoodBoat", "NGT-1", "trolley", "lift_1seat_up"};

    public CarItem() {
        super(new Properties().stacksTo(1));
    }

    /** 既定のモデルの乗り物 */
    public static CarEntity create(Level level, int kind) {
        CarEntity car = RealTrainModUnofficialEntities.CAR.get().create(level);
        if (car != null) {
            car.setVehicleId(jp.ngt.mccompat.LegacyItemForms.carModel(kind));
        }
        return car;
    }

    /** 定義の種類。無ければ自動車 */
    public static int kindOf(VehicleDefinition def) {
        String type = def == null ? "" : def.getVehicleType();
        return switch (type == null ? "" : type.toLowerCase(java.util.Locale.ROOT)) {
            case "ship" -> SHIP;
            case "plane" -> PLANE;
            case "trolley" -> TROLLEY;
            case "lift" -> LIFT;
            default -> CAR;
        };
    }

    /** 選んだモデル。列車や未選択は null */
    private static VehicleDefinition selected(ItemStack stack, Player player) {
        String id = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedModelId(stack);
        if ((id == null || id.isBlank()) && player != null) {
            id = com.portofino.realtrainmodunofficial.vehicle.ServerVehicleSelection.get(player.getUUID());
        }
        VehicleDefinition def = id == null || id.isBlank() ? null : VehicleRegistry.getById(id);
        return def == null || def.getVehicleConfig() == null ? null : def;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();
        VehicleDefinition def = selected(stack, player);
        if (def == null) {
            if (level.isClientSide() && player != null) {
                ClientHooks.openCarSelectScreen(player, stack);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        int kind = kindOf(def);
        if (kind == TROLLEY || kind == LIFT) {
            if (!level.isClientSide() && player != null) {
                placeOnTrack(level, player, stack, def, context);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        // 船は use で水の上に置く
        if (context.getClickedFace() != net.minecraft.core.Direction.UP || kind == SHIP) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            spawn(level, player, stack, def, Vec3.atBottomCenterOf(context.getClickedPos().above()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    /** トロッコは線路、リフトは滑車へ (AE) */
    private static void placeOnTrack(Level level, Player player, ItemStack stack, VehicleDefinition def, UseOnContext context) {
        BlockPos pos = context.getClickedPos();
        net.minecraft.world.entity.Entity vehicle;
        if (kindOf(def) == TROLLEY) {
            if (context.getClickedFace() != net.minecraft.core.Direction.UP
                    || !(level.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.BaseRailBlock)) {
                return;
            }
            var trolley = new jp.ngt.rtm.entity.vehicle.EntityTrolley(level);
            trolley.setVehicleId(def.getId());
            trolley.setPos(pos.getX() + 0.5D, pos.getY() + 0.0625D, pos.getZ() + 0.5D);
            applyItemDataMap(trolley.getResourceState(), stack);
            vehicle = trolley;
        } else {
            if (!(level.getBlockEntity(pos) instanceof jp.ngt.rtm.block.tileentity.TileEntityMechanism pulley)
                    || pulley.getMechanismType() != jp.ngt.rtm.block.tileentity.MechanismType.PULLEY) {
                return;
            }
            var lift = new jp.ngt.rtm.entity.vehicle.EntityLift(level);
            lift.setVehicleId(def.getId());
            lift.hang(pulley);
            applyItemDataMap(lift.getResourceState(), stack);
            vehicle = lift;
        }
        if (jp.ngt.ngtlib.util.PermissionManager.INSTANCE.hasPermission(player, jp.ngt.rtm.RTMCore.EDIT_VEHICLE)) {
            level.addFreshEntity(vehicle);
        }
        // 権限が無くても減る (AE)
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }

    private static void spawn(Level level, Player player, ItemStack stack, VehicleDefinition def, Vec3 pos) {
        if (player != null && !jp.ngt.ngtlib.util.PermissionManager.INSTANCE.hasPermission(player, jp.ngt.rtm.RTMCore.EDIT_VEHICLE)) {
            return;
        }
        CarEntity car = RealTrainModUnofficialEntities.CAR.get().create(level);
        if (car == null) {
            return;
        }
        float yaw = player == null ? 0.0F : net.minecraft.util.Mth.wrapDegrees(-player.getYRot());
        car.moveTo(pos.x, pos.y, pos.z, yaw, 0.0F);
        car.setVehicleId(def.getId());
        applyItemDataMap(car.getResourceState(), stack);
        level.addFreshEntity(car);
        if (player != null && !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }

    private static void applyItemDataMap(jp.ngt.rtm.modelpack.state.ResourceState state, ItemStack stack) {
        state.color = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedColor(stack);
        String dataMap = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedDataMap(stack);
        if (dataMap == null || dataMap.isBlank()) {
            return;
        }
        state.setArg(dataMap, true);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        VehicleDefinition def = selected(player.getItemInHand(hand), player);
        if (def != null && kindOf(def) == SHIP) {
            var hit = getPlayerPOVHitResult(level, player, net.minecraft.world.level.ClipContext.Fluid.ANY);
            if (hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK && !level.getFluidState(hit.getBlockPos()).isEmpty()) {
                if (!level.isClientSide) {
                    spawn(level, player, player.getItemInHand(hand), def, Vec3.atBottomCenterOf(hit.getBlockPos().above()));
                }
                return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
            }
        }
        if (level.isClientSide) {
            ClientHooks.openCarSelectScreen(player, player.getItemInHand(hand));
        }
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    @Override
    public Component getName(ItemStack stack) {
        int kind = jp.ngt.mccompat.LegacyItemForms.damage(stack);
        return kind == CAR ? super.getName(stack) : Component.translatable(this.getDescriptionId() + switch (kind) {
            case SHIP -> ".ship";
            case PLANE -> ".plane";
            case TROLLEY -> ".trolley";
            default -> ".lift";
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String selectedId = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedModelId(stack);
        if (selectedId != null && !selectedId.isBlank()) {
            VehicleDefinition def = VehicleRegistry.getById(selectedId);
            String name = def != null ? def.getDisplayName() : selectedId;
            tooltip.add(Component.translatable("tooltip.realtrainmodunofficial.model.selected", name));
        } else {
            tooltip.add(Component.translatable("tooltip.realtrainmodunofficial.model.none"));
        }
    }
}
