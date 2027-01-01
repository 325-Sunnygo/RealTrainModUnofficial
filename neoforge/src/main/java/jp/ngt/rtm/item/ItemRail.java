package jp.ngt.rtm.item;

import com.portofino.realtrainmodunofficial.ClientHooks;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge;
import com.portofino.realtrainmodunofficial.item.ModelSelectableItem;
import com.portofino.realtrainmodunofficial.menu.RailItemMenu;
import com.portofino.realtrainmodunofficial.rail.RailDefinition;
import com.portofino.realtrainmodunofficial.rail.RailRegistry;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.ngtlib.math.PooledVec3;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.ngtlib.util.PermissionManager;
import jp.ngt.rtm.RTMCore;
import jp.ngt.rtm.modelpack.cfg.RailConfig;
import jp.ngt.rtm.modelpack.cfg.RailConfig.BallastSet;
import jp.ngt.rtm.rail.BlockMarker;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import jp.ngt.rtm.rail.util.RailPosition;
import jp.ngt.rtm.rail.util.RailProperty;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** レール。種類と道床は Property に持つ */
public class ItemRail extends ItemWithModel implements ModelSelectableItem {

    public ItemRail(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // スニーク: 設定画面
        if (player.isShiftKeyDown() && player.getAbilities().instabuild && hand == InteractionHand.MAIN_HAND) {
            if (!level.isClientSide) {
                player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new RailItemMenu(id, inventory), Component.empty()));
            }
        } else if (level.isClientSide) {
            ClientHooks.openRailSelectScreen(player, stack);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        ItemStack itemStack = context.getItemInHand();
        if (player == null || world.getBlockState(pos).getBlock() instanceof BlockMarker) {
            return InteractionResult.PASS;
        }

        boolean editable = !world.isClientSide && PermissionManager.INSTANCE.hasPermission(player, RTMCore.EDIT_RAIL);
        if (world.getBlockEntity(pos) instanceof TileEntityLargeRailBase rail) {
            TileEntityLargeRailCore core = rail.getRailCore();
            if (editable && core != null) {
                changeRail(core, getProperty(itemStack), player);
            }
        } else if (editable) {
            this.placeRail(world, pos.getX(), pos.getY() + 1, pos.getZ(), itemStack, player);
        }
        return InteractionResult.sidedSuccess(world.isClientSide);
    }

    /** スニークで置き換え、普通は重ねる */
    private static void changeRail(TileEntityLargeRailCore core, RailProperty prop, Player player) {
        String message;
        if (prop == null) {
            message = "rail_model_none";
        } else if (player.isShiftKeyDown()) {
            core.replaceRail(prop);
            message = "rail_model_changed";
        } else {
            boolean had = core.subRails.stream().anyMatch(sub -> sub.railModel.equals(prop.railModel));
            core.addSubRail(prop);
            message = had ? "rail_subrail_removed" : "rail_subrail_added";
        }
        player.displayClientMessage(Component.translatable("message.realtrainmodunofficial." + message,
            prop == null ? "" : prop.railModel), true);
    }

    /** defaultBallast 1 つにつき 1 つ。無いレールは出さない */
    public static Collection<ItemStack> getSubItems() {
        Set<ItemStack> list = ItemStackLinkedSet.createTypeAndComponentsSet();
        RailRegistry.getAll().stream().sorted(Comparator.comparing(RailDefinition::getId)).forEach(def -> {
            for (BallastSet set : ballastSets(def)) {
                list.add(getRailItem(propertyOf(def.getId(), set)));
            }
        });
        return list;
    }

    private static BallastSet[] ballastSets(RailDefinition def) {
        BallastSet[] sets = def == null ? null : def.getConfig().defaultBallast;
        return sets == null ? new BallastSet[0] : sets;
    }

    private static RailProperty propertyOf(String model, BallastSet set) {
        return new RailProperty(model, RailProperty.getBlock(set.blockName), set.blockMetadata, set.height);
    }

    @Override
    public Component getName(ItemStack stack) {
        RailProperty prop = getProperty(stack);
        if (prop == null) {
            return super.getName(stack);
        }
        var name = Component.empty().append(super.getName(stack)).append(" (" + prop.railModel);
        if (!prop.blockState().isAir()) {
            name.append(", ").append(Component.translatable(prop.unlocalizedName));
        }
        return name.append(")");
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, List<Component> list, TooltipFlag flag) {
        RailProperty prop = getProperty(itemStack);
        if (prop == null) {
            list.add(Component.translatable("tooltip.realtrainmodunofficial.model.none").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        list.add(Component.literal("Height:" + prop.blockHeight).withStyle(ChatFormatting.GRAY));
        String shape = getShapeName(itemStack);
        if (!shape.isEmpty()) {
            list.add(Component.literal(shape).withStyle(ChatFormatting.GRAY));
        }
    }

    private static CompoundTag getTag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null ? data.copyTag() : new CompoundTag();
    }

    private static void setTag(ItemStack stack, CompoundTag nbt) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(nbt));
    }

    public boolean isSelectedItemAutoSplitEnabled() {
        var item=net.minecraft.client.Minecraft.getInstance().player;
        if(item==null)return true;var property=getProperty(item.getMainHandItem());return property==null || property.autoSplit;
    }
    public void setSelectedItemAutoSplitEnabled(boolean enabled) {
        var player=net.minecraft.client.Minecraft.getInstance().player;if(player==null)return;
        var stack=player.getMainHandItem();var property=getProperty(stack);if(property==null)property=getDefaultProperty();
        writePropToItem(new RailProperty(property.railModel,property.block,property.blockMetadata,property.blockHeight,enabled),stack);
    }

    @Override
    public String getModelType(Object stack) {
        return RailConfig.TYPE;
    }

    @Override
    public String getDefaultModelName(Object stack) {
        return "1067mm_Wood";
    }

    @Override
    public String getModelName(Object stack) {
        RailProperty prop = getProperty(stack);
        return prop == null ? this.getDefaultModelName(stack) : prop.railModel;
    }

    /** 道床は変えない */
    @Override
    public void setModelName(Object stack, String name) {
        RailProperty prop = getProperty(stack);
        if (prop == null) {
            prop = getDefaultProperty();
        }
        writePropToItem(new RailProperty(name, prop.block, prop.blockMetadata, prop.blockHeight, prop.autoSplit), ItemStackCompat.unwrap(stack));
    }

    public static RailProperty getDefaultProperty() {
        return new RailProperty("1067mm_Wood", Blocks.GRAVEL, 0, 0.0625F);
    }

    public static ItemStack getRailItem(RailProperty prop) {
        ItemStack itemStack = new ItemStack(RealTrainModUnofficialItems.RAIL_ITEM.get());
        writePropToItem(prop, itemStack);
        return itemStack;
    }

    public static void writePropToItem(RailProperty prop, ItemStack itemStack) {
        CompoundTag nbtP = new CompoundTag();
        prop.writeToNBT(nbtP);
        CompoundTag nbt = getTag(itemStack);
        nbt.put("Property", nbtP);
        setTag(itemStack, nbt);
        itemStack.set(RealTrainModUnofficialComponents.SELECTED_MODEL_ID.get(), prop.railModel);
        itemStack.remove(RealTrainModUnofficialComponents.SELECTED_BALLAST.get());
    }

    public static RailProperty getProperty(Object stackLike) {
        ItemStack stack = ItemStackCompat.unwrap(stackLike);
        return stack == null ? null : getProperty(stack);
    }

    /** 種類を選んでいなければ null */
    public static RailProperty getProperty(ItemStack stack) {
        CompoundTag nbt = getTag(stack);
        if (nbt.contains("Property")) {
            return RailProperty.readFromNBT(nbt.getCompound("Property"));
        }
        String model = LegacyItemStackBridge.getSelectedModelId(stack);
        return model.isEmpty() ? null : propertyOfOldItem(model, stack.get(RealTrainModUnofficialComponents.SELECTED_BALLAST.get()));
    }

    /** 前の版は種類とブロック名だけ */
    private static RailProperty propertyOfOldItem(String model, String ballast) {
        for (BallastSet set : ballastSets(RailRegistry.getById(model))) {
            if (ballast == null || RailProperty.getBlock(set.blockName) == RailProperty.getBlock(ballast)) {
                return propertyOf(model, set);
            }
        }
        return new RailProperty(model, ballast == null ? Blocks.GRAVEL : RailProperty.getBlock(ballast), 0, 0.0625F);
    }

    private static String getShapeName(ItemStack stack) {
        return getTag(stack).getString("ShapeName");
    }

    private static List<RailPosition> getRPFromItem(ItemStack stack) {
        List<RailPosition> list = new ArrayList<>();
        CompoundTag nbt = getTag(stack);
        byte size = nbt.getByte("Size");
        for (int i = 0; i < size; ++i) {
            list.add(RailPosition.readFromNBT(nbt.getCompound("RP" + i)));
        }
        return list;
    }

    private static void setRPToItem(ItemStack stack, RailPosition[] rps) {
        CompoundTag nbt = getTag(stack);
        int size = rps == null ? 0 : rps.length;
        nbt.putByte("Size", (byte) size);
        for (int i = 0; i < size; ++i) {
            if (rps[i] != null) {
                nbt.put("RP" + i, rps[i].writeToNBT());
            }
        }
        setTag(stack, nbt);
    }

    public static ItemStack copyItemFromRail(TileEntityLargeRailCore core) {
        ItemStack stack = ItemRail.getRailItem(core.getProperty());
        RailPosition[] rps = core.getLogicalRailPositions();
        setRPToItem(stack, rps);
        String shape = core.getRailShapeName();
        CompoundTag nbt = getTag(stack);
        nbt.putString("ShapeName", shape);
        setTag(stack, nbt);
        return stack;
    }

    private boolean placeRail(Level world, int x, int y, int z, ItemStack stack, Player player) {
        List<RailPosition> rps = getRPFromItem(stack);
        if (!rps.isEmpty()) {
            int dir = BlockMarker.getMarkerDir(null, BlockMarker.getFacing(player, false));
            RailPosition topRP = rps.get(0); // 並べ替え済み
            int difDir = dir - topRP.direction;
            int origX = topRP.blockX;
            int origY = topRP.blockY;
            int origZ = topRP.blockZ;
            for (RailPosition rp : rps) {
                Vec3 offset = PooledVec3.create(rp.offsetX, rp.offsetY, rp.offsetZ).rotateAroundY(difDir * 45.0F);
                double dif2X = (rp.blockX + 0.5D) - (origX + 0.5D);
                double dif2Y = (rp.blockY + 0.5D) - (origY + 0.5D);
                double dif2Z = (rp.blockZ + 0.5D) - (origZ + 0.5D);
                Vec3 vec = PooledVec3.create(dif2X, dif2Y, dif2Z);
                vec = vec.rotateAroundY(difDir * 45.0F);
                rp.blockX = Mth.floor(x + 0.5D + vec.getX()); // 整数で計算するとずれる
                rp.blockY = Mth.floor(y + 0.5D + vec.getY());
                rp.blockZ = Mth.floor(z + 0.5D + vec.getZ());
                rp.direction = (byte) ((rp.direction + difDir + 8) & 7);
                rp.anchorYaw = Mth.wrapDegrees(rp.anchorYaw + difDir * 45.0F);
                rp.offsetX = offset.getX();
                rp.offsetY = offset.getY();
                rp.offsetZ = offset.getZ();
                rp.init();
            }
            RailProperty state = ItemRail.getProperty(stack);
            boolean isCreative = player.getAbilities().instabuild;
            return BlockMarker.createRail(world, x, y, z, rps, state, true, isCreative);
        }
        return false;
    }
}
