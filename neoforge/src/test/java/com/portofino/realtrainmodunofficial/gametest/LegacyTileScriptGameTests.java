package com.portofino.realtrainmodunofficial.gametest;

import jp.ngt.mccompat.PlayerCompat;
import jp.ngt.mccompat.WorldCompat;
import jp.ngt.ngtlib.io.ScriptUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import javax.script.Invocable;

/** 本家の jp.ngt.rtm.block・electric・entity・rail のクラスがスクリプトから同じに使えるか */
@GameTestHolder("realtrainmodunofficial")
@PrefixGameTestTemplate(false)
public final class LegacyTileScriptGameTests {
    private static final String SETUP = """
        importPackage(Packages.net.minecraft.item);
        importPackage(Packages.net.minecraft.nbt);
        importPackage(Packages.jp.ngt.rtm);
        T = Packages.jp.ngt.rtm.block.tileentity;
        E = Packages.jp.ngt.rtm.electric;
        N = Packages.jp.ngt.rtm.entity;
        R = Packages.jp.ngt.rtm.rail;
        TT = Packages.jp.ngt.rtm.block.tt;
        B = RTMBlock;
        function start(w, p, x, y, z) { world = w; player = p; X = x; Y = y; Z = z; npc = new N.npc.EntityNPC(w); npc.func_70107_b(x, y, z); }
        function put(n, block, meta, tile) {
          world.func_147465_d(X + n, Y, Z, block, meta, 3);
          world.func_147455_a(X + n, Y, Z, tile);
          return world.func_147438_o(X + n, Y, Z) === tile && tile.field_145851_c === X + n;
        }
        function probe(source) { var value = eval(source); return value === undefined ? '<undefined>' : String(value); }
        """;

