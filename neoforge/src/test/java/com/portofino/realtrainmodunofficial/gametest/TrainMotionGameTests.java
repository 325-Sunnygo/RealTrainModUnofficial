package com.portofino.realtrainmodunofficial.gametest;

import com.portofino.realtrainmodunofficial.item.TrainItem;
import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.entity.train.EntityBogie;
import jp.ngt.rtm.entity.train.EntityTrain;
import jp.ngt.rtm.entity.train.util.TrainState;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import jp.ngt.rtm.rail.TileEntityTurnTableCore;
import jp.ngt.rtm.rail.util.RailMap;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/** 列車の動きを本家の式と比べる */
@GameTestHolder("realtrainmodunofficial")
@PrefixGameTestTemplate(false)
public final class TrainMotionGameTests {
    private static EntityTrain drive(GameTestHelper helper, BlockPos at, int notch) {
        EntityTrain train = AppleExtendedGameTests.place(helper, at,
            List.of(new TrainItem.Car(AppleExtendedGameTests.train(helper), false))).get(0);
        train.setTrainStateData(TrainState.TrainStateType.State_Direction.id, TrainState.Direction_Front.data);
        train.setNotch(notch);
        return train;
    }

    /** 惰行。坂は sin × 0.0125、平地は減速 */
    private static void coast(GameTestHelper helper, int offset, int rise, float speed) {
        BlockPos start = AppleExtendedGameTests.rail(helper, offset, 0, rise, 200, 4, 0);
        EntityTrain train = drive(helper, start.offset(0, rise / 2, 100), 0);
        float[] last = {speed, Float.NaN};
        int[] ticks = {0};
        float yaw = train.getYRot();
        AppleExtendedGameTests.everyTick(helper, List.of(train), () -> {
                train.brakeCount = 0;
                train.setSpeed(speed);
                last[1] = train.getXRot();
                helper.assertTrue(rise == 0 ? last[1] == 0.0F : Math.abs(last[1]) > 1.0F, "pitch " + last[1]);
            }, () -> {
                float drag = train.getConfig().deccelerations[0];
                float expected = last[1] == 0.0F
                    ? last[0] + (last[0] > 0.0F ? drag : last[0] < 0.0F ? -drag : 0.0F)
                    : last[0] - NGTMath.sin(last[1]) * 0.0125F;
                helper.assertTrue(train.getSpeed() == expected,
                    "tick " + ticks[0] + ": speed " + train.getSpeed() + " expected " + expected + " pitch " + last[1]);
                helper.assertTrue(train.getYRot() == yaw, "turned to " + train.getYRot());
                last[0] = train.getSpeed();
                last[1] = train.getXRot();
                if (++ticks[0] == 60) {
                    helper.assertTrue(rise == 0 ? last[0] < speed : Math.abs(last[0]) > 0.01F, "final speed " + last[0]);
                    AppleExtendedGameTests.remove(List.of(train));
                    helper.succeed();
                }
            });
    }

    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void gravityOnSlope(GameTestHelper helper) {
        coast(helper, 6144, 8, 0.0F);
    }

    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void coastingOnFlat(GameTestHelper helper) {
        coast(helper, 7168, 0, 0.3F);
    }

    /** 台車は真下のレールを向き、車間は変わらない */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void bogiesFollowCurve(GameTestHelper helper) {
        BlockPos start = AppleExtendedGameTests.rail(helper, 8192, 120, 0, 120, 6, 0);
        double[] middle = TileEntityLargeRailBase.getRailMapFromCoordinates(
            helper.getLevel(), null, start.getX() + 0.5D, start.getY(), start.getZ() + 0.5D).getRailPos(100, 50);
        var car = new TrainItem.Car(AppleExtendedGameTests.train(helper), false);
        List<EntityTrain> trains = AppleExtendedGameTests.place(helper,
            BlockPos.containing(middle[1], start.getY(), middle[0]), List.of(car, car, car));
        helper.assertTrue(trains.size() == 3, "cars placed: " + trains.size());
        EntityTrain front = trains.get(0);
        int[] ticks = {0};
        float yaw = front.getYRot();
        AppleExtendedGameTests.everyTick(helper, trains, () -> {
                front.setTrainStateData(TrainState.TrainStateType.State_Direction.id, TrainState.Direction_Front.data);
                front.setNotch(1);
            }, () -> {
                front.setSpeed(0.8F);
                if (++ticks[0] > 10) {
                    for (EntityTrain train : trains) {
                        checkBogies(helper, train, ticks[0]);
                    }
                    for (int i = 1; i < 3; i++) {
                        double gap = trains.get(i).position().distanceTo(trains.get(i - 1).position());
                        helper.assertTrue(gap > 18.5D && gap < 20.5D, "gap " + gap);
                    }
                }
                if (ticks[0] == 60) {
                    helper.assertTrue(Math.abs(Mth.wrapDegrees(front.getYRot() - yaw)) > 10.0F, "did not turn");
                    AppleExtendedGameTests.remove(trains);
                    helper.succeed();
                }
            });
    }

