package jp.ngt.rtm.item;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.LegacyItemForms;
import jp.ngt.rtm.block.OrnamentType;
import jp.ngt.rtm.electric.MachineType;
import jp.ngt.rtm.modelpack.cfg.ConnectorConfig;
import jp.ngt.rtm.modelpack.cfg.MachineConfig;
import jp.ngt.rtm.modelpack.cfg.MechanismConfig;
import jp.ngt.rtm.modelpack.cfg.OrnamentConfig;

/** 設置物のアイテム */
public abstract class ItemInstalledObject extends ItemWithModel {
    protected ItemInstalledObject(Properties properties) {
        super(properties);
    }

    private static IstlObjType type(Object stack) {
        return IstlObjType.getType(LegacyItemForms.damage(ItemStackCompat.unwrap(stack)));
    }

    @Override
    public String getModelType(Object stack) {
        return type(stack).modelType;
    }

    @Override
    public String getDefaultModelName(Object stack) {
        return type(stack).defaultModel;
    }

    @Override
    public String getSubType(Object stack) {
        return type(stack).subType;
    }

    @Override
    public int getGuiId(Object stack) {
        return switch (type(stack)) {
            case RAILLOAD_SIGN, FLAG -> jp.ngt.rtm.RTMCore.guiIdSelectItemTexture;
            case SIGNBOARD -> jp.ngt.rtm.RTMCore.guiIdSignboard;
            default -> super.getGuiId(stack);
        };
    }

    /** レールの上へ置く。レールが無ければ false */
    public boolean setEntityOnRail(Object world, Object target, int x, int y, int z, Object player, Object stack) {
        var level = jp.ngt.ngtlib.block.BlockUtil.toLevel(world);
        if (level.isClientSide || !(target instanceof jp.ngt.rtm.entity.EntityInstalledObject entity)) {
            return false;
        }
        var rail = jp.ngt.rtm.rail.TileEntityLargeRailBase.getRailMapFromCoordinates(level, null, x, y, z);
        if (rail == null) {
            return false;
        }
        int split = 128, index = rail.getNearlestPoint(split, x + 0.5D, z + 0.5D);
        double[] pos = rail.getRailPos(split, index);
        float yaw = rail.getRailYaw(split, index), facing = -jp.ngt.mccompat.PlayerCompat.unwrap(player).getYRot() + 180.0F;
        boolean invert = Math.abs(net.minecraft.util.Mth.wrapDegrees(yaw - facing)) > 90.0F;
        float sign = invert ? -1.0F : 1.0F;
        entity.moveTo(pos[1], rail.getRailHeight(split, index) + 0.0625D, pos[0], invert ? yaw + 180.0F : yaw, -rail.getRailPitch(split, index) * sign);
        entity.rotationRoll = rail.getRailRoll(split, index) * sign;
        entity.setModelName(this.getModelName(stack));
        entity.getResourceState().readFromNBT(this.getModelState(stack).writeToNBT());
        return level.addFreshEntity(entity);
    }

