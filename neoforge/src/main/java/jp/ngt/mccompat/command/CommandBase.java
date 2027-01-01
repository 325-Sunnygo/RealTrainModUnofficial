package jp.ngt.mccompat.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import jp.ngt.mccompat.LegacyItemForms;
import jp.ngt.ngtlib.command.LegacyCommand;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/** 旧 CommandBase。スクリプトが継承して、registerCommand で足す */
public abstract class CommandBase extends LegacyCommand {
    private static final String REST = "args";

    public CommandBase() {
        super("", "", 4);
    }

    /** getCommandAliases */
    public List<?> func_71514_a() {
        return List.of();
    }

    /** canCommandSenderUseCommand (1.7.10) */
    public boolean func_71519_b(Object sender) {
        CommandSourceStack source = source(sender);
        return source != null && source.hasPermission(this.func_82362_a());
    }

    /** checkPermission (1.12.2) */
    public boolean func_184882_a(Object server, Object sender) {
        return this.func_71519_b(sender);
    }

    /** 中身は子が書く */
    @Override
    public void func_71515_b(Object sender, String[] args) {
    }

    @Override
    public List<String> func_71516_a(Object sender, String[] args) {
        return List.of();
    }

    public final void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        this.register(dispatcher, this.func_71517_b());
        for (Object alias : this.func_71514_a() == null ? List.of() : this.func_71514_a()) {
            this.register(dispatcher, alias.toString());
        }
    }

    private void register(CommandDispatcher<CommandSourceStack> dispatcher, String name) {
        dispatcher.register(Commands.literal(name).requires(source -> source.hasPermission(this.func_82362_a()))
            .executes(context -> this.run(context, new String[0]))
            .then(Commands.argument(REST, StringArgumentType.greedyString())
                .suggests((context, builder) -> {
                    String typed = builder.getRemaining();
                    int word = typed.lastIndexOf(' ') + 1;
                    List<String> found = this.func_184883_a(context.getSource().getServer(), sender(context.getSource()), typed.split(" ", -1), null);
                    var at = builder.createOffset(builder.getStart() + word);
                    if (found != null) {
                        found.forEach(at::suggest);
                    }
                    return at.buildFuture();
                })
                .executes(context -> this.run(context, StringArgumentType.getString(context, REST).split(" ")))));
    }

    private int run(CommandContext<CommandSourceStack> context, String[] args) {
        try {
            this.func_184881_a(context.getSource().getServer(), sender(context.getSource()), args);
            return 1;
        } catch (CommandException e) {
            context.getSource().sendFailure(Component.literal(e.getMessage()).withStyle(ChatFormatting.RED));
            return 0;
        }
    }

    private static Object sender(CommandSourceStack source) {
        return source.getEntity() != null ? source.getEntity() : source.getServer();
    }

    private static double number(String text, double min, double max) {
        double value;
        try {
            value = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new CommandException("commands.generic.num.invalid", text);
        }
        if (value < min || value > max) {
            throw new CommandException(value < min ? "commands.generic.num.tooSmall" : "commands.generic.num.tooBig", text, value < min ? min : max);
        }
        return value;
    }

    private static int whole(String text, int min, int max) {
        if (!text.matches("[+-]?\\d+")) {
            throw new CommandException("commands.generic.num.invalid", text);
        }
        return (int) number(text, min, max);
    }

    /** parseInt (1.7.10) */
    public static int func_71526_a(Object sender, String text) {
        return whole(text, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    public static int func_71528_a(Object sender, String text, int min) {
        return whole(text, min, Integer.MAX_VALUE);
    }

    public static int func_71532_a(Object sender, String text, int min, int max) {
        return whole(text, min, max);
    }

    /** parseInt (1.12.2) */
    public static int func_175755_a(String text) {
        return whole(text, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    public static int func_180528_a(String text, int min) {
        return whole(text, min, Integer.MAX_VALUE);
    }

    public static int func_175764_a(String text, int min, int max) {
        return whole(text, min, max);
    }

    /** parseDouble */
    public static double func_82363_b(Object sender, String text) {
        return number(text, -Double.MAX_VALUE, Double.MAX_VALUE);
    }

    public static double func_175765_c(String text) {
        return number(text, -Double.MAX_VALUE, Double.MAX_VALUE);
    }

    public static double func_180526_a(String text, double min) {
        return number(text, min, Double.MAX_VALUE);
    }

    public static double func_175756_a(String text, double min, double max) {
        return number(text, min, max);
    }

    /** parseBoolean */
    public static boolean func_110662_c(Object sender, String text) {
        return func_180527_d(text);
    }

    public static boolean func_180527_d(String text) {
        return switch (text) {
            case "true", "1" -> true;
            case "false", "0" -> false;
            default -> throw new CommandException("commands.generic.boolean.invalid", text);
        };
    }

    /** getCommandSenderAsPlayer */
    public static ServerPlayer func_71521_c(Object sender) {
        CommandSourceStack source = source(sender);
        if (source == null || source.getPlayer() == null) {
            throw new CommandException("You must specify which player you wish to perform this action on.");
        }
        return source.getPlayer();
    }

    /** getPlayer (1.7.10) */
    public static ServerPlayer func_82359_c(Object sender, String name) {
        CommandSourceStack source = source(sender);
        ServerPlayer found = null;
        try {
            if (source != null) {
                found = new net.minecraft.commands.arguments.selector.EntitySelectorParser(new com.mojang.brigadier.StringReader(name), true).parse().findPlayers(source).stream().findFirst().orElse(null);
            }
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException ignored) {
            // 下で「居ない」になる
        }
        if (found == null) {
            throw new CommandException("commands.generic.player.notFound", name);
        }
        return found;
    }

    /** getPlayer (1.12.2) */
    public static ServerPlayer func_184888_a(Object server, Object sender, String name) {
        return func_82359_c(sender, name);
    }

    /** getItemByText・getBlockByText */
    public static Item func_147179_f(Object sender, String name) {
        Item item = LegacyItemForms.item(name);
        if (item == null) {
            throw new CommandException("commands.give.item.notFound", name);
        }
        return item;
    }

    public static Block func_147180_g(Object sender, String name) {
        Block block = jp.ngt.mccompat.LegacyBlockNames.block(name);
        if (block == null) {
            throw new CommandException("commands.give.block.notFound", name);
        }
        return block;
    }

    /** func_82360_a: 空白でつなぐ */
    public static String func_82360_a(Object sender, String[] words, int from) {
        return String.join(" ", Arrays.copyOfRange(words, from, words.length));
    }

    /** joinNiceString */
    public static String func_71527_a(Object[] words) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            text.append(i == 0 ? "" : i == words.length - 1 ? " and " : ", ").append(words[i]);
        }
        return text.toString();
    }

    /** doesStringStartWith */
    public static boolean func_71523_a(String typed, String word) {
        return word.regionMatches(true, 0, typed, 0, typed.length());
    }

    /** getListOfStringsMatchingLastWord */
    public static List<String> func_71530_a(String[] args, String... words) {
        return func_175762_a(args, Arrays.asList(words));
    }

    public static List<String> func_71531_a(String[] args, Iterable<?> words) {
        List<Object> all = new java.util.ArrayList<>();
        words.forEach(all::add);
        return func_175762_a(args, all);
    }

    public static List<String> func_175762_a(String[] args, Collection<?> words) {
        return words.stream().map(String::valueOf).filter(word -> func_71523_a(args[args.length - 1], word)).toList();
    }

    /** notifyOperators */
    public static void func_152373_a(Object sender, Object command, String key, Object... arguments) {
        CommandSourceStack source = source(sender);
        if (source != null) {
            source.sendSuccess(() -> Component.translatable(key, arguments), true);
        }
    }

    public static void func_152374_a(Object sender, Object command, int flags, String key, Object... arguments) { func_152373_a(sender, command, key, arguments); }

    /** setCommandListener */
    public static void func_71529_a(Object listener) { }

    /** isUsernameIndex */
    public boolean func_82358_a(String[] args, int index) { return false; }

    /** parseLong */
    public static long func_175766_b(String text) { return func_175760_a(text, Long.MIN_VALUE, Long.MAX_VALUE); }

    public static long func_175760_a(String text, long min, long max) {
        long value;
        try {
            value = Long.parseLong(text);
        } catch (NumberFormatException e) {
            throw new CommandException("commands.generic.num.invalid", text);
        }
        if (value < min || value > max) {
            throw new CommandException(value < min ? "commands.generic.num.tooSmall" : "commands.generic.num.tooBig", text, value < min ? min : max);
        }
        return value;
    }

    /** parseDouble (1.7.10: 送り手も渡す) */
    public static double func_110664_a(Object sender, String text, double min) { return number(text, min, Double.MAX_VALUE); }

    public static double func_110661_a(Object sender, String text, double min, double max) { return number(text, min, max); }

    /** parseDouble: ~ は基準から。center なら整数を真ん中へ */
    public static double func_175761_b(double base, String text, boolean center) { return func_175769_b(base, text, -30000000, 30000000, center); }

    public static double func_175769_b(double base, String text, int min, int max, boolean center) {
        boolean relative = text.startsWith("~");
        String rest = relative ? text.substring(1) : text;
        double value = relative ? base : 0.0D;
        if (!relative || !rest.isEmpty()) {
            value += number(rest, -Double.MAX_VALUE, Double.MAX_VALUE) + (center && !relative && !rest.contains(".") ? 0.5D : 0.0D);
        }
        if ((min != 0 || max != 0) && (value < min || value > max)) {
            throw new CommandException(value < min ? "commands.generic.num.tooSmall" : "commands.generic.num.tooBig", value, value < min ? min : max);
        }
        return value;
    }

    public static double func_110665_a(Object sender, double base, String text, int min, int max) { return Math.clamp(func_175761_b(base, text, true), min, max); }

    /** clamp_coord */
    public static double func_110666_a(Object sender, double base, String text) { return func_175761_b(base, text, true); }

    /** CoordinateArg: 結果, 足した分, ~ か */
    public record CoordinateArg(double func_179628_a, double func_179629_b, boolean func_179630_c) {
    }

    public static CoordinateArg func_175770_a(double base, String text, boolean center) { return func_175767_a(base, text, -30000000, 30000000, center); }

    public static CoordinateArg func_175767_a(double base, String text, int min, int max, boolean center) {
        boolean relative = text.startsWith("~");
        double result = func_175769_b(base, text, min, max, center);
        return new CoordinateArg(result, relative ? result - base : result, relative);
    }

    /** parseBlockPos */
    public static net.minecraft.core.BlockPos func_175757_a(Object sender, String[] args, int from, boolean center) {
        var at = source(sender).getPosition();
        return net.minecraft.core.BlockPos.containing(func_175769_b(at.x, args[from], -30000000, 30000000, center),
            func_175769_b(at.y, args[from + 1], -64, 320, false), func_175769_b(at.z, args[from + 2], -30000000, 30000000, center));
    }

    private static List<? extends net.minecraft.world.entity.Entity> find(Object sender, String name) {
        try {
            return new net.minecraft.commands.arguments.selector.EntitySelectorParser(new com.mojang.brigadier.StringReader(name), true).parse().findEntities(source(sender));
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            return List.of();
        }
    }

    /** getPlayers, getEntityList, getEntity */
    public static List<ServerPlayer> func_193513_a(Object server, Object sender, String name) {
        return find(sender, name).stream().filter(ServerPlayer.class::isInstance).map(ServerPlayer.class::cast).toList();
    }

    public static List<net.minecraft.world.entity.Entity> func_184890_c(Object server, Object sender, String name) { return List.copyOf(find(sender, name)); }

    public static net.minecraft.world.entity.Entity func_184885_b(Object server, Object sender, String name) {
        return find(sender, name).stream().findFirst().orElseThrow(() -> new CommandException("commands.generic.entity.notFound", name));
    }

    public static net.minecraft.world.entity.Entity func_184884_a(Object server, Object sender, String name, Class<?> type) {
        return find(sender, name).stream().filter(type::isInstance).findFirst().orElseThrow(() -> new CommandException("commands.generic.entity.notFound", name));
    }

    /** getPlayerName, getEntityName */
    public static String func_96332_d(Object sender, String name) { return func_82359_c(sender, name).getScoreboardName(); }

    public static String func_184886_d(Object server, Object sender, String name) { return func_96332_d(sender, name); }

    public static String func_184891_e(Object server, Object sender, String name) { return func_184885_b(server, sender, name).getScoreboardName(); }

    /** entityToNBT */
    public static net.minecraft.nbt.CompoundTag func_184887_a(net.minecraft.world.entity.Entity entity) {
        return entity.saveWithoutId(new net.minecraft.nbt.CompoundTag());
    }

    /** getChatComponentFromNthArg */
    public static Component func_147178_a(Object sender, String[] args, int from) { return func_147176_a(sender, args, from, false); }

    public static Component func_147176_a(Object sender, String[] args, int from, boolean selectors) { return Component.literal(func_180529_a(args, from)); }

    /** buildString */
    public static String func_180529_a(String[] args, int from) { return func_82360_a(null, args, from); }

    /** join, joinNiceString */
    public static Component func_180530_a(List<? extends Component> parts) {
        var text = Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            text.append(i == 0 ? "" : i == parts.size() - 1 ? " and " : ", ").append(parts.get(i));
        }
        return text;
    }

    public static Component func_147177_a(Component... parts) { return func_180530_a(List.of(parts)); }

    public static String func_96333_a(Collection<?> words) { return func_71527_a(words.toArray()); }

    /** getTabCompletionCoordinate */
    public static List<String> func_175771_a(String[] args, int from, net.minecraft.core.BlockPos pos) {
        int index = args.length - 1 - from;
        return pos == null ? List.of("~") : index < 0 || index > 2 ? List.of() : List.of(String.valueOf(index == 0 ? pos.getX() : index == 1 ? pos.getY() : pos.getZ()));
    }

    public static List<String> func_181043_b(String[] args, int from, net.minecraft.core.BlockPos pos) {
        int index = args.length - 1 - from;
        return pos == null ? List.of("~") : index < 0 || index > 1 ? List.of() : List.of(String.valueOf(index == 0 ? pos.getX() : pos.getZ()));
    }

    /** convertArgToBlockState: 番号か「名前=値」 */
    public static net.minecraft.world.level.block.state.BlockState func_190794_a(Block block, String text) {
        if (text.matches("\\d+")) {
            return jp.ngt.mccompat.init.Blocks.stateFor(block, Integer.parseInt(text));
        }
        try {
            String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).toString();
            return net.minecraft.commands.arguments.blocks.BlockStateParser.parseForBlock(net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(),
                text.equals("default") ? id : id + "[" + text + "]", false).blockState();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            throw new CommandException("commands.generic.blockstate.invalid", text, block);
        }
    }

    public static java.util.function.Predicate<net.minecraft.world.level.block.state.BlockState> func_190791_b(Block block, String text) {
        if (text.equals("*") || text.equals("-1")) {
            return state -> state.is(block);
        }
        var wanted = func_190794_a(block, text);
        return state -> state == wanted;
    }
}
