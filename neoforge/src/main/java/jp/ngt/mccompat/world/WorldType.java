package jp.ngt.mccompat.world;

import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** 旧 WorldType */
@SuppressWarnings("unused")
public record WorldType(int id, String name) {
    /** DEFAULT, FLAT, LARGE_BIOMES, AMPLIFIED, CUSTOMIZED, DEBUG */
    public static final WorldType field_77137_b = new WorldType(0, "default");
    public static final WorldType field_77138_c = new WorldType(1, "flat");
    public static final WorldType field_77135_d = new WorldType(2, "largeBiomes");
    public static final WorldType field_151360_e = new WorldType(3, "amplified");
    public static final WorldType field_180271_f = new WorldType(4, "customized");
    public static final WorldType field_180272_g = new WorldType(5, "debug_all_block_states");
    /** worldTypes */
    public static final WorldType[] field_77139_a = {field_77137_b, field_77138_c, field_77135_d, field_151360_e, field_180271_f, field_180272_g};

    /** サーバーが居なければ既定 */
    public static WorldType current() {
        var server = ServerLifecycleHooks.getCurrentServer();
        return server == null ? field_77137_b : server.getWorldData().isFlatWorld() ? field_77138_c
            : server.getWorldData().isDebugWorld() ? field_180272_g : field_77137_b;
    }

    /** getWorldTypeName */
    public String func_77127_a() { return this.name; }

    /** getTranslateName */
    public String func_77128_b() { return "generator." + this.name; }

    /** getWorldTypeID */
    public int func_82747_f() { return this.id; }

    /** canBeCreated */
    public boolean func_77126_d() { return true; }

    public static final WorldType field_77136_e = new WorldType(8, "default_1_1");

    /** getInfoTranslationKey、getVersion、getWorldTypeForGeneratorVersion、isVersioned、hasInfoNotice */
    public String func_151359_c() { return this.func_77128_b() + ".info"; }
    public int func_77131_c() { return this.id == 0 ? 1 : 0; }
    public WorldType func_77132_a(int version) { return this.id == 0 && version == 0 ? field_77136_e : this; }
    public boolean func_77125_e() { return this.id == 0; }
    public boolean func_151357_h() { return this.id == 3 || this.id == 4; }

    /** parseWorldType */
    public static WorldType func_77130_a(String name) {
        for (WorldType type : field_77139_a) {
            if (type.name.equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }
}
