package com.portofino.realtrainmodunofficial.gametest;

import com.portofino.realtrainmodunofficial.item.TrainItem;
import com.portofino.realtrainmodunofficial.registry.RtmDamageTypes;
import jp.ngt.rtm.entity.ClientMotionBuffer;
import jp.ngt.rtm.entity.MotionClock;
import jp.ngt.rtm.entity.RTMEntities;
import jp.ngt.rtm.entity.train.EntityBogie;
import jp.ngt.rtm.entity.train.EntityTrain;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.util.TrainState;
import jp.ngt.rtm.rail.BlockMarker;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import jp.ngt.rtm.rail.util.RailPosition;
import jp.ngt.rtm.rail.util.RailProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;

/** 連結と車間。どこで読み込みが切れても重ならない */
@GameTestHolder("realtrainmodunofficial")
@PrefixGameTestTemplate(false)
public final class FormationGameTests {
    private static final int LENGTH = 800;
    /** GameTestTrain 同士の車体と台車の間隔 */
    private static final double GAP = 20.0D;
    private static final double BOGIE_GAP = 7.0D;
    /** プレイヤーの代わり */
    private static final TicketType<ChunkPos> VIEWER = TicketType.create("rtmu_test_viewer", Comparator.comparingLong(ChunkPos::toLong), 5);

    /** 1 tick に 1 回、true になるまで今の段を繰り返す */
    private static void run(GameTestHelper helper, BooleanSupplier... steps) {
        int[] step = {0};
        long[] last = {0L};
        helper.onEachTick(() -> {
            long now = helper.getLevel().getGameTime();
            if (step[0] < steps.length && now != last[0]) {
                last[0] = now;
                if (steps[step[0]].getAsBoolean() && ++step[0] == steps.length) {
                    helper.succeed();
                }
            }
        });
    }

    private static BooleanSupplier once(Runnable action) {
        return during(1, action);
    }

    private static BooleanSupplier during(int ticks, Runnable action) {
        int[] count = {0};
        return () -> {
            action.run();
            return ++count[0] == ticks;
        };
    }

    /** 走らせながら毎 tick 確かめる。試験は実時間より速く、チャンクを待って止まることがあるので距離で数える */
    private static BooleanSupplier travel(List<? extends EntityTrainBase> trains, int cab, float speed, double distance, Runnable check) {
        double[] from = {Double.NaN};
        return () -> {
            EntityTrainBase train = trains.get(cab);
            if (Double.isNaN(from[0])) {
                from[0] = train.getZ();
            }
            train.setSpeed(speed);
            check.run();
            return Math.abs(train.getZ() - from[0]) >= distance;
        };
    }

    private static List<EntityTrain> place(GameTestHelper helper, BlockPos at, boolean... reversed) {
        List<TrainItem.Car> cars = new ArrayList<>();
        for (boolean value : reversed) {
            cars.add(new TrainItem.Car(AppleExtendedGameTests.train(helper), value));
        }
        List<EntityTrain> trains = AppleExtendedGameTests.place(helper, at, cars);
        helper.assertTrue(trains.size() == reversed.length, "cars placed: " + trains.size());
        return trains;
    }

    private static void force(ServerLevel level, BlockPos start, int fromZ, int toZ, boolean forced) {
        for (int cx = start.getX() - 8 >> 4; cx <= start.getX() + 8 >> 4; cx++) {
            for (int cz = start.getZ() + fromZ >> 4; cz <= start.getZ() + toZ >> 4; cz++) {
                level.setChunkForced(cx, cz, forced);
            }
        }
    }

    private static boolean ticking(List<? extends EntityTrainBase> trains) {
        return trains.stream().allMatch(train -> ((ServerLevel) train.level()).isPositionEntityTicking(train.blockPosition()));
    }

    /** 読み込まれている車両。無い所は null */
    private static List<EntityTrainBase> loaded(ServerLevel level, List<UUID> ids) {
        List<EntityTrainBase> trains = new ArrayList<>();
        for (UUID id : ids) {
            trains.add(level.getEntity(id) instanceof EntityTrainBase train ? train : null);
        }
        return trains;
    }

    private static boolean unloaded(ServerLevel level, List<UUID> ids) {
        return ids.stream().allMatch(id -> level.getEntity(id) == null);
    }

