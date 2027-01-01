package jp.ngt.ngtlib.item;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import jp.ngt.ngtlib.protection.ProtectionManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;

import java.util.List;

/** 保護の鍵 */
public class ItemProtectionKey extends Item {
    public ItemProtectionKey() {
        super(new Properties().stacksTo(1));
    }

    public static ItemStack getKey(String code) {
        ItemStack stack = new ItemStack(RealTrainModUnofficialItems.PROTECTION_KEY_ITEM.get());
        CompoundTag nbt = new CompoundTag();
        nbt.putString(ProtectionManager.KEY_ID, code);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(nbt));
        return stack;
    }

    /** 鍵でなければ null */
    public static String getCode(ItemStack stack) {
        CustomData data = stack.getItem() instanceof ItemProtectionKey ? stack.get(DataComponents.CUSTOM_DATA) : null;
        return data == null ? null : data.copyTag().getString(ProtectionManager.KEY_ID);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String code = getCode(stack);
        tooltip.add(Component.literal("ID:" + (code == null ? "" : code)).withStyle(ChatFormatting.GRAY));
    }
}
