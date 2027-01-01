package com.portofino.realtrainmodunofficial.gametest;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks;
import jp.ngt.mccompat.PlayerCompat;
import jp.ngt.mccompat.WorldCompat;
import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.rtm.entity.fluid.EntityFluid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/** NGTLib・KaizPatchX・RTM 直下のクラスが本家の書き方で使えるか */
@GameTestHolder("realtrainmodunofficial")
@PrefixGameTestTemplate(false)
public final class LegacyLibScriptGameTests {
    private static final String TEMPLATE = "signal_attachment_empty";

    private static final String IMPORTS = """
        importPackage(Packages.jp.ngt.ngtlib.command);
        importPackage(Packages.jp.ngt.ngtlib.item.craft);
        importPackage(Packages.jp.ngt.rtm);
        importPackage(Packages.jp.ngt.rtm.command);
        importPackage(Packages.jp.ngt.rtm.gui);
        importPackage(Packages.jp.ngt.rtm.item);
        importPackage(Packages.jp.ngt.rtm.modelpack);
        importPackage(Packages.jp.ngt.rtm.msims);
        importPackage(Packages.jp.ngt.rtm.network);
        importPackage(Packages.jp.ngt.rtm.rail.util);
        importPackage(Packages.jp.ngt.rtm.render);
        importPackage(Packages.jp.ngt.rtm.util);
        importPackage(Packages.jp.ngt.rtm.world);
        importPackage(Packages.jp.ngt.rtm.world.station);
        importPackage(Packages.jp.kaiz.kaizpatch);
        importPackage(Packages.jp.kaiz.kaizpatch.fixrtm.util);
        importPackage(Packages.net.minecraft.init);
        importPackage(Packages.net.minecraft.item);
        """;

    private LegacyLibScriptGameTests() {
    }

    /** body を関数にして動かし、返り値の文字列を見る */
    private static void run(GameTestHelper helper, String expected, String body, Object... args) {
        var engine = ScriptUtil.doScript(IMPORTS + "function test(world, a, b, c) {" + body + "}");
        Object[] all = new Object[4];
        all[0] = WorldCompat.of(helper.getLevel());
        System.arraycopy(args, 0, all, 1, args.length);
        String actual = String.valueOf(ScriptUtil.doScriptFunction(engine, "test", all));
        helper.assertTrue(expected.equals(actual), expected + " -> " + actual);
    }

    /** Kotlin から移した計算 */
    @GameTest(template = TEMPLATE)
    public static void kaizPatchUtils(GameTestHelper helper) {
        run(helper, "4,6,11,5,true,true", """
            var v = new Vec2d(1, 2).plus(new Vec2d(3, 4));
            var cross = GeometrixKt.crossStraightLineAndLineSegments(new Vec2d(0, 0), new Vec2d(1, 0), new Vec2d(0, 1), new Vec2d(2, 1));
            return [v.x, v.component2(), new Vec2d(1, 2).dot(new Vec2d(3, 4)), new Vec2d(0, 0).distanceTo(new Vec2d(3, 4)),
                v.equals(new Vec2d(4, 6)), cross].join(',');
            """);
        run(helper, "a9993e364706816aba3e25717850c26c9cd0d89d,16,true,1", """
            var pool = ArrayPool.Companion.getBytePool();
            var held = pool.request(10);
            var size = held.getArray().length, other = pool.request(10) !== held;
            held.close();
            return [DigestUtils.INSTANCE.sha1Hex('abc'), size, other, KaizPatchX.MAJOR_VERSION].join(',');
            """);
        helper.succeed();
    }

    /** レールの点の計算 */
    @GameTest(template = TEMPLATE)
    public static void railGeometry(GameTestHelper helper) {
        run(helper, "10,true,true,true", """
            var map = new RailMapBasic(new RailPosition(0, 64, 0, 0), new RailPosition(0, 64, 15, 4));
            var split = RailRenderSampling.railRenderSplit(map.getLength());
            var geometry = RailRenderGeometryFactory.createRailRenderGeometry(map, 0, 0, 1, 0);
            return [RailRenderSampling.railRenderSplit(5.3), split > 0, geometry.getPositions().length == split + 1,
                RailRenderGeometryFactory.isRailRenderGeometryValid(geometry, 1)].join(',');
            """);
        helper.succeed();
    }

