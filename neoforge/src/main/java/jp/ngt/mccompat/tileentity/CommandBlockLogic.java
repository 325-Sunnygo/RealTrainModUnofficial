package jp.ngt.mccompat.tileentity;

/** 旧 CommandBlockLogic */
@SuppressWarnings("unused")
public final class CommandBlockLogic {

    public final String Command;
    public final String field_145763_e;

    public CommandBlockLogic(String command) {
        this.Command = command == null ? "" : command;
        this.field_145763_e = this.Command;
    }

    /** getCommand */
    public String func_145753_i() {
        return this.Command;
    }

    public String getCommand() {
        return this.Command;
    }

    @Override
    public String toString() {
        return this.Command;
    }
}
