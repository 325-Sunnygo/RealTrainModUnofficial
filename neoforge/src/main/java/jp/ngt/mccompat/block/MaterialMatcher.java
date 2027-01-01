package jp.ngt.mccompat.block;

import jp.ngt.mccompat.BlockStateCompat;
import jp.ngt.mccompat.MaterialCompat;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

/** BlockMaterialMatcher */
public record MaterialMatcher(Object material) implements Predicate<Object> {
    /** forMaterial */
    public static MaterialMatcher func_189886_a(Object material) { return new MaterialMatcher(material); }

    @Override
    public boolean test(Object value) {
        Object state = value instanceof BlockStateCompat old ? old.vanilla() : value;
        return state instanceof BlockState found && this.material.equals(MaterialCompat.of(found));
    }

    public boolean apply(Object state) { return this.test(state); }
}
