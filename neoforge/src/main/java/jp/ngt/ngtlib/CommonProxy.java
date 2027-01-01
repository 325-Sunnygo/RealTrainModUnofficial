package jp.ngt.ngtlib;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;

import java.io.File;

/** サーバー側の処理 */
public class CommonProxy {
    static CommonProxy create() {
        return FMLEnvironment.dist == Dist.CLIENT ? Client.create() : new CommonProxy();
    }

    /** サーバーで読まない */
    private static final class Client {
        static CommonProxy create() {
            return new ClientProxy();
        }
    }

    public boolean isServer() {
        return true;
    }

    public Object getWorld() {
        return null;
    }

    public Object getPlayer() {
        return null;
    }

    public File getMinecraftDirectory(String folder) {
        return FMLPaths.GAMEDIR.get().resolve(folder).toFile();
    }

    public String getUserName() {
        return "";
    }

    public int getNewRenderType() {
        return -1;
    }

    public void removeGuiWarning() {
    }

    public void breakBlock(Object world, int x, int y, int z, int meta) {
        Level level = jp.ngt.ngtlib.block.BlockUtil.toLevel(world);
        if (level != null) {
            level.removeBlock(new BlockPos(x, y, z), false);
        }
    }

    public void zoom(Object player, int count) {
    }

    public int getChunkLoadDistance() {
        return 256;
    }
}
