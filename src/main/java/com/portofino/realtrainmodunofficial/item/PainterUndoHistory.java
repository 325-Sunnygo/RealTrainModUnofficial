package com.portofino.realtrainmodunofficial.item;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PainterUndoHistory {

    /** 1 count */
    private static final int MAX_HISTORY = 16;

    private static final Map<UUID, Deque<Snapshot>> HISTORY = new ConcurrentHashMap<>();
    /** for inner new */
    private static final Map<UUID, Deque<Snapshot>> REDO = new ConcurrentHashMap<>();

    private PainterUndoHistory() {
    }

    /** changefront state */
    public static final class Snapshot {
        private final List<BlockPos> positions = new ArrayList<>();
        private final List<BlockState> states = new ArrayList<>();
        private final List<CompoundTag> tags = new ArrayList<>();

        public void record(ServerLevel level, BlockPos pos, BlockState state) {
            positions.add(pos);
            states.add(state);
            var be = level.getBlockEntity(pos);
            tags.add(be == null ? null : be.saveWithoutMetadata(level.registryAccess()));
        }

        public int size() {
            return positions.size();
        }

        /** current world state sameposition ( for) */
        Snapshot captureCurrent(ServerLevel level) {
            Snapshot now = new Snapshot();
            for (BlockPos p : positions) {
                now.record(level, p, level.getBlockState(p));
            }
            return now;
        }

        /** return count return */
        public int restore(ServerLevel level) {
            // rear fromreturn (sameposition multiple first state )
            for (int i = positions.size() - 1; i >= 0; i--) {
                BlockPos p = positions.get(i);
                level.setBlock(p, states.get(i), 3);
                CompoundTag tag = tags.get(i);
                if (tag != null && level.getBlockEntity(p) != null) {
                    try {
                        level.getBlockEntity(p).loadWithComponents(tag, level.registryAccess());
                        level.getBlockEntity(p).setChanged();
                    } catch (Exception ignored) {
                        // block
                    }
                }
            }
            return positions.size();
        }
    }



    /** outer ( ) from */
    public static void push(java.util.UUID key, Snapshot snapshot) {
        if (key == null || snapshot.size() == 0) {
            return;
        }
        // new ( )
        REDO.remove(key);
        Deque<Snapshot> stack = HISTORY.computeIfAbsent(key, k -> new ArrayDeque<>());
        stack.push(snapshot);
        while (stack.size() > MAX_HISTORY) {
            stack.removeLast();
        }
    }

    /** front return blockcount 0 */


    public static int undo(ServerLevel level, java.util.UUID key) {
        Deque<Snapshot> stack = HISTORY.get(key);
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        Snapshot s = stack.pop();
        // returnfront
        Snapshot forRedo = s.captureCurrent(level);
        int n = s.restore(level);
        Deque<Snapshot> redo = REDO.computeIfAbsent(key, k -> new ArrayDeque<>());
        redo.push(forRedo);
        while (redo.size() > MAX_HISTORY) {
            redo.removeLast();
        }
        return n;
    }

    /** count 0 */


    public static int redo(ServerLevel level, java.util.UUID key) {
        Deque<Snapshot> stack = REDO.get(key);
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        Snapshot s = stack.pop();
        // front return
        Snapshot back = s.captureCurrent(level);
        int n = s.restore(level);
        Deque<Snapshot> undo = HISTORY.computeIfAbsent(key, k -> new ArrayDeque<>());
        undo.push(back);
        while (undo.size() > MAX_HISTORY) {
            undo.removeLast();
        }
        return n;
    }



    /** ( ) */

}
