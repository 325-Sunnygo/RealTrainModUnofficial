package jp.ngt.mccompat.world;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 1.7.10 の実績。同じ内容の進捗があれば一緒に達成する */
@SuppressWarnings("unused")
public final class Achievement {
    /** SRG 名 名前 列 行 アイコン 親 進捗 */
    private static final String TABLE = """
        field_76004_f openInventory 0 0 book - story/root
        field_76005_g mineWood 2 1 oak_log openInventory -
        field_76017_h buildWorkBench 4 -1 crafting_table mineWood -
        field_76018_i buildPickaxe 4 2 wooden_pickaxe buildWorkBench -
        field_76015_j buildFurnace 3 4 furnace buildPickaxe -
        field_76016_k acquireIron 1 4 iron_ingot buildFurnace story/smelt_iron
        field_76013_l buildHoe 2 -3 wooden_hoe buildWorkBench -
        field_76014_m makeBread -1 -3 bread buildHoe -
        field_76011_n bakeCake 0 -5 cake buildHoe -
        field_76012_o buildBetterPickaxe 6 2 stone_pickaxe buildPickaxe story/upgrade_tools
        field_76026_p cookFish 2 6 cooked_cod buildFurnace -
        field_76025_q onARail 2 3 rail acquireIron -
        field_76024_r buildSword 6 -1 wooden_sword buildWorkBench -
        field_76023_s killEnemy 8 -1 bone buildSword adventure/kill_a_mob
        field_76022_t killCow 7 -3 leather buildSword -
        field_76021_u flyPig 9 -3 saddle killCow -
        field_76020_v snipeSkeleton 7 0 bow killEnemy adventure/sniper_duel
        field_76019_w diamonds -1 5 diamond_ore acquireIron story/mine_diamond
        field_150966_x diamondsToYou -1 2 diamond diamonds -
        field_76029_x portal -1 7 obsidian diamonds story/enter_the_nether
        field_76028_y ghast -4 8 ghast_tear portal nether/return_to_sender
        field_76027_z blazeRod 0 9 blaze_rod portal nether/obtain_blaze_rod
        field_76001_A potion 2 8 potion blazeRod nether/brew_potion
        field_76002_B theEnd 3 10 ender_eye blazeRod story/enter_the_end
        field_76003_C theEnd2 4 13 dragon_egg theEnd end/kill_dragon
        field_75998_D enchantments -4 4 enchanting_table diamonds story/enchant_item
        field_75999_E overkill -4 1 diamond_sword enchantments -
        field_76000_F bookcase -3 6 bookshelf enchantments -
        field_150962_H breedCow 7 -5 wheat killCow husbandry/breed_an_animal
        field_150963_I spawnWither 7 12 wither_skeleton_skull theEnd2 nether/summon_wither
        field_150964_J killWither 7 10 nether_star spawnWither -
        field_150965_K fullBeacon 7 8 beacon killWither nether/create_full_beacon
        field_150961_L exploreAllBiomes 4 8 diamond_boots theEnd adventure/adventuring_time
        """;
    private static final Map<String, Achievement> FIELDS = new HashMap<>();
    private static final List<Achievement> ALL = new ArrayList<>();

    static {
        Map<String, Achievement> names = new HashMap<>();
        for (String line : TABLE.split("\n")) {
            String[] part = line.trim().split(" ");
            Achievement made = new Achievement(part[1], Integer.parseInt(part[2]), Integer.parseInt(part[3]), part[4], names.get(part[5]), part[6].equals("-") ? null : ResourceLocation.withDefaultNamespace(part[6]));
            names.put(part[1], made);
            FIELDS.put(part[0], made);
            ALL.add(made);
        }
    }

    /** displayColumn, displayRow, parentAchievement */
    public final int field_75993_a, field_75991_b;
    public final Achievement field_75992_c;
    /** statId */
    public final String field_75975_e;
    private final String name;
    private final String icon;
    private final ResourceLocation advancement;

    private Achievement(String name, int column, int row, String icon, Achievement parent, ResourceLocation advancement) {
        this.name = name;
        this.field_75993_a = column;
        this.field_75991_b = row;
        this.icon = icon;
        this.field_75992_c = parent;
        this.advancement = advancement;
        this.field_75975_e = "achievement." + name;
    }

    /** AchievementList の定数 */
    public static Map<String, Object> fields() {
        Map<String, Object> result = new HashMap<>(FIELDS);
        result.put("field_76007_e", new ArrayList<>(ALL));
        result.put("field_76010_a", ALL.stream().mapToInt(each -> each.field_75993_a).min().orElse(0));
        result.put("field_76008_b", ALL.stream().mapToInt(each -> each.field_75991_b).min().orElse(0));
        result.put("field_76009_c", ALL.stream().mapToInt(each -> each.field_75993_a).max().orElse(0));
        result.put("field_76006_d", ALL.stream().mapToInt(each -> each.field_75991_b).max().orElse(0));
        return result;
    }

    public Achievement parent() { return this.field_75992_c; }

    public boolean has(ServerPlayer player) {
        if (player.getTags().contains(this.field_75975_e)) return true;
        var found = this.advancement == null ? null : player.server.getAdvancements().get(this.advancement);
        return found != null && player.getAdvancements().getOrStartProgress(found).isDone();
    }

    public void grant(ServerPlayer player) {
        if (this.has(player) || this.parent() != null && !this.parent().has(player)) return;
        player.addTag(this.field_75975_e);
        var found = this.advancement == null ? null : player.server.getAdvancements().get(this.advancement);
        if (found != null) {
            for (String each : player.getAdvancements().getOrStartProgress(found).getRemainingCriteria()) player.getAdvancements().award(found, each);
        } else {
            player.server.getPlayerList().broadcastSystemMessage(Component.translatable("chat.type.advancement.task", player.getDisplayName(), this.func_150955_j()), false);
        }
    }

    public ItemStack getField_75990_d() { return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(this.icon))); }
    public Achievement func_75966_h() { return this; }
    public Achievement func_75987_b() { return this; }
    public Achievement func_75971_g() { return this; }
    public Achievement func_150953_b(Object type) { return this; }
    public Achievement func_75988_a(Object formatter) { return this; }
    /** isAchievement, getSpecial, getDescription, getStatName */
    public boolean func_75967_d() { return true; }
    public boolean func_75984_f() { return this.name.matches("bakeCake|flyPig|snipeSkeleton|ghast|overkill|breedCow|theEnd2|killWither|fullBeacon|exploreAllBiomes"); }
    public String func_75989_e() { return Component.translatable(this.field_75975_e + ".desc").getString(); }
    public Component func_150951_e() { return Component.translatable(this.field_75975_e); }
    public Component func_150955_j() { return Component.literal("[").append(this.func_150951_e()).append("]"); }

    @Override
    public String toString() { return this.field_75975_e; }
}
