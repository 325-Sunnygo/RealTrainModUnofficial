package jp.ngt.mccompat;

import net.minecraft.world.phys.AABB;

/** 旧 AxisAlignedBB */
@SuppressWarnings("unused")
public final class AxisAlignedBB {

    public AABB aabb;

    /** minX */
    public double field_72340_a;
    /** minY */
    public double field_72338_b;
    /** minZ */
    public double field_72339_c;
    /** maxX */
    public double field_72336_d;
    /** maxY */
    public double field_72337_e;
    /** maxZ */
    public double field_72334_f;

    public AxisAlignedBB(AABB aabb) {
        this.set(aabb);
    }

    private AxisAlignedBB set(AABB aabb) {
        this.aabb = aabb;
        this.field_72340_a = aabb.minX;
        this.field_72338_b = aabb.minY;
        this.field_72339_c = aabb.minZ;
        this.field_72336_d = aabb.maxX;
        this.field_72337_e = aabb.maxY;
        this.field_72334_f = aabb.maxZ;
        return this;
    }

    /** setBounds */
    public AxisAlignedBB func_72324_b(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return this.set(new AABB(minX, minY, minZ, maxX, maxY, maxZ));
    }

    public void func_72328_c(Object other) {
        this.set(unwrap(other));
    }

    public AxisAlignedBB(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        this(new AABB(minX, minY, minZ, maxX, maxY, maxZ));
    }

    /** getBoundingBox */
    public static AxisAlignedBB func_72330_a(double minX, double minY, double minZ,
                                             double maxX, double maxY, double maxZ) {
        return new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static AABB unwrap(Object obj) {
        if (obj instanceof AxisAlignedBB w) {
            return w.aabb;
        }
        if (obj instanceof AABB b) {
            return b;
        }
        return null;
    }

    /** expand */
    public AxisAlignedBB func_72314_b(double x, double y, double z) {
        return new AxisAlignedBB(this.aabb.inflate(x, y, z));
    }

    public AxisAlignedBB expand(double x, double y, double z) {
        return this.func_72314_b(x, y, z);
    }

    /** offset */
    public AxisAlignedBB func_72317_d(double x, double y, double z) {
        return new AxisAlignedBB(this.aabb.move(x, y, z));
    }

    public AxisAlignedBB offset(double x, double y, double z) {
        return this.func_72317_d(x, y, z);
    }

    /** intersectsWith */
    public boolean func_72326_a(Object other) {
        AABB o = unwrap(other);
        return o != null && this.aabb.intersects(o);
    }

    /** isVecInside */
    public boolean func_72318_a(Object vec) {
        if (vec instanceof net.minecraft.world.phys.Vec3 v) {
            return this.aabb.contains(v);
        }
        if (vec instanceof jp.ngt.ngtlib.math.Vec3 v) {
            return this.aabb.contains(v.getX(), v.getY(), v.getZ());
        }
        return false;
    }

    @Override
    public String toString() {
        return "AxisAlignedBB" + this.aabb;
    }
}
