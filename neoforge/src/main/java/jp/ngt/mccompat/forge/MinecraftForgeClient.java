package jp.ngt.mccompat.forge;

/** 旧 MinecraftForgeClient */
@SuppressWarnings("unused")
public final class MinecraftForgeClient {
    /** 描いていない間は -1 */
    private static int pass = -1;

    private MinecraftForgeClient() {
    }

    /** 0 不透明、1 半透明 */
    public static int getRenderPass() {
        return pass;
    }

    public static void setRenderPass(int value) {
        pass = value;
    }
}