    /** 足したレシピが本当のレシピになる */
    @GameTest(template = TEMPLATE)
    public static void recipes(GameTestHelper helper) {
        run(helper, "2,2,4,25,true,true", """
            var output = new ItemStack(Blocks.field_150357_h, 4);
            var recipe = RecipeManager.addRecipe(output, 'AB', 'B ', 'A', Blocks.field_150348_b, 'B', Items.field_151042_j);
            var items = RecipeManager.INSTANCE.getRecipeItems(recipe);
            return [recipe.recipeWidth, recipe.recipeHeight, recipe.func_77571_b().field_77994_a, items.length,
                items[5].func_77973_b() === Items.field_151042_j, RecipeManager.INSTANCE.getRecipe(output) === recipe].join(',');
            """);
        helper.assertTrue(helper.getLevel().getRecipeManager().getRecipes().stream()
            .anyMatch(holder -> holder.value().getResultItem(helper.getLevel().registryAccess()).is(Blocks.BEDROCK.asItem())), "recipe");
        helper.succeed();
    }

    /** 穴のある四角: 三角形の面積の和 */
    @GameTest(template = TEMPLATE)
    public static void polygonsAreSplit(GameTestHelper helper) {
        var tess = new jp.ngt.mccompat.lwjgl.GluTess();
        List<double[]> out = new java.util.ArrayList<>();
        tess.gluTessCallback(100101, new jp.ngt.mccompat.lwjgl.GluTess.Callback() {
            @Override
            public void vertex(Object data) {
                out.add((double[]) data);
            }
        });
        tess.gluTessBeginPolygon(null);
        for (double[][] contour : new double[][][]{{{0, 0, 0}, {4, 0, 0}, {4, 0, 4}, {0, 0, 4}}, {{1, 0, 1}, {3, 0, 1}, {3, 0, 3}, {1, 0, 3}}}) {
            tess.gluTessBeginContour();
            for (double[] at : contour) {
                tess.gluTessVertex(at, 0, at);
            }
            tess.gluTessEndContour();
        }
        tess.gluTessEndPolygon();
        double area = 0.0D;
        for (int i = 0; i < out.size(); i += 3) {
            double[] a = out.get(i), b = out.get(i + 1), c = out.get(i + 2);
            area += Math.abs((b[0] - a[0]) * (c[2] - a[2]) - (b[2] - a[2]) * (c[0] - a[0])) / 2.0D;
        }
        helper.assertTrue(area == 12.0D, "area: " + area);
        helper.succeed();
    }

    /** AppleExtended: 点 1 つとスクリプトの線形で敷く */
    @GameTest(template = TEMPLATE)
    public static void scriptedLineIsLaid(GameTestHelper helper) {
        var resolver = jp.ngt.rtm.rail.util.RailMapCustom.scriptResolver;
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        jp.ngt.rtm.rail.util.RailMapCustom.scriptResolver = name -> """
            function getLength() { return 8.0; }
            function getNearlestPoint(split, x, z) { return Math.max(0, Math.min(split, Math.round((z - %1$d) / 8 * split))); }
            function getPos(split, index) { return Java.to([%1$d + 8 * index / split, %2$d + 0.5], 'double[]'); }
            function getHeight(split, index) { return %3$d + 0.0625; }
            function getYaw(split, index) { return 0; }
            function getPitch(split, index) { return 0; }
            function getRoll(split, index) { return 0; }
            """.formatted(pos.getZ(), pos.getX(), pos.getY());
        try {
            var start = new jp.ngt.rtm.rail.util.RailPosition(pos.getX(), pos.getY(), pos.getZ(), 4, 0);
            start.scriptName = "scripts/LineTest.js";
            start.scriptArgs = "";
            helper.assertTrue(jp.ngt.rtm.rail.BlockMarker.createRail(helper.getLevel(), pos.getX(), pos.getY(), pos.getZ(), List.of(start),
                jp.ngt.rtm.item.ItemRail.getDefaultProperty(), true, true), "not laid");
            var core = (jp.ngt.rtm.rail.TileEntityLargeRailCore) helper.getLevel().getBlockEntity(pos);
            helper.assertTrue(core.getRailMap(null) instanceof jp.ngt.rtm.rail.util.RailMapCustom map && map.getLength() == 8.0D, "line: " + core.getRailMap(null));
            helper.assertTrue(helper.getLevel().getBlockEntity(pos.south(5)) instanceof jp.ngt.rtm.rail.TileEntityLargeRailBase, "no base block");
            helper.getLevel().destroyBlock(pos, false);
        } finally {
            jp.ngt.rtm.rail.util.RailMapCustom.scriptResolver = resolver;
        }
        helper.succeed();
    }

