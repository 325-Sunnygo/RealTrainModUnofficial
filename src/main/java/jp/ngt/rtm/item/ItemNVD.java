package jp.ngt.rtm.item;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialArmorMaterials;
import net.minecraft.world.item.ArmorItem;

/** jp.ngt.rtm.item.ItemNVD */
public class ItemNVD extends ArmorItem {
    public ItemNVD() {
        super(RealTrainModUnofficialArmorMaterials.nvd(), ArmorItem.Type.HELMET,
            new Properties().durability(ArmorItem.Type.HELMET.getDurability(
                RealTrainModUnofficialArmorMaterials.NVD_DURABILITY_MULTIPLIER)));
    }
}
