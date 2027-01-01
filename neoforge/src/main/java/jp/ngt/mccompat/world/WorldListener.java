package jp.ngt.mccompat.world;

import jp.ngt.mccompat.WorldCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** IWorldAccess と IWorldEventListener。world.addWorldAccess で足した物へ世界の出来事を知らせる */
@SuppressWarnings("unused")
public interface WorldListener {
    Map<Level, List<WorldListener>> ADDED = java.util.Collections.synchronizedMap(new WeakHashMap<>());

    static void add(Level level, WorldListener listener) { ADDED.computeIfAbsent(level, key -> new CopyOnWriteArrayList<>()).add(listener); }
    static void remove(Level level, WorldListener listener) { List<WorldListener> all = ADDED.get(level); if (all != null) all.remove(listener); }
    static void tell(Level level, Consumer<WorldListener> news) {
        if (ADDED.isEmpty()) return;
        List<WorldListener> all = ADDED.get(level);
        if (all != null) all.forEach(news);
    }

    static void block(Level level, BlockPos p, BlockState old, BlockState now, int flags) {
        tell(level, each -> {
            each.func_147586_a(p.getX(), p.getY(), p.getZ());
            each.func_184376_a(WorldCompat.of(level), p, old, now, flags);
        });
    }
    static void sound(Level level, Player except, double x, double y, double z, SoundEvent sound, Object source, float volume, float pitch) {
        tell(level, each -> {
            each.func_85102_a(except, sound.getLocation().getPath(), x, y, z, volume, pitch);
            each.func_184375_a(except, sound, source, x, y, z, volume, pitch);
        });
    }
    static void effect(Level level, Player except, int type, BlockPos p, int data) {
        tell(level, each -> {
            each.func_72706_a(except, type, p.getX(), p.getY(), p.getZ(), data);
            each.func_180439_a(except, type, p, data);
        });
    }
    static void broadcast(Level level, int type, BlockPos p, int data) {
        tell(level, each -> {
            each.func_82746_a(type, p.getX(), p.getY(), p.getZ(), data);
            each.func_180440_a(type, p, data);
        });
    }
    static void breaking(Level level, int breaker, BlockPos p, int progress) {
        tell(level, each -> {
            each.func_147587_b(breaker, p.getX(), p.getY(), p.getZ(), progress);
            each.func_180441_b(breaker, p, progress);
        });
    }

    // 1.7.10
    default void func_147586_a(int x, int y, int z) { }
    default void func_147588_b(int x, int y, int z) { }
    default void func_147585_a(int x0, int y0, int z0, int x1, int y1, int z1) { }
    default void func_72704_a(String sound, double x, double y, double z, float volume, float pitch) { }
    default void func_85102_a(Player except, String sound, double x, double y, double z, float volume, float pitch) { }
    default void func_72708_a(String type, double x, double y, double z, double vx, double vy, double vz) { }
    default void func_72702_a(String record, int x, int y, int z) { }
    default void func_82746_a(int type, int x, int y, int z, int data) { }
    default void func_72706_a(Player except, int type, int x, int y, int z, int data) { }
    default void func_147587_b(int breaker, int x, int y, int z, int progress) { }
    default void func_147584_b() { }
    // 両方
    default void func_72703_a(Entity entity) { }
    default void func_72709_b(Entity entity) { }
    // 1.12.2
    default void func_184376_a(Object world, BlockPos p, BlockState old, BlockState now, int flags) { }
    default void func_174959_b(BlockPos p) { }
    default void func_184375_a(Player except, SoundEvent sound, Object source, double x, double y, double z, float volume, float pitch) { }
    default void func_184377_a(SoundEvent sound, BlockPos p) { }
    default void func_180442_a(int type, boolean far, double x, double y, double z, double vx, double vy, double vz, int... data) { }
    default void func_190570_a(int type, boolean far, boolean always, double x, double y, double z, double vx, double vy, double vz, int... data) { }
    default void func_180440_a(int type, BlockPos p, int data) { }
    default void func_180439_a(Player except, int type, BlockPos p, int data) { }
    default void func_180441_b(int breaker, BlockPos p, int progress) { }
}
