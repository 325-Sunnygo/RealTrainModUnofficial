package net.neoforged.neoforge.client.extensions.common;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;

/** アイテムの独自描画 */
public interface IClientItemExtensions {

    IClientItemExtensions DEFAULT = new IClientItemExtensions() {
    };

    /** null なら標準の描画 */
    default BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return null;
    }
}
