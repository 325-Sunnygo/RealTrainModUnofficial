package jp.apple.appleextended;

import com.portofino.realtrainmodunofficial.item.TrainItem;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import jp.ngt.rtm.rail.util.RailMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** 編成アイテム */
public class FormationItem extends Item {
    public FormationItem(Properties properties) {
        super(properties);
    }

    static ItemStack create(List<FormationCar> cars, String name) {
        ItemStack stack = new ItemStack(AppleExtended.FORMATION_ITEM.get());
        CompoundTag tag = new CompoundTag();
        tag.put("formations", FormationCar.save(cars));
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        if (!name.isBlank()) {
            stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        }
        return stack;
    }

    private static List<FormationCar> cars(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? List.of() : FormationCar.load(data.copyTag());
    }

    /** 1.12.2 の名前 */
    public static List<jp.ngt.rtm.item.ItemTrain.TrainSet> getFormationFromItem(Object stack) {
        return jp.ngt.rtm.item.ItemTrain.getFormationFromItem(stack);
    }

    /** レールの上に編成を出す。user: 置いた人か向き */
    public static boolean spawnFormation(Object world, Object item, BlockPos pos, Object user) {
        Level level = jp.ngt.ngtlib.block.BlockUtil.toLevel(world);
        Player player = jp.ngt.mccompat.PlayerCompat.unwrap(user);
        RailMap rail = findRailMap(level, player, pos.getX(), pos.getY(), pos.getZ());
        List<TrainItem.Car> cars = new ArrayList<>();
        for (FormationCar car : cars(jp.ngt.mccompat.ItemStackCompat.unwrap(item))) {
            VehicleDefinition definition = VehicleRegistry.getById(car.model());
            if (definition != null) {
                cars.add(new TrainItem.Car(definition, car.reversed()));
            }
        }
        if (rail == null || cars.isEmpty()) {
            return false;
        }
        float facing = user instanceof Number yaw ? yaw.floatValue() : player == null ? 0.0F : -player.getYRot();
        TrainItem.placeFormation(level, player, facing, rail, pos, cars, train -> {
        });
        return true;
    }

    /** まだワールドに出ていない車両 */
    public static jp.ngt.rtm.entity.train.EntityTrain createTrainEntity(Object world, String model) {
        var train = new jp.ngt.rtm.entity.train.EntityTrain(world);
        train.setModelName(model);
        return train;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        BlockPos pos = context.getClickedPos();
        RailMap rail = findRailMap(level, player, pos.getX(), pos.getY(), pos.getZ());
        if (rail == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!spawnFormation(level, context.getItemInHand(), pos, player)) {
            return InteractionResult.FAIL;
        }
        if (!player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    /** 押した高さから 2 つ下まで */
    public static RailMap findRailMap(Object world, Object user, int x, int y, int z) {
        Level level = jp.ngt.ngtlib.block.BlockUtil.toLevel(world);
        Player player = jp.ngt.mccompat.PlayerCompat.unwrap(user);
        for (int down = 0; down <= 2; down++) {
            RailMap rail = TileEntityLargeRailBase.getRailMapFromCoordinates(level, player,
                x + 0.5D, y - down, z + 0.5D);
            if (rail != null) {
                return rail;
            }
        }
        return null;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        List<FormationCar> cars = cars(stack);
        if (!cars.isEmpty()) {
            tooltip.add(Component.literal(cars.size() + " 両: " + cars.get(0).model()));
        }
    }
}