    private static List<UUID> ids(List<? extends EntityTrainBase> trains) {
        return trains.stream().map(Entity::getUUID).toList();
    }

    private static void drive(EntityTrainBase train, int cab, TrainState direction) {
        train.getEntityData().set(EntityTrainBase.DATA_CAB_DIR, (byte) cab);
        train.setTrainStateData(TrainState.TrainStateType.State_Direction.id, direction.data);
        train.setNotch(5);
    }

    private static void checkGaps(GameTestHelper helper, List<? extends EntityTrainBase> trains) {
        checkBogieGaps(helper, trains);
        for (int i = 1; i < trains.size(); i++) {
            double gap = trains.get(i - 1).position().distanceTo(trains.get(i).position());
            helper.assertTrue(Math.abs(gap - GAP) < 0.01D, "car " + i + " of " + trains.size() + " at " + trains.get(i).position() + ": gap " + gap);
        }
    }

    /** 隣り合う台車の間隔は曲線でも変わらない */
    private static void checkBogieGaps(GameTestHelper helper, List<? extends EntityTrainBase> trains) {
        for (int i = 0; i < trains.size(); i++) {
            EntityTrainBase train = trains.get(i);
            String name = "car " + i + " of " + trains.size() + " at " + train.position() + ": ";
            for (int k = 0; k < 2; k++) {
                helper.assertTrue(train.getBogie(k).getTrain() == train && !train.getBogie(k).isRemoved(), name + "bogie " + k + " is gone");
            }
            if (i > 0) {
                double near = Double.MAX_VALUE;
                for (int k = 0; k < 4; k++) {
                    double[] a = trains.get(i - 1).getBogie(k & 1).getPosBuf();
                    double[] b = train.getBogie(k >> 1).getPosBuf();
                    near = Math.min(near, Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2])));
                }
                helper.assertTrue(Math.abs(near - BOGIE_GAP) < 0.005D, name + "bogie gap " + near);
            }
        }
    }

    /** 読み込まれているレールのコア。見るだけで、チャンクは読み込まない */
    private static TileEntityLargeRailCore core(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        return chunk != null && chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK) instanceof TileEntityLargeRailCore core ? core : null;
    }

    private static CompoundTag save(EntityTrainBase train) {
        CompoundTag tag = new CompoundTag();
        train.saveWithoutId(tag);
        return tag;
    }

    private static EntityTrain load(ServerLevel level, CompoundTag tag) {
        EntityTrain train = new EntityTrain(RTMEntities.TRAIN.get(), level);
        train.load(tag);
        level.addFreshEntity(train);
        return train;
    }

    /** 先頭の周りしか動いていない 10 両を、開き直して往復させる。レールの始点は数百 m 後ろにある */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 20000)
    public static void longTrainStaysCoupled(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos start = AppleExtendedGameTests.rail(helper, 24576, LENGTH);
        BlockPos corePos = TileEntityLargeRailBase.getRailFromCoordinates(level, start.getX() + 0.5D, start.getY(), start.getZ() + 0.5D)
            .getRailCore().getBlockPos();
        List<EntityTrain> placed = place(helper, start.offset(0, 0, 300), new boolean[10]);
        List<UUID> ids = ids(placed);
        List<EntityTrainBase> trains = new ArrayList<>();
        TileEntityLargeRailCore[] rail = {null};
        // 0 以上: その車両の周りにプレイヤーが居る。-2: 見えているだけで、どの車両も動かない
        int[] viewed = {-1};
        ChunkPos[] at = {null};
        helper.onEachTick(() -> {
            if (viewed[0] >= 0) {
                if (level.getEntity(ids.get(viewed[0])) instanceof EntityTrainBase train) {
                    at[0] = train.chunkPosition();
                }
                level.getChunkSource().addRegionTicket(VIEWER, at[0], 5, at[0]);
            } else if (viewed[0] == -2) {
                for (EntityTrainBase train : trains) {
                    level.getChunkSource().addRegionTicket(VIEWER, train.chunkPosition(), 1, train.chunkPosition());
                }
            }
        });
        run(helper,
            () -> ticking(placed),
            once(() -> {
                checkGaps(helper, placed); // 置いただけ
                at[0] = placed.get(0).chunkPosition();
                force(level, start, -8, LENGTH + 8, false);
            }),
            () -> unloaded(level, ids),
            once(() -> viewed[0] = 0),
            () -> level.getEntity(ids.get(0)) instanceof EntityTrainBase front && front.getFormation().isComplete(),
            once(() -> {
                trains.addAll(loaded(level, ids));
                helper.assertTrue(!trains.contains(null) && trains.get(9) != placed.get(9), "train was not reloaded");
                helper.assertTrue(!ticking(trains), "all cars are ticking");
                checkGaps(helper, trains);
            }),
            // 列車が乗っている間、遠くのコアは同じ物が動き続けて在線を読む
            () -> (rail[0] = core(level, corePos)) != null && rail[0].isCollidedTrain(),
            during(100, () -> helper.assertTrue(core(level, corePos) == rail[0] && rail[0].isCollidedTrain(), "rail core was reloaded")),
            once(() -> drive(trains.get(0), 0, TrainState.Direction_Front)),
            travel(trains, 0, 1.5F, 300.0D, () -> checkGaps(helper, trains)),
            once(() -> {
                trains.get(0).setSpeed(0.0F);
                trains.get(0).setTrainDirection(1);
                viewed[0] = -2;
            }),
            // どの車両も動いていない間に、コアが読み込みから外れる
            () -> rail[0].isRemoved(),
            once(() -> {
                helper.assertTrue(trains.stream().noneMatch(Entity::isRemoved), "train was unloaded");
                viewed[0] = 9;
            }),
            travel(trains, 0, 1.5F, 300.0D, () -> checkGaps(helper, trains)),
            once(() -> {
                helper.assertTrue(trains.get(0).getZ() - start.getZ() < 320.0D, "ran the wrong way: " + trains.get(0).getZ());
                TileEntityLargeRailCore now = core(level, corePos);
                helper.assertTrue(now != null && now != rail[0], "rail core was not reloaded");
                helper.assertTrue(now.isCollidedTrain(), "train is not on the reloaded rail");
                trains.forEach(Entity::discard);
                viewed[0] = -1;
            }));
    }

    /** 読み込まれていない所へも入れる。台車がチャンクの境目をまたいでいても、車両は 1 回だけ追跡される */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 400)
    public static void joinsUnloadedChunks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ChunkPos chunk = new ChunkPos(helper.absolutePos(BlockPos.ZERO).offset(36864, 0, 36864));
        List<EntityTrain> trains = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            EntityTrain train = new EntityTrain(RTMEntities.TRAIN.get(), level);
            train.setModelName(AppleExtendedGameTests.train(helper).getId());
            train.moveTo(chunk.getMinBlockX() + 8.0D, 90.0D, chunk.getMinBlockZ() + 256.0D * i + 3.0D, 180.0F * i, 0.0F);
            helper.assertTrue(!level.hasChunk(train.chunkPosition().x, train.chunkPosition().z) && level.addFreshEntity(train), "was loaded");
            trains.add(train);
        }
        for (EntityTrain train : trains) {
            force(level, train.blockPosition(), -16, 16, true);
        }
        run(helper,
            () -> ticking(trains),
            once(() -> {
                for (EntityTrain train : trains) {
                    helper.assertTrue(level.getEntity(train.getUUID()) == train && level.getEntity(train.getBogie(0).getId()) == train.getBogie(0)
                        && level.getEntity(train.getBogie(1).getId()) == train.getBogie(1), "car or bogie is not in the world");
                    force(level, train.blockPosition(), -16, 16, false);
                    train.discard();
                }
            }));
    }

    /** 力行のまま保存された編成が、後ろから少しずつ来る。揃うまで動かない */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 20000)
    public static void waitsForAllCars(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos start = AppleExtendedGameTests.rail(helper, 26624, LENGTH);
        List<EntityTrain> placed = place(helper, start.offset(0, 0, 300), new boolean[10]);
        List<UUID> ids = ids(placed);
        List<EntityTrainBase> trains = new ArrayList<>();
        double[] z = new double[10];
        int[] row = {-8};
        run(helper,
            () -> ticking(placed),
            once(() -> drive(placed.get(0), 0, TrainState.Direction_Front)),
            travel(placed, 0, 1.0F, 20.0D, () -> checkGaps(helper, placed)),
            once(() -> force(level, start, -8, LENGTH + 8, false)),
            () -> unloaded(level, ids),
            () -> {
                if (level.getGameTime() % 4L == 0L && row[0] < LENGTH) {
                    force(level, start, row[0], row[0] += 16, true);
                }
                List<EntityTrainBase> now = loaded(level, ids);
                for (int i = 0; i < 10; i++) {
                    if (now.get(i) != null) {
                        helper.assertTrue(z[i] == 0.0D || Math.abs(z[i] - now.get(i).getZ()) < 0.01D, "car " + i + " moved alone");
                        z[i] = now.get(i).getZ();
                    }
                }
                if (now.contains(null) || !now.get(0).getFormation().isComplete()) {
                    return false;
                }
                trains.addAll(now);
                force(level, start, row[0], LENGTH + 8, true);
                return true;
            },
            () -> {
                // 揃えばまた走り出す
                checkGaps(helper, trains);
                return trains.get(0).getZ() - z[0] > 30.0D;
            },
            once(() -> trains.forEach(Entity::discard)));
    }

    /** 前の版で重なった編成も、走れば元の間隔に戻る */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void overlappedCarsSeparate(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos start = AppleExtendedGameTests.rail(helper, 28672, 300);
        List<EntityTrain> placed = place(helper, start.offset(0, 0, 100), new boolean[4]);
        List<CompoundTag> saved = placed.stream().map(FormationGameTests::save).toList();
        placed.forEach(Entity::discard);
        // 前の版で保存した台車。車両が無いので消える
        EntityBogie old = new EntityBogie(RTMEntities.BOGIE.get(), level);
        old.moveTo(start.getX() + 0.5D, start.getY(), start.getZ() + 100.5D);
        level.addFreshEntity(old);
        List<EntityTrain> trains = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            CompoundTag tag = saved.get(i);
            tag.remove("Angles");
            if (i == 2) {
                var pos = tag.getList("Pos", Tag.TAG_DOUBLE);
                pos.set(2, DoubleTag.valueOf(pos.getDouble(2) + 32.4D)); // 先頭車に重ねる
            }
            trains.add(load(level, tag));
        }
        EntityTrain front = trains.get(0);
        run(helper,
            () -> ticking(trains) && old.isRemoved(),
            once(() -> {
                helper.assertTrue(front.getFormation().size() == 4 && front.getFormation().isComplete(), "formation was not restored");
                drive(front, 0, TrainState.Direction_Front);
            }),
            travel(trains, 0, 0.5F, 50.0D, () -> { }),
            travel(trains, 0, 0.5F, 20.0D, () -> checkGaps(helper, trains)),
            once(() -> trains.forEach(Entity::discard)));
    }

    /** 無くなった車両の前と後ろは別の編成になる */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void lostCarSplitsFormation(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos start = AppleExtendedGameTests.rail(helper, 29696, 300);
        List<EntityTrain> placed = place(helper, start.offset(0, 0, 150), new boolean[5]);
        List<CompoundTag> saved = placed.stream().map(FormationGameTests::save).toList();
        List<EntityTrain> front = new ArrayList<>();
        List<EntityTrain> back = new ArrayList<>();
        double z = placed.get(3).getZ();
        run(helper,
            () -> ticking(placed),
            once(() -> {
                placed.get(2).discard();
                checkSplit(helper, placed.subList(0, 2), placed.subList(3, 5));
                placed.forEach(Entity::discard);
                // 読み込んだら 3 両目が無い
                front.addAll(List.of(load(level, saved.get(0)), load(level, saved.get(1))));
                back.addAll(List.of(load(level, saved.get(3)), load(level, saved.get(4))));
                helper.assertTrue(!front.get(0).getFormation().isComplete(), "lost car was not noticed");
            }),
            () -> front.get(0).getFormation().isComplete() && back.get(0).getFormation().isComplete(),
            once(() -> {
                checkSplit(helper, front, back);
                drive(front.get(0), 0, TrainState.Direction_Front);
            }),
            travel(front, 0, 0.5F, 30.0D, () -> checkGaps(helper, front)),
            once(() -> {
                helper.assertTrue(Math.abs(back.get(0).getZ() - z) < 0.01D, "rear part moved");
                front.forEach(Entity::discard);
                back.forEach(Entity::discard);
            }));
    }

    private static void checkSplit(GameTestHelper helper, List<EntityTrain> front, List<EntityTrain> back) {
        var a = front.get(0).getFormation();
        var b = back.get(0).getFormation();
        helper.assertTrue(a != b && a.size() == 2 && b.size() == 2 && front.get(1).getFormation() == a && back.get(1).getFormation() == b,
            "sizes " + a.size() + " and " + b.size());
    }

    /** 走りながら連結し、どちらへも走り、切り離す */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void couplesAndUncouples(GameTestHelper helper) {
        BlockPos start = AppleExtendedGameTests.rail(helper, 30720, 400);
        List<EntityTrain> a = place(helper, start.offset(0, 0, 150), false, true, false);
        List<EntityTrain> b = place(helper, start.offset(0, 0, 250), true, false);
        List<EntityTrain> all = new ArrayList<>(b);
        all.addAll(a);
        EntityTrain hitting = a.get(0);
        EntityTrain hit = b.get(1);
        double[] z = all.stream().mapToDouble(Entity::getZ).toArray();
        run(helper,
            () -> ticking(all),
            once(() -> {
                drive(hitting, 0, TrainState.Direction_Front);
                hitting.getBogie(0).isActivated = true;
            }),
            () -> {
                hitting.setSpeed(0.4F);
                for (int i = 0; i < 5; i++) {
                    double moved = Math.abs(all.get(i).getZ() - z[i]);
                    helper.assertTrue(moved < 0.5D, "car " + i + " jumped " + moved);
                    z[i] = all.get(i).getZ();
                }
                checkGaps(helper, a);
                helper.assertTrue(hit.getZ() - hitting.getZ() > GAP - 0.5D, "ran into the other train");
                return hit.getFormation() == hitting.getFormation();
            },
            once(() -> {
                helper.assertTrue(hit.getFormation().size() == 5 && hitting.getConnectedTrain(0) == hit && hit.getConnectedTrain(1) == hitting, "wrong order");
                helper.assertTrue(all.stream().allMatch(train -> train.getSpeed() == 0.0F && !train.isControlCar()
                    && train.getNotch() == train.getEmergencyBrakeNotch()), "did not stop");
                drive(b.get(0), 1, TrainState.Direction_Front); // 後ろ向きの車両
            }),
            travel(all, 0, 1.0F, 2.0D, () -> { }),
            travel(all, 0, 1.0F, 50.0D, () -> checkGaps(helper, all)),
            once(() -> {
                helper.assertTrue(b.get(0).getZ() - start.getZ() > 300.0D, "ran the wrong way");
                b.get(0).setSpeed(0.0F);
                drive(a.get(2), 1, TrainState.Direction_Front);
            }),
            travel(all, 4, 1.0F, 40.0D, () -> checkGaps(helper, all)),
            once(() -> {
                hit.getFormation().onDisconnectedTrain(hit, 1);
                helper.assertTrue(hit.getFormation() != hitting.getFormation() && hit.getFormation().size() == 2 && hitting.getFormation().size() == 3, "was not cut");
                helper.assertTrue(hit.getSpeed() == 0.0F && a.get(2).getSpeed() > 0.9F, "speeds " + hit.getSpeed() + " " + a.get(2).getSpeed());
                z[0] = hit.getZ();
            }),
            travel(a, 2, 1.0F, 60.0D, () -> {
                checkGaps(helper, a);
                checkGaps(helper, b);
                helper.assertTrue(Math.abs(hit.getZ() - z[0]) < 0.01D, "cut cars moved");
            }),
            once(() -> all.forEach(Entity::discard)));
    }

    /** 連結しない列車には、力行を続けてもめり込まない。押していても、バックでも */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void collisionStopsWholeTrain(GameTestHelper helper) {
        BlockPos start = AppleExtendedGameTests.rail(helper, 31744, 400);
        List<EntityTrain> ahead = place(helper, start.offset(0, 0, 250), new boolean[2]);
        List<EntityTrain> trains = place(helper, start.offset(0, 0, 180), new boolean[3]);
        List<EntityTrain> behind = place(helper, start.offset(0, 0, 90), new boolean[2]);
        List<EntityTrain> all = new ArrayList<>(ahead);
        all.addAll(trains);
        all.addAll(behind);
        EntityTrain pushing = trains.get(2);
        run(helper,
            () -> ticking(all),
            once(() -> {
                drive(pushing, 0, TrainState.Direction_Front);
                pushing.setSpeed(0.5F);
            }),
            during(200, () -> checkGaps(helper, trains)),
            once(() -> {
                double gap = ahead.get(1).getZ() - trains.get(0).getZ();
                helper.assertTrue(gap < GAP && gap > GAP - 1.0D && pushing.getNotch() == 5, "gap ahead " + gap + " notch " + pushing.getNotch());
                drive(pushing, 0, TrainState.Direction_Back);
            }),
            during(400, () -> checkGaps(helper, trains)),
            once(() -> {
                double gap = pushing.getZ() - behind.get(0).getZ();
                helper.assertTrue(gap < GAP && gap > GAP - 1.5D, "gap behind " + gap);
                all.forEach(Entity::discard);
            }));
    }

    /** 轢かれた相手は、本家と同じ死因で傷を受ける */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void runsOverMob(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos start = AppleExtendedGameTests.rail(helper, 33792, 100);
        List<EntityTrain> trains = place(helper, start.offset(0, 0, 40), false);
        Pig pig = EntityType.PIG.create(level);
        pig.moveTo(start.getX() + 0.5D, start.getY() + 0.0625D, start.getZ() + 60.5D, 0.0F, 0.0F);
        pig.setNoAi(true);
        level.addFreshEntity(pig);
        run(helper,
            () -> ticking(trains) && pig.tickCount > 2,
            once(() -> drive(trains.get(0), 0, TrainState.Direction_Front)),
            () -> {
                trains.get(0).setSpeed(0.5F);
                return pig.getLastDamageSource() != null;
            },
            once(() -> {
                DamageSource source = pig.getLastDamageSource();
                helper.assertTrue(source.is(RtmDamageTypes.TRAIN) && source.getEntity() == trains.get(0), "source " + source.getMsgId());
                helper.assertTrue(source.getLocalizedDeathMessage(pig).getContents() instanceof TranslatableContents text
                    && text.getKey().equals("death.attack.train"), "message " + source.getLocalizedDeathMessage(pig));
                // 速さ × 7.2。力行中なので 0.5 より少し速い
                float damage = pig.getMaxHealth() - pig.getHealth();
                helper.assertTrue(damage >= 0.5F * 7.2F && damage < 0.52F * 7.2F, "damage " + damage);
                pig.discard();
                trains.forEach(Entity::discard);
            }));
    }

    /** 向きの混ざった編成が曲線を往復しても、連結面の間隔は変わらない */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void curveKeepsSpacing(GameTestHelper helper) {
        BlockPos start = AppleExtendedGameTests.rail(helper, 32768, 150, 0, 150, 6, 0);
        double[] middle = TileEntityLargeRailBase.getRailMapFromCoordinates(
            helper.getLevel(), null, start.getX() + 0.5D, start.getY(), start.getZ() + 0.5D).getRailPos(100, 50);
        List<EntityTrain> trains = place(helper, BlockPos.containing(middle[1], start.getY(), middle[0]), false, true, true, false);
        run(helper,
            () -> ticking(trains),
            once(() -> {
                checkBogieGaps(helper, trains);
                drive(trains.get(0), 0, TrainState.Direction_Front);
            }),
            travel(trains, 0, 0.7F, 25.0D, () -> checkBogieGaps(helper, trains)),
            once(() -> {
                trains.get(0).setSpeed(0.0F);
                drive(trains.get(3), 1, TrainState.Direction_Front);
            }),
            travel(trains, 3, 0.7F, 25.0D, () -> checkBogieGaps(helper, trains)),
            once(() -> trains.forEach(Entity::discard)));
    }

    /** 直線・曲線・直線と 4 本のレールをまたいで往復しても、継ぎ目で車間が変わらない */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void jointsKeepSpacing(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO).offset(34816, 0, 34816);
        int x = origin.getX(), y = 90, z = origin.getZ();
        for (int cx = x - 8 >> 4; cx <= x + 130 >> 4; cx++) {
            for (int cz = z - 8 >> 4; cz <= z + 170 >> 4; cz++) {
                level.setChunkForced(cx, cz, true);
                level.getChunk(cx, cz);
            }
        }
        // 終点の向かいの面から次が始まる
        int[][][] rails = {
            {{x, z, 0}, {x, z + 45, 4}},
            {{x, z + 46, 0}, {x, z + 91, 4}},
            {{x, z + 92, 0}, {x + 60, z + 152, 6}},
            {{x + 61, z + 152, 2}, {x + 120, z + 152, 6}}};
        for (int[][] rail : rails) {
            BlockMarker.createRail(level, rail[0][0], y, rail[0][1], List.of(new RailPosition(rail[0][0], y, rail[0][1], rail[0][2], 0),
                new RailPosition(rail[1][0], y, rail[1][1], rail[1][2], 0)), new RailProperty("1067mm_Wood", Blocks.GRAVEL, 0, 0.0625F, false), true, true);
        }
        List<EntityTrain> trains = place(helper, new BlockPos(x, y, z + 86), false, true, true, false);
        run(helper,
            () -> ticking(trains),
            once(() -> {
                checkBogieGaps(helper, trains);
                drive(trains.get(0), 0, TrainState.Direction_Front);
            }),
            travel(trains, 0, 0.7F, 40.0D, () -> checkBogieGaps(helper, trains)),
            // 曲線を抜けて最後のレールまで
            () -> {
                trains.get(0).setSpeed(1.5F);
                checkBogieGaps(helper, trains);
                return trains.get(0).getX() - x > 95.0D;
            },
            once(() -> {
                trains.get(0).setSpeed(0.0F);
                drive(trains.get(3), 1, TrainState.Direction_Front);
            }),
            // 最初のレールまで戻る
            () -> {
                trains.get(3).setSpeed(1.1F);
                checkBogieGaps(helper, trains);
                return trains.get(3).getZ() - z < 20.0D;
            },
            once(() -> trains.forEach(Entity::discard)));
    }

    /** 届く時刻がばらついても、途中から見え始めても、画面の車間はサーバーと同じ */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 100)
    public static void screenKeepsSpacing(GameTestHelper helper) {
        MotionClock clock = new MotionClock();
        ClientMotionBuffer[] cars = {new ClientMotionBuffer(), new ClientMotionBuffer(), new ClientMotionBuffer()};
        double z = 0.0D;
        float speed = 0.0F;
        double shown = 0.0D;
        long server = 100000L;
        for (int i = 0; i < 600; i++) {
            // 1 tick に 0~2 回届く
            for (int n = i % 7 == 3 ? 0 : i % 7 == 4 ? 2 : 1; n > 0; n--) {
                server++;
                speed = i < 200 ? speed + 0.01F : i < 300 ? 0.0F : 1.5F;
                z += speed;
                for (int k = 0; k < 3; k++) {
                    if (speed != 0.0F && (k < 2 || i > 350)) {
                        cars[k].push(server, 0.0D, 0.0D, z - k * GAP, new float[ClientMotionBuffer.ANGLES]);
                        clock.arrive(server);
                    }
                }
            }
            double now = clock.at(i);
            if (!cars[0].sample(now) || !cars[1].sample(now)) {
                continue;
            }
            double front = cars[0].outZ;
            helper.assertTrue(Math.abs(front - cars[1].outZ - GAP) < 1.0E-6D, "tick " + i + ": gap " + (front - cars[1].outZ));
            helper.assertTrue(front >= shown - 1.0E-6D && front <= z, "tick " + i + ": " + shown + " to " + front + " server " + z);
            helper.assertTrue(i < 20 || z - front <= speed * 5.0F + 2.0F, "tick " + i + ": late by " + (z - front));
            helper.assertTrue(!cars[2].sample(now) || i <= 360 || Math.abs(front - cars[2].outZ - GAP * 2.0D) < 1.0E-6D, "tick " + i + ": late car at " + cars[2].outZ);
            shown = front;
        }
        helper.succeed();
    }
}
