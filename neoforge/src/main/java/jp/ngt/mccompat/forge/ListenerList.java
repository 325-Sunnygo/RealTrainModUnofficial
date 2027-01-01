package jp.ngt.mccompat.forge;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** イベント 1 種類の聞き手 */
public final class ListenerList {
    private record Entry(EventPriority priority, IEventListener listener) {
    }

    private static final Map<Class<?>, ListenerList> LISTS = new ConcurrentHashMap<>();

    private final ListenerList parent;
    private final Map<Integer, List<Entry>> entries = new ConcurrentHashMap<>();

    private ListenerList(ListenerList parent) {
        this.parent = parent;
    }

    static ListenerList of(Class<?> type) {
        ListenerList known = LISTS.get(type);
        if (known != null) {
            return known;
        }
        ListenerList parent = type == Event.class ? null : of(type.getSuperclass());
        return LISTS.computeIfAbsent(type, key -> new ListenerList(parent));
    }

    public synchronized void register(int id, EventPriority priority, IEventListener listener) {
        List<Entry> list = new ArrayList<>(this.entries.getOrDefault(id, List.of()));
        list.add(new Entry(priority, listener));
        this.entries.put(id, list);
    }

    public synchronized void unregister(int id, IEventListener listener) {
        List<Entry> list = new ArrayList<>(this.entries.getOrDefault(id, List.of()));
        list.removeIf(entry -> entry.listener == listener);
        this.entries.put(id, list);
    }

    public static void unregisterAll(int id, IEventListener listener) {
        LISTS.values().forEach(list -> list.unregister(id, listener));
    }

    /** 優先度の順。同じなら自分が親より先 */
    public IEventListener[] getListeners(int id) {
        List<Entry> all = new ArrayList<>();
        for (ListenerList list = this; list != null; list = list.parent) {
            all.addAll(list.entries.getOrDefault(id, List.of()));
        }
        all.sort(Comparator.comparing(Entry::priority));
        return all.stream().map(Entry::listener).toArray(IEventListener[]::new);
    }

    boolean isEmpty(int id) {
        for (ListenerList list = this; list != null; list = list.parent) {
            if (!list.entries.getOrDefault(id, List.of()).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
