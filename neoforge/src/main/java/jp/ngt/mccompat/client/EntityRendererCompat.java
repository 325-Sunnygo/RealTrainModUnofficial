package jp.ngt.mccompat.client;

import jp.ngt.mccompat.EntityCompatUtil;
import jp.ngt.mccompat.forge.MinecraftForgeClient;
import jp.ngt.ngtlib.renderer.GLRecorder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.Entity;

/** Render。今の描画を呼ぶ */
public class EntityRendererCompat {
    public static final EntityRendererCompat INSTANCE = new EntityRendererCompat();

    public EntityRendererCompat() {
    }

    /** 1.12.2 */
    public EntityRendererCompat(Object renderManager) {
    }

    public void func_76986_a(Object target, double x, double y, double z, float yaw, float partialTick) {
        GLRecorder recorder = GLRecorder.active();
        Entity entity = EntityCompatUtil.unwrapEntity(target);
        // 今の描画は 1 度で全部のパスを描く
        if (recorder != null && entity != null && MinecraftForgeClient.getRenderPass() <= 0) {
            recorder.renderEntity(entity, (float) x, (float) y, (float) z, yaw, partialTick);
        }
    }

    public void doRender(Object entity, double x, double y, double z, float yaw, float partialTick) {
        this.func_76986_a(entity, x, y, z, yaw, partialTick);
    }

    /** shouldRender */
    public boolean func_177071_a(Object entity, Object camera, double x, double y, double z) {
        return camera instanceof Frustum frustum
            && Minecraft.getInstance().getEntityRenderDispatcher().shouldRender(EntityCompatUtil.unwrapEntity(entity), frustum, x, y, z);
    }

    public boolean shouldRender(Object entity, Object camera, double x, double y, double z) {
        return this.func_177071_a(entity, camera, x, y, z);
    }

    public void renderArtillery(Object entity, double x, double y, double z, float yaw, float partialTick) {
        this.func_76986_a(entity, x, y, z, yaw, partialTick);
    }
}
