package jp.ngt.ngtlib.command;

import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.util.Usage;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

/** /usage (1.12.2)。手の物の説明を出す */
public class CommandUsage extends LegacyCommand {
    public CommandUsage() {
        super("usage", "commands.usage.usage", 0);
    }

    @Override
    public void func_71515_b(Object sender, String[] args) {
        CommandSourceStack source = source(sender);
        if (source != null && source.getPlayer() != null) {
            Usage.INSTANCE.requestUsage(source.getPlayer());
        }
    }

    public static void showUsage() {
        NGTLog.showChatMessage(Component.translatable("message.usage").withStyle(ChatFormatting.RED));
    }
}
