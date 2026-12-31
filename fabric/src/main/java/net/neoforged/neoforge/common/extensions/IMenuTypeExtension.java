package net.neoforged.neoforge.common.extensions;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** MenuType を作る */
public interface IMenuTypeExtension<T extends AbstractContainerMenu> {

    @FunctionalInterface
    interface MenuSupplier<T extends AbstractContainerMenu> {
        T create(int windowId, Inventory inv, RegistryFriendlyByteBuf data);
    }

    static <T extends AbstractContainerMenu> MenuType<T> create(MenuSupplier<T> supplier) {
        // 追加データは専用の通信で送る
        return new MenuType<>((windowId, inv) -> supplier.create(windowId, inv, null),
            FeatureFlags.VANILLA_SET);
    }
}
