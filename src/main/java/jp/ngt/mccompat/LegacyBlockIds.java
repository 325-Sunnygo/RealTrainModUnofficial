package jp.ngt.mccompat;

import com.mojang.serialization.Dynamic;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.datafix.fixes.BlockStateData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 1.12.2 までのブロック ID・メタデータと、今の BlockState の対応。表は Minecraft のワールド変換が持っている物。 */
public final class LegacyBlockIds {
    /** 番号の無いブロック (mod) は、この値 + 登録順 */
    public static final int MOD_OFFSET = 4096;
    private static final Map<String, String> RENAMED = Map.of(
        "minecraft:grass_path", "minecraft:dirt_path", "minecraft:grass", "minecraft:short_grass",
        "minecraft:sign", "minecraft:oak_sign", "minecraft:wall_sign", "minecraft:oak_wall_sign");
    private static final BlockState[] STATES = new BlockState[4096];
    private static final Map<Block, List<Integer>> BY_BLOCK = new HashMap<>();
    private static final Map<BlockState, Integer> CACHE = new ConcurrentHashMap<>();

    static {
        for (int index = 0; index < STATES.length; index++) {
            Dynamic<?> tag = BlockStateData.getTag(index);
            String name = tag.get("Name").asString("minecraft:air");
            if ("minecraft:air".equals(name) && index >= 16) {
                continue;
            }
            ResourceLocation id = ResourceLocation.tryParse(RENAMED.getOrDefault(name, name));
            Block block = id == null ? null : BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
            if (block == null) {
                continue;
            }
            BlockState state = block.defaultBlockState();
            for (Map.Entry<String, String> entry : tag.get("Properties").asMap(
                key -> key.asString(""), value -> value.asString("")).entrySet()) {
                state = with(state, block.getStateDefinition().getProperty(entry.getKey()), entry.getValue());
            }
            STATES[index] = state;
            BY_BLOCK.computeIfAbsent(block, key -> new ArrayList<>()).add(index);
        }
    }

    private LegacyBlockIds() {
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> property, String value) {
        return property == null ? state : property.getValue(value).map(found -> state.setValue(property, found)).orElse(state);
    }

    /** 番号とメタデータの BlockState。無ければ null */
    public static BlockState state(int id, int meta) {
        if (id < 0 || id >= 256) {
            return null;
        }
        BlockState state = STATES[id << 4 | meta & 15];
        return state != null ? state : STATES[id << 4];
    }

    /** {@code 番号 << 4 | メタデータ}。昔に無かったブロックは -1 */
    public static int index(BlockState state) {
        return CACHE.computeIfAbsent(state, LegacyBlockIds::search);
    }

    private static int search(BlockState state) {
        int best = -1;
        int bestScore = -1;
        for (int index : BY_BLOCK.getOrDefault(state.getBlock(), List.of())) {
            int score = 0;
            for (Property<?> property : state.getProperties()) {
                if (state.getValue(property).equals(STATES[index].getValue(property))) {
                    score++;
                }
            }
            if (score > bestScore) {
                best = index;
                bestScore = score;
            }
        }
        return best;
    }

    public static int meta(BlockState state) {
        int index = index(state);
        return index < 0 ? 0 : index & 15;
    }

    public static int id(Block block) {
        int index = index(block.defaultBlockState());
        return index < 0 ? MOD_OFFSET + BuiltInRegistries.BLOCK.getId(block) : index >> 4;
    }

    public static Block block(int id) {
        if (id >= MOD_OFFSET) {
            return BuiltInRegistries.BLOCK.byId(id - MOD_OFFSET);
        }
        BlockState state = state(id, 0);
        return state == null ? Blocks.AIR : state.getBlock();
    }

    /** 昔は 1 つだったブロック (色違い・木の種類違い) の代表。昔に無かった物は null */
    public static Block canonical(Block block) {
        int index = index(block.defaultBlockState());
        return index < 0 ? null : STATES[index >> 4 << 4] == null ? block : STATES[index >> 4 << 4].getBlock();
    }
}
