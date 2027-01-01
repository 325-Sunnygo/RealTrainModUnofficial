package jp.ngt.ngtlib.protection;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** 鍵を掛けられる物 */
public interface Lockable {
    /** 実際に鍵の掛かる相手 (int[3]・BlockEntity・Entity) */
    Object getTarget(Level world, int x, int y, int z);

    default boolean lock(Player player, String code) {
        return true;
    }

    default boolean unlock(Player player, String code) {
        return true;
    }

    /** 1:左 2:右 3:両方 */
    default int getProhibitedAction() {
        return 1;
    }
}
