package jp.ngt.mccompat;

import net.minecraft.world.entity.Entity;

/** 包んだエンティティの出し入れ */
public final class EntityCompatUtil {
    private EntityCompatUtil() {
    }

    public static Entity unwrapEntity(Object obj) {
        if (obj instanceof Entity e) {
            return e;
        }
        if (obj instanceof PlayerCompat p) {
            return p.player;
        }
        return null;
    }

    /** getUniqueID */
    public static java.util.UUID func_110124_au(Object entity) {
        return entity instanceof net.minecraft.world.entity.Entity e ? e.getUUID() : null;
    }

    /** closeScreen */
    public static void func_71053_j(Object player) {
        if (player instanceof net.minecraft.world.entity.player.Player p) {
            p.closeContainer();
        }
    }
}
