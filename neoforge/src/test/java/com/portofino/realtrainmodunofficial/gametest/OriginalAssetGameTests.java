package com.portofino.realtrainmodunofficial.gametest;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.entity.CarEntity;
import com.portofino.realtrainmodunofficial.item.CarItem;
import com.portofino.realtrainmodunofficial.item.TrainItem;
import com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import jp.ngt.ngtlib.block.NGTObject;
import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.renderer.model.EncryptedModel;
import jp.ngt.ngtlib.renderer.model.ModelLoader;
import jp.ngt.ngtlib.renderer.model.VecAccuracy;
import jp.ngt.rtm.RTMResource;
import jp.ngt.rtm.entity.RTMEntities;
import jp.ngt.rtm.entity.train.EntityTrain;
import jp.ngt.rtm.entity.train.util.TrainState;
import jp.ngt.rtm.modelpack.ModelPackManager;
import jp.ngt.rtm.modelpack.ResourceType;
import jp.ngt.rtm.rail.BlockMarker;
import jp.ngt.rtm.rail.util.RailPosition;
import jp.ngt.rtm.rail.util.RailProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 本家 (KaizPatchX と AppleExtended) に入っている車両と乗り物が、全部そろっていて使える */
@GameTestHolder("realtrainmodunofficial")
@PrefixGameTestTemplate(false)
public final class OriginalAssetGameTests {
    private static final List<String> TRAINS = List.of("223h", "223h_am", "223nd", "N2100", "N2200", "Test4", "Test5", "Test6",
        "chiki7000", "df200", "hoki800", "kiha600", "kiha600_rusty", "koki100", "minecart", "mo1600", "objTest", "ohmi220",
        "s300", "s300nd", "s300ndp", "siki1000", "soyuz", "torpedo-car",
        // AppleExtended
        "223-2000_M", "223-2000_Mc", "223-2000_T", "223-2000_Tc", "223-5000_Mc", "223-5000_Tc", "MechaCentipede", "NM-23", "NPM_Test",
        "RocketSled", "Test7", "c-toki200", "kiha127", "ohmi800m", "ohmi800t", "shader-test", "shader-test_223-2000_Mc");
    private static final Map<String, Integer> VEHICLES = Map.ofEntries(Map.entry("127mmTank", CarItem.CAR), Map.entry("CV33", CarItem.CAR),
        Map.entry("SteveCar", CarItem.CAR), Map.entry("NGT-1", CarItem.PLANE), Map.entry("NGT-100", CarItem.PLANE),
        Map.entry("WoodBoat", CarItem.SHIP), Map.entry("musashi", CarItem.SHIP),
        // AppleExtended
        Map.entry("B-2_C", CarItem.PLANE), Map.entry("Crusader", CarItem.CAR), Map.entry("EB20", CarItem.TROLLEY), Map.entry("NGT-18", CarItem.PLANE),
        Map.entry("ShieldMachine", CarItem.CAR), Map.entry("T-34", CarItem.CAR), Map.entry("TankTest", CarItem.CAR), Map.entry("VehicleTest", CarItem.CAR));
    private static final Pattern FILE = Pattern.compile("\"((?:[a-z_-]+:)?[^\":\\n]+\\.(?:mqo|mqoz|obj|ngto|ngtz|npm|png|gif|js|csv|ogg|class))\"", Pattern.CASE_INSENSITIVE);
    /** 本家にも無い物と、バニラの絵 */
    private static final List<String> NOT_OURS = List.of("textures/train/objtest/test5.png", "textures/vehicle/button_vehicle_test.png",
        "hoge:sounds/train/test.ogg", "textures/entity/minecart.png", "textures/entity/steve.png", "textures/entity/chest/normal.png");