    private static void checkBogies(GameTestHelper helper, EntityTrain train, int tick) {
        for (int i = 0; i < 2; i++) {
            EntityBogie bogie = train.getBogie(i);
            float[] pos = train.getConfig().getBogiePos()[i];
            Vec3 at = new Vec3(pos[0], pos[1], pos[2]).rotateAroundX(train.getXRot()).rotateAroundY(train.getYRot());
            double off = bogie.position().distanceTo(train.position().add(at.getX(), at.getY(), at.getZ()));
            helper.assertTrue(off < 1.0E-4D, "tick " + tick + ": bogie " + i + " is " + off + " away from the body");
            RailMap map = TileEntityLargeRailBase.getRailMapFromCoordinates(helper.getLevel(), bogie, bogie.getX(), bogie.getY(), bogie.getZ());
            int split = (int) (map.getLength() * 100);
            float rail = map.getRailRotation(split, map.getNearlestPoint(split, bogie.getX(), bogie.getZ()));
            float turn = Mth.wrapDegrees(bogie.getYRot() - EntityBogie.fixBogieYaw(bogie.getYRot(), rail));
            helper.assertTrue(Math.abs(turn) < 0.5F, "tick " + tick + ": bogie " + i + " is turned " + turn + " from the rail");
        }
    }

    /** 列車が一緒に回り 15 度ごとに止まる */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void turntableTurnsTrain(GameTestHelper helper) {
        BlockPos start = AppleExtendedGameTests.rail(helper, 9216, 0, 0, 24, 4, 1);
        BlockPos core = start.offset(0, 0, 12);
        EntityTrain train = AppleExtendedGameTests.place(helper, core,
            List.of(new TrainItem.Car(AppleExtendedGameTests.train(helper), false))).get(0);
        float yaw = train.getYRot();
        double x = train.getX() - core.getX() - 0.5D;
        double z = train.getZ() - core.getZ() - 0.5D;
        int[] ticks = {0};
        AppleExtendedGameTests.everyTick(helper, List.of(train), () -> helper.getLevel().setBlock(core.below(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3), () -> {
            if (++ticks[0] == 15) {
                helper.getLevel().setBlock(core.below(), Blocks.STONE.defaultBlockState(), 3);
            }
            if (ticks[0] != 60) {
                return;
            }
            float rotation = ((TileEntityTurnTableCore) helper.getLevel().getBlockEntity(core)).getRotation();
            helper.assertTrue(rotation == 15.0F, "table rotation " + rotation);
            helper.assertTrue(Math.abs(Mth.wrapDegrees(train.getYRot() - yaw) - rotation) < 1.0E-3F, "train turned " + (train.getYRot() - yaw));
            Vec3 at = new Vec3(x, 0.0D, z).rotateAroundY(rotation);
            double off = Math.hypot(train.getX() - core.getX() - 0.5D - at.getX(), train.getZ() - core.getZ() - 0.5D - at.getZ());
            helper.assertTrue(off < 1.0E-2D, "train moved off the table by " + off);
            checkBogies(helper, train, 80);
            AppleExtendedGameTests.remove(List.of(train));
            helper.succeed();
        });
    }

    /** 残った列車に非常ブレーキが掛かる */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void logoutStopsTrain(GameTestHelper helper) {
        BlockPos start = AppleExtendedGameTests.rail(helper, 10240, 200);
        EntityTrain train = drive(helper, start.offset(0, 0, 100), 0);
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.CREATIVE);
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(player.startRiding(train, true), "could not ride");
            EntityTrain.leaveOnLogout(player);
            helper.assertTrue(player.getVehicle() == null, "still riding");
            helper.assertTrue(train.getNotch() == train.getEmergencyBrakeNotch(), "notch " + train.getNotch());
            AppleExtendedGameTests.remove(List.of(train));
            helper.succeed();
        });
    }
}
