package net.neoforged.neoforge.client;

import net.minecraft.client.renderer.RenderType;

import java.util.Iterator;
import java.util.List;

/** ブロックを描く層 */
public final class ChunkRenderTypeSet implements Iterable<RenderType> {
    private static final ChunkRenderTypeSet NONE = of();
    private final List<RenderType> types;

    private ChunkRenderTypeSet(List<RenderType> types) {
        this.types = types;
    }

    public static ChunkRenderTypeSet of(RenderType... types) {
        return new ChunkRenderTypeSet(List.of(types));
    }

    public static ChunkRenderTypeSet none() {
        return NONE;
    }

    @Override
    public Iterator<RenderType> iterator() {
        return this.types.iterator();
    }
}
