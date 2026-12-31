package net.neoforged.neoforge.common.extensions;

import java.util.function.Consumer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Item に足すメソッド */
public interface IItemExtension {
    default void initializeClient(Consumer<IClientItemExtensions> consumer) {
    }
}
