package jp.ngt.rtm.block;

import com.mojang.blaze3d.vertex.VertexConsumer;
import jp.ngt.ngtlib.block.BlockUtil;
import jp.ngt.rtm.entity.EntityMeltedMetalFX;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** 細長い火花 */
public class ParticleSpark extends TextureSheetParticle {
    private static final float WIDTH = 0.0625F;

    public ParticleSpark(Object world, double x, double y, double z, double mX, double mY, double mZ) {
        super((ClientLevel) BlockUtil.toLevel(world), x, y, z, mX, mY, mZ);
        this.gravity = 0.5F;
        this.quadSize *= 2.0F;
        this.setColor(0xCCFFFF);
        this.setSprite(EntityMeltedMetalFX.sprite("generic_0"));
    }

    protected void setColor(int color) {
        this.setColor((color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F);
    }

    /** だんだん明るくなる */
    @Override
    protected int getLightColor(float partialTick) {
        int light = (int) (240.0F * Mth.clamp((this.age + partialTick) / this.lifetime, 0.0F, 1.0F));
        return light << 16 | light;
    }

    @Override
    protected void renderRotatedQuad(VertexConsumer buffer, Quaternionf rotation, float x, float y, float z, float partialTick) {
        int light = this.getLightColor(partialTick);
        float height = this.getQuadSize(partialTick);
        this.corner(buffer, rotation, x, y, z, WIDTH, -height, this.getU1(), this.getV1(), light);
        this.corner(buffer, rotation, x, y, z, WIDTH, height, this.getU1(), this.getV0(), light);
        this.corner(buffer, rotation, x, y, z, -WIDTH, height, this.getU0(), this.getV0(), light);
        this.corner(buffer, rotation, x, y, z, -WIDTH, -height, this.getU0(), this.getV1(), light);
    }

    private void corner(VertexConsumer buffer, Quaternionf rotation, float x, float y, float z, float dx, float dy, float u, float v, int light) {
        Vector3f at = new Vector3f(dx, dy, 0.0F).rotate(rotation).add(x, y, z);
        buffer.addVertex(at.x(), at.y(), at.z()).setUv(u, v).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setLight(light);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
}
