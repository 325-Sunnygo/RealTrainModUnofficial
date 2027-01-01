package jp.ngt.rtm.item;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialArmorMaterials;
import net.minecraft.world.item.ArmorItem;

/** 暗視装置 */
public class ItemNVD extends ArmorItem {
    public ItemNVD() {
        super(RealTrainModUnofficialArmorMaterials.nvd(), ArmorItem.Type.HELMET,
            new Properties().durability(ArmorItem.Type.HELMET.getDurability(
                RealTrainModUnofficialArmorMaterials.NVD_DURABILITY_MULTIPLIER)));
    }

    public String getArmorTexture(Object stack, Object entity, Object slot, String type) {
        return "rtm:textures/models/nvd_layer_1.png";
    }
}
