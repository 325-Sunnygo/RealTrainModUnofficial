package jp.ngt.rtm.command;

import jp.ngt.ngtlib.command.LegacyCommand;

/** /trec */
public class CommandTRec extends LegacyCommand {
    public CommandTRec() {
        super("trec", "commands.trec.usage", 0);
    }
}
