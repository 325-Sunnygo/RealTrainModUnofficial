package jp.ngt.rtm.rail.util;

import com.portofino.realtrainmodunofficial.rail.RailDefinition;
import com.portofino.realtrainmodunofficial.rail.RailRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** レールの種類と道床 */
public final class RailProperty {
    public final boolean autoSplit;
    public final String railModel;
    public final Block block;
    public final int blockMetadata;
    public final float blockHeight;
    public final String unlocalizedName;

    public static RailProperty getDefaultProperty() {
        return new RailProperty("1067mm_Wood", Blocks.GRAVEL, 0, 0.0625F);
    }

    public RailProperty(String par1, Block par2, int par3, float par4) {this(par1,par2,par3,par4,true);}
    public RailProperty(String par1, Block par2, int par3, float par4,boolean autoSplit) {
        this.autoSplit=autoSplit;
        this.railModel = par1;
        this.block = par2;
        this.blockMetadata = par3;
        this.blockHeight = (par4 <= 0.0F) ? 0.0625F : par4;
        this.unlocalizedName = par2.getDescriptionId();
    }

    public static RailProperty readFromNBT(CompoundTag nbt) {
        String s0 = nbt.getString("RailModel");
        String s1 = nbt.getString("BlockName");
        int i0 = nbt.getInt("BlockMetadata");
        Block block = resolveBlock(s1,i0);
        float b0 = nbt.getFloat("BlockHeight");
        return new RailProperty(s0, block, i0, b0,!nbt.contains("AutoSplit") || nbt.getBoolean("AutoSplit"));
    }

    public static Block resolveBlock(String name,int metadata) {
        ResourceLocation key=ResourceLocation.tryParse(name);
        if(key==null) return Blocks.AIR;
        if(!key.getNamespace().equals("minecraft")) return BuiltInRegistries.BLOCK.get(key);
        return jp.ngt.ngtlib.block.LegacyBlockStates.toState(key.toString(),metadata).getBlock();
    }

    public net.minecraft.world.level.block.state.BlockState blockState() {
        ResourceLocation key=BuiltInRegistries.BLOCK.getKey(block);
        return key.getNamespace().equals("minecraft")
                ? jp.ngt.ngtlib.block.LegacyBlockStates.toState(key.toString(),blockMetadata)
                : block.defaultBlockState();
    }

    public void writeToNBT(Object nbt) {writeToNBT(java.util.Objects.requireNonNull(jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt)));}
    public static RailProperty readFromNBT(Object nbt) {return readFromNBT(java.util.Objects.requireNonNull(jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt)));}
    public void writeToNBT(CompoundTag nbt) {
        nbt.putBoolean("AutoSplit",autoSplit);
        nbt.putString("RailModel", this.railModel);
        String s1 = BuiltInRegistries.BLOCK.getKey(this.block).toString();
        nbt.putString("BlockName", s1);
        nbt.putInt("BlockMetadata", this.blockMetadata);
        nbt.putFloat("BlockHeight", this.blockHeight);
    }

    /** 道床の幅 */
    /** 定義ごとに 1 つ */
    private static final jp.ngt.rtm.modelpack.modelset.ModelSetRail DUMMY = new jp.ngt.rtm.modelpack.modelset.ModelSetRail();

    public jp.ngt.rtm.modelpack.modelset.ModelSetRail getModelSet() {
        var definition = RailRegistry.getById(this.railModel);
        return definition == null ? DUMMY : definition.getModelSet();
    }

    public int getBallastWidth() {
        RailDefinition def = RailRegistry.getById(this.railModel);
        int width = def != null ? def.getBallastWidth() : 3;
        if (width < 1) {
            width = 3;
        }
        // 奇数にする (本家)
        if (width % 2 == 0) {
            width += 1;
        }
        return width;
    }
}