    /** 式 => 期待する文字列。空なら例外と undefined でなければよい。大域変数は次の行でも使う */
    private static final String CASES = """
        put(0, B.light, 3, light = new T.TileEntityLight()) => true
        light instanceof T.TileEntityLight && light instanceof T.TileEntityMachineBase => true
        light instanceof T.TileEntityOrnament || light instanceof E.TileEntitySignal => false
        T.TileEntityLight.class === light.getClass() => true
        put(1, B.signal, 0, signal = new E.TileEntitySignal()) => true
        signal instanceof E.TileEntitySignal => true
        put(2, B.connector, 6, output = new E.TileEntityConnectorOut()) => true
        output instanceof E.TileEntityConnectorBase && output instanceof E.TileEntityElectricalWiring && !(output instanceof E.TileEntityConnectorIn) => true
        put(3, B.insulator, 0, insulator = new E.TileEntityInsulator()) => true
        put(4, B.effect, 0, effect = new T.TileEntityEffect()) => true
        put(5, B.mirror, 3, mirror = new T.TileEntityMirror()) => true
        put(6, B.paint, 0, new T.TileEntityPaint()) => true
        put(7, B.movingMachine, 0, machine = new T.TileEntityMovingMachine()) => true
        put(8, B.marker, 0, marker = new R.TileEntityMarker()) => true
        mirror.mirrors => null
        T.TileEntityEffect.nuclearDamage.func_76355_l() => inFire
        T.TileEntityPole.getFixedModelName(1) => LinePoleFrame01
        new (E['TileEntitySignalConverter$TileEntitySC_Increment'])() instanceof E['TileEntitySignalConverter$TileEntitySC_Increment'] => true
        new (E['TileEntitySignalConverter$TileEntitySC_Increment'])() instanceof E['TileEntitySignalConverter$TileEntitySC_Decrement'] => false
        importClass(Packages.jp.ngt.rtm.electric.TileEntitySignal); signal instanceof TileEntitySignal => true
        B.light.getLightValue(world, X, Y, Z) =>
        B.light.getPickBlock(null, world, X, Y, Z).func_77973_b() === RTMItem.installedObject => true
        B.linePole.isLadder(world, X, Y, Z, null) => true
        B.marker.removedByPlayer(world, player, X + 8, Y, Z, true); world.func_147437_c(X + 8, Y, Z) => true
        wire = new E.Connection(); tag = new NBTTagCompound(); tag.func_74768_a('x', 5); tag.func_74768_a('type', 1); wire.readFromNBT(tag); wire.x + ',' + wire.type => 5,WIRE
        a = new R.util.RailPosition(0, 64, 0, 0); b = new R.util.RailPosition(0, 64, 20, 4); R.util.RailPosition.readFromNBT(a.writeToNBT()).equals(a) => true
        new R.util.RailMapBasic(a, b).getLength() > 10 => true
        R['BlockMarker$MarkerType'].SWITCH.color => 255
        Packages.jp.ngt.rtm.block.decoration.DecorationStore.INSTANCE.getSaveFolder(world).isDirectory() => true
        new (TT['TimeTable$TTEntry'])(null, Java.to(['a', '1:30', '2:00', '3'], 'java.lang.String[]')).arrivalTime => 5400
        TT['TimeTable$TTSection'].get('<Entry>') => Entry
        car = new N.vehicle.EntityCar(world); car instanceof N.vehicle.EntityCar && car instanceof N.vehicle.EntityVehicleBase && !(car instanceof N.vehicle.EntityShip) => true
        npc instanceof N.vehicle.EntityVehicleBase => false
        N.vehicle.EntityVehicleBase.MAX_DOOR_MOVE + ',' + N.vehicle.EntityVehicleBase.MAX_PANTOGRAPH_MOVE => 60,40
        car.setAccelerationForward(0.5); car.getAccelerationForward() => 0.5
        car.getNGTO() => null
        train = new N.train.EntityFreightCar(world); train.cargoEntities.length => 5
        train instanceof N.vehicle.EntityVehicleBase && train instanceof N.train.EntityTrainBase => true
        train.getPickedResult(null).func_77973_b() === RTMItem.itemtrain => true
        bogie = new N.train.EntityBogie(world); bogie.setBogieId(1); bogie.setFront(true); bogie.setBogieId(0); bogie.isFront() + ',' + bogie.getBogieId() => true,0
        N.train.util['BogieController$MotionState'].FLY => FLY
        floor = new N.train.parts.EntityFloor(world, train, [1, 2, 3], 1); floor.getPartVec().getZ() => 3
        box = new N.train.parts.EntityContainer(world, new ItemStack(RTMItem.itemCargo, 1, 0), X, Y, Z); box.getCargoItem().func_77973_b() === RTMItem.itemCargo => true
        new N.train.parts.EntityArtillery(world, new ItemStack(RTMItem.itemCargo, 1, 1), X, Y, Z) instanceof N.train.parts.EntityCargoWithModel => true
        bullet = new N.EntityBullet(world, npc, 3.0, Packages.jp.ngt.rtm.item['ItemAmmunition$BulletType'].rifle_7_62mm); bullet.getBulletType() => rifle_7_62mm
        new N.EntityMMBoundingBox(world, machine, true).getShape() =>
        N.npc.Role.getRole('guard') === N.npc.Role.GUARD => true
        new N.npc.InventoryNPC(npc).mainInventory.length => 27
        npc.getPickedResult(null).func_77973_b() === RTMItem.itemMotorman => true
        tag = new NBTTagCompound(); new N.train.util.FormationData('rtm').writeToNBT(tag); tag.func_74764_b('Formations') => true
        ids = new java.util.ArrayList(); ids.add('a'); tracker = new N.EntryTracker(); tracker.update(ids).size() + ',' + tracker.update(ids).size() => 1,0
        N.EntityTransponderKt.isTrainFacingTransponderDirection(0, 180, 0) + ',' + N.EntityTransponderKt.isTrainFacingTransponderDirection(0, 180, 1) => true,false
        """;

    private LegacyTileScriptGameTests() {
    }

    @GameTest(template = "signal_attachment_empty")
    public static void originalClassesWork(GameTestHelper helper) throws Exception {
        BlockPos pos = helper.absolutePos(BlockPos.ZERO).offset(2048, 20, 4096);
        helper.getLevel().setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, true);
        helper.getLevel().setChunkForced((pos.getX() >> 4) + 1, pos.getZ() >> 4, true);
        Invocable script = (Invocable) ScriptUtil.doScript(SETUP, "tiles.js");
        script.invokeFunction("start", WorldCompat.of(helper.getLevel()),
            PlayerCompat.of(FakePlayerFactory.getMinecraft(helper.getLevel())), pos.getX(), pos.getY(), pos.getZ());
        StringBuilder wrong = new StringBuilder();
        for (String line : CASES.split("\n")) {
            int split = line.lastIndexOf(" =>");
            String source = line.substring(0, split), expected = line.substring(split + 3).trim(), actual;
            try {
                actual = String.valueOf(script.invokeFunction("probe", source));
            } catch (Exception | LinkageError e) {
                actual = "!" + e;
            }
            if (expected.isEmpty() ? actual.startsWith("!") || actual.equals("<undefined>") : !expected.equals(actual)) {
                wrong.append('\n').append(source).append(" => ").append(actual).append(" (expected ").append(expected).append(')');
            }
        }
        helper.assertTrue(wrong.isEmpty(), "scripts see different values:" + wrong);
        helper.succeed();
    }
}
