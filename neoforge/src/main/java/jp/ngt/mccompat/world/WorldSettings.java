package jp.ngt.mccompat.world;

import net.minecraft.world.level.GameType;

/** 新しい世界の設定 */
public final class WorldSettings {
    private final long seed;
    private final GameType type;
    private final boolean structures;
    private final boolean hardcore;
    private final WorldType terrain;
    private boolean commands;
    private boolean bonusChest;
    private String options = "";

    public WorldSettings(long seed, GameType type, boolean structures, boolean hardcore, WorldType terrain) {
        this.seed = seed;
        this.type = type;
        this.structures = structures;
        this.hardcore = hardcore;
        this.terrain = terrain;
    }

    public WorldSettings func_77159_a() { this.bonusChest = true; return this; }
    public WorldSettings func_77166_b() { this.commands = true; return this; }
    public WorldSettings func_82750_a(String value) { this.options = value; return this; }
    public boolean func_77167_c() { return this.bonusChest; }
    public long func_77160_d() { return this.seed; }
    public GameType func_77162_e() { return this.type; }
    public boolean func_77158_f() { return this.hardcore; }
    public boolean func_77164_g() { return this.structures; }
    public WorldType func_77165_h() { return this.terrain; }
    public boolean func_77163_i() { return this.commands; }
    public String func_82749_j() { return this.options; }
    public static GameType func_77161_a(int id) { return GameType.byId(id); }
}
