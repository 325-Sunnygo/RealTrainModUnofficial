package jp.ngt.mccompat.command;

import net.minecraft.network.chat.Component;

/** 旧 CommandException と、その子 */
public class CommandException extends RuntimeException {
    private final Object[] arguments;

    public CommandException(String message, Object... arguments) {
        super(Component.translatable(message, arguments).getString());
        this.arguments = arguments;
    }

    public Object[] func_74844_a() {
        return this.arguments;
    }
}
