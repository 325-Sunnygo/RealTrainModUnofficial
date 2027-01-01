package jp.ngt.mccompat.forge;

/** 旧 Event */
public class Event {
    public enum Result {DENY, DEFAULT, ALLOW}

    private boolean canceled;
    private Result result = Result.DEFAULT;

    public boolean isCancelable() {
        return this.getClass().isAnnotationPresent(Cancelable.class);
    }

    public boolean isCanceled() {
        return this.canceled;
    }

    public void setCanceled(boolean cancel) {
        if (!this.isCancelable()) {
            throw new IllegalArgumentException("Attempted to cancel a uncancelable event");
        }
        this.canceled = cancel;
    }

    public boolean hasResult() {
        return false;
    }

    public Result getResult() {
        return this.result;
    }

    public void setResult(Result value) {
        this.result = value;
    }

    public ListenerList getListenerList() {
        return ListenerList.of(this.getClass());
    }
}
