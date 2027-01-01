package jp.ngt.mccompat.forge;

import jp.ngt.mccompat.WorldCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.io.File;

/** 旧 DimensionManager */
@SuppressWarnings("unused")
public final class DimensionManager {
    private DimensionManager() {
    }

    /** 無ければ null */
    public static WorldCompat getWorld(int dimension) {
        var server = ServerLifecycleHooks.getCurrentServer();
        ServerLevel level = server == null ? null : server.getLevel(dimension == -1 ? Level.NETHER : dimension == 1 ? Level.END : Level.OVERWORLD);
        return WorldCompat.of(level);
    }

    public static WorldCompat[] getWorlds() {
        var server = ServerLifecycleHooks.getCurrentServer();
        return server == null ? new WorldCompat[0] : new WorldCompat[]{getWorld(0), getWorld(-1), getWorld(1)};
    }

    public static Integer[] getIDs() {
        return new Integer[]{0, -1, 1};
    }

    public static Integer[] getStaticDimensionIDs() {
        return getIDs();
    }

    public static boolean isDimensionRegistered(int dimension) {
        return dimension >= -1 && dimension <= 1;
    }

    public static File getCurrentSaveRootDirectory() {
        var server = ServerLifecycleHooks.getCurrentServer();
        return server == null ? null : server.getWorldPath(LevelResource.ROOT).normalize().toFile();
    }
}
