package jp.ngt.ngtlib.event;

import net.minecraft.world.level.Level;

/** true を返すまで毎 tick 呼ばれる処理 (1.12.2) */
@FunctionalInterface
public interface TickProcessEntry {
    boolean process(Level world);
}
