package jp.ngt.mccompat.forge;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** 旧 EventBus */
public final class EventBus {
    private static int maxID;

    private final int busID = maxID++;
    private final Map<Object, List<IEventListener>> targets = new IdentityHashMap<>();

    /** @SubscribeEvent の付いたメソッドを登録 */
    public synchronized void register(Object target) {
        if (this.targets.containsKey(target)) {
            return;
        }
        List<IEventListener> listeners = new ArrayList<>();
        for (Method method : target.getClass().getMethods()) {
            SubscribeEvent annotation = method.getAnnotation(SubscribeEvent.class);
            if (annotation == null) {
                continue;
            }
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length != 1 || !Event.class.isAssignableFrom(parameters[0])) {
                throw new IllegalArgumentException("Method " + method + " has @SubscribeEvent annotation, but takes a argument that is not an Event");
            }
            method.setAccessible(true);
            IEventListener listener = event -> call(method, target, event, annotation.receiveCanceled());
            ListenerList.of(parameters[0]).register(this.busID, annotation.priority(), listener);
            listeners.add(listener);
        }
        this.targets.put(target, listeners);
    }

    private static void call(Method method, Object target, Event event, boolean receiveCanceled) {
        if (event.isCanceled() && !receiveCanceled) {
            return;
        }
        try {
            method.invoke(target, event);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(e.getCause());
        }
    }

    public synchronized void unregister(Object target) {
        List<IEventListener> listeners = this.targets.remove(target);
        if (listeners != null) {
            listeners.forEach(listener -> ListenerList.unregisterAll(this.busID, listener));
        }
    }

    /** 取り消されたら true */
    public boolean post(Event event) {
        for (IEventListener listener : event.getListenerList().getListeners(this.busID)) {
            try {
                listener.invoke(event);
            } catch (RuntimeException e) {
                RealTrainModUnofficial.LOGGER.error("[RTMU] イベントの処理に失敗: {}", event.getClass().getName(), e);
            }
        }
        return event.isCancelable() && event.isCanceled();
    }

    /** 聞いている物があるか */
    public boolean listens(Class<? extends Event> type) {
        return !ListenerList.of(type).isEmpty(this.busID);
    }
}
