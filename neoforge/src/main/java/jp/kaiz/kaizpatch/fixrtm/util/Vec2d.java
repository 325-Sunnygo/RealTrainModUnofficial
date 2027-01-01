package jp.kaiz.kaizpatch.fixrtm.util;

/** 平面のベクトル */
public record Vec2d(double x, double y) {
    public double getX() { return this.x; }
    public double getY() { return this.y; }
    public double component1() { return this.x; }
    public double component2() { return this.y; }

    public Vec2d copy(double x, double y) { return new Vec2d(x, y); }
    public Vec2d minus(Vec2d other) { return new Vec2d(this.x - other.x, this.y - other.y); }
    public Vec2d plus(Vec2d other) { return new Vec2d(this.x + other.x, this.y + other.y); }
    public double dot(Vec2d other) { return this.x * other.x + this.y * other.y; }

    public double distanceTo(Vec2d other) {
        Vec2d difference = this.minus(other);
        return Math.sqrt(difference.dot(difference));
    }
}
