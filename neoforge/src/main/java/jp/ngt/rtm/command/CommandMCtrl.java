package jp.ngt.rtm.command;

import jp.ngt.ngtlib.command.LegacyCommand;

/** /mctrl */
public class CommandMCtrl extends LegacyCommand {
    public CommandMCtrl() {
        super("mctrl", "commands.mctrl.usage", 0);
    }
}
