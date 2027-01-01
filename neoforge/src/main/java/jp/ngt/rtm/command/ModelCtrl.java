package jp.ngt.rtm.command;

import com.portofino.realtrainmodunofficial.entity.CarEntity;
import jp.ngt.ngtlib.command.LegacyCommand;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.util.TrainState;
import jp.ngt.rtm.entity.train.parts.EntityArtillery;
import jp.ngt.rtm.item.ItemAmmunition.BulletType;
import jp.ngt.rtm.modelpack.IModelSelector;
import jp.ngt.rtm.modelpack.cfg.FirearmConfig;
import jp.ngt.rtm.modelpack.state.ResourceState;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

/** /mctrl でできる事 */
public enum ModelCtrl {
    NOTCH("notch"::equals, EntityTrainBase.class::isInstance,
        (target, player, order, value) -> ((EntityTrainBase) target).setNotch(Integer.parseInt(value)),
        "mctrl <train> notch <-8 ~ 5>"),
    DIR("dir"::equals, EntityTrainBase.class::isInstance,
        (target, player, order, value) -> {
            ((EntityTrainBase) target).setTrainDirection(Integer.parseInt(value));
            return true;
        },
        "mctrl <train> dir <0 or 1>"),
    DATA_MAP(s -> s.startsWith("dm:"),
        obj -> obj instanceof IModelSelector selector && selector.getResourceState() instanceof ResourceState,
        (target, player, order, value) -> {
            String dataName = order.replace("dm:", "");
            if (((ResourceState) ((IModelSelector) target).getResourceState()).getDataMap().set(dataName, value, 3)) {
                return true;
            }
            return fail(player, "[" + dataName + "] is not key.");
        },
        "mctrl <?> dm:<data name> <(type)value>"),
    VEHICLE_STATE(s -> s.startsWith("state:"), EntityTrainBase.class::isInstance,
        (target, player, order, value) -> {
            try {
                TrainState state = TrainState.valueOf(value);
                TrainState.TrainStateType type = TrainState.TrainStateType.valueOf(order.replace("state:", ""));
                ((EntityTrainBase) target).setTrainStateData(type.id, state.data);
                return true;
            } catch (IllegalArgumentException e) {
                return fail(player, "Illegal argument.");
            }
        },
        "mctrl <train> state:<data name> <value>"),
    V_MOV_DIST("move"::equals, CarEntity.class::isInstance,
        (target, player, order, value) -> {
            CarEntity vehicle = (CarEntity) target;
            vehicle.controller.setMoveDistance(vehicle, Double.parseDouble(value));
            return true;
        },
        "mctrl <vehicle> move <distance>"),
    V_ADD_YAW("addYaw"::equals, obj -> obj instanceof CarEntity || obj instanceof EntityArtillery,
        (target, player, order, value) -> {
            float yaw = Float.parseFloat(value);
            if (target instanceof EntityArtillery firearm) {
                firearm.controller.addYaw(firearm, yaw);
            } else if (target instanceof CarEntity vehicle) {
                vehicle.controller.addYaw(vehicle, yaw);
            }
            return true;
        },
        "mctrl <vehicle or artillery> addYaw <value>"),
    V_ADD_PITCH("addPitch"::equals, obj -> obj instanceof CarEntity || obj instanceof EntityArtillery,
        (target, player, order, value) -> {
            if (target instanceof EntityArtillery firearm) {
                firearm.controller.addPitch(firearm, -Float.parseFloat(value));
            }
            return true;
        },
        "mctrl <artillery> addPitch <value>"),
    FIRE("fire"::equals, EntityArtillery.class::isInstance,
        (target, player, order, value) -> {
            EntityArtillery firearm = (EntityArtillery) target;
            int ammo = firearm.getModelSet().getConfig() instanceof FirearmConfig config ? config.ammoType : 0;
            firearm.fire(null, BulletType.getBulletType(ammo), Integer.parseInt(value));
            return true;
        },
        "mctrl <artillery> fire <number of bullet>"),
    NO_FUNC(s -> false, obj -> false, (target, player, order, value) -> false, "");

    public final CommandMatcher matcher;
    public final TargetFilter filter;
    public final CommandExecutor executor;
    public final String discription;

    ModelCtrl(CommandMatcher par1, TargetFilter par2, CommandExecutor par3, String par4) {
        this.matcher = par1;
        this.filter = par2;
        this.executor = par3;
        this.discription = par4;
    }

    public static ModelCtrl getCommand(String par1) {
        for (ModelCtrl ctrl : values()) {
            if (ctrl.matcher.match(par1)) {
                return ctrl;
            }
        }
        return NO_FUNC;
    }

    private static boolean fail(Object sender, String message) {
        CommandSourceStack source = LegacyCommand.source(sender);
        if (source != null) {
            source.sendFailure(Component.literal(message));
        }
        return false;
    }

    public interface CommandMatcher {
        boolean match(String s);
    }

    public interface TargetFilter {
        boolean match(Object obj);
    }

    /** player: 出し手。null でもよい */
    public interface CommandExecutor {
        boolean exec(Object target, Object player, String order, String value);
    }
}
