package jp.ngt.rtm.entity;

import jp.ngt.ngtlib.block.BlockUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

/** 溶けた金属の火花。地面で跳ねる */
public class EntityMeltedMetalFX extends TextureSheetParticle {
    public EntityMeltedMetalFX(Object world, double x, double y, double z, double mX, double mY, double mZ) {
        super((ClientLevel) BlockUtil.toLevel(world), x, y, z, mX, mY, mZ);
        this.xd = mX + Math.random() * 0.01D - 0.005D;
        this.yd = 0.0D;
        this.zd = mZ + Math.random() * 0.01D - 0.005D;
        this.lifetime = (int) (15.0D / (Math.random() * 0.8D + 0.2D));
        this.quadSize = 0.08F;
        this.setSprite(sprite("lava"));
    }

    /** 粒の画像 */
    public static TextureAtlasSprite sprite(String name) {
        return ((TextureAtlas) Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES))
            .getSprite(ResourceLocation.withDefaultNamespace(name));
    }

    private float rest() {
        return Math.max(0.0F, 1.0F - (float) this.age / this.lifetime);
    }

    @Override
    protected int getLightColor(float partialTick) {
        int light = (int) (240.0F * this.rest());
        return light << 16 | light;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        }
        this.yd -= 0.05D;
        if (this.onGround) {
            this.yd *= -(10.0D + Math.random() * 4.0D * this.rest());
            this.xd += Math.random() * 0.08D - 0.04D;
            this.zd += Math.random() * 0.08D - 0.04D;
        }
        this.move(this.xd, this.yd, this.zd);
        if (this.onGround) {
            this.yd = 0.0D;
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
}
