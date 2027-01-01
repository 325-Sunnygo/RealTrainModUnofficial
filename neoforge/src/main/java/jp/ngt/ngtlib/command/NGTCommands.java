package jp.ngt.ngtlib.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import jp.ngt.ngtlib.item.ItemProtectionKey;
import jp.ngt.ngtlib.util.NGTCertificate;
import jp.ngt.ngtlib.util.PermissionManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** /permit・/protect・/ngt */
public final class NGTCommands {
    private interface Change {
        void apply(CommandSourceStack source, String player, String category);
    }

    private NGTCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("permit").requires(source -> source.hasPermission(3))
            .executes(ctx -> usage(ctx.getSource()))
            .then(change("add", PermissionManager.INSTANCE::addPermission))
            .then(change("remove", PermissionManager.INSTANCE::removePermission))
            .then(Commands.literal("list").executes(ctx -> {
                PermissionManager.INSTANCE.showPermissionList(ctx.getSource());
                return 1;
            }))
            .then(Commands.literal("myname").executes(ctx -> say(ctx.getSource(), "My name is " + ctx.getSource().getTextName()))));
        dispatcher.register(Commands.literal("protect").requires(source -> source.hasPermission(3))
            .executes(ctx -> say(ctx.getSource(), "Invalid command"))
            .then(Commands.argument("code", StringArgumentType.greedyString()).executes(ctx -> {
                String code = StringArgumentType.getString(ctx, "code").split(" ")[0];
                ctx.getSource().getPlayerOrException().spawnAtLocation(ItemProtectionKey.getKey(code), 0.5F);
                return say(ctx.getSource(), "Give Key [" + code + "]");
            })));
        dispatcher.register(Commands.literal("ngt")
            .executes(ctx -> say(ctx.getSource(), "commands.ngt.invalid_command"))
            .then(Commands.argument("key", StringArgumentType.word()).executes(ctx ->
                NGTCertificate.registerKey(ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "key")) ? 1 : 0)));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> change(String name, Change change) {
        ArgumentBuilder<CommandSourceStack, ?> category = Commands.argument("category", StringArgumentType.greedyString())
            .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(PermissionManager.INSTANCE.getPermissionList(), builder))
            .executes(ctx -> {
                change.apply(ctx.getSource(), StringArgumentType.getString(ctx, "player"), StringArgumentType.getString(ctx, "category"));
                return 1;
            });
        return Commands.literal(name).then(Commands.argument("player", StringArgumentType.word())
            .suggests((ctx, builder) -> {
                List<String> names = new ArrayList<>(List.of(ctx.getSource().getServer().getPlayerNames()));
                names.add("-all");
                return SharedSuggestionProvider.suggest(names, builder);
            }).then(category));
    }

    private static int usage(CommandSourceStack source) {
        for (String line : new String[]{"add <player> <category>", "remove <player> <category>", "list", "myname"}) {
            say(source, "/permit " + line);
        }
        return 0;
    }

    private static int say(CommandSourceStack source, String message) {
        source.sendSystemMessage(Component.translatable(message));
        return 1;
    }
}
