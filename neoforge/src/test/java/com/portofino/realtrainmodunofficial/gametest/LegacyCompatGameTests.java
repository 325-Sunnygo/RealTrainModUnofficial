package com.portofino.realtrainmodunofficial.gametest;

import com.mojang.authlib.GameProfile;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import jp.ngt.mccompat.WorldCompat;
import jp.ngt.ngtlib.block.BlockLiquidBase;
import jp.ngt.ngtlib.block.BlockSet;
import jp.ngt.ngtlib.block.NGTOUtil;
import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.rtm.block.BlockConverter;
import jp.ngt.rtm.block.BlockRSWire;
import jp.ngt.rtm.block.tileentity.TileEntityConverter;
import jp.ngt.rtm.block.tileentity.TileEntityConverterCore;
import jp.ngt.rtm.block.tileentity.TileEntityPaint;
import jp.ngt.rtm.item.ItemPaintTool;
import jp.ngt.rtm.item.PaintProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import javax.script.ScriptEngine;
import java.util.UUID;

/** 本家のブロック・アイテムの見え方と、転炉・塗装・RS ワイヤー */
@GameTestHolder("realtrainmodunofficial")
@PrefixGameTestTemplate(false)
public final class LegacyCompatGameTests {
    private static final String IMPORTS = "importPackage(Packages.jp.ngt.rtm);importPackage(Packages.net.minecraft.item);"
        + "importPackage(Packages.net.minecraft.block);importPackage(Packages.net.minecraft.nbt);";

