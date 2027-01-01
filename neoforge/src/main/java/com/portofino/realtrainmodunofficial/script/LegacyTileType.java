package com.portofino.realtrainmodunofficial.script;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import jp.ngt.mccompat.LegacyVariant;
import jp.ngt.rtm.block.BlockInstalled;
import jp.ngt.rtm.electric.TileEntityDummyEW;
import org.openjdk.nashorn.api.scripting.AbstractJSObject;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import static com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory.*;

/** 本家では別のクラスで、RTMU では 1 つのクラスにまとめた物の型 */
final class LegacyTileType extends AbstractJSObject {
    private static final String BLOCK = "jp.ngt.rtm.block.tileentity.";
    private static final String ELECTRIC = "jp.ngt.rtm.electric.";
    private static final Map<String, LegacyTileType> TYPES = new HashMap<>();

    static {
        tile(ELECTRIC + "TileEntitySignal", SIGNAL);
        tile(ELECTRIC + "TileEntityInsulator", INSULATOR);
        tile(ELECTRIC + "TileEntityConnector", CONNECTOR_INPUT, CONNECTOR_OUTPUT);
        tile(ELECTRIC + "TileEntityConnectorIn", CONNECTOR_INPUT);
        tile(ELECTRIC + "TileEntityConnectorOut", CONNECTOR_OUTPUT);
        register(ELECTRIC + "TileEntityConnectorBase", INSULATOR, CONNECTOR_INPUT, CONNECTOR_OUTPUT);
        Set<InstalledObjectCategory> wiring = EnumSet.of(INSULATOR, CONNECTOR_INPUT, CONNECTOR_OUTPUT);
        put(ELECTRIC + "TileEntityElectricalWiring", new LegacyTileType(InstalledObjectBlockEntity.class, value -> value instanceof TileEntityDummyEW
            || value instanceof InstalledObjectBlockEntity tile && wiring.contains(tile.getCategory())))
            .member("getWireType", args -> {
                net.minecraft.world.item.ItemStack held = jp.ngt.mccompat.PlayerCompat.unwrap(args[0]).getMainHandItem();
                return held.getItem() instanceof com.portofino.realtrainmodunofficial.item.WireItem item ? item.wireModelOf(held) : "";
            })
            .member("getWireEntity", args -> {
                int x = toInt(args[1]);
                int y = toInt(args[2]);
                int z = toInt(args[3]);
                var found = jp.ngt.ngtlib.block.BlockUtil.toLevel(args[0]).getEntitiesOfClass(jp.ngt.rtm.entity.EntityElectricalWiring.class,
                    new net.minecraft.world.phys.AABB(x, y, z, x + 1, y + 2, z + 1));
                return found.isEmpty() ? null : found.getFirst().getTileEW();
            });
        tile(ELECTRIC + "TileEntitySpeaker", SPEAKER);
        tile(ELECTRIC + "TileEntityTicketVendor", TICKET_VENDOR);
        tile(BLOCK + "TileEntityCrossingGate", CROSSING);
        tile(BLOCK + "TileEntityLight", LIGHT);
        tile(BLOCK + "TileEntityPoint", POINT);
        tile(BLOCK + "TileEntityTurnstile", TICKET_GATE);
        register(BLOCK + "TileEntityMachineBase", CROSSING, LIGHT, POINT, TICKET_GATE, SPEAKER, TICKET_VENDOR);
        tile(BLOCK + "TileEntityFluorescent", FLUORESCENT);
        tile(BLOCK + "TileEntityPipe", PIPE);
        tile(BLOCK + "TileEntityPlantOrnament", PLANT);
        tile(BLOCK + "TileEntityPole", OVERHEAD_LINE_POLE).member("getFixedModelName", args -> switch (toInt(args[0])) {
            case 1 -> "LinePoleFrame01";
            case 2 -> "LinePole02";
            case 3 -> "SignalPole01";
            default -> "LinePole01";
        });
        // 階段は足場の子 (本家)
        tile(BLOCK + "TileEntityScaffold", SCAFFOLD, STAIR);
        tile(BLOCK + "TileEntityScaffoldStairs", STAIR);
        register(BLOCK + "TileEntityOrnament", FLUORESCENT, PIPE, PLANT, OVERHEAD_LINE_POLE, SCAFFOLD, STAIR);
        tile(BLOCK + "TileEntityFlag", FLAG);
        tile(BLOCK + "TileEntityRailroadSign", RAILROAD_SIGN);
        tile(BLOCK + "TileEntitySignBoard", SIGNBOARD);
    }

