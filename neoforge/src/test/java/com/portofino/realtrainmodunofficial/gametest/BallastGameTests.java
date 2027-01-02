package com.portofino.realtrainmodunofficial.gametest;

import com.mojang.authlib.GameProfile;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.client.render.BallastGeometry;
import com.portofino.realtrainmodunofficial.menu.RailItemMenu;
import com.portofino.realtrainmodunofficial.menu.WorkBenchMenu;
import com.portofino.realtrainmodunofficial.network.SelectModelPayload;
import com.portofino.realtrainmodunofficial.rail.RailDefinition;
import com.portofino.realtrainmodunofficial.rail.RailRegistry;
import jp.ngt.ngtlib.block.NGTOUtil;
import jp.ngt.rtm.RTMRail;
import jp.ngt.rtm.block.tileentity.TileEntityTrainWorkBench;
import jp.ngt.rtm.item.ItemRail;
import jp.ngt.rtm.rail.BlockLargeRailBase;
import jp.ngt.rtm.rail.BlockMarker;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import jp.ngt.rtm.rail.util.RailPosition;
import jp.ngt.rtm.rail.util.RailProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.UUID;

/** 道床が JSON の設定どおりか */
@GameTestHolder("realtrainmodunofficial")
@PrefixGameTestTemplate(false)
public final class BallastGameTests {
    private static final int Y = 90;

    /** 試験ごとに離れた所 */
    private static BlockPos far(GameTestHelper helper, int index) {
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        BlockPos pos = new BlockPos((origin.getX() >> 4) + 200 + index * 8 << 4, Y, (origin.getZ() >> 4) + 300 << 4).offset(4, 0, 2);
        for (int x = -1; x <= 2; x++) {
            for (int z = -1; z <= 2; z++) {
                helper.getLevel().getChunk((pos.getX() >> 4) + x, (pos.getZ() >> 4) + z);
            }
        }
        return pos;
    }

    private static void same(GameTestHelper helper, Object expected, Object actual, String what) {
        helper.assertTrue(String.valueOf(expected).equals(String.valueOf(actual)), what + ": " + actual + " (expected " + expected + ")");
    }

    private static String text(RailProperty prop) {
        return prop == null ? "null" : prop.railModel + "/" + BuiltInRegistries.BLOCK.getKey(prop.block).getPath() + ":" + prop.blockMetadata
            + "/" + BuiltInRegistries.BLOCK.getKey(prop.blockState().getBlock()).getPath() + "/" + prop.blockHeight;
    }

    private static ItemStack variant(String model, int index) {
        return ItemRail.getSubItems().stream().filter(stack -> ItemRail.getProperty(stack).railModel.equals(model)).toList().get(index);
    }

