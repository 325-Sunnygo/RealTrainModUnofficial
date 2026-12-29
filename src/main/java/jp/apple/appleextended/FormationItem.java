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

/** ARTPE の編成アイテム。レールに使うと編成ごと置く。 */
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

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        BlockPos pos = context.getClickedPos();
        RailMap rail = findRail(level, player, pos);
        if (rail == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        List<TrainItem.Car> cars = new ArrayList<>();
        for (FormationCar car : cars(context.getItemInHand())) {
            VehicleDefinition definition = VehicleRegistry.getById(car.model());
            if (definition != null) {
                cars.add(new TrainItem.Car(definition, car.reversed()));
            }
        }
        if (cars.isEmpty()) {
            return InteractionResult.FAIL;
        }
        TrainItem.placeFormation(level, player, rail, pos, cars, train -> {
        });
        if (!player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    private static RailMap findRail(Level level, Player player, BlockPos pos) {
        for (int down = 0; down <= 2; down++) {
            RailMap rail = TileEntityLargeRailBase.getRailMapFromCoordinates(level, player,
                pos.getX() + 0.5D, pos.getY() - down, pos.getZ() + 0.5D);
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
