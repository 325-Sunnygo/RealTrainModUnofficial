package jp.ngt.mccompat;

import net.minecraft.world.level.LightLayer;

/** 旧 EnumSkyBlock */
public enum EnumSkyBlock {
    Sky(LightLayer.SKY),
    Block(LightLayer.BLOCK);

    public static final EnumSkyBlock SKY = Sky;
    public static final EnumSkyBlock BLOCK = Block;

    public final LightLayer layer;
    /** defaultLightValue */
    public final int field_77198_c;

    EnumSkyBlock(LightLayer layer) {
        this.layer = layer;
        this.field_77198_c = layer == LightLayer.SKY ? 15 : 0;
    }
}
