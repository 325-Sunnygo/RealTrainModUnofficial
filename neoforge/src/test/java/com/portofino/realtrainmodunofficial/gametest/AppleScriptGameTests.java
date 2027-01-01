package com.portofino.realtrainmodunofficial.gametest;

import jp.ngt.mccompat.WorldCompat;
import jp.ngt.mccompat.forge.Side;
import jp.ngt.ngtlib.event.TickProcessQueue;
import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.rtm.RTMResource;
import jp.ngt.rtm.modelpack.state.ResourceStateRail;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import javax.script.ScriptEngine;

/** 1.12.2 だけにあるクラスをスクリプトから使う */
@GameTestHolder("realtrainmodunofficial")
@PrefixGameTestTemplate(false)
public final class AppleScriptGameTests {
    private static final String IMPORTS = "importPackage(Packages.jp.ngt.ngtlib.math);importPackage(Packages.jp.ngt.ngtlib.util);"
        + "importPackage(Packages.jp.ngt.ngtlib.io);importPackage(Packages.jp.ngt.ngtlib.event);importPackage(Packages.jp.ngt.rtm);"
        + "importPackage(Packages.jp.ngt.rtm.modelpack.state);importPackage(Packages.jp.ngt.rtm.entity.util);importPackage(Packages.net.minecraft.nbt);"
        + "importPackage(Packages.jp.apple.appleextended.highlight);importPackage(Packages.net.minecraft.init);";

    private static void run(GameTestHelper helper, String expected, String body, Object... args) {
        ScriptEngine engine = ScriptUtil.doScript(IMPORTS + "function test(w,x,y,z){" + body + "}");
        Object actual = ScriptUtil.doScriptFunction(engine, "test", args);
        helper.assertTrue(expected.equals(String.valueOf(actual)), body + " -> " + actual + " (expected " + expected + ")");
    }

    @GameTest(template = "signal_attachment_empty")
    public static void appleMathAndData(GameTestHelper helper) {
        run(helper, "-5,10,125", "var c=new Complex(3,4),d=c.multiply(new Complex(1,2));return [c.multiply(c).add(new Complex(2,-24)).absSq()==25?-5:0,"
            + "c.add(new Complex(0,-3)).absSq(),d.absSq()].join(',');");
        run(helper, "true,true,true", "var m=Mat3.IDENTITY.rotateAroundY(90),a=m.getX(),b=m.getY(),c=m.getZ();"
            + "return [Math.abs(a.getX()*c.getX()+a.getZ()*c.getZ())<1e-4,Math.abs(a.getX())<1e-4,Math.abs(b.getY()-1)<1e-4].join(',');");
        run(helper, "7,abc", "var n=new NBTTagCompound();n.func_74768_a('I',7);n.func_74778_a('S','abc');var r=NBTUtil.decompress(NBTUtil.compress(n));"
            + "return [r.func_74762_e('I'),r.func_74779_i('S')].join(',');");
        run(helper, "minecraft:textures/Train_A.png,rtm,true", "var a=new ResourceLocationCustom('textures/Train_A.png'),b=new ResourceLocationCustom('rtm','Tex/B.png');"
            + "return [a,b.func_110624_b(),a.compareTo(b)<0].join(',');");
        helper.succeed();
    }

    @GameTest(template = "signal_attachment_empty")
    public static void appleResourceStates(GameTestHelper helper) {
        run(helper, "true,ModelRail,true,0.5,false", "var s=new ResourceStateRail(RTMResource.RAIL,null);s.setResourceName('1067mm_Wood');s.setBlock(Blocks.field_150348_b,0);"
            + "s.setHeight(0.5);s.autoSplit=false;var r=new ResourceStateRail(RTMResource.RAIL,null);r.readFromNBT(s.writeToNBT());"
            + "return [r.getResourceName()=='1067mm_Wood',RTMResource.RAIL,r.block==Blocks.field_150348_b,r.blockHeight,r.autoSplit].join(',');");

        ResourceStateRail state = new ResourceStateRail(RTMResource.RAIL, null);
        state.setResourceName("1067mm_Wood");
        state.setBlock(Blocks.STONE, 0);
        state.setHeight(0.25F);
        ResourceStateRail copy = ResourceStateRail.of(state.toProperty());
        helper.assertTrue(copy.getResourceName().equals("1067mm_Wood") && copy.block == Blocks.STONE && copy.blockHeight == 0.25F && copy.autoSplit,
            "rail state was changed: " + copy.writeToNBT(true));
        helper.succeed();
    }

    /** true を返すまで続く */
    @GameTest(template = "signal_attachment_empty")
    public static void appleTickProcess(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        run(helper, "ok", "var n=0;TickProcessQueue.getInstance(Packages.net.minecraftforge.fml.relauncher.Side.SERVER).add(new TickProcessEntry({process:function(world){"
            + "n++;if(n<3)return false;w.func_147465_d(x,y,z,Blocks.field_150340_R,0,3);return true;}}));return 'ok';",
            new WorldCompat(helper.getLevel()), pos.getX(), pos.getY(), pos.getZ());
        helper.assertTrue(!helper.getLevel().getBlockState(pos).is(Blocks.GOLD_BLOCK), "entry ran at once");
        helper.succeedWhen(() -> {
            helper.assertTrue(helper.getLevel().getBlockState(pos).is(Blocks.GOLD_BLOCK), "entry did not finish");
            helper.assertTrue(TickProcessQueue.getInstance(Side.SERVER).isEmpty(), "entry was not removed");
        });
    }

    @GameTest(template = "signal_attachment_empty")
    public static void appleLibApi(GameTestHelper helper) {
        run(helper, "1,0.5,3,true", "var e=HighlightEntry.builder().item(function(s){return true;}).block(function(b){return b==Blocks.field_150348_b;})"
            + ".color(1,0.5,0).alpha(0.25).lineWidth(3).build();return [e.r,e.g,e.lineWidth,e.blockPredicate.test(Blocks.field_150348_b)].join(',');");
        run(helper, "appleextended,true", "var L=Packages.jp.apple.appleextended.AppleLib;return [L.MODID,L.RegistryEvents.BLOCK_TRAIN_MODEL!=null].join(',');");
        for (String name : new String[]{"jp.ngt.rtm.modelpack.IResourceSelector", "jp.ngt.rtm.block.tt.TimeTable$TTEntry", "jp.ngt.rtm.block.tt.TimeTableManager",
            "jp.ngt.rtm.item.ItemTrain$TrainSet", "jp.apple.appleextended.rail.util.RailSection", "jp.apple.appleextended.artpe.item.ItemArtpeTrain",
            "jp.apple.appleextended.tileentity.TileEntityTrainModel", "jp.ngt.rtm.entity.vehicle.VehicleController", "jp.ngt.rtm.modelpack.ResourceType"}) {
            run(helper, "function", "var p=Packages;w.split('.').forEach(function(n){p=p[n];});return typeof p;", name);
        }
        helper.succeed();
    }
}
