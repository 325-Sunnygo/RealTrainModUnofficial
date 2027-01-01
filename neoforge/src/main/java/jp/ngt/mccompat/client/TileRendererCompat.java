package jp.ngt.mccompat.client;

import jp.ngt.mccompat.forge.MinecraftForgeClient;
import jp.ngt.ngtlib.renderer.NGTRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;

/** TileEntitySpecialRenderer。今の描画を呼ぶ */
public class TileRendererCompat {
    public static final TileRendererCompat INSTANCE = new TileRendererCompat();

    public void func_147500_a(Object tile, double x, double y, double z, float partialTick) {
        NGTRenderer.renderTileEntityByRenderer(tile, x, y, z, partialTick, MinecraftForgeClient.getRenderPass());
    }

    public void renderTileEntityAt(Object tile, double x, double y, double z, float partialTick) {
        this.func_147500_a(tile, x, y, z, partialTick);
    }

    public void func_192841_a(Object tile, double x, double y, double z, float partialTick, int destroyStage, float alpha) {
        this.func_147500_a(tile, x, y, z, partialTick);
    }

    public void render(Object tile, double x, double y, double z, float partialTick, int destroyStage, float alpha) {
        this.func_147500_a(tile, x, y, z, partialTick);
    }

    /** isGlobalRenderer。画面の外でも描くか */
    public boolean func_188185_a(Object tile) {
        return offScreen((BlockEntity) tile);
    }

    public boolean isGlobalRenderer(Object tile) {
        return offScreen((BlockEntity) tile);
    }

    private static <T extends BlockEntity> boolean offScreen(T tile) {
        BlockEntityRenderer<T> renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(tile);
        return renderer != null && renderer.shouldRenderOffScreen(tile);
    }

    // RTM の描画ごとの名前
    public void renderRailroadSignAt(Object tile, double x, double y, double z, float partialTick) {
        this.func_147500_a(tile, x, y, z, partialTick);
    }

    public void renderSignBoardAt(Object tile, double x, double y, double z, float partialTick) {
        this.func_147500_a(tile, x, y, z, partialTick);
    }

    public void renderStation(Object tile, double x, double y, double z, float partialTick) {
        this.func_147500_a(tile, x, y, z, partialTick);
    }

    public void renderTileEntitySignalAt(Object tile, double x, double y, double z, float partialTick) {
        this.func_147500_a(tile, x, y, z, partialTick);
    }

    public void renderTileEntityMarker(Object tile, double x, double y, double z, float partialTick) {
        this.func_147500_a(tile, x, y, z, partialTick);
    }

    /** setRendererDispatcher, getFontRenderer, onWorldChange */
    public void func_147497_a(Object dispatcher) { }

    public Object func_147498_b() { return jp.ngt.mccompat.Minecraft.func_71410_x().field_71466_p; }

    public void func_147496_a(Object world) { }
}
