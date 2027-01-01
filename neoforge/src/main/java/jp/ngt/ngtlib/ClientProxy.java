package jp.ngt.ngtlib;

import jp.ngt.ngtlib.util.NGTUtil;
import jp.ngt.ngtlib.util.NGTUtilClient;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

/** 画面側の処理 */
public class ClientProxy extends CommonProxy {
    private int renderType = 100;

    @Override
    public boolean isServer() {
        return false;
    }

    @Override
    public Object getWorld() {
        return NGTUtilClient.getClientWorld();
    }

    @Override
    public Object getPlayer() {
        return NGTUtilClient.getClientPlayer();
    }

    @Override
    public String getUserName() {
        return Minecraft.getInstance().getUser().getName();
    }

    @Override
    public int getNewRenderType() {
        return this.renderType++;
    }

    @Override
    public void breakBlock(Object world, int x, int y, int z, int meta) {
        var gameMode = Minecraft.getInstance().gameMode;
        if (NGTUtil.isServer()) {
            super.breakBlock(world, x, y, z, meta);
        } else if (gameMode != null) {
            gameMode.destroyBlock(new BlockPos(x, y, z));
        }
    }

    @Override
    public int getChunkLoadDistance() {
        return Minecraft.getInstance().options.renderDistance().get() << 4;
    }
}
