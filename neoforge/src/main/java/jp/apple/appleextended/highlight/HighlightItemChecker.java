package jp.apple.appleextended.highlight;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.item.InstalledObjectItem;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.PlayerCompat;
import net.minecraft.world.item.ItemStack;

/** 持っている物の種類 */
public final class HighlightItemChecker {
    private HighlightItemChecker() {
    }

    private static boolean is(Object stack, InstalledObjectCategory... categories) {
        ItemStack item = ItemStackCompat.unwrap(stack);
        return item != null && item.getItem() instanceof InstalledObjectItem installed && java.util.List.of(categories).contains(installed.getCategory());
    }

    public static boolean isHoldingConnectorItem(Object player) {
        var user = PlayerCompat.unwrap(player);
        return isConnectorItem(user.getMainHandItem()) || isConnectorItem(user.getOffhandItem());
    }

    public static boolean isConnectorItem(Object stack) {
        return is(stack, InstalledObjectCategory.CONNECTOR_INPUT, InstalledObjectCategory.CONNECTOR_OUTPUT);
    }

    public static boolean isInsulatorItem(Object stack) {
        return is(stack, InstalledObjectCategory.INSULATOR);
    }

    public static boolean isCrossingItem(Object stack) {
        return is(stack, InstalledObjectCategory.CROSSING);
    }

    public static boolean isLightItem(Object stack) {
        return is(stack, InstalledObjectCategory.LIGHT);
    }

    public static boolean isWireItem(Object stack) {
        return ItemStackCompat.unwrap(stack).getItem() instanceof jp.ngt.rtm.item.ItemWire;
    }

    public static boolean isMiniatureItem(Object stack) {
        return ItemStackCompat.unwrap(stack).getItem() instanceof com.portofino.realtrainmodunofficial.item.MiniatureItem;
    }

    public static boolean isItemBlockTrainModel(Object stack) {
        return ItemStackCompat.unwrap(stack).getItem() instanceof jp.apple.appleextended.TrainModelItem;
    }
}
