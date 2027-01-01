package jp.ngt.ngtlib.util;

import jp.ngt.mccompat.LegacyItemForms;
import jp.ngt.mccompat.PlayerCompat;
import jp.ngt.ngtlib.io.NGTLog;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 使い方の説明 (1.12.2) */
public final class Usage {
    public static final Usage INSTANCE = new Usage();

    private final Map<UsageKey, UsageEntry> usages = new LinkedHashMap<>();

    private Usage() {
    }

    /** 手に持つ物か乗っている物の説明を出す */
    public void requestUsage(Object target) {
        Player player = PlayerCompat.unwrap(target);
        for (UsageEntry entry : this.usages.values()) {
            if (entry.pattern.match(player)) {
                entry.sendMessage(player);
                return;
            }
        }
        NGTLog.sendChatMessage(player, "usage.none");
    }

    public void addTooltip(Object par1, int par2, List<Object> tooltip) {
        UsageEntry entry = this.getEntry(par1, par2);
        if (entry != null) {
            for (String message : entry.messages) {
                tooltip.add("§e" + Component.translatable(message).getString());
            }
        }
    }

    /** 無ければ null */
    public UsageEntry getEntry(Object par1, int par2) {
        UsageEntry entry = this.usages.get(new UsageKey(par1, par2));
        return entry != null ? entry : this.usages.get(new UsageKey(par1, -1));
    }

    /** key: アイテム・ブロック・エンティティのクラス。meta が負なら全部 */
    public UsageEntry add(Object key, int meta, String... messages) {
        UsageEntry entry = new UsageEntry(player -> key instanceof Class<?> type
            ? type.isInstance(player.getVehicle()) : holds(player, key, meta), messages);
        this.usages.put(new UsageKey(key, meta), entry);
        return entry;
    }

    public UsageEntry add(Class<?> type, String... messages) {
        return this.add(type, -1, messages);
    }

    private static boolean holds(Player player, Object key, int meta) {
        var stack = player.getMainHandItem();
        return key instanceof net.minecraft.world.level.ItemLike like && LegacyItemForms.family(stack.getItem()) == LegacyItemForms.family(like.asItem())
            && (meta < 0 || meta == LegacyItemForms.damage(stack));
    }

    public static class UsageEntry {
        public final UsagePattern pattern;
        public final String[] messages;

        public UsageEntry(UsagePattern par1, String... par2) {
            this.pattern = par1;
            this.messages = par2;
        }

        public void sendMessage(Object player) {
            for (String message : this.messages) {
                NGTLog.sendChatMessage(player, message);
            }
        }
    }

    @FunctionalInterface
    public interface UsagePattern {
        boolean match(Player player);
    }

    /** key2 が負なら種類を問わない */
    public static class UsageKey {
        public final Object key1;
        public final int key2;

        public UsageKey(Object par1, int par2) {
            this.key1 = par1 instanceof net.minecraft.world.item.Item item ? LegacyItemForms.family(item) : par1;
            this.key2 = par2;
        }

        @Override
        public int hashCode() {
            return this.key1.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof UsageKey key && key.key1 == this.key1 && (this.key2 < 0 || key.key2 < 0 || key.key2 == this.key2);
        }
    }
}
