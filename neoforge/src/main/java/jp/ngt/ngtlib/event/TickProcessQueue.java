package jp.ngt.ngtlib.event;

import jp.ngt.mccompat.forge.Side;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/** 次の tick 以降に回す処理 (1.12.2) */
public final class TickProcessQueue {
    private static final TickProcessQueue SERVER = new TickProcessQueue();
    private static final TickProcessQueue CLIENT = new TickProcessQueue();

    private final Queue<TickProcessEntry> added = new ConcurrentLinkedQueue<>();
    private final List<TickProcessEntry> entries = new ArrayList<>();

    private TickProcessQueue() {
    }

    public static TickProcessQueue getInstance(Side side) {
        return side == Side.SERVER ? SERVER : CLIENT;
    }

    public void add(TickProcessEntry entry) {
        this.added.add(entry);
    }

    /** delay 回待ってから */
    public void add(TickProcessEntry entry, int delay) {
        int[] count = {0};
        this.added.add(world -> count[0]++ >= delay && entry.process(world));
    }

    /** interval ごとに maxRetry まで */
    public void add(TickProcessEntry entry, int maxRetry, int interval) {
        int[] count = {0};
        this.added.add(world -> {
            int now = count[0]++;
            return now % interval == 0 && (entry.process(world) || maxRetry <= now);
        });
    }

    public void onTick(Level world) {
        for (TickProcessEntry entry; (entry = this.added.poll()) != null; ) {
            this.entries.add(entry);
        }
        if (!this.entries.isEmpty()) {
            this.entries.removeIf(entry -> done(entry, world));
        }
    }

    /** 例外が出た物は捨てる */
    private static boolean done(TickProcessEntry entry, Level world) {
        try {
            return entry.process(world);
        } catch (RuntimeException e) {
            jp.ngt.ngtlib.io.NGTLog.logger.error("[TickProcessQueue] entry failed", e);
            return true;
        }
    }

    public boolean isEmpty() {
        return this.added.isEmpty() && this.entries.isEmpty();
    }

    public void clear() {
        this.added.clear();
        this.entries.clear();
    }
}
