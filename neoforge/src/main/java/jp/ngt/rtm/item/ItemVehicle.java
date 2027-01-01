package jp.ngt.rtm.item;

import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.LegacyItemForms;
import jp.ngt.rtm.modelpack.cfg.VehicleConfig;

/** 車・船・飛行機・トロッコ・リフトのアイテム */
public abstract class ItemVehicle extends ItemWithModel {
    protected ItemVehicle(Properties properties) {
        super(properties);
    }

    private static int kind(Object stack) {
        return LegacyItemForms.damage(ItemStackCompat.unwrap(stack));
    }

    @Override
    public String getModelType(Object stack) {
        return VehicleConfig.TYPE;
    }

    @Override
    public String getSubType(Object stack) {
        return switch (kind(stack)) {
            case 1 -> "Ship";
            case 2 -> "Plane";
            case 3 -> "Trolley";
            case 4 -> "Lift";
            default -> "Car";
        };
    }

    @Override
    public String getDefaultModelName(Object stack) {
        return com.portofino.realtrainmodunofficial.item.CarItem.DEFAULT_MODELS[kind(stack)];
    }
}
