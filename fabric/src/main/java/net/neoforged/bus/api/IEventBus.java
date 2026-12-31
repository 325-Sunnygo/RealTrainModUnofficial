package net.neoforged.bus.api;

import java.util.function.Consumer;

/** イベントバス */
public interface IEventBus {
    <T extends Event> void addListener(Consumer<T> listener);

    <T extends Event> void addListener(Class<T> type, Consumer<T> listener);

    void register(Object target);

    <T extends Event> T post(T event);
}
