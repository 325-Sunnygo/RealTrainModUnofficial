package jp.ngt.rtm.item;

import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.LegacyItemForms;
import jp.ngt.rtm.modelpack.cfg.NPCConfig;

/** 運転士と NPC のアイテム */
public abstract class ItemNPC extends ItemWithModel {
    protected ItemNPC(Properties properties) {
        super(properties);
    }

    @Override
    public String getModelType(Object stack) {
        return NPCConfig.TYPE;
    }

    @Override
    public String getDefaultModelName(Object stack) {
        return LegacyItemForms.damage(ItemStackCompat.unwrap(stack)) == 1 ? "AttendantNGT01" : "MotormanNGT01";
    }
}
