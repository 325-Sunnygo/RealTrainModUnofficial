package jp.ngt.rtm.entity;

import jp.ngt.rtm.entity.train.parts.EntityArtillery;
import net.minecraft.util.Mth;

/** 無人の砲を少しずつ回す (1.12.2) */
public class FirearmController {
    private static final float SPEED = 5.0F;

    private float yawDif, pitchDif;
    private float prevYaw, prevPitch;

    public void onUpdate(EntityArtillery entity) {
        if (this.yawDif != 0.0F) {
            float rest = Mth.wrapDegrees(this.prevYaw + this.yawDif - entity.getBarrelYaw());
            entity.setBarrelYaw(entity.getBarrelYaw() + Mth.clamp(rest, -SPEED, SPEED));
            if (Math.abs(rest) <= SPEED) {
                this.yawDif = 0.0F;
            }
        }
        if (this.pitchDif != 0.0F) {
            float rest = Mth.wrapDegrees(this.prevPitch + this.pitchDif - entity.getBarrelPitch());
            entity.setBarrelPitch(entity.getBarrelPitch() + Mth.clamp(rest, -SPEED, SPEED));
            if (Math.abs(rest) <= SPEED) {
                this.pitchDif = 0.0F;
            }
        }
    }

    public void addYaw(EntityArtillery entity, float par1) {
        this.yawDif = par1;
        this.prevYaw = entity.getBarrelYaw();
    }

    public void addPitch(EntityArtillery entity, float par1) {
        this.pitchDif = par1;
        this.prevPitch = entity.getBarrelPitch();
    }
}
