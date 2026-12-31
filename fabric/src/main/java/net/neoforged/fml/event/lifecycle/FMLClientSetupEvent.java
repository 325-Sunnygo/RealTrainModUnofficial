package net.neoforged.fml.event.lifecycle;

import net.neoforged.bus.api.Event;

import java.util.concurrent.CompletableFuture;

/** 画面側の初期化。enqueueWork はすぐ実行 */
public class FMLClientSetupEvent extends Event {
    public CompletableFuture<Void> enqueueWork(Runnable work) {
        work.run();
        return CompletableFuture.completedFuture(null);
    }
}
