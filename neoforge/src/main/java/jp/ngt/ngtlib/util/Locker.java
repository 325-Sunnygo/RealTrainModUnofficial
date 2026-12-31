package jp.ngt.ngtlib.util;

/** 本家 Locker */
public class Locker {
    private boolean locking;

    public synchronized void lock() {
        while (this.locking) {
            try {
                this.wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        this.locking = true;
    }

    public synchronized void unlock() {
        this.locking = false;
        this.notifyAll();
    }
}