    /** ダメージ値ごとの種類 */
    public enum IstlObjType {
        NONE(-1, "", "", "", null),
        FLUORESCENT(0, OrnamentConfig.TYPE, OrnamentType.Lamp.toString(), "Fluorescent01", InstalledObjectCategory.FLUORESCENT),
        PLANT(1, OrnamentConfig.TYPE, OrnamentType.Plant.toString(), "Tree01", InstalledObjectCategory.PLANT),
        INSULATOR(3, ConnectorConfig.TYPE, "Relay", "Insulator01", InstalledObjectCategory.INSULATOR),
        PIPE(4, OrnamentConfig.TYPE, OrnamentType.Pipe.toString(), "Pipe01", InstalledObjectCategory.PIPE),
        CROSSING(5, MachineConfig.TYPE, MachineType.Gate.toString(), "CrossingGate01L", InstalledObjectCategory.CROSSING),
        /** 標識と信号機は別のアイテム */
        RAILLOAD_SIGN(6, "", "", "", InstalledObjectCategory.RAILROAD_SIGN),
        SIGNAL(7, jp.ngt.rtm.modelpack.cfg.SignalConfig.TYPE, "", "4colorB", InstalledObjectCategory.SIGNAL),
        CONNECTOR_IN(8, ConnectorConfig.TYPE, "Input", "Input01", InstalledObjectCategory.CONNECTOR_INPUT),
        CONNECTOR_OUT(9, ConnectorConfig.TYPE, "Output", "Output01", InstalledObjectCategory.CONNECTOR_OUTPUT),
        ATC(10, MachineConfig.TYPE, MachineType.Antenna_Send.toString(), "ATC_01", InstalledObjectCategory.ATC),
        TRAIN_DETECTOR(11, MachineConfig.TYPE, MachineType.Antenna_Receive.toString(), "TrainDetector_01", InstalledObjectCategory.TRAIN_DETECTOR),
        TURNSTILE(12, MachineConfig.TYPE, MachineType.Turnstile.toString(), "Turnstile01", InstalledObjectCategory.TICKET_GATE),
        BUMPING_POST(13, MachineConfig.TYPE, MachineType.BumpingPost.toString(), "BumpingPost_Type2", InstalledObjectCategory.BUMPING_POST),
        LINEPOLE(14, OrnamentConfig.TYPE, OrnamentType.Pole.toString(), "LinePole01", InstalledObjectCategory.OVERHEAD_LINE_POLE),
        POINT(16, MachineConfig.TYPE, MachineType.Point.toString(), "Point01M", InstalledObjectCategory.POINT),
        SIGNBOARD(17, "", "", "", InstalledObjectCategory.SIGNBOARD),
        TICKET_VENDOR(18, MachineConfig.TYPE, MachineType.Vendor.toString(), "Vendor01", InstalledObjectCategory.TICKET_VENDOR),
        LIGHT(19, MachineConfig.TYPE, MachineType.Light.toString(), "SearchLight01", InstalledObjectCategory.LIGHT),
        FLAG(20, "", "", "", InstalledObjectCategory.FLAG),
        STAIR(21, OrnamentConfig.TYPE, OrnamentType.Stair.toString(), "ScaffoldStair01", InstalledObjectCategory.STAIR),
        SCAFFOLD(22, OrnamentConfig.TYPE, OrnamentType.Scaffold.toString(), "Scaffold01", InstalledObjectCategory.SCAFFOLD),
        SPEAKER(23, MachineConfig.TYPE, MachineType.Speaker.toString(), "Speaker01", InstalledObjectCategory.SPEAKER),
        TRANSPONDER(24, MachineConfig.TYPE, MachineType.Transponder.toString(), "Transponder_01", InstalledObjectCategory.TRANSPONDER),
        MECHANISM(25, MechanismConfig.TYPE, "", "gear_1000mm", InstalledObjectCategory.MECHANISM);

        public final byte id;
        public final String modelType;
        public final String subType;
        public final String defaultModel;
        public final InstalledObjectCategory category;

        IstlObjType(int id, String modelType, String subType, String defaultModel, InstalledObjectCategory category) {
            this.id = (byte) id;
            this.modelType = modelType;
            this.subType = subType;
            this.defaultModel = defaultModel;
            this.category = category;
        }

        public int getId() {
            return this.id;
        }

        /** type。無ければ null */
        public jp.ngt.rtm.modelpack.ResourceType getType() {
            return switch (this) {
                case NONE -> null;
                case RAILLOAD_SIGN -> jp.ngt.rtm.RTMResource.RRS;
                case SIGNBOARD -> jp.ngt.rtm.RTMResource.SIGNBOARD;
                case FLAG -> jp.ngt.rtm.RTMResource.FLAG;
                default -> {
                    var base = jp.ngt.rtm.modelpack.ResourceType.find(this.modelType);
                    yield base == null || this.subType.isEmpty() ? base : base.getSubType(this.subType);
                }
            };
        }

        public static IstlObjType getType(int id) {
            for (IstlObjType type : values()) {
                if (type.id == id) {
                    return type;
                }
            }
            return NONE;
        }

        public static IstlObjType getType(String name) {
            for (IstlObjType type : values()) {
                if (type.name().equals(name)) {
                    return type;
                }
            }
            return NONE;
        }

        public static IstlObjType getType(InstalledObjectCategory category) {
            for (IstlObjType type : values()) {
                if (type.category == category) {
                    return type;
                }
            }
            return NONE;
        }
    }
}
