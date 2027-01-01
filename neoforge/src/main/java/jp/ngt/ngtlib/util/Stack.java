package jp.ngt.ngtlib.util;

import java.util.ArrayDeque;
import java.util.Deque;

/** 古い物から消える */
public class Stack<E> {
    private final Deque<E> list = new ArrayDeque<>();
    private final int maxSize;

    public Stack(int size) {
        this.maxSize = size;
    }

    public void push(E element) {
        while (this.list.size() > this.maxSize) this.list.removeLast();
        this.list.addFirst(element);
    }

    /** 空なら null */
    public E pop() {
        return this.list.pollFirst();
    }
}
