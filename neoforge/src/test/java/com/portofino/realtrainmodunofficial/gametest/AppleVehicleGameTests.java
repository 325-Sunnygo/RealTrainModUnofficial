package com.portofino.realtrainmodunofficial.gametest;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.item.CarItem;
import com.portofino.realtrainmodunofficial.item.TrainItem;
import jp.ngt.mccompat.LegacyItemForms;
import jp.ngt.ngtlib.util.PermissionManager;
import jp.ngt.rtm.RTMCore;
import jp.ngt.rtm.block.tileentity.MechanismType;
import jp.ngt.rtm.block.tileentity.TileEntityMechanism;
import jp.ngt.rtm.entity.train.EntityTrain;
import jp.ngt.rtm.entity.train.util.TrainState;
import jp.ngt.rtm.entity.vehicle.EntityLift;
import jp.ngt.rtm.entity.vehicle.EntityTrolley;
import jp.apple.appleextended.config.AppleConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/** 機構・リフト・トロッコ・レーザー銃・脱線の確認 */
@GameTestHolder("realtrainmodunofficial")
@PrefixGameTestTemplate(false)
public final class AppleVehicleGameTests {
    /** ほかのテストから離れた空中 */
    private static BlockPos area(GameTestHelper helper, int offset) {
        BlockPos pos = helper.absolutePos(BlockPos.ZERO).offset(offset, 0, offset).atY(90);
        for (int x = pos.getX() - 16 >> 4; x <= pos.getX() + 16 >> 4; x++) {
            for (int z = pos.getZ() - 16 >> 4; z <= pos.getZ() + 16 >> 4; z++) {
                helper.getLevel().setChunkForced(x, z, true);
                helper.getLevel().getChunk(x, z);
            }
        }
        return pos;
    }

    private static TileEntityMechanism mechanism(GameTestHelper helper, BlockPos pos, String model) {
        helper.getLevel().setBlock(pos, RealTrainModUnofficialBlocks.MECHANISM.get().defaultBlockState(), 3);
        TileEntityMechanism tile = (TileEntityMechanism) helper.getLevel().getBlockEntity(pos);
        tile.setModelName(model);
        tile.setSide(1);
        helper.assertTrue(tile.getMechanismConfig().getName().equals(model), model + " -> " + tile.getMechanismConfig().getName());
        return tile;
    }

    private static void speed(GameTestHelper helper, TileEntityMechanism tile, float expected) {
        float actual = tile.getOutputRaw(1);
        helper.assertTrue(Math.abs(actual - expected) < 0.01F, tile.getMechanismConfig().getName() + ": " + actual + " expected " + expected);
    }

    private static void permit(Player player, String category, Runnable action) {
        var names = PermissionManager.INSTANCE.getPlayerList(category);
        names.add(player.getGameProfile().getName());
        try {
            action.run();
        } finally {
            names.remove(player.getGameProfile().getName());
        }
    }