    /** 試験の枠から離れた所。時間の進む読み込みにする */
    private static BlockPos far(GameTestHelper helper, int index) {
        BlockPos pos = helper.absolutePos(BlockPos.ZERO).offset(2048 + index * 64, 20, 2048);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                helper.getLevel().setChunkForced((pos.getX() >> 4) + x, (pos.getZ() >> 4) + z, true);
            }
        }
        return pos;
    }

    private static void same(GameTestHelper helper, Object expected, Object actual, String what) {
        helper.assertTrue(String.valueOf(expected).equals(String.valueOf(actual)), what + ": " + actual + " (expected " + expected + ")");
    }

    @GameTest(template = "signal_attachment_empty")
    public static void scriptsSeeOriginalBlocks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = far(helper, 0);
        ScriptEngine engine = ScriptUtil.doScript(IMPORTS
            + "function place(w,x,y,z){w.func_147465_d(x,y,z,RTMBlock.light,3,3);var b=w.func_147439_a(x,y,z),t=w.func_147438_o(x,y,z),n=new NBTTagCompound();t.func_145841_b(n);"
            + "return [b==RTMBlock.light,w.func_72805_g(x,y,z),b instanceof Packages.jp.ngt.rtm.block.BlockMachineBase,n.func_74779_i('id'),n.func_74779_i('ModelName'),"
            + "Block.func_149682_b(b)>=4096,Block.field_149771_c.func_148750_c(b),Block.func_149684_b('RTM:light_block')==b,b.func_149716_u()].join(',');}"
            + "function edit(w,x,y,z){var t=w.func_147438_o(x,y,z),n=new NBTTagCompound();t.func_145841_b(n);n.func_74776_a('Yaw',45.0);n.func_74776_a('offsetX',0.25);t.func_145839_a(n);}"
            + "function pole(w,x,y,z){w.func_147465_d(x,y,z,RTMBlock.framework,0,3);w.func_147465_d(x,y+1,z,RTMBlock.connector,8,3);"
            + "return [w.func_147439_a(x,y,z)==RTMBlock.framework,w.func_147439_a(x,y,z)==RTMBlock.linePole,w.func_147439_a(x,y+1,z)==RTMBlock.connector,w.func_72805_g(x,y+1,z)].join(',');}");
        WorldCompat world = new WorldCompat(level);
        InstalledObjectBlockEntity tile;
        Object placed = ScriptUtil.doScriptFunction(engine, "place", world, pos.getX(), pos.getY(), pos.getZ());
        helper.assertTrue(level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity, "light was not placed: " + level.getBlockState(pos));
        tile = (InstalledObjectBlockEntity) level.getBlockEntity(pos);
        String model = tile.getDefinitionId().substring(tile.getDefinitionId().lastIndexOf(':') + 1);
        same(helper, "true,3,true,TELight," + model + ",true,RTM:light_block,true,true", placed, "light seen by script");
        helper.assertTrue(tile.getCategory() == InstalledObjectCategory.LIGHT && tile.getMountFace() == 3, "light category/face");

        CompoundTag before = tile.savePlain();
        ScriptUtil.doScriptFunction(engine, "edit", world, pos.getX(), pos.getY(), pos.getZ());
        helper.assertTrue(tile.getYaw() == 45.0F && tile.getRenderOffset().x == 0.25D, "edited NBT was not applied: " + tile.getYaw());
        before.putFloat("Yaw", 45.0F);
        before.putFloat("offsetX", 0.25F);
        same(helper, before, tile.savePlain(), "other values changed by an NBT round trip");

        same(helper, "true,false,true,8", ScriptUtil.doScriptFunction(engine, "pole", world, pos.getX() + 3, pos.getY(), pos.getZ()), "framework/connector");
        InstalledObjectBlockEntity output = (InstalledObjectBlockEntity) level.getBlockEntity(pos.offset(3, 1, 0));
        helper.assertTrue(output.getCategory() == InstalledObjectCategory.CONNECTOR_OUTPUT && output.getMountFace() == 2, "output connector");

        // 別の場所へ写す
        BlockPos copy = pos.offset(0, 0, 4);
        BlockSet set = BlockSet.getBlockSet(level, pos.getX(), pos.getY(), pos.getZ(), false);
        same(helper, "RTM:light_block", set.writeToNBT().func_74779_i("Block"), "saved block name");
        NGTOUtil.setBlock(level, copy, BlockSet.readFromNBT(set.writeToNBT()), 3);
        helper.assertTrue(level.getBlockEntity(copy) instanceof InstalledObjectBlockEntity, "copy was not placed");
        same(helper, tile.savePlain(), ((InstalledObjectBlockEntity) level.getBlockEntity(copy)).savePlain(), "copied tile");

        // 本家が保存した形
        CompoundTag data = new CompoundTag(), saved = new CompoundTag();
        data.putString("id", "fluorescent");
        data.putString("ModelName", "FluorescentCovered01");
        data.putByte("dir", (byte) 3);
        data.putFloat("Yaw", 15.0F);
        data.putFloat("offsetZ", 0.5F);
        saved.putString("Block", "RTM:fluorescent");
        saved.putByte("Meta", (byte) 0);
        saved.put("TagData", data);
        BlockPos lamp = pos.offset(0, 0, 8);
        NGTOUtil.setBlock(level, lamp, BlockSet.readFromNBT(saved), 3);
        helper.assertTrue(level.getBlockEntity(lamp) instanceof InstalledObjectBlockEntity, "fluorescent was not placed: " + level.getBlockState(lamp));
        CompoundTag lampTag = ((InstalledObjectBlockEntity) level.getBlockEntity(lamp)).savePlain();
        same(helper, "FLUORESCENT,3,15.0,0.5,true", lampTag.getString("Category") + "," + lampTag.getByte("FluorescentDir") + "," + lampTag.getFloat("AdjustYaw")
            + "," + lampTag.getFloat("offsetZ") + "," + lampTag.getString("DefinitionId").endsWith("FluorescentCovered01"), "original fluorescent NBT");
        helper.succeed();
    }

    @GameTest(template = "signal_attachment_empty")
    public static void scriptsSeeOriginalItems(GameTestHelper helper) {
        ScriptEngine engine = ScriptUtil.doScript(IMPORTS
            + "function items(){var p=new ItemStack(RTMItem.installedObject,1,14),s=new ItemStack(RTMItem.itemSignal,2,0),c=new ItemStack(RTMItem.installedObject,1,3);"
            + "var before=c.func_77960_j();c.func_77964_b(19);var d=new ItemStack(Item.func_111206_d('minecraft:dye'),1,4),w=new ItemStack(Item.func_111206_d('wool'),1,14);"
            + "var m=new ItemStack(RTMItem.money,1,8),t=new ItemStack(RTMItem.itemtrain,1,0),n=new NBTTagCompound();p.func_77955_b(n);var r=ItemStack.func_77949_a(n);"
            + "return [p.func_77960_j(),p.func_77973_b()==RTMItem.installedObject,s.func_77973_b()==RTMItem.itemSignal,s.func_77960_j(),s.field_77994_a,before,c.func_77960_j(),"
            + "c.func_77973_b()==RTMItem.installedObject,d.func_77960_j(),w.func_77960_j(),m.func_77960_j(),m.func_77973_b()==RTMItem.money,t.func_77960_j(),"
            + "n.func_74779_i('id'),n.func_74765_d('Damage'),r.func_77960_j(),Item.field_150901_e.func_148750_c(RTMItem.itemtrain),"
            + "p.func_77973_b() instanceof Packages.jp.ngt.rtm.item.ItemInstalledObject,RTMItem.installedObject.getSubType(c)].join(',');}"
            + "function raw(){var c=new ItemStack(RTMItem.installedObject,1,3);c.func_77964_b(19);return c;}"
            + "function dye(){return new ItemStack(Item.func_111206_d('minecraft:dye'),1,4);}");
        same(helper, "14,true,true,0,2,3,19,true,4,14,8,true,0,RTM:installedObject,14,14,RTM:itemTrain,true,Light",
            ScriptUtil.doScriptFunction(engine, "items"), "items seen by script");
        ItemStack light = jp.ngt.mccompat.ItemStackCompat.unwrap(ScriptUtil.doScriptFunction(engine, "raw"));
        helper.assertTrue(light.is(RealTrainModUnofficialItems.LIGHT_ITEM.get()), "damage 19 did not become the light item: " + light);
        ItemStack dye = jp.ngt.mccompat.ItemStackCompat.unwrap(ScriptUtil.doScriptFunction(engine, "dye"));
        helper.assertTrue(dye.is(net.minecraft.world.item.Items.LAPIS_LAZULI), "dye 4 is " + dye);
        helper.succeed();
    }

    @GameTest(template = "signal_attachment_empty", timeoutTicks = 100)
    public static void converterWorks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos base = far(helper, 2);
        int x = base.getX(), y = base.getY(), z = base.getZ();
        level.setBlock(base, Blocks.COBBLESTONE.defaultBlockState(), 3);
        var brick = RealTrainModUnofficialBlocks.FIRE_BRICK.get().defaultBlockState();
        var steel = RealTrainModUnofficialBlocks.STEEL_MATERIAL.get().defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = 0; dy <= 7; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    // 鋼材で埋めて、中だけ耐火レンガ
                    boolean inner = Math.abs(dx) <= 1 && Math.abs(dz) <= 1 && dy >= 2 && dy <= 6;
                    if (dx != 0 || dy != 0 || dz != 0) {
                        level.setBlock(base.offset(dx, dy, dz), inner ? brick : steel, 3);
                    }
                }
            }
        }
        same(helper, 0, BlockConverter.shouldCreateConverter(level, x, y, z), "converter direction");
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "converter_test"));
        ItemStack crowbar = new ItemStack(RealTrainModUnofficialItems.CROWBAR_ITEM.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, crowbar);
        crowbar.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(base), net.minecraft.core.Direction.UP, base, false)));
        BlockPos corePos = base.above(4);
        helper.assertTrue(level.getBlockEntity(corePos) instanceof TileEntityConverterCore, "core was not created: " + level.getBlockState(corePos));
        TileEntityConverterCore core = (TileEntityConverterCore) level.getBlockEntity(corePos);
        BlockPos side = base.offset(3, 1, 0);
        helper.assertTrue(level.getBlockEntity(side) instanceof TileEntityConverter part && part.getCore() == core, "outer block does not know the core");
        helper.assertTrue(level.getBlockState(base.offset(3, 7, 3)).is(steel.getBlock()), "block outside the converter was replaced");

        var iron = RealTrainModUnofficialBlocks.PIG_IRON_L.get().defaultBlockState().setValue(BlockLiquidBase.AMOUNT, 15);
        for (int i = 0; i < 40 && core.getMode() == 0; i++) {
            level.setBlock(corePos.above(), iron, 2);
            core.tick();
        }
        same(helper, 1, core.getMode(), "mode after filling");
        level.setBlock(corePos.above(), Blocks.AIR.defaultBlockState(), 2);
        for (int i = 0; i < 20000 && core.getMode() != 3; i++) {
            core.tick();
        }
        same(helper, 3, core.getMode(), "mode after refining");
        // 傾けて注ぐ
        for (BlockPos clear : BlockPos.betweenClosed(base.offset(-3, 0, 3), base.offset(3, 7, 8))) {
            if (!(level.getBlockEntity(clear) instanceof TileEntityConverter)) {
                level.setBlock(clear, Blocks.AIR.defaultBlockState(), 2);
            }
        }
        level.setBlock(base.offset(4, 1, 0), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        TileEntityConverter part = (TileEntityConverter) level.getBlockEntity(side);
        for (int i = 0; i < 400; i++) {
            part.tick();
            core.tick();
        }
        helper.assertTrue(core.getPitch() == 90.0F, "converter did not tilt: " + core.getPitch());
        boolean poured = false;
        for (BlockPos near : BlockPos.betweenClosed(base.offset(-6, -3, -6), base.offset(6, 8, 6))) {
            poured |= level.getBlockState(near).is(RealTrainModUnofficialBlocks.STEEL_L.get());
        }
        helper.assertTrue(poured, "no steel was poured");

        level.destroyBlock(side, true);
        helper.assertTrue(level.getBlockState(corePos).isAir() && level.getBlockState(base.offset(-3, 0, 1)).isAir(), "converter remained after breaking a part");
        // チャンクのエンティティが見えるようになるまで待つ
        helper.runAfterDelay(20, () -> {
            int ingots = level.getEntitiesOfClass(ItemEntity.class, new AABB(base).inflate(16.0D), item -> item.getItem().is(RealTrainModUnofficialItems.INGOT_STEEL_ITEM.get()))
                .stream().mapToInt(item -> item.getItem().getCount()).sum();
            same(helper, 208, ingots, "dropped ingots");
            helper.succeed();
        });
    }

    @GameTest(template = "signal_attachment_empty")
    public static void paintToolPaints(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos wall = far(helper, 4);
        level.setBlock(wall, Blocks.STONE.defaultBlockState(), 3);
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "paint_test"));
        ItemStack tool = new ItemStack(RealTrainModUnofficialItems.PAINT_TOOL_ITEM.get());
        PaintProperty property = new PaintProperty();
        property.color = 0xFF8000;
        property.radius = 3;
        property.setProperty(tool);
        same(helper, 0xFF8000, PaintProperty.getProperty(tool).color, "saved colour");
        ItemPaintTool item = (ItemPaintTool) tool.getItem();
        item.usePaintTool(tool, player, level, wall.getX(), wall.getY(), wall.getZ(), 1, 0.5F, 1.0F, 0.5F);
        helper.assertTrue(level.getBlockEntity(wall.above()) instanceof TileEntityPaint, "paint block was not created: " + level.getBlockState(wall.above()));
        TileEntityPaint paint = (TileEntityPaint) level.getBlockEntity(wall.above());
        same(helper, "true,255,ff8000,0,false", paint.hasColor(1) + "," + paint.getAlpha(8, 8, 1) + "," + Integer.toHexString(paint.getColor(8, 8, 1)) + ","
            + paint.getAlpha(0, 0, 1) + "," + paint.hasColor(0), "painted pixels");
        CompoundTag saved = paint.saveWithoutMetadata(level.registryAccess());
        same(helper, "1536,1536,127", saved.getIntArray("Colors").length + "," + saved.getByteArray("Alphas").length + "," + saved.getByteArray("Alphas")[256 + 8 * 16 + 8], "paint NBT");
        property.type = PaintProperty.EnumPaintType.eraser_square.ordinal();
        property.radius = 17;
        property.setProperty(tool);
        item.usePaintTool(tool, player, level, wall.getX(), wall.getY(), wall.getZ(), 1, 0.5F, 1.0F, 0.5F);
        helper.assertTrue(level.getBlockState(wall.above()).isAir(), "erased paint remained");
        helper.succeed();
    }

    @GameTest(template = "signal_attachment_empty", timeoutTicks = 100)
    public static void rsWireCarriesPower(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos start = far(helper, 6);
        for (int i = 0; i < 24; i++) {
            level.setBlock(start.offset(i, 0, 0), RealTrainModUnofficialBlocks.RS_WIRE.get().defaultBlockState(), 3);
        }
        BlockPos end = start.offset(23, 0, 0), source = start.offset(-1, 0, 0), lamp = end.offset(1, 0, 0);
        level.setBlock(lamp, Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        level.setBlock(source, Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        helper.assertTrue(level.getBlockState(end).getValue(BlockRSWire.META) >= 6, "power did not reach the end");
        helper.assertTrue(level.getBlockState(lamp).getValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT), "lamp is off");
        level.setBlock(source, Blocks.AIR.defaultBlockState(), 3);
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(level.getBlockState(start).getValue(BlockRSWire.META) < 6 && level.getBlockState(end).getValue(BlockRSWire.META) < 6, "wire stayed powered");
            helper.assertTrue(!level.getBlockState(lamp).getValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT), "lamp stayed on");
            helper.succeed();
        });
    }

    @GameTest(template = "signal_attachment_empty")
    public static void advancementsExist(GameTestHelper helper) {
        for (String name : new String[]{"root", "start_iron_making", "get_steel", "start_iron_making2", "build_converter", "lay_rail", "ride_train", "accidents_will_happen"}) {
            helper.assertTrue(helper.getLevel().getServer().getAdvancements().get(ResourceLocation.fromNamespaceAndPath("realtrainmodunofficial", "rtm/" + name)) != null,
                "missing advancement " + name);
        }
        for (String block : new String[]{"iron_pillar", "fire_brick", "brick_slab", "brick_double_slab", "steel_material", "moving_machine"}) {
            var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
                ResourceLocation.fromNamespaceAndPath("realtrainmodunofficial", "blocks/" + block));
            helper.assertTrue(helper.getLevel().getServer().reloadableRegistries().getLootTable(key) != net.minecraft.world.level.storage.loot.LootTable.EMPTY,
                "missing loot table " + block);
        }
        helper.succeed();
    }

    /** jar に入る名前で読めるか */
    @GameTest(template = "signal_attachment_empty")
    public static void originalAssetsAreFound(GameTestHelper helper) {
        for (String path : new String[]{"realtrainmodunofficial:models/converter.obj", "rtm:textures/tileentity/converter.png", "rtm:textures/tileentity/converter_empty.png",
            "rtm:textures/tileentity/converter_burning.png", "rtm:textures/tileentity/converter_finish.png", "rtm:textures/gui/paintTool.png"}) {
            helper.assertTrue(jp.ngt.ngtlib.io.NGTFileLoader.findAsset(path, null) != null, "missing asset " + path);
        }
        var model = jp.ngt.ngtlib.renderer.model.ModelLoader.loadModel(new jp.ngt.mccompat.ResourceLocation("realtrainmodunofficial", "models/converter.obj"),
            jp.ngt.ngtlib.renderer.model.VecAccuracy.MEDIUM);
        for (String part : new String[]{"dai", "jiku", "body1", "body2"}) {
            helper.assertTrue(model.getGroupObjects().stream().anyMatch(group -> group.name.equals(part)), "missing converter part " + part);
        }
        helper.succeed();
    }

    /** 溶けた銑鉄をパイプの先のスロットまで送る */
    @GameTest(template = "signal_attachment_empty")
    public static void slotsSendLiquidThroughPipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos in = far(helper, 8);
        var facing = jp.ngt.rtm.block.BlockSlot.FACING;
        var slot = RealTrainModUnofficialBlocks.SLOT.get().defaultBlockState();
        // 西の液体を吸い、東へ 3 本のパイプ、上のスロットから出す
        level.setBlock(in, slot.setValue(facing, net.minecraft.core.Direction.WEST), 3);
        for (int i = 1; i <= 3; i++) {
            jp.ngt.ngtlib.block.BlockUtil.setBlock(level, in.offset(i, 0, 0), jp.ngt.rtm.RTMBlock.pipe, 0, 3);
        }
        BlockPos out = in.offset(3, 1, 0);
        level.setBlock(out, slot.setValue(facing, net.minecraft.core.Direction.DOWN), 3);
        var iron = RealTrainModUnofficialBlocks.PIG_IRON_L.get().defaultBlockState().setValue(BlockLiquidBase.AMOUNT, 9);
        level.setBlock(in.west(), iron, 2);
        var block = (jp.ngt.rtm.block.BlockSlot) slot.getBlock();
        block.inhaleLiquid(level, in);
        helper.assertTrue(level.getBlockState(in.west()).isAir(), "liquid was not taken");
        same(helper, iron, level.getBlockState(out.above()), "liquid at the outlet");
        level.setBlock(in.west(), iron, 2);
        block.inhaleLiquid(level, in);
        same(helper, iron, level.getBlockState(out.above(2)), "second liquid is stacked");
        helper.succeed();
    }

    /** 本家の new とクラスの判定 */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 200)
    public static void scriptsCreateOriginalEntities(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = far(helper, 10);
        WorldCompat world = new WorldCompat(level);
        ScriptEngine engine = ScriptUtil.doScript("importPackage(Packages.jp.ngt.rtm.entity);importPackage(Packages.jp.ngt.rtm.entity.vehicle);importPackage(Packages.jp.ngt.rtm.entity.train);"
            + "function make(w){var r=[];[new EntityATC(w),new EntityTrainDetector(w),new EntityTransponder(w),new EntityBumpingPost(w),new Packages.jp.ngt.rtm.entity.npc.EntityNPC(w),"
            + "new Packages.jp.ngt.rtm.entity.npc.EntityMotorman(w),new EntityTrain(w),new EntityBullet(w)].forEach(function(e){r.push(e!=null);});return r.join(',');}"
            + "function vehicle(w,k){return k==0?new EntityCar(w):k==1?new EntityShip(w):new EntityPlane(w);}"
            + "function kind(e){return [e instanceof EntityVehicle,e instanceof EntityCar,e instanceof EntityShip,e instanceof EntityPlane].join(',');}");
        same(helper, "true,true,true,true,true,true,true,true", ScriptUtil.doScriptFunction(engine, "make", world), "created entities");
        boolean packs = com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry.getAll().stream().anyMatch(def -> com.portofino.realtrainmodunofficial.item.CarItem.kindOf(def) == 2);
        if (!packs) {
            registerVehicles();
        }
        String[] kinds = {"true,true,false,false", "true,false,true,false", "true,false,false,true"};
        for (int i = 0; i < 3; i++) {
            same(helper, kinds[i], ScriptUtil.doScriptFunction(engine, "kind", ScriptUtil.doScriptFunction(engine, "vehicle", world, i)), "vehicle type " + i);
            ItemStack item = jp.ngt.mccompat.LegacyItemForms.stack(RealTrainModUnofficialItems.CAR_ITEM.get(), 1, i);
            same(helper, i, jp.ngt.mccompat.LegacyItemForms.damage(item), "vehicle item damage");
        }

        // 船は浮き、飛行機は前へ飛ぶ
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-4, -1, -4), pos.offset(4, 4, 4))) {
            boolean wall = at.getY() < pos.getY() || Math.abs(at.getX() - pos.getX()) == 4 || Math.abs(at.getZ() - pos.getZ()) == 4;
            level.setBlock(at, wall ? Blocks.STONE.defaultBlockState() : at.getY() < pos.getY() + 3 ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
        }
        var ship = com.portofino.realtrainmodunofficial.item.CarItem.create(level, 1);
        ship.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(ship);
        var plane = com.portofino.realtrainmodunofficial.item.CarItem.create(level, 2);
        plane.moveTo(pos.getX() + 0.5D, pos.getY() + 30.0D, pos.getZ() + 0.5D, 0.0F, 0.0F);
        plane.speed = 0.5F;
        level.addFreshEntity(plane);
        helper.assertTrue(!plane.onGround() && plane.disableUnmount() == (plane.getSpeed() > 0.0F), "plane dismount rule");
        helper.runAfterDelay(100, () -> {
            helper.assertTrue(!ship.isRemoved() && ship.getY() > pos.getY() + 1.5D && ship.getY() < pos.getY() + 4.0D, "ship does not float: " + (ship.getY() - pos.getY()));
            ship.discard();
            plane.discard();
            helper.succeed();
        });
    }

    private static ItemStack bullet(int variant) {
        return jp.ngt.rtm.item.ItemAmmunition.create(RealTrainModUnofficialItems.BULLET_ITEM.get(), variant);
    }

    private static ItemStack craft(GameTestHelper helper, int width, int height, ItemStack... items) {
        var level = helper.getLevel();
        var input = net.minecraft.world.item.crafting.CraftingInput.of(width, height, java.util.List.of(items));
        return level.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level)
            .map(recipe -> recipe.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    /** 本家のレシピ */
    @GameTest(template = "signal_attachment_empty")
    public static void recipesMatchOriginal(GameTestHelper helper) {
        var manager = helper.getLevel().getRecipeManager();
        long files = helper.getLevel().getServer().getResourceManager().listResources("recipe", id -> id.getNamespace().equals("realtrainmodunofficial")).size();
        long loaded = manager.getRecipes().stream().filter(recipe -> recipe.id().getNamespace().equals("realtrainmodunofficial") && !recipe.id().getPath().startsWith("script/")).count();
        same(helper, files, loaded, "loaded recipes");

        ItemStack none = ItemStack.EMPTY, powder = new ItemStack(RealTrainModUnofficialItems.MATERIAL_ITEMS.get(4).get());
        same(helper, 4, jp.ngt.rtm.item.ItemAmmunition.getVariant(craft(helper, 1, 3, bullet(5), powder, bullet(6))), "handgun ammunition");
        helper.assertTrue(craft(helper, 1, 3, bullet(13), powder, bullet(6)).isEmpty(), "wrong bullet was accepted");
        ItemStack magazine = new ItemStack(RealTrainModUnofficialItems.MAGAZINE_HANDGUN_ITEM.get());
        helper.assertTrue(craft(helper, 2, 1, magazine, bullet(4)).isEmpty(), "full magazine was loaded");
        magazine.setDamageValue(10);
        same(helper, 9, craft(helper, 2, 1, magazine, bullet(4)).getDamageValue(), "magazine after loading one bullet");
        helper.assertTrue(craft(helper, 2, 1, magazine, bullet(12)).isEmpty(), "rifle bullet was loaded into a handgun magazine");

        ItemStack brick = new ItemStack(RealTrainModUnofficialItems.FIRE_BRICK_ITEM.get());
        ItemStack slab = craft(helper, 3, 1, brick, brick, brick);
        helper.assertTrue(slab.is(RealTrainModUnofficialItems.BRICK_SLAB_ITEM.get()) && slab.getCount() == 6, "brick slab recipe: " + slab);
        ItemStack orange = new ItemStack(net.minecraft.world.item.Items.ORANGE_DYE), paper = new ItemStack(net.minecraft.world.item.Items.PAPER);
        ItemStack tickets = craft(helper, 3, 2, orange, new ItemStack(net.minecraft.world.item.Items.INK_SAC), orange, paper, paper, paper);
        same(helper, 9, tickets.getCount(), "tickets");

        // 5x5 の作業台。空白の行がある物も作れる
        var level = helper.getLevel();
        ItemStack steel = new ItemStack(RealTrainModUnofficialItems.INGOT_STEEL_ITEM.get());
        ItemStack[] grid = new ItemStack[25];
        java.util.Arrays.fill(grid, none);
        for (int i = 20; i < 25; i++) {
            grid[i] = steel;
        }
        var input = net.minecraft.world.item.crafting.CraftingInput.of(5, 5, java.util.List.of(grid));
        var sheet = manager.getRecipeFor(com.portofino.realtrainmodunofficial.recipe.RealTrainModUnofficialRecipes.WORK_BENCH_TYPE.get(), input, level);
        helper.assertTrue(sheet.isPresent() && sheet.get().value().result().is(RealTrainModUnofficialItems.MATERIAL_ITEMS.get(8).get()), "sheet steel cannot be made");
        helper.succeed();
    }

    /** AppleExtended の設置と破壊の記録 */
    @GameTest(template = "signal_attachment_empty")
    public static void blockChangesAreLogged(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos base = far(helper, 13);
        level.setBlock(base.below(), Blocks.STONE.defaultBlockState(), 2);
        String name = "log" + Long.toString(System.nanoTime(), 36);
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), name));
        player.gameMode.changeGameModeForPlayer(net.minecraft.world.level.GameType.CREATIVE);
        player.moveTo(base.getX() + 3.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
        ItemStack dirt = new ItemStack(Blocks.DIRT);
        player.setItemInHand(InteractionHand.MAIN_HAND, dirt);
        var hit = new BlockHitResult(Vec3.atCenterOf(base.below()).add(0.0D, 0.5D, 0.0D), net.minecraft.core.Direction.UP, base.below(), false);
        jp.apple.appleextended.config.AppleConfig.enableBlockChangeLog = true;
        dirt.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        player.gameMode.destroyBlock(base);
        helper.succeedWhen(() -> {
            StringBuilder lines = new StringBuilder();
            java.io.File[] files = new java.io.File(jp.apple.appleextended.util.AppleDir.getAppleLibDir(), "log").listFiles();
            for (java.io.File file : files == null ? new java.io.File[0] : files) {
                try {
                    java.nio.file.Files.lines(file.toPath()).filter(line -> line.contains(name)).forEach(line -> lines.append(line.substring(line.indexOf(name) + name.length())));
                } catch (java.io.IOException e) {
                    throw new java.io.UncheckedIOException(e);
                }
            }
            String at = " minecraft:dirt " + base.getX() + " " + base.getY() + " " + base.getZ();
            same(helper, " PLACE" + at + " BREAK" + at, lines, "block log");
        });
    }

    @GameTest(template = "signal_attachment_empty")
    public static void wrenchModesWork(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos base = far(helper, 12);
        for (BlockPos at : BlockPos.betweenClosed(base.offset(-2, -1, -2), base.offset(2, -1, 20))) {
            level.setBlock(at, Blocks.STONE.defaultBlockState(), 2);
        }
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "wrench_test"));
        player.gameMode.changeGameModeForPlayer(net.minecraft.world.level.GameType.CREATIVE);
        player.moveTo(base.getX() + 0.5D, base.getY(), base.getZ() + 0.5D, 180.0F, 0.0F);
        ItemStack wrench = new ItemStack(RealTrainModUnofficialItems.WRENCH_ITEM.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, wrench);
        var item = (com.portofino.realtrainmodunofficial.item.RtmWrenchItem) wrench.getItem();

        // 空中で右クリック: 0 1 2 6 … 11 0。固定すると変わらない
        StringBuilder modes = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            modes.append(jp.ngt.mccompat.LegacyItemForms.damage(wrench)).append(' ');
            wrench.use(level, player, InteractionHand.MAIN_HAND);
        }
        same(helper, "0 1 2 6 7 8 9 10 11 0", modes.toString() + jp.ngt.mccompat.LegacyItemForms.damage(wrench), "wrench modes");
        item.toggleModeLock(wrench, player);
        wrench.use(level, player, InteractionHand.MAIN_HAND);
        helper.assertTrue(item.isModeLocked((Object) wrench) && jp.ngt.mccompat.LegacyItemForms.damage(wrench) == 0, "locked wrench changed its mode");
        item.toggleModeLock(wrench, player);
        helper.assertTrue(!player.gameMode.destroyBlock(base.below()) && !level.getBlockState(base.below()).isAir(), "wrench broke a block");

        // 0-2: マーカーを置く
        for (int mode = 0; mode < 3; mode++) {
            clickTop(level, player, wrench, mode, base.offset(mode - 1, -1, 10));
            var expected = (mode == 0 ? jp.ngt.rtm.rail.RTMRailBlocks.MARKER : mode == 1 ? jp.ngt.rtm.rail.RTMRailBlocks.MARKER_SWITCH : jp.ngt.rtm.rail.RTMRailBlocks.MARKER_STRAIGHT).get();
            helper.assertTrue(level.getBlockState(base.offset(mode - 1, 0, 10)).is(expected), "wrench mode " + mode + " placed " + level.getBlockState(base.offset(mode - 1, 0, 10)));
            level.removeBlock(base.offset(mode - 1, 0, 10), false);
        }

        // 向かい合う 2 つのマーカー
        player.setYRot(0.0F);
        clickTop(level, player, wrench, 0, base.offset(0, -1, 0));
        player.setYRot(180.0F);
        clickTop(level, player, wrench, 0, base.offset(0, -1, 16));
        var marker = (jp.ngt.rtm.rail.TileEntityMarker) level.getBlockEntity(base);
        boolean distance = marker.displayDistance, fit = marker.fitNeighbor;
        clickMarker(level, player, wrench, 6, base);
        helper.assertTrue(marker.displayDistance != distance, "mode 6 did not toggle the distance");
        int display = marker.getDisplayMode();
        clickMarker(level, player, wrench, 7, base);
        same(helper, (display + 1) % 3, marker.getDisplayMode(), "mode 7 display");
        clickMarker(level, player, wrench, 8, base);
        same(helper, "1,2", marker.getMarkerRP().height + "," + marker.getDisplayMode(), "mode 8 height and display");
        clickMarker(level, player, wrench, 9, base);
        helper.assertTrue(marker.followMouseMoving && marker.followingPlayer == player, "mode 9 did not hold the anchor");
        wrench.use(level, player, InteractionHand.MAIN_HAND);
        helper.assertTrue(!marker.followMouseMoving && jp.ngt.mccompat.LegacyItemForms.damage(wrench) == 9, "right click did not release the anchor");
        clickMarker(level, player, wrench, 10, base);
        helper.assertTrue(marker.fitNeighbor != fit, "mode 10 did not toggle fitting");

        // 11: 敷いたレールをマーカーに戻す
        marker.tick();
        ((jp.ngt.rtm.rail.TileEntityMarker) level.getBlockEntity(base.offset(0, 0, 16))).tick();
        level.getServer().getPlayerList().op(player.getGameProfile()); // レールの編集権限
        player.setItemInHand(InteractionHand.MAIN_HAND, jp.ngt.rtm.item.ItemRail.getRailItem(jp.ngt.rtm.item.ItemRail.getDefaultProperty()));
        clickMarker(level, player, player.getMainHandItem(), -1, base);
        helper.assertTrue(level.getBlockEntity(base.offset(0, 0, 8)) instanceof jp.ngt.rtm.rail.TileEntityLargeRailBase, "rail was not laid: " + level.getBlockState(base.offset(0, 0, 8)));
        player.setItemInHand(InteractionHand.MAIN_HAND, wrench);
        clickTop(level, player, wrench, 11, base.offset(0, 0, 8));
        helper.assertTrue(level.getBlockEntity(base) instanceof jp.ngt.rtm.rail.TileEntityMarker back && back.getMarkerRP().height == 1
            && level.getBlockEntity(base.offset(0, 0, 16)) instanceof jp.ngt.rtm.rail.TileEntityMarker, "markers did not come back: " + level.getBlockState(base));
        helper.assertTrue(level.getBlockState(base.offset(0, 0, 8)).isAir(), "rail remained after mode 11");
        level.getServer().getPlayerList().deop(player.getGameProfile());
        helper.succeed();
    }

    /** 中心だけ動き、湧きや成長は起こさず、放っておけば消える */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void trainChunkLoaderIsLight(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = far(helper, 0).offset(3200, 0, 3200);
        var chunk = new net.minecraft.world.level.ChunkPos(at);
        var source = level.getChunkSource();
        helper.assertTrue(!source.hasChunk(chunk.x, chunk.z), "chunk was already loaded");
        // 列車と同じく 1 秒ごとに更新する。読み込みにかかる時間は決まっていないので、動き出すまで待つ
        int[] ticks = {0};
        boolean[] renewing = {true};
        helper.onEachTick(() -> {
            if (renewing[0] && ticks[0]++ % 20 == 0) {
                com.portofino.realtrainmodunofficial.world.TrainChunkLoader.load(level, chunk.x, chunk.z);
            }
        });
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(level.isPositionEntityTicking(at), "center chunk does not tick")).thenExecute(() -> {
            helper.assertTrue(!level.isPositionEntityTicking(at.offset(16, 0, 0)) && source.hasChunk(chunk.x + 2, chunk.z) && !source.hasChunk(chunk.x + 3, chunk.z), "loaded area is not 5x5");
            helper.assertTrue(!level.getForcedChunks().contains(chunk.toLong()), "forced chunks were used");
            renewing[0] = false;
        }).thenWaitUntil(() -> helper.assertTrue(!source.hasChunk(chunk.x, chunk.z), "chunk stayed loaded")).thenSucceed();
    }

    /** リードの生き物を寝台へ。席は保存され、もう 1 回で降りる */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 400, batch = "config_consumers")
    public static void leashedMobTakesSeat(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos base = far(helper, 14);
        var saved = com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry.getAll();
        var all = new java.util.ArrayList<>(saved);
        var gson = new com.google.gson.Gson();
        var definition = gson.fromJson("{\"id\":\"seat_test\",\"vehicleType\":\"EC\"}", com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition.class);
        var config = gson.fromJson("{\"trainName\":\"seat_test\",\"trainType\":\"EC\",\"trainDistance\":6.0,\"slotPos\":[[1.0,0.5,2.0,3],[-1.0,0.5,2.0,0]]}", jp.ngt.rtm.modelpack.cfg.TrainConfig.class);
        config.init();
        definition.setModelConfig(config);
        all.add(definition);
        com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry.setDefinitions(all);
        var train = new jp.ngt.rtm.entity.train.EntityTrain(jp.ngt.rtm.entity.RTMEntities.TRAIN.get(), level);
        train.moveTo(base.getX() + 0.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
        train.setModelName("seat_test");
        train.spawnTrain(level);
        java.util.function.Supplier<java.util.List<jp.ngt.rtm.entity.train.parts.EntityFloor>> berths = () -> level.getEntitiesOfClass(
            jp.ngt.rtm.entity.train.parts.EntityFloor.class, new AABB(base).inflate(12.0D), floor -> floor.getSeatType() == 3);
        // チャンクが動き出すまで待つ
        helper.startSequence().thenWaitUntil(() -> same(helper, 1, berths.get().size(), "berths")).thenExecute(() -> {
            var floor = berths.get().get(0);
            var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "seat_test"));
            player.moveTo(floor.position());
            var pig = net.minecraft.world.entity.EntityType.PIG.create(level);
            pig.moveTo(floor.position());
            level.addFreshEntity(pig);
            pig.setLeashedTo(player, true);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.LEAD));
            floor.interact(player, InteractionHand.MAIN_HAND);
            helper.assertTrue(pig.getVehicle() == train && !pig.isLeashed(), "pig did not sit: " + pig.getVehicle());
            same(helper, 3, jp.ngt.rtm.entity.train.parts.EntityFloor.seatTypeOf(pig), "seat type");
            CompoundTag nbt = new CompoundTag();
            train.saveWithoutId(nbt);
            helper.assertTrue(nbt.getString("seats").contains(pig.getUUID().toString()), "seat was not saved");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            floor.interact(player, InteractionHand.MAIN_HAND);
            helper.assertTrue(pig.getVehicle() == null && !train.hasSeat(pig), "pig did not leave");
            pig.discard();
            for (int i = 0; i < 2; i++) {
                if (train.getBogie(i) != null) {
                    train.getBogie(i).discard();
                }
            }
            train.discard();
            com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry.setDefinitions(saved);
            helper.succeed();
        });
    }

    private static void clickTop(ServerLevel level, net.minecraft.server.level.ServerPlayer player, ItemStack wrench, int mode, BlockPos pos) {
        jp.ngt.mccompat.LegacyItemForms.withDamage(wrench, mode);
        wrench.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos).add(0.0D, 0.5D, 0.0D), net.minecraft.core.Direction.UP, pos, false)));
    }

    /** mode: レンチでなければ負 */
    private static void clickMarker(ServerLevel level, net.minecraft.server.level.ServerPlayer player, ItemStack stack, int mode, BlockPos pos) {
        if (mode >= 0) {
            jp.ngt.mccompat.LegacyItemForms.withDamage(stack, mode);
        }
        level.getBlockState(pos).useItemOn(stack, level, player, InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(pos), net.minecraft.core.Direction.UP, pos, false));
    }

    /** パックが無い試験環境用 */
    private static void registerVehicles() {
        var all = new java.util.ArrayList<>(com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry.getAll());
        String[] types = {"Car", "Ship", "Plane"};
        for (int i = 0; i < 3; i++) {
            String name = com.portofino.realtrainmodunofficial.item.CarItem.DEFAULT_MODELS[i];
            var config = new com.google.gson.Gson().fromJson("{\"name\":\"" + name + "\",\"vehicleType\":\"" + types[i] + "\"}", jp.ngt.rtm.modelpack.cfg.VehicleConfig.class);
            var definition = new com.google.gson.Gson().fromJson("{\"id\":\"" + name + "\",\"vehicleType\":\"" + types[i] + "\"}",
                com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition.class);
            definition.setModelConfig(config);
            all.add(definition);
        }
        com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry.setDefinitions(all);
    }
}
