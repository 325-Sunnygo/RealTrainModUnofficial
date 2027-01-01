package com.portofino.realtrainmodunofficial.client.render;

import java.nio.file.*;
import java.util.*;
import java.lang.reflect.*;
import com.portofino.realtrainmodunofficial.rail.*;
import jp.ngt.rtm.item.ItemRail;
import jp.ngt.rtm.rail.util.RailProperty;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;

/** 本家のレール定義の確認 */
public final class LegacyRailPropertyRegression {
    private static int checks;
    private static void check(boolean value,String why) { checks++;if(!value) throw new AssertionError(why); }
    public static void main(String[] args) throws Exception {
        var originalRegistry=RailRegistry.getAll();
        var loadedField=RailPackLoader.class.getDeclaredField("LOADED");loadedField.setAccessible(true);
        @SuppressWarnings("unchecked") var loaded=(List<RailDefinition>)loadedField.get(null);
        var originalLoaded=new ArrayList<>(loaded);
        Method parse=RailPackLoader.class.getDeclaredMethod("parseRailJson",byte[].class,String.class);parse.setAccessible(true);
        try {
            loaded.clear();
            Path reference=Path.of("../reference/KaizPatchX-master/src/main/resources/assets/minecraft/models/json");
            int types=0;
            try(var files=Files.list(reference)) {
                for(Path source:files.filter(f->f.getFileName().toString().startsWith("ModelRail_")).toList()) {
                    Path current=Path.of("neoforge/src/main/resources/assets/minecraft/models/json").resolve(source.getFileName());
                    check(Arrays.equals(Files.readAllBytes(source),Files.readAllBytes(current)),"original rail type bytes: "+source.getFileName());
                    parse.invoke(null,Files.readAllBytes(current),"original-regression");types++;
                }
            }
            RailRegistry.setDefinitions(loaded);
            check(types==24 && RailRegistry.getAll().size()==24,"all 24 original rail types registered");
            var defaults=ItemRail.getDefaultProperty();
            check(defaults.railModel.equals("1067mm_Wood") && defaults.block==Blocks.GRAVEL && defaults.blockHeight==0.0625F,"default item property matches original");
            var snow=new RailProperty("1067mm_Wood",RailProperty.getBlock("snow"),0,0.24F);
            check(snow.block==Blocks.SNOW_BLOCK,"original snow is the full snow block");
            CompoundTag nbt=new CompoundTag();snow.writeToNBT(nbt);var restored=RailProperty.readFromNBT(nbt);
            check(nbt.getString("BlockName").equals("minecraft:snow") && restored.railModel.equals(snow.railModel) && restored.block==snow.block
                    && restored.blockHeight==snow.blockHeight,"complete ballast property survives NBT");
            CompoundTag granite=new CompoundTag();new RailProperty("1067mm_Wood",Blocks.STONE,2,0.375F).writeToNBT(granite);var held=RailProperty.readFromNBT(granite);
            check(held.blockMetadata==2 && held.blockHeight==0.375F && held.block==Blocks.STONE && held.blockState().is(Blocks.POLISHED_GRANITE),
                    "same-block variants keep distinct metadata and height");
            CompoundTag oldCarpet=new CompoundTag();oldCarpet.putString("RailModel","1067mm_Tram");
            oldCarpet.putString("BlockName","minecraft:carpet");oldCarpet.putInt("BlockMetadata",7);oldCarpet.putFloat("BlockHeight",0.0625F);
            check(RailProperty.readFromNBT(oldCarpet).blockState().getBlock()==Blocks.GRAY_CARPET,"original rail NBT carpet remains visible after loading");
            check(RailProperty.getBlock("minecraft:grass")==Blocks.GRASS_BLOCK,"legacy grass means grass block rather than a plant");
            check(RailProperty.getBlock("unknown_mod:gravel")==Blocks.AIR,"unknown mod ID must not be replaced with vanilla gravel");
            float[] corners={-0.25F,1.25F,0.2F,0.8F};
            float[] heights=BallastGeometry.finiteHeights(corners,0.0625F);
            check(Arrays.equals(corners,heights),"slope and cant corners must not be clipped to the owner unit cube");
            heights[0]=3;check(corners[0]==-0.25F,"model data owns an independent corner array");
            check(BallastGeometry.finiteHeights(new float[]{Float.NaN,0,1,Float.POSITIVE_INFINITY},0.0625F)[0]==0.0625F,
                    "invalid heights fall back without affecting valid geometry");
            System.out.println("Legacy rail property regressions: "+checks+" passed");
        } finally { loaded.clear();loaded.addAll(originalLoaded);RailRegistry.setDefinitions(originalRegistry); }
    }
}