    /** 駅の範囲。置いた時に登録される */
    @GameTest(template = TEMPLATE)
    public static void stations(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        helper.getLevel().setBlockAndUpdate(pos, RealTrainModUnofficialBlocks.STATION_CORE.get().defaultBlockState());
        run(helper, "true,false,true,true", """
            StationManager.INSTANCE.loadData(world);
            var list = StationManager.INSTANCE.stationCollection;
            var out = [list.getStation(a, b, c) != null, list.add(a, b, c), list.getStation(a + 7, b + 2, c + 7) != null];
            list.remove(a, b, c);
            out.push(list.getStation(a, b, c) == null);
            return out.join(',');
            """, pos.getX(), pos.getY(), pos.getZ());
        helper.getLevel().removeBlock(pos, false);
        helper.succeed();
    }

    /** コマンドと画面の入口 */
    @GameTest(template = TEMPLATE)
    public static void commandsAndMenus(GameTestHelper helper) {
        var player = PlayerCompat.of(FakePlayerFactory.getMinecraft(helper.getLevel()));
        var pig = helper.spawn(EntityType.PIG, 1, 2, 1);
        run(helper, "mctrl,true,true", """
            return [new CommandMCtrl().func_71517_b(), ModelCtrl.getCommand('addYaw') === ModelCtrl.V_ADD_YAW,
                ModelCtrl.getCommand('no such command') === ModelCtrl.NO_FUNC].join(',');
            """);
        run(helper, "true,true,true", """
            var gui = RTMGuiHandler.INSTANCE;
            return [gui.getServerGuiElement(RTMCore.guiIdRailItemSettings, a, world, 0, 0, 0) != null,
                gui.getServerGuiElement(RTMCore.guiIdNPC, a, world, b.func_145782_y(), 0, 0) == null,
                gui.getServerGuiElement(RTMCore.guiIdTrainWorkBench, a, world, 0, -60, 0) == null].join(',');
            """, player, pig);
        run(helper, "3,true", """
            var buffer = Packages.io.netty.buffer.Unpooled.buffer(), moved = new PacketVehicleMovement();
            new PacketVehicleMovement(b).toBytes(buffer);
            moved.fromBytes(buffer);
            buffer.release();
            return [new PacketSyncItem(a, new ItemStack(Items.field_151055_y), 3).slotNumber,
                moved.getEntityId() == b.func_145782_y()].join(',');
            """, player, pig);
        pig.discard();
        helper.succeed();
    }

    /** モデルの一覧とアイテムの種類 */
    @GameTest(template = TEMPLATE)
    public static void modelsAndEnums(GameTestHelper helper) {
        run(helper, "true,true", """
            return [ModelPackManager.INSTANCE.getModelList('ModelRail').size() > 0,
                ModelPackManager.INSTANCE.getModelSet('ModelRail', '1067mm_Wood') != null].join(',');
            """);
        run(helper, "6,true,Ordinary,Route,9,true", """
            var chunks = new java.util.HashSet();
            RTMChunkManager.INSTANCE.getChunksAround(chunks, 0, 0, 1);
            return [ItemInstalledObject.IstlObjType.RAILLOAD_SIGN.getId(),
                ItemInstalledObject.IstlObjType.getType(23) === ItemInstalledObject.IstlObjType.SPEAKER,
                TicketType.Ordinary, DataFormat.Route, chunks.size(), RTMFluid.slag === RTMBlock.slag].join(',');
            """);
        helper.succeed();
    }

    /** バケツから流す */
    @GameTest(template = TEMPLATE)
    public static void liquidBucket(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        helper.getLevel().setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        run(helper, "true", """
            var type = ItemBucketLiquid.FLUID_LIST[1];
            var left = ItemBucketLiquid.useBucket(world, a, b, type, 2, ItemBucketLiquid.getItem(type, 2, 1500), false);
            return left.func_77973_b() === Items.field_151133_ar;
            """, PlayerCompat.of(FakePlayerFactory.getMinecraft(helper.getLevel())), hit);
        var fluids = helper.getLevel().getEntitiesOfClass(EntityFluid.class, new AABB(pos.above()).inflate(0.5D));
        helper.assertTrue(fluids.size() == 2, "fluid " + fluids.size());
        fluids.forEach(EntityFluid::discard);
        helper.getLevel().removeBlock(pos, false);
        helper.succeed();
    }
}
