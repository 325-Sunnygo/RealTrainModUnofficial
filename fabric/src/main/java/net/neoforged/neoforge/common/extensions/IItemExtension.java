package net.neoforged.neoforge.common.extensions;

import java.util.function.Consumer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** NeoForge が Item に足しているメソッド。 */
public interface IItemExtension {
    default void initializeClient(Consumer<IClientItemExtensions> consumer) {
    }
}
