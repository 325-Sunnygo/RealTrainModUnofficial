package jp.ngt.mccompat;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** 1.7.10 MovingObjectPosition scriptcompatibility (SRG ) */
public final class MovingObjectPosition {
    /** blockX */
    public final int field_72311_b;
    /** blockY */
    public final int field_72312_c;
    /** blockZ */
    public final int field_72309_d;
    /** hitVec */
    public final Vec3Compat field_72307_f;
    /** sideHit */
    public final int field_72310_e;
    /** sideHit (1.8+ EnumFacing ) */
    public final net.minecraft.core.Direction field_178784_b;

    /** typeOfHit: 0=MISS(TILE?), block onlygenerate */
    public final String typeOfHit = "BLOCK";

    /** typeOfHit */
    public MovingObjectType field_72313_a = MovingObjectType.BLOCK;
    /** entityHit */
    public net.minecraft.world.entity.Entity field_72308_g;

    /** 1.7.10 の MovingObjectPosition.MovingObjectType、1.12.2 の RayTraceResult.Type */
    public enum MovingObjectType {MISS, BLOCK, ENTITY}

    public MovingObjectPosition(net.minecraft.world.phys.EntityHitResult hit) {
        this(new BlockHitResult(hit.getLocation(), net.minecraft.core.Direction.UP, hit.getEntity().blockPosition(), false));
        this.field_72313_a = MovingObjectType.ENTITY;
        this.field_72308_g = hit.getEntity();
    }

    public MovingObjectPosition(BlockHitResult hit) {
        this.field_72311_b = hit.getBlockPos().getX();
        this.field_72312_c = hit.getBlockPos().getY();
        this.field_72309_d = hit.getBlockPos().getZ();
        this.field_72307_f = new Vec3Compat(hit.getLocation());
        this.field_72310_e = hit.getDirection().ordinal();
        this.field_178784_b = hit.getDirection();
    }

    /** func_178782_a = getBlockPos (1.12) */
    public net.minecraft.core.BlockPos func_178782_a() {
        return new net.minecraft.core.BlockPos(field_72311_b, field_72312_c, field_72309_d);
    }

    public static MovingObjectPosition of(HitResult hit) {
        if (hit instanceof BlockHitResult bhr && hit.getType() == HitResult.Type.BLOCK) {
            return new MovingObjectPosition(bhr);
        }
        return hit instanceof net.minecraft.world.phys.EntityHitResult entity ? new MovingObjectPosition(entity) : null;
    }

    /** 1.7.10 Vec3 compatibility (xCoord/yCoord/zCoord SRG ) */
    public static final class Vec3Compat {
        /** xCoord */
        public final double field_72450_a;
        /** yCoord */
        public final double field_72448_b;
        /** zCoord */
        public final double field_72449_c;

        public Vec3Compat(net.minecraft.world.phys.Vec3 v) {
            this.field_72450_a = v.x;
            this.field_72448_b = v.y;
            this.field_72449_c = v.z;
        }
    }
}
