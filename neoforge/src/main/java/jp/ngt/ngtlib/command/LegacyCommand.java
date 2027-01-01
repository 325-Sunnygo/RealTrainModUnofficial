package jp.ngt.ngtlib.command;

import jp.ngt.mccompat.EntityCompatUtil;
import jp.ngt.mccompat.tileentity.TileEntityCommandBlock;
import jp.ngt.ngtlib.block.BlockUtil;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.List;

/** 旧 CommandBase。中身は今のコマンドに任せる */
public abstract class LegacyCommand {
    private final String name;
    private final String usage;
    private final int permission;

    protected LegacyCommand(String name, String usage, int permission) {
        this.name = name;
        this.usage = usage;
        this.permission = permission;
    }

    /** getCommandName */
    public String func_71517_b() {
        return this.name;
    }

    /** getCommandUsage */
    public String func_71518_a(Object sender) {
        return this.usage;
    }

    /** getRequiredPermissionLevel */
    public int func_82362_a() {
        return this.permission;
    }

    /** processCommand (1.7.10) */
    public void func_71515_b(Object sender, String[] args) {
        CommandSourceStack source = source(sender);
        if (source != null) {
            source.getServer().getCommands().performPrefixedCommand(source,
                args.length == 0 ? this.name : this.name + " " + String.join(" ", args));
        }
    }

    /** execute (1.12.2) */
    public void func_184881_a(Object server, Object sender, String[] args) {
        this.func_71515_b(sender, args);
    }

    /** 補完 (1.7.10) */
    public List<String> func_71516_a(Object sender, String[] args) {
        CommandSourceStack source = source(sender);
        if (source == null) {
            return List.of();
        }
        var dispatcher = source.getServer().getCommands().getDispatcher();
        List<String> result = new ArrayList<>();
        dispatcher.getCompletionSuggestions(dispatcher.parse(this.name + " " + String.join(" ", args), source)).join()
            .getList().forEach(suggestion -> result.add(suggestion.getText()));
        return result;
    }

    /** 補完 (1.12.2) */
    public List<String> func_184883_a(Object server, Object sender, String[] args, Object pos) {
        return this.func_71516_a(sender, args);
    }

    /** 旧 ICommandSender → 今の出し手 */
    public static CommandSourceStack source(Object sender) {
        if (sender instanceof CommandSourceStack stack) {
            return stack;
        }
        if (sender instanceof MinecraftServer server) {
            return server.createCommandSourceStack();
        }
        if (sender instanceof TileEntityCommandBlock command) {
            return command.blockEntity.getCommandBlock().createCommandSourceStack();
        }
        Entity entity = EntityCompatUtil.unwrapEntity(sender);
        if (entity != null) {
            return entity.level() instanceof ServerLevel ? entity.createCommandSourceStack() : null;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server != null && BlockUtil.toLevel(sender) instanceof ServerLevel level
            ? server.createCommandSourceStack().withLevel(level) : null;
    }
}
