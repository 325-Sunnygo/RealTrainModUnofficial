package jp.ngt.mccompat.tileentity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.Level;

/** 旧 CommandBlockLogic */
@SuppressWarnings("unused")
public final class CommandBlockLogic {
    public final BaseCommandBlock logic;

    public CommandBlockLogic(BaseCommandBlock logic) {
        this.logic = logic;
    }

    /** getCommand */
    public String func_145753_i() { return this.logic.getCommand(); }
    public String getCommand() { return this.logic.getCommand(); }
    public String getField_145763_e() { return this.logic.getCommand(); }

    /** setCommand, setName */
    public void func_145752_a(String command) { this.logic.setCommand(command); }
    public void func_145754_b(String name) { this.logic.setCustomName(Component.literal(name)); }
    public String func_70005_c_() { return this.logic.getName().getString(); }
    public Component func_145748_c_() { return this.logic.getName(); }

    /** getSuccessCount, getLastOutput */
    public int func_145760_g() { return this.logic.getSuccessCount(); }
    public void func_184167_a(int count) { this.logic.setSuccessCount(count); }
    public Component func_145749_h() { return this.logic.getLastOutput(); }
    public void func_145750_b(Component text) { this.logic.setLastOutput(text); }
    public void func_145747_a(Component text) { this.logic.sendSystemMessage(text); }
    public void func_175573_a(boolean track) { this.logic.setTrackOutput(track); }
    public boolean func_175571_m() { return this.logic.isTrackOutput(); }
    public boolean func_174792_t_() { return this.logic.acceptsSuccess(); }

    /** trigger, updateCommand */
    public boolean func_145755_a(Level world) { return this.logic.performCommand(world); }
    public void func_145756_e() { this.logic.onUpdated(); }

    public boolean func_70003_b(int level, String command) { return level <= 2; }
    public boolean func_175574_a(Player player) { return this.logic.usedBy(player).consumesAction(); }

    public CompoundTag func_189510_a(CompoundTag tag) { return this.logic.save(tag, this.logic.getLevel().registryAccess()); }
    public void func_145758_a(CompoundTag tag) { this.func_189510_a(tag); }
    public void func_145759_b(CompoundTag tag) { this.logic.load(tag, this.logic.getLevel().registryAccess()); }

    @Override
    public String toString() { return this.logic.getCommand(); }
}
