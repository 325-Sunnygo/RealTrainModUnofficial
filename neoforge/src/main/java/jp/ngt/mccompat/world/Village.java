package jp.ngt.mccompat.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** 旧い村。今の村の印 (ベッドと鐘) から組み立てる */
@SuppressWarnings("unused")
public final class Village {
    private static final int JOIN = 32;
    private final ServerLevel level;
    private final List<Door> doors;
    private final Map<String, Integer> reputation = new HashMap<>();
    private BlockPos center;
    private int radius;

    private Village(ServerLevel level, List<BlockPos> marks) {
        this.level = level;
        this.doors = new ArrayList<>(marks.stream().map(Door::new).toList());
        this.func_75573_l();
    }

    private static List<BlockPos> marks(ServerLevel level, BlockPos at, int range) {
        return level.getPoiManager().findAll(type -> type.is(PoiTypes.HOME) || type.is(PoiTypes.MEETING), pos -> true, at, range, PoiManager.Occupancy.ANY).map(BlockPos::immutable).toList();
    }

    /** 村の外側までの距離が range 以内で一番近い村 */
    public static Village nearest(ServerLevel level, BlockPos at, int range) {
        BlockPos first = marks(level, at, range + JOIN).stream().min(Comparator.comparingDouble(at::distSqr)).orElse(null);
        if (first == null) return null;
        Village found = new Village(level, marks(level, first, JOIN));
        double reach = range + found.radius;
        return found.center.distSqr(at) <= reach * reach ? found : null;
    }

    /** プレイヤーの周りの村 */
    public static List<Village> all(ServerLevel level) {
        List<Village> result = new ArrayList<>();
        for (ServerPlayer player : level.players()) {
            Village found = nearest(level, player.blockPosition(), 64);
            if (found != null && result.stream().noneMatch(each -> each.center.closerThan(found.center, JOIN))) result.add(found);
        }
        return result;
    }

    private AABB box() { return new AABB(this.center).inflate(this.radius, 4.0D, this.radius); }

