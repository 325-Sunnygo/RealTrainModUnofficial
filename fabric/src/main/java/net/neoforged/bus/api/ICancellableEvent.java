package net.neoforged.bus.api;

/** 取り消せるイベント */
public interface ICancellableEvent {
    default void setCanceled(boolean canceled) {
        ((Event) this).canceled = canceled;
    }

    default boolean isCanceled() {
        return ((Event) this).canceled;
    }
}