    static {
        for (int i = 0; i < 5; i++) {
            int type = i;
            put(ELECTRIC + "TileEntitySignalConverter$TileEntitySC_" + new String[]{"RSIn", "RSOut", "Increment", "Decrement", "Wireless"}[i],
                new LegacyTileType(jp.ngt.rtm.electric.TileEntitySignalConverter.class, value -> value instanceof jp.ngt.rtm.electric.TileEntitySignalConverter tile
                    && tile.getBlockState().getValue(jp.ngt.rtm.electric.BlockSignalConverter.TYPE) == type))
                .create(0, args -> jp.ngt.rtm.electric.TileEntitySignalConverter.createTileEntity(type));
        }
        train("EntityFreightCar", com.portofino.realtrainmodunofficial.item.TrainItem.Category.FREIGHT);
        train("EntityTrainElectricCar", com.portofino.realtrainmodunofficial.item.TrainItem.Category.ELECTRIC);
        train("EntityTrainDieselCar", com.portofino.realtrainmodunofficial.item.TrainItem.Category.DIESEL);
        train("EntityTrainTest", com.portofino.realtrainmodunofficial.item.TrainItem.Category.TEST);
        train("EntityTanker", com.portofino.realtrainmodunofficial.item.TrainItem.Category.TANKER);
        vehicle("EntityCar", com.portofino.realtrainmodunofficial.item.CarItem.CAR, jp.ngt.rtm.entity.vehicle.EntityCar.class);
        vehicle("EntityShip", com.portofino.realtrainmodunofficial.item.CarItem.SHIP, jp.ngt.rtm.entity.vehicle.EntityShip.class);
        vehicle("EntityPlane", com.portofino.realtrainmodunofficial.item.CarItem.PLANE, jp.ngt.rtm.entity.vehicle.EntityPlane.class);
        put("jp.ngt.rtm.entity.vehicle.EntityVehicle", new LegacyTileType(com.portofino.realtrainmodunofficial.entity.CarEntity.class,
            value -> value instanceof com.portofino.realtrainmodunofficial.entity.CarEntity || value instanceof jp.ngt.rtm.entity.vehicle.EntityVehicle));
        // 車は列車とは別の系統
        put("jp.ngt.rtm.entity.vehicle.EntityVehicleBase", new LegacyTileType(jp.ngt.rtm.entity.vehicle.EntityVehicleBase.class,
            value -> value instanceof jp.ngt.rtm.entity.vehicle.EntityVehicleBase || value instanceof com.portofino.realtrainmodunofficial.entity.CarEntity
                || value instanceof jp.ngt.rtm.entity.vehicle.EntityVehicle)).member("fixRiderPos", args -> {
            if (jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(args[0]) instanceof net.minecraft.world.entity.LivingEntity rider) {
                jp.ngt.rtm.entity.vehicle.EntityVehicleBase.fixRiderPos(rider, jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(args[1]));
            }
            return null;
        });
        // NGTLib の土台。今は素のクラスから作る
        for (String meta : new String[]{"", "WithMeta"}) {
            put("jp.ngt.ngtlib.block.BlockCustom" + meta, new LegacyTileType(net.minecraft.world.level.block.Block.class,
                value -> value instanceof net.minecraft.world.level.block.Block block && !(block instanceof net.minecraft.world.level.block.EntityBlock)
                    && own(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block))));
            put("jp.ngt.ngtlib.block.BlockContainerCustom" + meta, new LegacyTileType(net.minecraft.world.level.block.BaseEntityBlock.class,
                value -> value instanceof jp.ngt.rtm.block.BlockInstalled || value instanceof net.minecraft.world.level.block.EntityBlock
                    && own(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey((net.minecraft.world.level.block.Block) value))));
        }
        put("jp.ngt.ngtlib.item.ItemCustom", new LegacyTileType(net.minecraft.world.item.Item.class,
            value -> value instanceof net.minecraft.world.item.Item item && own(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item))));
        put("jp.ngt.ngtlib.entity.EntityCustom", new LegacyTileType(net.minecraft.world.entity.Entity.class,
            value -> value instanceof net.minecraft.world.entity.Entity entity
                && own(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()))));
        put("net.minecraft.block.BlockContainer", new LegacyTileType(net.minecraft.world.level.block.BaseEntityBlock.class,
            value -> value instanceof net.minecraft.world.level.block.BaseEntityBlock || value instanceof jp.ngt.rtm.block.BlockInstalled));
        LegacyKinds.register();
        variants();
        jp.ngt.mccompat.client.ParticleFactory.types().forEach((name, type) -> put("net.minecraft.client.particle." + name,
            new LegacyTileType(jp.ngt.mccompat.client.ParticleFactory.class, value -> value instanceof jp.ngt.mccompat.client.ParticleFactory made && made.name().equals(type)))
            .create(0, args -> new jp.ngt.mccompat.client.ParticleFactory(type)));
        LegacyTileType achievements = put("net.minecraft.stats.AchievementList", new LegacyTileType(java.util.List.class, value -> false));
        jp.ngt.mccompat.world.Achievement.fields().forEach(achievements::constant);
        com.portofino.realtrainmodunofficial.script.legacy.LegacyPackets.register((name, type, make) -> put(name, new LegacyTileType(type, type::isInstance)).create(-1, make));
    }

    /** new で作る物。無ければ null */
    private Function<Object[], Object> factory;
    private int arguments;
    private final Map<String, Object> members = new java.util.concurrent.ConcurrentHashMap<>();
    private String name;
    private final Class<?> type;
    private final java.util.function.Predicate<Object> test;

    private LegacyTileType(Class<?> type, java.util.function.Predicate<Object> test) {
        this.type = type;
        this.test = test;
    }

    static <T> void kind(String name, Class<T> type, java.util.function.Predicate<T> test) {
        put(name, new LegacyTileType(type, value -> type.isInstance(value) && test.test(type.cast(value))));
    }

    private static boolean own(net.minecraft.resources.ResourceLocation id) {
        return id.getNamespace().equals(com.portofino.realtrainmodunofficial.RealTrainModUnofficial.MODID);
    }

    /** NGTO の乗り物も同じ種類 */
    private static void vehicle(String name, int kind, Class<?> ngto) {
        LegacyTileType type = new LegacyTileType(com.portofino.realtrainmodunofficial.entity.CarEntity.class, value -> ngto.isInstance(value)
            || value instanceof com.portofino.realtrainmodunofficial.entity.CarEntity car && com.portofino.realtrainmodunofficial.item.CarItem.kindOf(
                com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry.getById(car.getVehicleId())) == kind);
        type.create(1, args -> com.portofino.realtrainmodunofficial.item.CarItem.create(jp.ngt.ngtlib.block.BlockUtil.toLevel(args[0]), kind));
        put("jp.ngt.rtm.entity.vehicle." + name, type);
    }

    private static void train(String name, com.portofino.realtrainmodunofficial.item.TrainItem.Category category) {
        LegacyTileType type = new LegacyTileType(jp.ngt.rtm.entity.train.EntityTrain.class,
            value -> value instanceof jp.ngt.rtm.entity.train.EntityTrainBase train && com.portofino.realtrainmodunofficial.item.TrainItem.accepts(category,
                com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry.getById(train.getModelName())));
        type.create(1, args -> new jp.ngt.rtm.entity.train.EntityTrain(args[0]));
        put("jp.ngt.rtm.entity.train." + name, type);
    }

    private static LegacyTileType register(String name, InstalledObjectCategory first, InstalledObjectCategory... rest) {
        Set<InstalledObjectCategory> categories = EnumSet.of(first, rest);
        return put(name, new LegacyTileType(InstalledObjectBlockEntity.class, value -> value instanceof InstalledObjectBlockEntity tile
            && !(tile instanceof TileEntityDummyEW) && categories.contains(tile.getCategory())));
    }

    /** new できる設置物 */
    private static LegacyTileType tile(String name, InstalledObjectCategory first, InstalledObjectCategory... rest) {
        return register(name, first, rest).create(0, args -> BlockInstalled.createTile(net.minecraft.core.BlockPos.ZERO,
            BlockInstalled.of(first).defaultBlockState().setValue(BlockInstalled.META, first == CONNECTOR_OUTPUT ? 6 : 0)));
    }

    private static LegacyTileType put(String name, LegacyTileType type) {
        type.name = name;
        TYPES.put(name, type);
        return type;
    }

    private LegacyTileType create(int arguments, Function<Object[], Object> factory) {
        this.arguments = arguments;
        this.factory = factory;
        return this;
    }

    private LegacyTileType member(String name, Function<Object[], Object> body) {
        this.members.put(name, new AbstractJSObject() {
            @Override
            public boolean isFunction() {
                return true;
            }

            @Override
            public Object call(Object self, Object... args) {
                return body.apply(args);
            }
        });
        return this;
    }

    private LegacyTileType constant(String name, Object value) {
        this.members.put(name, value);
        return this;
    }

    /** 1.12.2 のブロックの種類 (EnumType) */
    static void variants() {
        LegacyVariant.types().forEach((type, all) -> {
            LegacyTileType made = put("net.minecraft." + (type.startsWith("Item") ? "item." : "block.") + type, new LegacyTileType(LegacyVariant.class, value -> value instanceof LegacyVariant variant && variant.is(type)));
            all.forEach(each -> made.constant(each.name(), each));
            LegacyVariant.functions(type).forEach(name -> made.member(name, args -> LegacyVariant.call(type, name, args)));
        });
    }

    private static int toInt(Object value) {
        return ((Number) value).intValue();
    }

    static LegacyTileType find(String fqn) {
        return TYPES.get(fqn);
    }

    /** importClass 用の本家の名前 */
    String simpleName() {
        return this.name.substring(Math.max(this.name.lastIndexOf('.'), this.name.lastIndexOf('$')) + 1);
    }

    @Override
    public boolean isFunction() {
        return true;
    }

    @Override
    public Object newObject(Object... arguments) {
        if (this.factory == null || this.arguments >= 0 && arguments.length != this.arguments) {
            throw new UnsupportedOperationException("new " + this.type.getSimpleName());
        }
        return this.factory.apply(arguments);
    }

    @Override
    public boolean isInstance(Object value) {
        return this.test.test(value);
    }

    @Override
    public Object getMember(String name) {
        if ("class".equals(name)) {
            return this.type;
        }
        Object member = this.members.get(name);
        if (member == null) {
            member = this.constant(name);
        }
        return member != null ? member : LegacyScope.resolve(this.name + "$" + name);
    }

    @Override
    public boolean hasMember(String name) {
        return this.getMember(name) != null;
    }

    /** まとめた先のクラスの定数 */
    private Object constant(String name) {
        try {
            java.lang.reflect.Field field = this.type.getField(name);
            int flags = field.getModifiers();
            if (!java.lang.reflect.Modifier.isStatic(flags) || !java.lang.reflect.Modifier.isFinal(flags)) {
                return null;
            }
            Object value = field.get(null);
            if (value != null) {
                this.members.put(name, value);
            }
            return value;
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