    public BlockPos func_180608_a() { return this.center; }
    public Object func_75577_a() { return new jp.ngt.mccompat.ChunkCoordinates(this.center.getX(), this.center.getY(), this.center.getZ()); }
    public int func_75568_b() { return this.radius; }
    public int func_75567_c() { return this.doors.size(); }
    public int func_75561_d() { return 0; }
    public int func_75562_e() { return this.level.getEntities(EntityType.VILLAGER, this.box(), villager -> true).size(); }
    public boolean func_179866_a(BlockPos p) { return this.center.distSqr(p) < this.radius * this.radius; }
    public boolean func_75570_a(int x, int y, int z) { return this.func_179866_a(new BlockPos(x, y, z)); }
    public List<Door> func_75558_f() { return this.doors; }
    public Door func_179865_b(BlockPos p) { return this.doors.stream().min(Comparator.comparingInt(door -> door.func_179848_a(p))).orElse(null); }
    public Door func_179863_c(BlockPos p) { return this.func_179865_b(p); }
    public Door func_179864_e(BlockPos p) { return this.doors.stream().filter(door -> door.pos.equals(p)).findFirst().orElse(null); }
    public Door func_75564_b(int x, int y, int z) { return this.func_179865_b(new BlockPos(x, y, z)); }
    public Door func_75569_c(int x, int y, int z) { return this.func_179865_b(new BlockPos(x, y, z)); }
    public Door func_75578_e(int x, int y, int z) { return this.func_179864_e(new BlockPos(x, y, z)); }
    public void func_75576_a(Door door) { this.doors.add(door); this.func_75573_l(); }
    public boolean func_75566_g() { return this.doors.isEmpty(); }
    public boolean func_179860_f(BlockPos p) { return this.level.getBlockState(p).is(BlockTags.WOODEN_DOORS); }
    public boolean func_75574_f(int x, int y, int z) { return this.func_179860_f(new BlockPos(x, y, z)); }
    /** ゴーレムが出る場所 */
    public Object func_179862_a(BlockPos p, int width, int height, int depth) {
        for (int i = 0; i < 10; i++) {
            BlockPos found = p.offset(this.level.random.nextInt(16) - 8, this.level.random.nextInt(6) - 3, this.level.random.nextInt(16) - 8);
            if (this.func_179866_a(found) && this.func_179861_a(new BlockPos(width, height, depth), found)) return new jp.ngt.mccompat.Vec3Compat(found.getX(), found.getY(), found.getZ());
        }
        return null;
    }
    public Object func_75559_a(int x, int y, int z, int width, int height, int depth) { return this.func_179862_a(new BlockPos(x, y, z), width, height, depth); }
    public boolean func_179861_a(BlockPos size, BlockPos p) { return this.level.getBlockState(p.below()).isFaceSturdy(this.level, p.below(), Direction.UP) && BlockPos.betweenClosedStream(p, p.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1)).noneMatch(each -> this.level.getBlockState(each).isSolid()); }
    public boolean func_75563_b(int x, int y, int z, int width, int height, int depth) { return this.func_179861_a(new BlockPos(width, height, depth), new BlockPos(x, y, z)); }
    /** 評判は今は村人ごと。全員の合計を足す */
    private int gossip(Player player) { return player == null ? 0 : Math.clamp(this.level.getEntities(EntityType.VILLAGER, this.box(), villager -> true).stream().mapToInt(villager -> villager.getPlayerReputation(player)).min().orElse(0) / 5, -30, 10); }
    private Player player(String name) { for (ServerPlayer each : this.level.players()) if (each.getGameProfile().getName().equals(name) || each.getStringUUID().equals(name)) return each; return null; }
    public int func_82684_a(String name) { return Math.clamp(this.reputation.getOrDefault(name, 0) + this.gossip(this.player(name)), -30, 10); }
    public int func_82684_a(UUID id) { return this.func_82684_a(id.toString()); }
    public int func_82688_a(String name, int amount) { this.reputation.merge(name, amount, Integer::sum); return this.func_82684_a(name); }
    public int func_82688_a(UUID id, int amount) { return this.func_82688_a(id.toString(), amount); }
    public boolean func_82687_d(String name) { return this.func_82684_a(name) <= -15; }
    public boolean func_82687_d(UUID id) { return this.func_82687_d(id.toString()); }
    public void func_82683_b(int amount) { this.level.players().forEach(player -> this.func_82688_a(player.getGameProfile().getName(), amount)); }
    public void func_75575_a(LivingEntity enemy) { this.level.getEntities(EntityType.IRON_GOLEM, this.box(), golem -> true).forEach(golem -> golem.setTarget(enemy)); }
    public LivingEntity func_75571_b(LivingEntity from) { return this.level.getEntities(EntityType.IRON_GOLEM, this.box(), golem -> golem.getTarget() != null).stream().map(Mob::getTarget).min(Comparator.comparingDouble(from::distanceToSqr)).orElse(null); }
    public Player func_82685_c(LivingEntity from) { return this.level.players().stream().filter(player -> this.func_179866_a(player.blockPosition()) && this.func_82687_d(player.getGameProfile().getName())).min(Comparator.comparingDouble(from::distanceToSqr)).orElse(null); }
    public boolean func_82686_i() { return true; }
    public void func_82692_h() { }
    public void func_75560_a(int tick) { }
    public void func_82691_a(Object world) { }
    public void func_75579_h() { }
    public void func_75572_i() { }
    public void func_75565_j() { }
    public void func_75557_k() { this.doors.removeIf(door -> !this.level.getPoiManager().exists(door.pos, type -> true)); this.func_75573_l(); }
    public void func_75573_l() {
        if (this.doors.isEmpty()) { this.center = this.center == null ? BlockPos.ZERO : this.center; this.radius = 0; return; }
        int x = 0, y = 0, z = 0;
        for (Door door : this.doors) { x += door.pos.getX(); y += door.pos.getY(); z += door.pos.getZ(); }
        this.center = new BlockPos(x / this.doors.size(), y / this.doors.size(), z / this.doors.size());
        this.radius = Math.max(32, (int) Math.sqrt(this.doors.stream().mapToDouble(door -> door.pos.distSqr(this.center)).max().orElse(0.0D)) + 1);
    }
    public void func_82690_a(CompoundTag tag) { }
    public void func_82689_b(CompoundTag tag) { tag.putInt("Doors", this.doors.size()); tag.putInt("Radius", this.radius); tag.putInt("CX", this.center.getX()); tag.putInt("CY", this.center.getY()); tag.putInt("CZ", this.center.getZ()); }

    /** VillageDoorInfo */
    public static final class Door {
        private final BlockPos pos;
        private final int insideX, insideZ;
        private int activity, restricted;
        private boolean detached;
        public final int field_75481_a, field_75479_b, field_75480_c, field_75477_d, field_75478_e;

        private Door(BlockPos pos) { this(pos, 0, 2, 0); }
        public Door(BlockPos pos, int insideX, int insideZ, int activity) {
            this.pos = pos;
            this.field_75481_a = pos.getX();
            this.field_75479_b = pos.getY();
            this.field_75480_c = pos.getZ();
            this.field_75477_d = this.insideX = insideX;
            this.field_75478_e = this.insideZ = insideZ;
            this.activity = activity;
        }
        public Door(BlockPos pos, Direction inside, int activity) { this(pos, inside.getStepX() * 2, inside.getStepZ() * 2, activity); }
        public Door(int x, int y, int z, int insideX, int insideZ, int activity) { this(new BlockPos(x, y, z), insideX, insideZ, activity); }

        public BlockPos func_179852_d() { return this.pos; }
        public BlockPos func_179856_e() { return this.pos.offset(this.insideX, 0, this.insideZ); }
        public int func_179847_f() { return this.insideX; }
        public int func_179855_g() { return this.insideZ; }
        public int func_75471_a() { return this.pos.getX() + this.insideX; }
        public int func_75472_c() { return this.pos.getZ() + this.insideZ; }
        /** 1.7.10 は家の中の高さ、1.12.2 は最後に使った時刻 */
        public int func_75473_b() { return this.activity != 0 ? this.activity : this.pos.getY(); }
        public void func_179849_a(int time) { this.activity = time; }
        public int func_179848_a(BlockPos p) { return (int) this.pos.distSqr(p); }
        public int func_179846_b(BlockPos p) { return (int) this.func_179856_e().distSqr(p); }
        public int func_75474_b(int x, int y, int z) { return this.func_179848_a(new BlockPos(x, y, z)); }
        public int func_75469_c(int x, int y, int z) { return this.func_179846_b(new BlockPos(x, y, z)); }
        public boolean func_179850_c(BlockPos p) { return this.func_75467_a(p.getX(), p.getZ()); }
        public boolean func_75467_a(int x, int z) { return (x - this.pos.getX()) * this.insideX + (z - this.pos.getZ()) * this.insideZ >= 0; }
        public Direction func_188567_j() { return Direction.getNearest(this.insideX, 0, this.insideZ); }
        public void func_75466_d() { this.restricted = 0; }
        public void func_75470_e() { this.restricted++; }
        public int func_75468_f() { return this.restricted; }
        public boolean func_179851_i() { return this.detached; }
        public void func_179853_a(boolean detached) { this.detached = detached; }
    }
}
