package com.portofino.realtrainmodunofficial.gametest;

import jp.ngt.mccompat.PlayerCompat;
import jp.ngt.mccompat.WorldCompat;
import jp.ngt.ngtlib.io.ScriptUtil;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 旧い Minecraft・Forge・LWJGL の名前がスクリプトから使えるか */
@GameTestHolder("realtrainmodunofficial")
@PrefixGameTestTemplate(false)
public final class LegacyNamesGameTests {
    /** 式 => 期待する文字列。空なら例外と undefined でなければよい */
    private static final String CASES = """
        Packages.net.minecraft.init.Blocks.field_150348_b === Packages.net.minecraft.block.Block.func_149684_b('stone') => true
        Packages.net.minecraft.init.Blocks.field_150404_cg => 
        Packages.net.minecraft.init.Blocks.field_192443_dR => 
        Packages.net.minecraft.init.Items.field_151042_j === Packages.net.minecraft.item.Item.func_150899_d(265) => true
        new (Packages.net.minecraft.item.ItemStack)(Packages.net.minecraft.init.Items.field_151055_y, 3).field_77994_a => 3
        Packages.net.minecraft.util.StatCollector.func_74838_a('item.rtm.none') => item.rtm.none
        Packages.net.minecraft.util.EnumChatFormatting.RED.toString() => \u00a7c
        Packages.net.minecraft.world.biome.BiomeGenBase.field_76772_c.field_76756_M => 1
        world.func_72964_e(0, 0).field_76635_g => 0
        world.func_72912_H().func_76070_v() !== '' => true
        world.field_73011_w.field_76574_g => 0
        world.func_82736_K().func_82766_b('keepInventory') => 
        world.func_73046_m().func_71203_ab().func_72394_k() => 
        Packages.net.minecraft.util.DamageSource.field_76377_j.func_76355_l() => generic
        new (Packages.net.minecraft.util.DamageSource)('train').func_76355_l() => 
        new (Packages.net.minecraft.potion.PotionEffect)(1, 200, 2).func_76458_c() => 2
        pig.func_110138_aP() => 10
        pig.func_110148_a(Packages.net.minecraft.entity.SharedMonsterAttributes.field_111263_d).func_111126_e() > 0 => true
        pig.func_70661_as().func_75500_f() => true
        pig.field_70714_bg => 
        pig.func_70690_d(new (Packages.net.minecraft.potion.PotionEffect)(1, 200, 1)) => void
        pig.func_70660_b(Packages.net.minecraft.potion.Potion.field_76424_c).func_76458_c() => 1
        player.func_71024_bL().func_75116_a() => 20
        player.field_71075_bZ.field_75098_d => 
        Packages.net.minecraft.entity.EntityList.func_75621_b(pig) => Pig
        Packages.net.minecraft.enchantment.EnchantmentHelper.func_82781_a(new (Packages.net.minecraft.item.ItemStack)(Packages.net.minecraft.init.Items.field_151048_u)).size() => 0
        Packages.net.minecraft.nbt.JsonToNBT.func_180713_a('{a:1}').func_74762_e('a') => 1
        Packages.net.minecraft.item.crafting.FurnaceRecipes.func_77602_a().func_151395_a(new (Packages.net.minecraft.item.ItemStack)(Packages.net.minecraft.init.Blocks.field_150366_p)).func_77973_b() === Packages.net.minecraft.init.Items.field_151042_j => true
        Packages.net.minecraftforge.oredict.OreDictionary.getOres('ingotIron').size() => 1
        Packages.net.minecraftforge.common.DimensionManager.getWorld(0).field_73011_w.field_76574_g => 0
        Packages.net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new (Packages.net.minecraft.util.ResourceLocation)('minecraft:stone')) === Packages.net.minecraft.init.Blocks.field_150348_b => true
        Packages.cpw.mods.fml.common.registry.GameRegistry.findBlock('minecraft', 'grass') === Packages.net.minecraft.init.Blocks.field_150349_c => true
        Packages.org.lwjgl.util.vector.Vector3f.cross(new (Packages.org.lwjgl.util.vector.Vector3f)(1, 0, 0), new (Packages.org.lwjgl.util.vector.Vector3f)(0, 1, 0), null).z => 1
        new (Packages.org.lwjgl.util.vector.Matrix4f)().translate(new (Packages.org.lwjgl.util.vector.Vector3f)(1, 2, 3)).m31 => 2
        new (Packages.net.minecraft.util.ChatComponentTranslation)('a.b').func_150256_b().func_150238_a(Packages.net.minecraft.util.EnumChatFormatting.RED) => 
        new (Packages.net.minecraft.entity.monster.EntityCreeper)(world).func_70093_af() => false
        new (Packages.net.minecraft.entity.ai.attributes.AttributeModifier)('rtm', 2, 0).func_111164_d() => 2
        pig.func_70096_w() => 
        pig.func_82183_n().func_82634_f() => false
        new (Packages.net.minecraft.util.IntHashMap)().func_76037_b(3) => false
        Packages.net.minecraft.util.Direction.field_71583_a.length => 4
        new (Packages.net.minecraft.village.MerchantRecipe)(new (Packages.net.minecraft.item.ItemStack)(Packages.net.minecraft.init.Items.field_151166_bC), new (Packages.net.minecraft.item.ItemStack)(Packages.net.minecraft.init.Items.field_151025_P)).func_77397_d().func_77973_b() === Packages.net.minecraft.init.Items.field_151025_P => true
        Packages.net.minecraft.stats.StatList.field_75953_u => 
        Packages.net.minecraft.block.BlockPlanks.EnumType.BIRCH === Packages.net.minecraft.block.BlockPlanks.EnumType.func_176837_a(2) => true
        Packages.net.minecraft.block.BlockPlanks.EnumType.BIRCH.func_176839_a() => 2
        Packages.net.minecraft.util.EnumParticleTypes.func_179342_a(Packages.net.minecraft.util.EnumParticleTypes.FLAME.func_179348_c()) === Packages.net.minecraft.util.EnumParticleTypes.FLAME => true
        world.func_72869_a('blockcrack_1_0', 0, 0, 0, 0, 0, 0) => void
        world.func_72869_a('reddust', 0, 0, 0, 1, 0, 0) => void
        Packages.net.minecraft.entity.passive.EntityVillager.field_70958_bB => void
        Packages.net.minecraft.init.Items.field_151042_j.func_77655_b('rtm').func_77637_a(null) === Packages.net.minecraft.init.Items.field_151042_j => true
        Packages.net.minecraft.creativetab.CreativeTabs.field_78032_a.length > 5 => true
        Packages.net.minecraft.init.Blocks.field_150348_b.func_149666_a => 
        Packages.net.minecraft.block.state.pattern.BlockMaterialMatcher.func_189886_a(Packages.net.minecraft.block.material.Material.field_151576_e).apply(Packages.net.minecraft.init.Blocks.field_150348_b.func_176223_P()) => true
        Packages.net.minecraftforge.fluids.FluidRegistry.getFluidName(new (Packages.net.minecraftforge.fluids.FluidStack)(Packages.net.minecraftforge.fluids.FluidRegistry.LAVA, 1000)) => lava
        Packages.net.minecraftforge.fluids.FluidRegistry.lookupFluidForBlock(Packages.net.minecraft.init.Blocks.field_150355_j) === Packages.net.minecraftforge.fluids.FluidRegistry.WATER => true
        Packages.jp.apple.appleextended.artpe.ARTPECore.MODID => artpe
        Packages.jp.apple.appleextended.arse.block.ARSEBlocks.sounder => 
        """;

