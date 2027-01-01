package com.portofino.realtrainmodunofficial.script.legacy;

import jp.ngt.mccompat.LegacyBlockIds;
import jp.ngt.mccompat.LegacyItemForms;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** 番号で鳴らす音と効果。今は無い番号は音に直す */
record LegacyEvents(int id, int data, SoundEvent sound) {
    /** 1.7.10 の番号 */
    static LegacyEvents old(int id, int data) {
        int now = switch (id) {
            case 1003 -> 1006;
            case 1004 -> 1009;
            case 1005 -> 1010;
            case 1007, 1008 -> id + 8;
            case 1009, 1010, 1011, 1012 -> id + 9;
            case 1013, 1014, 1015, 1016, 1017, 1018 -> id + 10;
            case 1020, 1021, 1022 -> id + 9;
            default -> id;
        };
        if (id == 2002) {
            var potion = LegacyItemForms.stack(Items.POTION, 1, data).get(DataComponents.POTION_CONTENTS);
            return new LegacyEvents(2002, potion == null ? 0x385DC6 : potion.getColor(), null);
        }
        return of(now, data);
    }

    /** 1.12.2 の番号 */
    static LegacyEvents of(int id, int data) {
        SoundEvent sound = switch (id) {
            case 1005 -> SoundEvents.IRON_DOOR_OPEN;
            case 1006 -> SoundEvents.WOODEN_DOOR_OPEN;
            case 1007 -> SoundEvents.WOODEN_TRAPDOOR_OPEN;
            case 1008 -> SoundEvents.FENCE_GATE_OPEN;
            case 1011 -> SoundEvents.IRON_DOOR_CLOSE;
            case 1012 -> SoundEvents.WOODEN_DOOR_CLOSE;
            case 1013 -> SoundEvents.WOODEN_TRAPDOOR_CLOSE;
            case 1014 -> SoundEvents.FENCE_GATE_CLOSE;
            case 1036 -> SoundEvents.IRON_TRAPDOOR_CLOSE;
            case 1037 -> SoundEvents.IRON_TRAPDOOR_OPEN;
            default -> null;
        };
        if (sound != null) return new LegacyEvents(id, data, sound);
        return switch (id) {
            case 1010 -> {
                Item disc = data == 0 ? null : LegacyItemForms.item(data);
                var registries = LegacyMobMembers.registries();
                JukeboxSong song = disc == null ? null : JukeboxSong.fromStack(registries, new ItemStack(disc)).map(net.minecraft.core.Holder::value).orElse(null);
                yield song == null ? new LegacyEvents(1011, 0, null) : new LegacyEvents(1010, registries.registryOrThrow(Registries.JUKEBOX_SONG).getId(song), null);
            }
            // 煙: 3x3 の番号 → 向き
            case 2000 -> new LegacyEvents(id, Direction.getNearest(data % 3 - 1, 0.0F, data / 3 % 3 - 1).get3DDataValue(), null);
            case 2001 -> {
                BlockState state = LegacyBlockIds.state(data & 4095, data >> 12 & 15);
                yield new LegacyEvents(id, Block.getId(state == null ? LegacyBlockIds.block(data & 4095).defaultBlockState() : state), null);
            }
            default -> new LegacyEvents(id, data, null);
        };
    }

    void play(Level level, Player except, BlockPos pos) {
        if (this.sound == null) level.levelEvent(except, this.id, pos, this.data);
        else level.playSound(except, pos, this.sound, SoundSource.BLOCKS, 1.0F, this.pitch(level.random.nextFloat()));
    }

    void playAll(Level level, BlockPos pos) {
        if (this.sound == null) level.globalLevelEvent(this.id, pos, this.data);
        else this.play(level, null, pos);
    }

    Packet<?> packet(BlockPos pos, boolean global) {
        return this.sound == null ? new ClientboundLevelEventPacket(this.id, pos, this.data, global)
            : new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(this.sound), SoundSource.BLOCKS, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 1.0F, this.pitch(0.5F), 0L);
    }

    private float pitch(float random) {
        return random * 0.1F + 0.9F;
    }
}