    /** どの種類の定義も、指しているモデル・絵・音・スクリプトが jar にあり、モデルは読める */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 200)
    public static void originalFilesExist(GameTestHelper helper) throws Exception {
        Path dir = ModList.get().getModFileById(RealTrainModUnofficial.MODID).getFile().findResource("assets", "minecraft", "models", "json");
        List<Path> files;
        try (var list = Files.list(dir)) {
            files = list.filter(path -> {
                String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
                return name.startsWith("model") && name.endsWith(".json");
            }).sorted().toList();
        }
        helper.assertTrue(files.size() >= 200, "definitions in the jar: " + files.size());
        List<String> wrong = new ArrayList<>();
        for (Path file : files) {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            Matcher matcher = FILE.matcher(json);
            while (matcher.find()) {
                String name = matcher.group(1);
                String lower = name.toLowerCase(Locale.ROOT);
                if (lower.endsWith(".class")) {
                    try {
                        Class.forName("jp.ngt.rtm.modelpack.model." + name.substring(0, name.length() - 6));
                    } catch (ClassNotFoundException e) {
                        wrong.add(file.getFileName() + ": " + name);
                    }
                    continue;
                }
                String path = name.contains("/") || name.contains(":") ? name : "models/" + name;
                byte[] bytes = NGTFileLoader.findAsset(path);
                if (bytes == null) {
                    if (!NOT_OURS.contains(lower)) {
                        wrong.add(file.getFileName() + ": " + name);
                    }
                } else if (lower.endsWith(".ngto")) {
                    NGTObject ngto = NGTObject.load(new ByteArrayInputStream(bytes));
                    if (ngto == null || ngto.xSize <= 0 || ngto.ySize <= 0 || ngto.zSize <= 0) {
                        wrong.add(file.getFileName() + ": " + name + " is broken");
                    }
                } else if (lower.endsWith(".mqo") || lower.endsWith(".mqoz") || lower.endsWith(".obj")) {
                    if (ModelLoader.parse(bytes, name).groupObjects.isEmpty()) {
                        wrong.add(file.getFileName() + ": " + name + " is empty");
                    }
                } else if (lower.endsWith(".npm")) {
                    // 暗号化されたモデル。定義の JSON が鍵になる
                    try {
                        byte[] md5 = EncryptedModel.getMD5(EncryptedModel.formatJson(json));
                        if (EncryptedModel.getInstance(new ByteArrayInputStream(bytes), md5).getModel(name, VecAccuracy.MEDIUM, 4).groupObjects.isEmpty()) {
                            wrong.add(file.getFileName() + ": " + name + " is empty");
                        }
                    } catch (RuntimeException e) {
                        wrong.add(file.getFileName() + ": " + name + " " + e);
                    }
                }
            }
        }
        helper.assertTrue(wrong.isEmpty(), "missing files: " + wrong);
        helper.succeed();
    }

    /** 何も選んでいない時に使うモデルが、どの種類にもある */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 200)
    public static void defaultModelsExist(GameTestHelper helper) throws Exception {
        List<String> missing = new ArrayList<>();
        int checked = 0;
        for (var field : RTMResource.class.getFields()) {
            if (!(field.get(null) instanceof ResourceType type) || type.defaultName == null) {
                continue;
            }
            String kind = type.name + (type.subType == null ? "" : "/" + type.subType);
            // リフトの既定名は AppleExtended にも実物が無い。CarItem が lift_1seat_up にする
            if (kind.equals("ModelVehicle/Lift")) {
                continue;
            }
            checked++;
            boolean found = type.defaultName.startsWith("textures/") ? NGTFileLoader.findAsset(type.defaultName) != null
                : !ModelPackManager.INSTANCE.getModelSet(type.name, type.defaultName).isDummy();
            if (!found) {
                missing.add(kind + ": " + type.defaultName);
            }
        }
        helper.assertTrue(checked > 30 && missing.isEmpty(), "checked " + checked + ", missing defaults: " + missing);
        helper.succeed();
    }

    /** どの車両も 2 両つないで走れて、間隔は設定どおり */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void originalTrainsRun(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<List<EntityTrain>> pairs = new ArrayList<>();
        // 線路を 8 ブロックおきに横へ並べる
        BlockPos origin = helper.absolutePos(BlockPos.ZERO).offset(40960, 0, 40960).atY(90);
        for (int cx = origin.getX() - 8 >> 4; cx <= origin.getX() + TRAINS.size() * 8 + 8 >> 4; cx++) {
            for (int cz = origin.getZ() - 8 >> 4; cz <= origin.getZ() + 108 >> 4; cz++) {
                level.setChunkForced(cx, cz, true);
                level.getChunk(cx, cz);
            }
        }
        for (int i = 0; i < TRAINS.size(); i++) {
            VehicleDefinition definition = VehicleRegistry.getById(TRAINS.get(i));
            helper.assertTrue(definition != null, "not registered: " + TRAINS.get(i));
            BlockPos start = origin.offset(i * 8, 0, 0);
            BlockMarker.createRail(level, start.getX(), start.getY(), start.getZ(), List.of(new RailPosition(start.getX(), start.getY(), start.getZ(), 0, 0),
                new RailPosition(start.getX(), start.getY(), start.getZ() + 100, 4, 0)), new RailProperty("1067mm_Wood", Blocks.GRAVEL, 0, 0.0625F, false), true, true);
            var car = new TrainItem.Car(definition, false);
            List<EntityTrain> pair = AppleExtendedGameTests.place(helper, start.offset(0, 0, 70), List.of(car, car));
            helper.assertTrue(pair.size() == 2, TRAINS.get(i) + ": cars placed " + pair.size());
            pairs.add(pair);
        }
        // 何も選んでいない列車は kiha600 (本家)
        EntityTrain plain = new EntityTrain(RTMEntities.TRAIN.get(), level);
        plain.setModelName("");
        helper.assertTrue(plain.getModelName().equals("kiha600") && plain.getConfig().trainDistance == pairs.get(TRAINS.indexOf("kiha600")).get(0).getConfig().trainDistance,
            "default train is " + plain.getModelName());
        List<Entity> all = new ArrayList<>();
        pairs.forEach(all::addAll);
        int[] ticks = {0};
        AppleExtendedGameTests.everyTick(helper, all, () -> {
            for (List<EntityTrain> pair : pairs) {
                pair.get(0).setTrainStateData(TrainState.TrainStateType.State_Direction.id, TrainState.Direction_Front.data);
                pair.get(0).setNotch(1);
            }
        }, () -> {
            for (int i = 0; i < pairs.size(); i++) {
                EntityTrain front = pairs.get(i).get(0), back = pairs.get(i).get(1);
                front.setSpeed(0.5F);
                double gap = front.position().distanceTo(back.position());
                double expected = front.getConfig().trainDistance + back.getConfig().trainDistance;
                helper.assertTrue(front.getFormation().size() == 2 && Math.abs(gap - expected) < 0.01D,
                    TRAINS.get(i) + ": gap " + gap + " expected " + expected);
            }
            if (++ticks[0] == 30) {
                for (int i = 0; i < pairs.size(); i++) {
                    helper.assertTrue(pairs.get(i).get(1).getZ() - pairs.get(i).get(0).getZ() < 0.0D && pairs.get(i).get(0).onRail,
                        TRAINS.get(i) + " did not run");
                }
                all.forEach(Entity::discard);
                helper.succeed();
            }
        });
    }

    /** 車・飛行機・船 */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 400)
    public static void originalVehiclesSpawn(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        List<CarEntity> cars = new ArrayList<>();
        for (String name : VEHICLES.keySet()) {
            VehicleDefinition definition = VehicleRegistry.getById(name);
            helper.assertTrue(definition != null, "not registered: " + name);
            helper.assertTrue(CarItem.kindOf(definition) == VEHICLES.get(name), name + " is " + definition.getVehicleType());
            CarEntity car = RealTrainModUnofficialEntities.CAR.get().create(level);
            car.setVehicleId(name);
            car.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(car);
            cars.add(car);
        }
        for (int kind : new int[]{CarItem.CAR, CarItem.SHIP, CarItem.PLANE}) {
            helper.assertTrue(VEHICLES.containsKey(CarItem.DEFAULT_MODELS[kind]), "default model " + CarItem.DEFAULT_MODELS[kind]);
        }
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(cars.stream().allMatch(car -> car.tickCount > 5 && car.isAlive()), "vehicles are not ticking"))
            .thenExecute(() -> cars.forEach(Entity::discard)).thenSucceed();
    }
}
