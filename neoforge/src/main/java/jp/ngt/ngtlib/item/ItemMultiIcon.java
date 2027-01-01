package jp.ngt.ngtlib.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

/** ダメージ値ごとに名前と絵が違うアイテム */
public class ItemMultiIcon extends Item {
    /** ダメージ値 → 画像。モデルの custom_model_data で選ぶ */
    protected final Map<Integer, String> iconNameMap;

    public ItemMultiIcon(Map<Integer, String> icons, Item.Properties properties) {
        super(properties);
        this.iconNameMap = icons;
    }

    @Override
    public Component getName(ItemStack stack) {
        var data = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA);
        return Component.translatable(this.getDescriptionId(stack) + "." + (data == null ? 0 : data.value()));
    }
}
