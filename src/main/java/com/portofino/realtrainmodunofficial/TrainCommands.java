package com.portofino.realtrainmodunofficial;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.portofino.realtrainmodunofficial.item.TrainItem;
import com.portofino.realtrainmodunofficial.network.ClientNoticePayload;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import jp.ngt.rtm.entity.RTMEntities;
import jp.ngt.rtm.entity.npc.macro.MacroRecorder;
import jp.ngt.rtm.entity.train.EntityBogie;
import jp.ngt.rtm.entity.train.EntityTrain;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.parts.EntityFloor;
import jp.ngt.rtm.entity.train.parts.EntityVehiclePart;
import jp.ngt.rtm.entity.train.util.FormationManager;
import jp.ngt.rtm.entity.train.util.TrainState;
import jp.ngt.rtm.modelpack.IModelSelector;
import jp.ngt.rtm.modelpack.cfg.TrainConfigAdapter;
import jp.ngt.rtm.modelpack.state.ResourceState;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import jp.ngt.rtm.rail.util.RailMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.ObjIntConsumer;
import java.util.function.Predicate;

@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class TrainCommands {
    private TrainCommands() {
    }

    @SubscribeEvent
    public static void onCommandsRegister(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        registerRtm(dispatcher);
        registerMctrl(dispatcher);
        // 本家は 1 つのコマンドで開始と終了を切り替える。
        dispatcher.register(Commands.literal("trec").executes(ctx -> {
            ServerPlayer player = ctx.getSource().getPlayerOrException();
            return (MacroRecorder.isRecording(player) ? MacroRecorder.stop(player) : MacroRecorder.start(player)) ? 1 : 0;
        }));
    }

    /** 本家 CommandRTM。macro は RTMU で前から使える書き方。 */
    private static void registerRtm(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("rtm")
            .then(op("use1122marker")
                .executes(ctx -> notifyClient(ctx.getSource(), ClientNoticePayload.USE_1122_MARKER, "flip"))
                .then(Commands.argument("value", BoolArgumentType.bool())
                    .executes(ctx -> notifyClient(ctx.getSource(), ClientNoticePayload.USE_1122_MARKER,
                        String.valueOf(BoolArgumentType.getBool(ctx, "value"))))))
            .then(op("flySpeed")
                .then(Commands.argument("speed", FloatArgumentType.floatArg())
                    .executes(ctx -> notifyClient(ctx.getSource(), ClientNoticePayload.FLY_SPEED,
                        String.valueOf(Mth.clamp(FloatArgumentType.getFloat(ctx, "speed"), 0.0F, 10.0F))))))
            .then(op("delRidingFormation").executes(ctx -> deleteRidingFormation(ctx.getSource())))
            .then(op("delAllTrain").executes(ctx -> executeDeleteTrain(ctx.getSource())))
            .then(op("delAlltrain").executes(ctx -> executeDeleteTrain(ctx.getSource())))
            .then(nearby("door", (train, value) -> train.setTrainStateData(TrainState.TrainStateType.State_Door.id, (byte) value)))
            .then(nearby("pan", (train, value) -> train.setTrainStateData(TrainState.TrainStateType.State_Pantograph.id, (byte) value)))
            .then(nearby("speed", (train, value) -> train.setSpeed(value / 72.0F)))
            .then(op("summon")
                .then(Commands.argument("args", StringArgumentType.greedyString())
                    .suggests((ctx, builder) -> suggestWords(builder,
                        List.of("ModelTrain:EC", "ModelTrain:DC", "ModelTrain:CC", "ModelTrain:TC", "ModelTrain:Test")))
                    .executes(ctx -> summon(ctx.getSource(), StringArgumentType.getString(ctx, "args")))))
            .then(Commands.literal("macro")
                .then(Commands.literal("start").executes(ctx -> {
                    if (!MacroRecorder.start(ctx.getSource().getPlayerOrException())) {
                        ctx.getSource().sendFailure(Component.literal("すでに録画中です"));
                    }
                    return 1;
                }))
                .then(Commands.literal("stop").executes(ctx -> {
                    if (!MacroRecorder.stop(ctx.getSource().getPlayerOrException())) {
                        ctx.getSource().sendFailure(Component.literal("録画していません (/rtm macro start)"));
                    }
                    return 1;
                }))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> op(String name) {
        return Commands.literal(name).requires(source -> source.hasPermission(2));
    }

    /** 実行者から 16 ブロック以内の列車全部に効くコマンド */
    private static LiteralArgumentBuilder<CommandSourceStack> nearby(String name, ObjIntConsumer<EntityTrainBase> action) {
        return op(name).then(Commands.argument("value", IntegerArgumentType.integer()).executes(ctx -> {
            ServerPlayer player = ctx.getSource().getPlayerOrException();
            int value = IntegerArgumentType.getInteger(ctx, "value");
            List<EntityTrainBase> trains = player.level().getEntitiesOfClass(EntityTrainBase.class,
                AABB.ofSize(player.position(), 32.0D, 32.0D, 32.0D));
            trains.forEach(train -> action.accept(train, value));
            return trains.size();
        }));
    }

    private static int notifyClient(CommandSourceStack source, String notice, String value) throws CommandSyntaxException {
        PacketDistributor.sendToPlayer(source.getPlayerOrException(), new ClientNoticePayload(notice, value));
        return 1;
    }

    private static int deleteRidingFormation(CommandSourceStack source) throws CommandSyntaxException {
        if (!(source.getPlayerOrException().getVehicle() instanceof EntityTrainBase riding) || riding.getFormation() == null) {
            return 0;
        }
        List<EntityTrainBase> trains = riding.getFormation().getTrainStream().toList();
        trains.forEach(Entity::discard);
        reply(source, "Deleted " + trains.size() + "trains.");
        return trains.size();
    }

    private static void reply(CommandSourceStack source, String text) {
        source.sendSuccess(() -> Component.literal(text), false);
    }

    /** summon <ModelTrain:種別> <モデル名> <x> <y> <z> [yaw] [NBT] */
    private static int summon(CommandSourceStack source, String line) {
        String[] args = line.trim().split(" +", 7);
        if (args.length < 5) {
            source.sendFailure(Component.literal("/rtm summon <ModelTrain:EC> <model> <x> <y> <z> [yaw] [nbt]"));
            return 0;
        }
        String type = args[0];
        if (!type.startsWith("ModelTrain:")) {
            source.sendFailure(Component.literal("Type named " + type + " not found."));
            return 0;
        }
        String subType = type.substring("ModelTrain:".length());
        TrainItem.Category category = switch (subType) {
            case "CC" -> TrainItem.Category.FREIGHT;
            case "TC" -> TrainItem.Category.TANKER;
            case "EC" -> TrainItem.Category.ELECTRIC;
            case "DC" -> TrainItem.Category.DIESEL;
            case "Test" -> TrainItem.Category.TEST;
            default -> null;
        };
        if (category == null) {
            source.sendFailure(Component.literal("SubType named " + subType + " not found."));
            return 0;
        }
        BlockPos pos;
        float wantedYaw;
        try {
            pos = new BlockPos(Integer.parseInt(args[2]), Integer.parseInt(args[3]), Integer.parseInt(args[4]));
            wantedYaw = args.length > 5 ? Float.parseFloat(args[5]) : 0.0F;
        } catch (NumberFormatException e) {
            source.sendFailure(Component.translatable("commands.summon.invalidPosition"));
            return 0;
        }
        CompoundTag nbt = new CompoundTag();
        if (args.length > 6) {
            try {
                nbt = TagParser.parseTag(args[6]);
            } catch (CommandSyntaxException e) {
                source.sendFailure(Component.literal(e.getMessage()));
                return 0;
            }
        }
        VehicleDefinition definition = VehicleRegistry.getById(args[1]);
        if (!TrainItem.accepts(category, definition)) {
            source.sendFailure(Component.literal("Model named " + args[1] + " not found in " + type + "."));
            return 0;
        }
        ServerLevel level = source.getLevel();
        Entity sender = source.getEntity();
        RailMap rail = TileEntityLargeRailBase.getRailMapFromCoordinates(level, sender, pos.getX(), pos.getY(), pos.getZ());
        if (rail == null) {
            source.sendFailure(Component.literal("Rail not found."));
            return 0;
        }
        float reach = TrainConfigAdapter.get(definition.getId()).trainDistance + 4.0F;
        for (Entity entity : level.getEntities(sender, new AABB(pos).inflate(16.0D, 4.0D, 16.0D))) {
            if ((entity instanceof EntityTrainBase || entity instanceof EntityBogie || entity instanceof EntityVehiclePart)
                    && entity.distanceToSqr(pos.getX(), pos.getY(), pos.getZ()) < reach * reach
                    && rail.equals(TileEntityLargeRailBase.getRailMapFromCoordinates(level, sender,
                        entity.getX(), entity.getY(), entity.getZ()))) {
                source.sendFailure(Component.translatable("commands.summon.failed"));
                source.sendFailure(Component.translatable("message.realtrainmodunofficial.train.already_exists"));
                return 0;
            }
        }
        int split = 128;
        int index = rail.getNearlestPoint(split, pos.getX() + 0.5D, pos.getZ() + 0.5D);
        float railYaw = Mth.wrapDegrees(rail.getRailYaw(split, index));
        float yaw = EntityBogie.fixBogieYaw(wantedYaw, railYaw);
        float pitch = EntityBogie.fixBogiePitch(rail.getRailPitch(split, index), railYaw, yaw);
        double[] point = rail.getRailPos(split, index);
        EntityTrain train = new EntityTrain(RTMEntities.TRAIN.get(), level);
        train.moveTo(point[1], rail.getRailHeight(split, index) + EntityTrainBase.TRAIN_HEIGHT, point[0], yaw, pitch);
        train.getResourceState().readFromNBT(nbt);
        train.setModelName(definition.getId());
        train.spawnTrain(level);
        train.onModelChanged();
        source.sendSuccess(() -> Component.translatable("commands.summon.success", train.getDisplayName()), true);
        return 1;
    }

    /** 最後の単語だけを補完する。 */
    @SafeVarargs
    private static CompletableFuture<Suggestions> suggestWords(SuggestionsBuilder builder, List<String> first,
                                                               List<String>... rest) {
        String typed = builder.getRemaining();
        int start = typed.lastIndexOf(' ') + 1;
        int word = (int) typed.chars().filter(c -> c == ' ').count();
        List<String> choices = word == 0 ? first : word <= rest.length ? rest[word - 1] : List.of();
        return SharedSuggestionProvider.suggest(choices, builder.createOffset(builder.getStart() + start));
    }

    /** 本家 CommandMCtrl。"@a" や "dm:名前" を引用符なしで書けるよう、引数は自前で分ける。 */
    private static void registerMctrl(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("mctrl")
            .executes(ctx -> mctrlHelp(ctx.getSource()))
            .then(Commands.argument("args", StringArgumentType.greedyString())
                .suggests((ctx, builder) -> suggestWords(builder, List.of("@a", "@n", "@r:", "@s", "help"),
                    List.of("notch", "dir", "dm:", "state:")))
                .executes(ctx -> mctrl(ctx.getSource(), StringArgumentType.getString(ctx, "args")))));
    }

    private static int mctrlHelp(CommandSourceStack source) {
        reply(source, "Target filter -> @a...all, @n...nearest, @r:00...range, or name");
        reply(source, "mctrl <train> notch <-8 ~ 5>");
        reply(source, "mctrl <train> dir <0 or 1>");
        reply(source, "mctrl <?> dm:<data name> <(type)value>");
        reply(source, "mctrl <train> state:<data name> <value>");
        return 1;
    }

    private static int mctrl(CommandSourceStack source, String line) {
        String[] args = line.trim().split(" +", 3);
        if (args[0].equals("help")) {
            return mctrlHelp(source);
        }
        if (args.length < 3) {
            source.sendFailure(Component.literal("Invalid command."));
            return 0;
        }
        String order = args[1];
        String value = args[2];
        // 以前の RTMU の書き方 "dm 名前 値" / "state 種類 値" も受け付ける。
        if (order.equals("dm") || order.equals("state")) {
            String[] pair = value.split(" +", 2);
            if (pair.length < 2) {
                source.sendFailure(Component.literal("Invalid command."));
                return 0;
            }
            order = order + ":" + pair[0];
            value = pair[1];
        }
        Predicate<Entity> filter;
        Predicate<Entity> action;
        String text = value;
        try {
            if (order.equals("notch")) {
                int notch = Integer.parseInt(value);
                filter = EntityTrainBase.class::isInstance;
                action = entity -> ((EntityTrainBase) entity).setNotch(notch);
            } else if (order.equals("dir")) {
                int dir = Integer.parseInt(value);
                filter = EntityTrainBase.class::isInstance;
                action = entity -> {
                    ((EntityTrainBase) entity).setTrainDirection(dir);
                    return true;
                };
            } else if (order.startsWith("dm:")) {
                String name = order.substring(3);
                filter = entity -> entity instanceof IModelSelector selector && selector.getResourceState() instanceof ResourceState;
                action = entity -> {
                    if (((ResourceState) ((IModelSelector) entity).getResourceState()).getDataMap().set(name, text, 3)) {
                        return true;
                    }
                    source.sendFailure(Component.literal("[" + name + "] is not key."));
                    return false;
                };
            } else if (order.startsWith("state:")) {
                TrainState state = TrainState.valueOf(value);
                TrainState.TrainStateType type = TrainState.TrainStateType.valueOf(order.substring(6));
                filter = EntityTrainBase.class::isInstance;
                action = entity -> {
                    ((EntityTrainBase) entity).setTrainStateData(type.id, state.data);
                    return true;
                };
            } else {
                source.sendFailure(Component.literal("Target not found."));
                return 0;
            }
        } catch (IllegalArgumentException e) {
            source.sendFailure(Component.literal("Illegal argument."));
            return 0;
        }
        List<Entity> targets = resolveTargets(source, args[0], filter);
        if (targets.isEmpty()) {
            source.sendFailure(Component.literal("Target not found."));
            return 0;
        }
        return (int) targets.stream().filter(action).count();
    }

    private static List<Entity> resolveTargets(CommandSourceStack source, String target, Predicate<Entity> filter) {
        if (target.equals("@s")) {
            Entity sender = source.getEntity();
            Entity riding = sender == null ? null : sender.getVehicle();
            return riding != null && filter.test(riding) ? List.of(riding) : List.of();
        }
        List<Entity> all = new ArrayList<>();
        for (Entity entity : source.getLevel().getAllEntities()) {
            if (entity.isAlive() && filter.test(entity)) {
                all.add(entity);
            }
        }
        Vec3 pos = source.getPosition();
        if (target.equals("@a")) {
            return all;
        }
        if (target.equals("@n")) {
            return all.stream().min(Comparator.comparingDouble(entity -> entity.distanceToSqr(pos))).map(List::of).orElse(List.of());
        }
        if (target.startsWith("@r:")) {
            double range;
            try {
                range = Double.parseDouble(target.substring(3));
            } catch (NumberFormatException e) {
                return List.of();
            }
            all.removeIf(entity -> entity.distanceToSqr(pos) > range * range);
            return all;
        }
        all.removeIf(entity -> !entity.getName().getString().equals(target));
        return all;
    }

    private static int executeDeleteTrain(CommandSourceStack source) {
        int trains = 0;
        List<Entity> targets = new ArrayList<>();
        for (ServerLevel level : source.getServer().getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof EntityTrainBase) {
                    trains++;
                    targets.add(entity);
                } else if (entity instanceof EntityBogie || entity instanceof EntityFloor) {
                    targets.add(entity);
                }
            }
        }
        targets.forEach(Entity::discard);
        int formations = FormationManager.getInstance().clearFormations();
        reply(source, "Deleted " + trains + "trains.");
        reply(source, "Deleted " + targets.size() + "entities.");
        reply(source, "Deleted " + formations + "formations.");
        return trains;
    }
}