    private static FakePlayer player(ServerLevel level, boolean creative) {
        FakePlayer player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "ballast_test"));
        player.getAbilities().instabuild = creative;
        return player;
    }

    /** z 方向のレール */
    private static TileEntityLargeRailCore lay(ServerLevel level, BlockPos pos, int length, int rise, RailProperty prop) {
        var start = new RailPosition(pos.getX(), pos.getY(), pos.getZ(), (byte) 0);
        var end = new RailPosition(pos.getX(), pos.getY() + rise, pos.getZ() + length, (byte) 4);
        BlockMarker.createRail(level, pos.getX(), pos.getY(), pos.getZ(), List.of(start, end), prop, true, true);
        return (TileEntityLargeRailCore) level.getBlockEntity(pos);
    }

    private static List<TileEntityLargeRailBase> rails(ServerLevel level, BlockPos pos, int length) {
        List<TileEntityLargeRailBase> list = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-4, -1, -2), pos.offset(4, 3, length + 2))) {
            if (level.getBlockEntity(p) instanceof TileEntityLargeRailBase rail) {
                list.add(rail);
            }
        }
        return list;
    }

    @GameTest(template = "signal_attachment_empty")
    public static void creativeVariantsFollowJson(GameTestHelper helper) {
        int expected = 0;
        for (RailDefinition def : RailRegistry.getAll()) {
            expected += def.getConfig().defaultBallast == null ? 0 : def.getConfig().defaultBallast.length;
        }
        List<String> names = ItemRail.getSubItems().stream().map(stack -> text(ItemRail.getProperty(stack))).toList();
        same(helper, expected, names.size(), "creative rail items");
        helper.assertTrue(names.equals(names.stream().sorted((a, b) -> a.substring(0, a.indexOf('/')).compareTo(b.substring(0, b.indexOf('/')))).toList()),
            "creative rails are not ordered by name");
        same(helper, "1067mm_Wood/gravel:0/gravel/0.0625", text(ItemRail.getProperty(variant("1067mm_Wood", 0))), "wood");
        same(helper, "1067mm_Wood/snow_block:0/snow_block/0.24", text(ItemRail.getProperty(variant("1067mm_Wood", 1))), "snow");
        same(helper, "1067mm_Tram/white_carpet:7/gray_carpet/0.0625", text(ItemRail.getProperty(variant("1067mm_Tram", 0))), "tram");
        for (String model : new String[]{"1067mm_HP_Wood", "GuidingRail", "Monorail_StraddleBeam", "1067mm_Guard", "1067mm_overpass_N_slab"}) {
            same(helper, model + "/air:0/air/0.0625", text(ItemRail.getProperty(variant(model, 0))), "no ballast");
        }
        helper.assertTrue(names.stream().noneMatch(name -> name.startsWith("762mm_PC/") || name.startsWith("1524mm_PC/")), "rail without defaultBallast is listed");
        same(helper, "Rail (1067mm_HP_Wood)", variant("1067mm_HP_Wood", 0).getHoverName().getString(), "name without ballast");
        same(helper, "Rail (1067mm_Wood, Gravel)", variant("1067mm_Wood", 0).getHoverName().getString(), "name with ballast");
        helper.succeed();
    }

    @GameTest(template = "signal_attachment_empty")
    public static void modelChangeKeepsBallast(GameTestHelper helper) {
        ItemStack none = variant("1067mm_HP_Wood", 0);
        ItemRail item = (ItemRail) none.getItem();
        item.setModelName(none, "1067mm_PC");
        same(helper, "1067mm_PC/air:0/air/0.0625", text(ItemRail.getProperty(none)), "model change on a rail without ballast");
        same(helper, "1067mm_PC", item.getModelName(none), "model name");

        // 選択画面から
        FakePlayer player = player(helper.getLevel(), true);
        IPayloadContext context = (IPayloadContext) Proxy.newProxyInstance(BallastGameTests.class.getClassLoader(), new Class<?>[]{IPayloadContext.class},
            (proxy, method, args) -> {
                if (method.getName().equals("enqueueWork")) ((Runnable) args[0]).run();
                return method.getName().equals("player") ? player : null;
            });
        ItemStack snow = variant("1067mm_Wood", 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, snow);
        SelectModelPayload.handleOnServer(new SelectModelPayload("762mm_PC"), context);
        same(helper, "762mm_PC/snow_block:0/snow_block/0.24", text(ItemRail.getProperty(snow)), "selection screen");

        // 前の版の道床なし
        ItemStack old = new ItemStack(RealTrainModUnofficialItems.RAIL_ITEM.get());
        same(helper, "null", text(ItemRail.getProperty(old)), "rail without a model");
        old.set(RealTrainModUnofficialComponents.SELECTED_MODEL_ID.get(), "1067mm_HP_Wood");
        old.set(RealTrainModUnofficialComponents.SELECTED_BALLAST.get(), "");
        same(helper, "1067mm_HP_Wood/air:0/air/0.0625", text(ItemRail.getProperty(old)), "old item");
        player.setItemInHand(InteractionHand.MAIN_HAND, old);
        SelectModelPayload.handleOnServer(new SelectModelPayload("1435mm_PC"), context);
        same(helper, "1435mm_PC/air:0/air/0.0625", text(ItemRail.getProperty(old)), "old item after selection");
        helper.assertTrue(old.get(RealTrainModUnofficialComponents.SELECTED_BALLAST.get()) == null, "old ballast value remains");
        helper.succeed();
    }

    @GameTest(template = "signal_attachment_empty")
    public static void settingsMenu(GameTestHelper helper) {
        FakePlayer player = player(helper.getLevel(), true);
        ItemStack rail = variant("1067mm_Wood", 0);
        player.getInventory().selected = 0;
        player.getInventory().setItem(0, rail);
        RailItemMenu menu = new RailItemMenu(1, player.getInventory());
        menu.setCarried(new ItemStack(Items.GRAY_WOOL));
        menu.clicked(0, 0, ClickType.PICKUP, player);
        menu.apply(0.5F, false);
        same(helper, "1067mm_Wood/white_wool:7/gray_wool/0.5", text(ItemRail.getProperty(rail)), "ballast slot");
        menu.apply(-1.0F, true);
        same(helper, "1067mm_Wood/air:0/air/0.0625", text(ItemRail.getProperty(rail)), "No Ballast");
        menu = new RailItemMenu(1, player.getInventory());
        menu.apply(0.25F, false);
        same(helper, "1067mm_Wood/air:0/air/0.25", text(ItemRail.getProperty(rail)), "height only");
        helper.succeed();
    }

    @GameTest(template = "signal_attachment_empty", timeoutTicks = 200)
    public static void laidBallast(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        int index = 0;
        for (var entry : new TreeMap<>(java.util.Map.of("NoModel_W1", 1, "NoModel_W3", 3, "NoModel_W5", 5, "1067mm_HP_Wood", 3)).entrySet()) {
            BlockPos pos = far(helper, index++);
            lay(level, pos, 12, 0, ItemRail.getProperty(variant(entry.getKey(), 0)));
            boolean none = entry.getKey().equals("1067mm_HP_Wood");
            for (int z = 2; z <= 10; z++) {
                int width = 0;
                for (int x = -4; x <= 4; x++) {
                    BlockPos p = pos.offset(x, 0, z);
                    if (!(level.getBlockState(p).getBlock() instanceof BlockLargeRailBase)) continue;
                    width++;
                    BallastGeometry.Shape shape = BallastGeometry.shapeAt(level, p);
                    helper.assertTrue(none == (shape == null), entry.getKey() + " ballast at " + p + ": " + shape);
                    if (!none) {
                        same(helper, Blocks.STONE, shape.source().getBlock(), entry.getKey() + " block");
                        for (float h : shape.heights()) same(helper, 0.0625F, h, entry.getKey() + " height");
                    }
                }
                same(helper, entry.getValue(), width, entry.getKey() + " width");
            }
        }

        // 厚みは見た目だけで、当たり判定はレールの高さ
        BlockPos snow = far(helper, index++);
        TileEntityLargeRailCore core = lay(level, snow, 12, 0, ItemRail.getProperty(variant("1067mm_Wood", 1)));
        BlockPos side = snow.offset(1, 0, 6);
        for (float h : BallastGeometry.shapeAt(level, side).heights()) helper.assertTrue(Math.abs(h - 0.24F) < 1.0E-5F, "snow height " + h);
        same(helper, 0.0625D, level.getBlockState(side).getCollisionShape(level, side).max(net.minecraft.core.Direction.Axis.Y), "collision height");
        // 敷いた後の置き換え
        core.replaceRail(ItemRail.getProperty(variant("1067mm_HP_Wood", 0)));
        helper.assertTrue(BallastGeometry.shapeAt(level, side) == null, "ballast remains after replacing with a rail without ballast");
        core.replaceRail(ItemRail.getProperty(variant("1067mm_Tram", 0)));
        same(helper, Blocks.GRAY_CARPET, BallastGeometry.shapeAt(level, side).source().getBlock(), "replaced ballast");

        // 坂は前後で高さが違う
        BlockPos slope = far(helper, index);
        lay(level, slope, 12, 1, ItemRail.getProperty(variant("1067mm_Wood", 0)));
        for (TileEntityLargeRailBase rail : rails(level, slope, 12)) {
            BlockPos p = rail.getBlockPos();
            if (p.getZ() - slope.getZ() < 2 || p.getZ() - slope.getZ() > 9) continue;
            float[] h = BallastGeometry.shapeAt(level, p).heights();
            helper.assertTrue(h[0] > h[3] && h[1] > h[2] && Math.abs(h[0] - h[1]) < 0.02F, "slope corners " + java.util.Arrays.toString(h));
        }
        helper.succeed();
    }

    @GameTest(template = "signal_attachment_empty", timeoutTicks = 200)
    public static void turntableHasBallastAtCore(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = far(helper, 10);
        var start = new RailPosition(pos.getX(), Y, pos.getZ(), 0, 1);
        var end = new RailPosition(pos.getX(), Y, pos.getZ() + 8, 4, 1);
        BlockMarker.createRail(level, pos.getX(), Y, pos.getZ(), List.of(start, end), ItemRail.getProperty(variant("1067mm_Wood", 0)), true, true);
        BlockPos center = pos.offset(0, 0, 4);
        helper.assertTrue(level.getBlockState(center).is(jp.ngt.rtm.rail.RTMRailBlocks.TURNTABLE_CORE.get()), "no turntable core");
        same(helper, Blocks.GRAVEL, BallastGeometry.shapeAt(level, center).source().getBlock(), "turntable core ballast");
        same(helper, Blocks.GRAVEL, BallastGeometry.shapeAt(level, center.offset(3, 0, 0)).source().getBlock(), "turntable edge ballast");
        helper.succeed();
    }

    @GameTest(template = "signal_attachment_empty", timeoutTicks = 200)
    public static void nbtRoundTrip(GameTestHelper helper) {
        List<String> lost = new ArrayList<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            CompoundTag nbt = new CompoundTag();
            new RailProperty("1067mm_Wood", block, 0, 0.3F, false).writeToNBT(nbt);
            RailProperty read = RailProperty.readFromNBT(nbt);
            if (read.blockState().getBlock() != block || read.blockHeight != 0.3F || read.autoSplit) {
                lost.add(BuiltInRegistries.BLOCK.getKey(block) + " -> " + text(read) + " " + nbt.getString("BlockName"));
            }
        }
        helper.assertTrue(lost.isEmpty(), "ballast lost in NBT: " + lost.size() + " " + lost);

        // 本家のセーブ
        CompoundTag carpet = new CompoundTag();
        carpet.putString("RailModel", "1067mm_Tram");
        carpet.putString("BlockName", "minecraft:carpet");
        carpet.putInt("BlockMetadata", 7);
        carpet.putFloat("BlockHeight", 0.0F);
        same(helper, "1067mm_Tram/white_carpet:7/gray_carpet/0.0625", text(RailProperty.readFromNBT(carpet)), "1.7.10 rail");
        CompoundTag written = new CompoundTag();
        RailProperty.readFromNBT(carpet).writeToNBT(written);
        same(helper, "minecraft:carpet/7", written.getString("BlockName") + "/" + written.getInt("BlockMetadata"), "1.7.10 names");
        // 前の版のセーブ
        carpet.putString("BlockName", "minecraft:gray_carpet");
        carpet.putInt("BlockMetadata", 0);
        same(helper, "1067mm_Tram/white_carpet:7/gray_carpet/0.0625", text(RailProperty.readFromNBT(carpet)), "flattened rail");

        // 同じブロックでもメタ値と高さはアイテムに残る
        same(helper, "1067mm_Wood/stone:2/polished_granite/0.375",
            text(ItemRail.getProperty(ItemRail.getRailItem(new RailProperty("1067mm_Wood", Blocks.STONE, 2, 0.375F)))), "item metadata");

        ServerLevel level = helper.getLevel();
        BlockPos pos = far(helper, 12);
        TileEntityLargeRailCore core = lay(level, pos, 10, 0, ItemRail.getProperty(variant("1067mm_Tram", 0)));
        core.addSubRail(ItemRail.getProperty(variant("1067mm_HP_Wood", 0)));
        CompoundTag saved = core.saveWithFullMetadata(level.registryAccess());
        core.setProperty(ItemRail.getDefaultProperty());
        core.loadWithComponents(saved, level.registryAccess());
        same(helper, "1067mm_Tram/white_carpet:7/gray_carpet/0.0625", text(core.getProperty()), "saved rail");
        same(helper, "1067mm_HP_Wood/air:0/air/0.0625", text(core.subRails.get(0)), "saved sub rail");

        same(helper, "1067mm_Abt/air:0/air/0.0625", text(RTMRail.getProperty((byte) 2, 0)), "old rail without ballast");
        same(helper, "1435mm_PC/snow_block:0/snow_block/0.24375", text(RTMRail.getProperty((byte) 3, 4)), "old rail on snow");
        same(helper, "1067mm_Tram/white_wool:7/gray_wool/0.0625", text(RTMRail.getProperty((byte) 0, 5)), "old tram rail");
        helper.succeed();
    }

    @GameTest(template = "signal_attachment_empty", timeoutTicks = 200)
    public static void dropAndPickKeepBallast(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (boolean creative : new boolean[]{false, true}) {
            BlockPos pos = far(helper, creative ? 15 : 14);
            lay(level, pos, 10, 0, ItemRail.getProperty(variant("1067mm_Tram", 0)));
            BlockPos hit = pos.offset(1, 0, 5);
            ItemStack picked = level.getBlockState(hit).getBlock().getCloneItemStack(level, hit, level.getBlockState(hit));
            helper.assertTrue(picked.is(RealTrainModUnofficialItems.RAIL_ITEM.get()), "picked " + picked);
            same(helper, "1067mm_Tram/white_carpet:7/gray_carpet/0.0625", text(ItemRail.getProperty(picked)), "picked rail");
            Player player = player(level, creative);
            level.getServer().getPlayerList().op(player.getGameProfile());
            level.getBlockState(hit).getBlock().onDestroyedByPlayer(level.getBlockState(hit), level, hit, player, true, level.getFluidState(hit));
            List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(hit).inflate(3.0D));
            same(helper, creative ? 0 : 1, drops.size(), "drops");
            for (ItemEntity drop : drops) {
                same(helper, "1067mm_Tram/white_carpet:7/gray_carpet/0.0625", text(ItemRail.getProperty(drop.getItem())), "dropped rail");
                helper.assertTrue(ItemStack.isSameItemSameComponents(drop.getItem(), variant("1067mm_Tram", 0)), "drop differs from the creative item");
                drop.discard();
            }
            same(helper, 0, rails(level, pos, 10).size(), "blocks left");
            level.getServer().getPlayerList().deop(player.getGameProfile());
        }
        helper.succeed();
    }

    @GameTest(template = "signal_attachment_empty", timeoutTicks = 200)
    public static void workBenchBallast(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(0, 1, 0));
        level.setBlock(pos, RealTrainModUnofficialBlocks.RAIL_WORKBENCH.get().defaultBlockState(), 3);
        var bench = (TileEntityTrainWorkBench) level.getBlockEntity(pos);
        WorkBenchMenu menu = new WorkBenchMenu(1, player(level, true).getInventory(), bench, true);
        menu.setRail("1067mm_PC", 0.125F);
        same(helper, "1067mm_PC/air:0/air/0.125", text(ItemRail.getProperty(menu.getSample())), "no ballast");
        menu.getSlot(36).set(new ItemStack(Items.SPRUCE_PLANKS));
        same(helper, "1067mm_PC/oak_planks:1/spruce_planks/0.125", text(ItemRail.getProperty(menu.getSample())), "ballast");
        level.removeBlock(pos, false);
        helper.succeed();
    }

    /** 写した先へ線形も動くこと */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 200)
    public static void copiedRailMoves(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos from = far(helper, 17), to = far(helper, 19).offset(3, 7, 5);
        for (int length : new int[]{10, 28}) { // 28 はチャンクで分かれる
            TileEntityLargeRailCore source = lay(level, from, length, 0, ItemRail.getProperty(variant("1067mm_Tram", 0)));
            int before = rails(level, from, length).size();
            var copy = NGTOUtil.copyBlocks(level, from.getX() - 2, from.getY(), from.getZ(), 5, 1, length + 1);
            BlockPos move = to.subtract(from);
            NGTOUtil.setBlocks(level, to.getX() - 2, to.getY(), to.getZ(), copy, 3);
            List<TileEntityLargeRailBase> moved = rails(level, to, length);
            same(helper, before, moved.size(), "copied blocks");
            for (TileEntityLargeRailBase rail : moved) {
                TileEntityLargeRailCore core = rail.getRailCore();
                helper.assertTrue(core != null && core != source, "copied block does not belong to the copy: " + rail.getBlockPos());
                var map = core.getRailMap(null);
                helper.assertTrue(Math.abs(map.getRailPos(8, 4)[1] - (to.getX() + 0.5D)) < 0.01D && Math.abs(map.getRailHeight(8, 4) - to.getY() - 0.0625D) < 0.01D,
                    "rail map did not move: " + java.util.Arrays.toString(map.getRailPos(8, 4)) + " " + map.getRailHeight(8, 4));
            }
            var copied = (TileEntityLargeRailCore) level.getBlockEntity(to);
            RailPosition[] a = source.getLogicalRailPositions(), b = copied.getLogicalRailPositions();
            for (int i = 0; i < 2; i++) {
                same(helper, new BlockPos(a[i].blockX, a[i].blockY, a[i].blockZ).offset(move), new BlockPos(b[i].blockX, b[i].blockY, b[i].blockZ), "logical end " + i);
            }
            copied.breakLogicalRail();
            same(helper, 0, rails(level, to, length).size(), "blocks left after breaking the copy");
            same(helper, before, rails(level, from, length).size(), "source after breaking the copy");
            source.breakLogicalRail();
        }
        helper.succeed();
    }
}
