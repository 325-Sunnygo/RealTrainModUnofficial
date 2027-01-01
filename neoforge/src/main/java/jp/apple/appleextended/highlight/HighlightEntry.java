package jp.apple.appleextended.highlight;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.Objects;
import java.util.function.Predicate;

/** 持つ物と、その時に枠を出すブロック */
public class HighlightEntry {
    public final Predicate<ItemStack> itemPredicate;
    public final Predicate<Block> blockPredicate;
    public final float r, g, b, a;
    public final float lineWidth;

    private HighlightEntry(Builder builder) {
        this.itemPredicate = Objects.requireNonNull(builder.itemPredicate, "itemPredicate is required");
        this.blockPredicate = Objects.requireNonNull(builder.blockPredicate, "blockPredicate is required");
        this.r = builder.r;
        this.g = builder.g;
        this.b = builder.b;
        this.a = builder.a;
        this.lineWidth = builder.lineWidth;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Predicate<ItemStack> itemPredicate;
        private Predicate<Block> blockPredicate;
        private float r, g = 1.0F, b, a = 0.6F;
        private float lineWidth = 2.0F;

        public Builder item(Predicate<ItemStack> predicate) {
            this.itemPredicate = predicate;
            return this;
        }

        public Builder block(Predicate<Block> predicate) {
            this.blockPredicate = predicate;
            return this;
        }

        public Builder color(float r, float g, float b) {
            this.r = r;
            this.g = g;
            this.b = b;
            return this;
        }

        public Builder alpha(float a) {
            this.a = a;
            return this;
        }

        public Builder lineWidth(float width) {
            this.lineWidth = width;
            return this;
        }

        public HighlightEntry build() {
            return new HighlightEntry(this);
        }
    }
}
