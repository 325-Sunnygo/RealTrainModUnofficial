package jp.ngt.mccompat;

import net.minecraft.world.level.LightLayer;

/** 旧 EnumSkyBlock */
public enum EnumSkyBlock {
    Sky(LightLayer.SKY),
    Block(LightLayer.BLOCK);

    public static final EnumSkyBlock SKY = Sky;
    public static final EnumSkyBlock BLOCK = Block;

    public final LightLayer layer;

    EnumSkyBlock(LightLayer layer) {
        this.layer = layer;
    }
}
