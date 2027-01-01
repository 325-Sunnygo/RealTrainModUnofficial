package com.portofino.realtrainmodunofficial.script.legacy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 手書きの SRG 名。自動生成より優先 */
final class LegacyCommonMembers {
    private LegacyCommonMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(Entity.class, LegacyEntityMembers.OfEntity.class, null);
        registry.add(LivingEntity.class, LegacyEntityMembers.OfLiving.class, null);
        registry.add(Player.class, LegacyEntityMembers.OfPlayer.class, null);
        registry.add(ServerPlayer.class, LegacyEntityMembers.OfServerPlayer.class, null);
        registry.add(ItemEntity.class, LegacyEntityMembers.OfItemEntity.class, null);
        registry.add(Inventory.class, LegacyEntityMembers.OfInventory.class, null);
        registry.add(Abilities.class, LegacyEntityMembers.OfAbilities.class, null);
        registry.add(Level.class, LegacyWorldMembers.OfLevel.class, LegacyWorldMembers.LevelStatics.class);
        registry.add(ServerLevel.class, LegacyWorldMembers.OfServerLevel.class, null);
        registry.add(LevelChunk.class, LegacyWorldMembers.OfChunk.class, null);
        registry.add(Biome.class, LegacyWorldMembers.OfBiome.class, null);
        registry.add(MinecraftServer.class, LegacyWorldMembers.OfServer.class, LegacyWorldMembers.ServerStatics.class);
        registry.add(jp.ngt.mccompat.WorldCompat.ProviderCompat.class, LegacyWorldMembers.OfProvider.class, null);
        registry.add(Block.class, LegacyBlockMembers.OfBlock.class, LegacyBlockMembers.BlockStatics.class);
        registry.add(BlockState.class, LegacyBlockMembers.OfState.class, null);
        registry.add(BlockEntity.class, LegacyBlockMembers.OfBlockEntity.class, LegacyBlockMembers.BlockEntityStatics.class);
        registry.add(BlockPos.class, LegacyBlockMembers.OfBlockPos.class, LegacyBlockMembers.BlockPosStatics.class);
        registry.add(Vec3i.class, LegacyBlockMembers.OfVec3i.class, null);
        registry.add(Direction.class, LegacyBlockMembers.OfDirection.class, LegacyBlockMembers.DirectionStatics.class);
        registry.add(ItemStack.class, LegacyItemMembers.OfStack.class, LegacyItemMembers.StackStatics.class);
        registry.add(Item.class, LegacyItemMembers.OfItem.class, LegacyItemMembers.ItemStatics.class);
        registry.add(CompoundTag.class, LegacyItemMembers.OfCompound.class, null);
        registry.add(ListTag.class, LegacyItemMembers.OfList.class, null);
        registry.add(Vec3.class, LegacyWorldMembers.OfVec3.class, null);
        registry.add(AABB.class, LegacyWorldMembers.OfBox.class, LegacyWorldMembers.BoxStatics.class);
        registry.add(net.minecraft.util.Mth.class, null, LegacyWorldMembers.MathStatics.class);
        registry.add(Component.class, LegacyWorldMembers.OfComponent.class, null);
        LegacyServerMembers.register(registry);
        LegacyMobMembers.register(registry);
        LegacyMiscMembers.register(registry);
        LegacyLevelMembers.register(registry);
        LegacyGearMembers.register(registry);
        LegacyKindMembers.register(registry);
        LegacyCreatureMembers.register(registry);
        LegacyOddMembers.register(registry);
        LegacyStockMembers.register(registry);
        LegacyAdvancementMembers.register(registry);
        LegacyBasicMembers.register(registry);
        LegacyRecordMembers.register(registry);
        LegacyPlaceMembers.register(registry);
        LegacyTriggerMembers.register(registry);
    }
}
