package com.portofino.realtrainmodunofficial.gametest;

import com.google.gson.Gson;
import com.portofino.realtrainmodunofficial.item.TrainItem;
import com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import jp.apple.appleextended.AppleExtended;
import jp.apple.appleextended.SounderBlockEntity;
import jp.ngt.rtm.entity.EntityTransponder;
import jp.ngt.rtm.entity.train.EntityTrain;
import jp.ngt.rtm.entity.train.util.Formation;
import jp.ngt.rtm.modelpack.ModelPackManager;
import jp.ngt.rtm.modelpack.cfg.ModelConfig;
import jp.ngt.rtm.modelpack.cfg.TrainConfigAdapter;
import jp.ngt.rtm.rail.BlockMarker;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import jp.ngt.rtm.rail.util.RailPosition;
import jp.ngt.rtm.rail.util.RailProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

@GameTestHolder("realtrainmodunofficial")
@PrefixGameTestTemplate(false)
public final class AppleExtendedGameTests {
    private static final int Y = 90;

    private static BlockPos rail(GameTestHelper helper, int offset, int length) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        int x = origin.getX() + offset;
        int z = origin.getZ() + offset;
        for (int cx = x - 8 >> 4; cx <= x + 8 >> 4; cx++) {
            for (int cz = z - 8 >> 4; cz <= z + length + 8 >> 4; cz++) {
                level.setChunkForced(cx, cz, true);
                level.getChunk(cx, cz);
            }
        }
        BlockMarker.createRail(level, x, Y, z, List.of(new RailPosition(x, Y, z, (byte) 0), new RailPosition(x, Y, z + length, (byte) 4)),
            new RailProperty("1067mm_Wood", Blocks.GRAVEL, 0, 0.0625F, false), true, true);
        return new BlockPos(x, Y, z);
    }

    private static VehicleDefinition train(GameTestHelper helper) {
        VehicleDefinition existing = VehicleRegistry.getById("GameTestTrain");
        if (existing != null) {
            return existing;
        }
        ModelPackManager manager = ModelPackManager.INSTANCE;
        String name = manager.registerModelset("ModelTrain", """
            {"trainName": "GameTestTrain", "trainType": "EC", "trainDistance": 10.0,
             "trainModel2": {"modelFile": "x.mqo", "textures": [["default", "x.png", ""]]},
             "bogieModel2": {"modelFile": "x.mqo", "textures": [["default", "x.png", ""]]},
             "bogiePos": [[0.0, 0.0, 6.5], [0.0, 0.0, -6.5]], "playerPos": [[0.0, 0.0, 8.0], [0.0, 0.0, -8.0]],
             "maxSpeed": [0.36, 0.72, 1.08, 1.44, 1.8]}""", "gametest");
        VehicleDefinition definition = new Gson().fromJson("""
            {"id": "GameTestTrain", "displayName": "GameTestTrain", "modelScale": 1,
             "modelOffset": {"x": 0, "y": 0, "z": 0}, "vehicleType": "EC"}""", VehicleDefinition.class);
        definition.setModelConfig((ModelConfig) manager.getModelSet("ModelTrain", name).getConfig());
        List<VehicleDefinition> definitions = new ArrayList<>(VehicleRegistry.getAll());
        definitions.add(definition);
        VehicleRegistry.setDefinitions(definitions);
        return definition;
    }

    private static List<EntityTrain> place(GameTestHelper helper, BlockPos at, List<TrainItem.Car> cars) {
        ServerLevel level = helper.getLevel();
        List<EntityTrain> trains = new ArrayList<>();
        TrainItem.placeFormation(level, helper.makeMockPlayer(GameType.CREATIVE),
            TileEntityLargeRailBase.getRailMapFromCoordinates(level, null, at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D),
            at, cars, trains::add);
        return trains;
    }

    private static void remove(List<EntityTrain> trains) {
        for (EntityTrain train : trains) {
            for (int i = 0; i < 2; i++) {
                if (train.getBogie(i) != null) {
                    train.getBogie(i).discard();
                }
            }
            train.discard();
        }
    }

    /** 向きの混ざった 4 両が 1 編成になり、レールの上で等間隔に並ぶ。 */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 400)
    public static void formationWithReversedCars(GameTestHelper helper) {
        BlockPos start = rail(helper, 3072, 200);
        VehicleDefinition car = train(helper);
        boolean[] reversed = {false, true, true, false};
        List<TrainItem.Car> cars = new ArrayList<>();
        for (boolean value : reversed) {
            cars.add(new TrainItem.Car(car, value));
        }
        List<EntityTrain> trains = place(helper, start.offset(0, 0, 100), cars);
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(trains.size() == 4, "cars placed: " + trains.size());
            Formation formation = trains.get(0).getFormation();
            float gap = 2.0F * TrainConfigAdapter.get(car.getId()).trainDistance;
            for (int i = 0; i < trains.size(); i++) {
                EntityTrain train = trains.get(i);
                helper.assertTrue(train.getFormation() == formation && formation.size() == 4, "car " + i + " not in the formation");
                float turn = Math.abs(Mth.wrapDegrees(train.getYRot() - trains.get(0).getYRot()));
                helper.assertTrue(Math.abs(turn - (reversed[i] ? 180.0F : 0.0F)) < 2.0F, "car " + i + " turned by " + turn);
                if (i > 0) {
                    double distance = train.position().distanceTo(trains.get(i - 1).position());
                    helper.assertTrue(Math.abs(distance - gap) < 0.5D, "gap " + i + ": " + distance + " expected " + gap);
                }
            }
            remove(trains);
            helper.succeed();
        });
    }

    /** サウンダーで音が付き、サウンドリムーバーで消える。地上子は通過した列車の信号を変える。 */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 400)
    public static void tracksideDevices(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos start = rail(helper, 5120, 100);
        BlockPos center = start.offset(0, 0, 50);
        List<EntityTrain> trains = place(helper, center, List.of(new TrainItem.Car(train(helper), false)));
        EntityTrain train = trains.get(0);
        EntityTransponder transponder = new EntityTransponder(RealTrainModUnofficialEntities.TRANSPONDER.get(), level);
        transponder.moveTo(train.getX(), Y + 0.0625D, train.getZ(), 0.0F, 0.0F);
        level.addFreshEntity(transponder);
        BlockPos device = center.offset(3, 1, 0);
        level.setBlock(device, AppleExtended.SOUNDER.get().defaultBlockState(), 3);
        ((SounderBlockEntity) level.getBlockEntity(device)).configure("rtm:test", "", true, false);
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(train.getPersistentData().getString("arse_sound").equals("rtm:test"), "sound was not attached");
            helper.assertTrue(train.getSignal() == 1, "transponder signal: " + train.getSignal() + " model " + transponder.getModelId() + " script " + transponder.getModelSet().serverSE
                + " data " + transponder.getResourceState().getDataMap().getArg() + " box " + transponder.getBoundingBox() + " train " + train.getBoundingBox());
            level.setBlock(device, AppleExtended.SOUND_REMOVER.get().defaultBlockState(), 3);
        });
        helper.runAfterDelay(100, () -> {
            helper.assertTrue(train.getPersistentData().getString("arse_sound").equals("none"), "sound was not removed");
            transponder.discard();
            remove(trains);
            helper.succeed();
        });
    }
}
