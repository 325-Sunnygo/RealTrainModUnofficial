package jp.ngt.mccompat;

/** 旧 TextureMap */
@SuppressWarnings("unused")
public final class TextureMap {
    private TextureMap() {
    }

    /** locationBlocksTexture */
    public static final net.minecraft.resources.ResourceLocation field_110575_b =
        net.minecraft.resources.ResourceLocation.withDefaultNamespace("textures/atlas/blocks.png");
    /** locationItemsTexture。今は同じ 1 枚 */
    public static final net.minecraft.resources.ResourceLocation field_110576_c = field_110575_b;
    /** LOCATION_MISSING_TEXTURE */
    public static final net.minecraft.resources.ResourceLocation field_174945_f = net.minecraft.resources.ResourceLocation.withDefaultNamespace("missingno");
}
