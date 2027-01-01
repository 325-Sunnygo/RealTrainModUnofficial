package jp.ngt.rtm.command;

import jp.ngt.ngtlib.command.LegacyCommand;

/** /rtm */
public class CommandRTM extends LegacyCommand {
    public CommandRTM() {
        super("rtm", "commands.rtm.usage", 2);
    }
}