    /** 電動機 → 歯車 → クラッチ → 減速機 */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void mechanismTurns(GameTestHelper helper) {
        BlockPos pos = area(helper, 13312);
        mechanism(helper, pos, "motor_3000");
        TileEntityMechanism gear = mechanism(helper, pos.above(), "gear_1000mm");
        TileEntityMechanism small = mechanism(helper, pos.above().east(), "gear_500mm");
        TileEntityMechanism clutch = mechanism(helper, pos.above(2), "clutch");
        TileEntityMechanism decelerator = mechanism(helper, pos.above(3), "decelerator_05");
        helper.startSequence().thenExecuteAfter(20, () -> {
            speed(helper, gear, 0.0F);
            helper.getLevel().setBlock(pos.west(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        }).thenWaitUntil(() -> {
            speed(helper, gear, 3000.0F);
            speed(helper, small, -6000.0F);
            speed(helper, clutch, 3000.0F);
            speed(helper, decelerator, 150.0F);
        }).thenExecute(() -> helper.getLevel().setBlock(pos.above(2).west(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3)
        ).thenExecuteAfter(5, () -> {
            speed(helper, gear, 3000.0F);
            speed(helper, clutch, 0.0F);
            speed(helper, decelerator, 0.0F);
        }).thenSucceed();
    }

    /** 電線でつないだ滑車の間をリフトが動く */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 60000)
    public static void liftFollowsPulleys(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = area(helper, 14336);
        mechanism(helper, pos, "motor_3000");
        mechanism(helper, pos.above(), "decelerator_05");
        TileEntityMechanism near = mechanism(helper, pos.above(2), "pulley_1000mm");
        TileEntityMechanism far = mechanism(helper, pos.above(2).south(10), "pulley_1000mm");
        level.setBlock(pos.west(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(RealTrainModUnofficialItems.WIRE_ITEM.get()));
        near.onRightClick(player);
        helper.assertTrue(near.isConnectedToPlayer(), "not waiting for the target");
        far.onRightClick(player);
        far.onRightClick(player);
        near.onRightClick(player);
        helper.assertTrue(far.getBlockPos().equals(near.getPulleySource()) && near.getBlockPos().equals(far.getPulleySource()),
            near.getPulleySource() + " " + far.getPulleySource());
        EntityLift lift = new EntityLift(level);
        lift.setVehicleId(LegacyItemForms.carModel(CarItem.LIFT));
        helper.assertTrue(lift.getGripPos()[1] == 3.5F, "grip " + lift.getGripPos()[1]);
        double[] range = {Double.MAX_VALUE, -Double.MAX_VALUE};
        helper.startSequence().thenWaitUntil(() -> {
            speed(helper, near, 150.0F);
            speed(helper, far, 150.0F);
        }).thenExecute(() -> {
            lift.hang(near);
            level.addFreshEntity(lift);
        }).thenWaitUntil(() -> {
            double x = lift.getX() - pos.getX() - 0.5D, z = lift.getZ() - pos.getZ() - 0.5D;
            helper.assertTrue(Math.abs(x) < 0.51D && z > -0.51D && z < 10.51D
                && Math.abs(lift.getY() + 3.5D - pos.getY() - 2.5D) < 0.01D, "left the rope: " + lift.position());
            range[0] = Math.min(range[0], z);
            range[1] = Math.max(range[1], z);
            helper.assertTrue(range[0] < 0.5D && range[1] > 9.5D, "moved only " + range[0] + " to " + range[1]);
        }).thenExecute(() -> {
            CompoundTag saved = lift.saveWithoutId(new CompoundTag());
            EntityLift copy = new EntityLift(level);
            copy.load(saved);
            helper.assertTrue(copy.saveWithoutId(new CompoundTag()).getIntArray("pulley_pos").length == 3
                && copy.getVehicleId().equals(lift.getVehicleId()), "lift data was lost");
            lift.discard();
        }).thenSucceed();
    }

    /** 本家の NBT と、設置物だった頃の機構 */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 400)
    public static void mechanismData(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = area(helper, 15360);
        CompoundTag tag = new CompoundTag(), state = new CompoundTag();
        state.putString("ResourceName", "pulley_4000mm");
        tag.putString("id", "minecraft:temechanism");
        tag.put("state", state);
        tag.putByte("side", (byte) 2);
        tag.putByte("dir", (byte) 3);
        tag.putIntArray("source", new int[]{pos.getX(), 70, pos.getZ()});
        tag.putBoolean("invert", true);
        TileEntityMechanism tile = mechanism(helper, pos, "gear_1000mm");
        tile.loadLegacy(tag);
        TileEntityMechanism copy = mechanism(helper, pos.above(2), "gear_1000mm");
        copy.loadLegacy(tile.saveLegacy());
        for (TileEntityMechanism loaded : List.of(tile, copy)) {
            helper.assertTrue(loaded.getMechanismType() == MechanismType.PULLEY && loaded.getSide() == Direction.NORTH && loaded.getDir() == 3
                && loaded.invertWirePos && !loaded.isConnectedToPlayer() && pos.atY(70).equals(loaded.getPulleySource()), "loaded " + loaded.savePlain());
        }
        BlockPos old = pos.east(3);
        level.setBlock(old, RealTrainModUnofficialBlocks.INSTALLED_OBJECT.get().defaultBlockState(), 3);
        ((InstalledObjectBlockEntity) level.getBlockEntity(old)).setDefinition(
            mechanism(helper, pos.above(4), "clutch").getDefinitionId(), InstalledObjectCategory.MECHANISM, 0.0F);
        helper.succeedWhen(() -> helper.assertTrue(level.getBlockEntity(old) instanceof TileEntityMechanism converted
            && converted.getMechanismConfig().getName().equals("clutch"), "not converted: " + level.getBlockEntity(old)));
    }

    /** 線路へ置く、引く、壊す */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void trolleysPull(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = area(helper, 16384);
        for (int i = -8; i <= 8; i++) {
            level.setBlock(pos.offset(0, -1, i), Blocks.STONE.defaultBlockState(), 3);
            level.setBlock(pos.offset(0, 0, i), Blocks.RAIL.defaultBlockState(), 3);
        }
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = LegacyItemForms.stack(RealTrainModUnofficialItems.CAR_ITEM.get(), 1, CarItem.TROLLEY);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        helper.assertTrue(LegacyItemForms.damage(stack) == CarItem.TROLLEY, "damage " + LegacyItemForms.damage(stack));
        permit(player, RTMCore.EDIT_VEHICLE, () -> stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
            new BlockHitResult(pos.getCenter(), Direction.UP, pos, false))));
        helper.assertTrue(stack.isEmpty(), "item was not used");
        EntityTrolley back = new EntityTrolley(level);
        back.setVehicleId(LegacyItemForms.carModel(CarItem.TROLLEY));
        back.setPos(pos.getX() + 0.5D, pos.getY() + 0.0625D, pos.getZ() - 1.1D);
        level.addFreshEntity(back);
        EntityTrolley[] front = {null};
        double[] start = {0.0D};
        helper.startSequence().thenWaitUntil(() -> {
            front[0] = level.getEntitiesOfClass(EntityTrolley.class, new AABB(pos), entity -> entity != back).stream().findFirst().orElse(null);
            helper.assertTrue(front[0] != null && front[0].tickCount > 2 && back.tickCount > 2, "no trolley");
        }).thenExecute(() -> {
            start[0] = back.getZ();
            front[0].setDeltaMovement(0.0D, 0.0D, 0.3D);
        }).thenWaitUntil(() -> helper.assertTrue(back.getZ() > start[0] + 0.1D, "not pulled: " + back.getZ())
        ).thenExecute(() -> {
            var source = level.damageSources().playerAttack(player);
            front[0].hurt(source, 1.0F);
            helper.assertTrue(!front[0].isRemoved(), "broken without the permission");
            permit(player, RTMCore.EDIT_VEHICLE, () -> front[0].hurt(source, 1.0F));
            helper.assertTrue(front[0].isRemoved(), "not broken");
            back.discard();
        }).thenWaitUntil(() -> helper.assertTrue(level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(8.0D)).stream()
            .anyMatch(item -> LegacyItemForms.damage(item.getItem()) == CarItem.TROLLEY), "no drop")).thenSucceed();
    }

    /** 真下へ撃つ */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void razerMeltsBlocks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = area(helper, 17408);
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-6, 0, -6), pos.offset(6, 0, 6))) {
            level.setBlock(at, Blocks.STONE.defaultBlockState(), 3);
        }
        level.setBlock(pos, Blocks.BEDROCK.defaultBlockState(), 3);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.moveTo(pos.getX() + 0.5D, pos.getY() + 12.0D, pos.getZ() + 0.5D, 0.0F, 90.0F);
        ItemStack gun = new ItemStack(RealTrainModUnofficialItems.RAZER_GUN_ITEM.get());
        Pig pig = EntityType.PIG.create(level);
        pig.moveTo(pos.getX() + 2.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 0.0F, 0.0F);
        pig.setNoAi(true);
        level.addFreshEntity(pig);
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(pig.tickCount > 2, "pig is not ticking")
        ).thenExecute(() -> {
            // 権限が無い
            gun.getItem().onUseTick(level, player, gun, 60);
            helper.assertTrue(gun.getDamageValue() == 0, "fired without the permission");
            permit(player, RTMCore.USE_RAZER, () -> {
                gun.getItem().onUseTick(level, player, gun, 58);
                helper.assertTrue(gun.getDamageValue() == 0, "fired twice");
                gun.getItem().onUseTick(level, player, gun, 60);
            });
            helper.assertTrue(gun.getDamageValue() == 1, "did not fire");
            helper.assertTrue(Math.abs(player.getDeltaMovement().y - 1.5D) < 0.01D, "recoil " + player.getDeltaMovement());
        }).thenExecuteAfter(5, () -> {
            helper.assertTrue(level.getBlockState(pos).is(Blocks.BEDROCK), "bedrock was melted");
            helper.assertTrue(level.getBlockState(pos.offset(1, 0, 0)).isAir(), "not melted");
            helper.assertTrue(level.getBlockState(pos.offset(-3, 0, -2)).is(Blocks.MAGMA_BLOCK), "no magma");
            helper.assertTrue(level.getBlockState(pos.offset(5, 0, 0)).is(Blocks.STONE), "melted too much");
            helper.assertTrue(!pig.isAlive(), "pig is alive");
        }).thenSucceed();
    }

    /** レールの端で止まり、戻れる */
    @GameTest(template = "signal_attachment_empty", timeoutTicks = 4000)
    public static void trainStopsOffRail(GameTestHelper helper) {
        BlockPos start = AppleExtendedGameTests.rail(helper, 18432, 60);
        EntityTrain train = AppleExtendedGameTests.place(helper, start.offset(0, 0, 30),
            List.of(new TrainItem.Car(AppleExtendedGameTests.train(helper), false))).get(0);
        int[] ticks = {0};
        boolean[] stopped = {false};
        double[] at = {0.0D};
        AppleExtendedGameTests.everyTick(helper, List.of(train), () -> {
            train.setTrainStateData(TrainState.TrainStateType.State_Direction.id, TrainState.Direction_Front.data);
            AppleConfig.enableTrainSafety = true;
        }, () -> {
            if (!stopped[0] && train.onRail) {
                train.setSpeed(0.8F);
            } else if (!stopped[0]) {
                stopped[0] = true;
                at[0] = train.getZ();
                helper.assertTrue(train.getSpeed() == 0.0F, "speed " + train.getSpeed());
            } else if (++ticks[0] == 10) {
                helper.assertTrue(!train.onRail && train.getZ() == at[0] && train.getSpeed() == 0.0F, "moved to " + train.getZ());
            } else if (ticks[0] > 10) {
                train.setSpeed(-0.8F);
                if (ticks[0] == 20) {
                    helper.assertTrue(train.onRail && Math.abs(train.getZ() - at[0]) > 2.0D, "did not return: " + train.getZ());
                    AppleExtendedGameTests.remove(List.of(train));
                    helper.succeed();
                }
            }
        });
    }
}
