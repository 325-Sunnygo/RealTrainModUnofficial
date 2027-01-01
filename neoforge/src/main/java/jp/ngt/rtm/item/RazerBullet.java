package jp.ngt.rtm.item;

import jp.ngt.ngtlib.event.TickProcessEntry;
import jp.ngt.rtm.item.ItemGun.GunType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** レーザー。通った所を溶かして消す (AE) */
public class RazerBullet implements TickProcessEntry {
    protected static final int RANGE = 4;
    protected static final float SPEED = 2.0F;
    protected static final int MAX_AGE = (int) (256 / SPEED);

    protected final LivingEntity shooter;
    protected Vec3 pos;
    protected final Vec3 motion;

    public RazerBullet(LivingEntity shooter) {
        this.shooter = shooter;
        this.pos = shooter.getEyePosition();
        this.motion = Vec3.directionFromRotation(shooter.getXRot(), shooter.getYRot()).scale(SPEED);
        // 反動は人だけ
        if (shooter instanceof Player) {
            shooter.setDeltaMovement(shooter.getDeltaMovement().subtract(this.motion.scale(0.01D * (GunType.razer_gun.speed / SPEED))));
            shooter.hurtMarked = true;
        }
    }

    /** 1 回で端まで進む */
    @Override
    public boolean process(Level world) {
        Level level = this.shooter.level();
        for (int i = 0; i < MAX_AGE; ++i) {
            this.pos = this.pos.add(this.motion);
            this.deleteBlocks(level);
            this.deleteEntities(level);
            if (this.pos.y < level.getMinBuildHeight() || this.pos.y > level.getMaxBuildHeight()) {
                break;
            }
        }
        return true;
    }

    protected void deleteBlocks(Level level) {
        int x = Mth.floor(this.pos.x), y = Mth.floor(this.pos.y), z = Mth.floor(this.pos.z);
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int i = -RANGE; i < RANGE; ++i) {
            for (int k = -RANGE; k < RANGE; ++k) {
                // 遠くのチャンクを作らせない
                if (!level.hasChunk((x + i) >> 4, (z + k) >> 4)) {
                    continue;
                }
                for (int j = -RANGE; j < RANGE; ++j) {
                    int length = i * i + j * j + k * k;
                    if (length > RANGE * RANGE) {
                        continue;
                    }
                    BlockState state = level.getBlockState(at.set(x + i, y + j, z + k));
                    if (!state.isAir() && !state.is(Blocks.BEDROCK)) {
                        // 縁はマグマ
                        level.setBlock(at, (length >= RANGE * RANGE - 6 ? Blocks.MAGMA_BLOCK : Blocks.AIR).defaultBlockState(), 3);
                    }
                }
            }
        }
    }

    protected void deleteEntities(Level level) {
        for (Entity entity : level.getEntities(this.shooter, AABB.ofSize(this.pos, RANGE * 2, RANGE * 2, RANGE * 2))) {
            if (entity.distanceToSqr(this.pos) <= RANGE * RANGE) {
                entity.hurt(level.damageSources().magic(), 10000.0F);
            }
        }
    }
}
