package jp.ngt.mccompat;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** 旧 IBlockState */
public final class BlockStateCompat {

    private final BlockState state;

    public BlockStateCompat(BlockState state) {
        this.state = state;
    }

    public BlockState vanilla() {
        return this.state;
    }

    /** getBlock */
    public Block func_177230_c() {
        return this.state == null ? null : jp.ngt.mccompat.init.Blocks.canonical(this.state.getBlock());
    }

    public Block getBlock() {
        return func_177230_c();
    }

    /** getProperties */
    public Map<String, MetaValue> func_177228_b() {
        Map<String, MetaValue> map = new LinkedHashMap<>();
        map.put("meta", new MetaValue(
                this.state == null ? 0 : jp.ngt.mccompat.init.Blocks.metaOf(this.state)));
        return map;
    }

    public Map<String, MetaValue> getProperties() {
        return func_177228_b();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof BlockStateCompat other) {
            return java.util.Objects.equals(this.state, other.state);
        }
        return java.util.Objects.equals(this.state, o);
    }

    @Override
    public int hashCode() {
        return this.state == null ? 0 : this.state.hashCode();
    }

    @Override
    public String toString() {
        return String.valueOf(this.state);
    }

    public static final class MetaValue implements Comparable<MetaValue> {
        private final int meta;

        MetaValue(int meta) {
            this.meta = meta;
        }

        /** getMetadata */
        public int func_176765_a() {
            return this.meta;
        }

        public int getMetadata() {
            return this.meta;
        }

        @Override
        public int compareTo(MetaValue o) {
            return Integer.compare(this.meta, o.meta);
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof MetaValue v && v.meta == this.meta;
        }

        @Override
        public int hashCode() {
            return this.meta;
        }

        @Override
        public String toString() {
            return String.valueOf(this.meta);
        }
    }

    public Collection<MetaValue> values() {
        return func_177228_b().values();
    }
}
