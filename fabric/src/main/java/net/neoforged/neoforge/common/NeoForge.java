package net.neoforged.neoforge.common;

import net.neoforged.bus.ShimEventBus;
import net.neoforged.bus.api.IEventBus;

/** イベントバスの置き場 */
public final class NeoForge {
    public static final IEventBus EVENT_BUS = new ShimEventBus();

    private NeoForge() {
    }
}
