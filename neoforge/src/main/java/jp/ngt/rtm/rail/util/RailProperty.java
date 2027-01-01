package jp.ngt.rtm.rail.util;

import com.portofino.realtrainmodunofficial.rail.RailRegistry;
import com.portofino.realtrainmodunofficial.script.legacy.LegacyBlockMembers;
import jp.ngt.mccompat.LegacyBlockIds;
import jp.ngt.mccompat.LegacyBlockNames;
import jp.ngt.mccompat.nbt.NBTTagCompound;
import jp.ngt.rtm.modelpack.modelset.ModelSetRail;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Objects;

/** レールの種類と道床 */
public final class RailProperty {
    /** 定義が無い時 */
    private static final ModelSetRail DUMMY = new ModelSetRail();

    public final String railModel;
    /** 本家と同じブロックとメタ値の組 (灰色の絨毯 = 絨毯 + 7) */
    public final Block block;
    public final int blockMetadata;
    public final float blockHeight;
    public final boolean autoSplit;
    public final String unlocalizedName;
    private final BlockState state;

    public RailProperty(String par1, Block par2, int par3, float par4) {
        this(par1, par2, par3, par4, true);
    }

    public RailProperty(String par1, Block par2, int par3, float par4, boolean autoSplit) {
        this.railModel = par1;
        this.state = jp.ngt.mccompat.init.Blocks.stateFor(par2, par3);
        Block base = LegacyBlockIds.canonical(this.state.getBlock());
        int meta = jp.ngt.mccompat.init.Blocks.metaOf(this.state);
        boolean legacy = base != null && base != par2 && jp.ngt.mccompat.init.Blocks.stateFor(base, meta) == this.state;
        this.block = legacy ? base : par2;
        this.blockMetadata = legacy ? meta : par3;
        this.blockHeight = (par4 <= 0.0F) ? 0.0625F : par4;
        this.autoSplit = autoSplit;
        this.unlocalizedName = this.state.getBlock().getDescriptionId();
    }

    public static RailProperty readFromNBT(Object nbt) {
        return readFromNBT(Objects.requireNonNull(NBTTagCompound.unwrap(nbt)));
    }

    public static RailProperty readFromNBT(CompoundTag nbt) {
        return new RailProperty(nbt.getString("RailModel"), getBlock(nbt.getString("BlockName")), nbt.getInt("BlockMetadata"),
                nbt.getFloat("BlockHeight"), !nbt.contains("AutoSplit") || nbt.getBoolean("AutoSplit"));
    }

    /** 旧名か今の名前のブロック。無ければ空気 */
    public static Block getBlock(String name) {
        Block block = name == null ? Blocks.AIR : LegacyBlockMembers.BlockStatics.func_149684_b(name);
        if (block == null) {
            ResourceLocation key = ResourceLocation.tryParse(name);
            block = key == null ? Blocks.AIR : BuiltInRegistries.BLOCK.get(key);
        }
        return block;
    }

    /** 本家の名前。それで別の物になる時だけ、: を付けた今の名前 */
    private static String nameOf(Block block) {
        String name = LegacyBlockNames.name(block);
        return getBlock(name) == block ? name : ":" + BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    public void writeToNBT(Object nbt) {
        this.writeToNBT(Objects.requireNonNull(NBTTagCompound.unwrap(nbt)));
    }

    public void writeToNBT(CompoundTag nbt) {
        nbt.putString("RailModel", this.railModel);
        nbt.putString("BlockName", nameOf(this.block));
        nbt.putInt("BlockMetadata", this.blockMetadata);
        nbt.putFloat("BlockHeight", this.blockHeight);
        nbt.putBoolean("AutoSplit", this.autoSplit);
    }

    /** 道床に使うブロック */
    public BlockState blockState() {
        return this.state;
    }

    public ModelSetRail getModelSet() {
        var definition = RailRegistry.getById(this.railModel);
        return definition == null ? DUMMY : definition.getModelSet();
    }
}