    private LegacyNamesGameTests() {
    }

    @GameTest(template = "signal_attachment_empty")
    public static void oldNamesWork(GameTestHelper helper) throws Exception {
        var engine = ScriptUtil.doScript("function probe(source, world, player, pig) { var value = eval(source); return value === undefined ? '<undefined>' : String(value); }", "names.js");
        var pig = helper.spawn(EntityType.PIG, 1, 2, 1);
        var player = FakePlayerFactory.getMinecraft(helper.getLevel());
        StringBuilder wrong = new StringBuilder();
        for (String line : CASES.split("\n")) {
            int split = line.lastIndexOf(" =>");
            if (split < 0) {
                continue;
            }
            String source = line.substring(0, split), expected = line.substring(split + 3).trim(), actual;
            try {
                actual = String.valueOf(((javax.script.Invocable) engine).invokeFunction("probe", source, WorldCompat.of(helper.getLevel()), PlayerCompat.of(player), pig));
            } catch (Exception | LinkageError e) {
                actual = "!" + e;
            }
            boolean fine = expected.isEmpty() ? !actual.startsWith("!") && !actual.equals("<undefined>") && !actual.equals("null")
                : expected.equals("void") ? !actual.startsWith("!") : expected.equals(actual);
            if (!fine) {
                wrong.append("\n").append(source).append(" -> ").append(actual);
            }
        }
        pig.discard();
        helper.assertTrue(wrong.isEmpty(), wrong.toString());
        helper.succeed();
    }

    /** AppleExtended の .groovy */
    private static final String GROOVY = """
        package scripts
        import net.minecraft.entity.Entity
        import net.minecraft.entity.player.EntityPlayer
        import net.minecraft.entity.passive.EntityPig
        import net.minecraft.init.Blocks
        import net.minecraft.item.ItemStack
        import net.minecraft.util.math.BlockPos
        import net.minecraft.world.World
        import net.minecraft.util.text.TextFormatting
        import jp.ngt.ngtlib.math.NGTMath
        import org.lwjgl.util.vector.Vector3f

        class Counter { int count = 0; World world; int next(Entity entity) { ++count } }
        counter = new Counter()

        String run(World world, EntityPlayer player, Entity pig) {
            List<String> out = []
            ItemStack stack = new ItemStack(Blocks.field_150348_b, 3)
            out << stack.func_190916_E()
            out << (world.func_180495_p(new BlockPos(0, -60, 0)) != null)
            out << (pig instanceof EntityPig)
            out << (player instanceof EntityPlayer)
            out << (pig !instanceof EntityPlayer)
            pig.field_70177_z = 90.0f
            pig.field_70177_z += 5
            out << pig.field_70177_z
            out << [pig, pig]*.func_145782_y().unique().size()
            counter.world = world
            [1, 2].each { counter.next(pig) }
            out << counter.count
            out << Math.round(NGTMath.toRadians(180.0f) * 100)
            out << new Vector3f(1, 2, 2).length()
            out << ((Entity) pig).field_70170_p.field_72995_K
            out << TextFormatting.RED.toString().length()
            Entity none = null
            out << none?.func_145782_y()
            return out.join(',')
        }
        """;

    @GameTest(template = "signal_attachment_empty")
    public static void groovyScriptsWork(GameTestHelper helper) throws Exception {
        var engine = ScriptUtil.doScript(GROOVY, "scripts/names.groovy");
        var pig = helper.spawn(EntityType.PIG, 1, 2, 1);
        Object actual = ScriptUtil.doScriptFunction(engine, "run", WorldCompat.of(helper.getLevel()),
            PlayerCompat.of(FakePlayerFactory.getMinecraft(helper.getLevel())), pig);
        pig.discard();
        helper.assertTrue("3,true,true,true,true,95.0,1,2,314,3.0,false,2,null".equals(actual), String.valueOf(actual));
        helper.succeed();
    }
}
