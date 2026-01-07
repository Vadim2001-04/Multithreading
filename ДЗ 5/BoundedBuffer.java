package com.example.multithreading;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class BoundedBuffer<T> {
    private final Object[] items;
    private int putIndex = 0;
    private int takeIndex = 0;
    private int count = 0;

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition();
    private final Condition notEmpty = lock.newCondition();

    public BoundedBuffer(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
        this.items = new Object[capacity];
    }

    public void put(T item) throws InterruptedException {
        lock.lock();
        try {
            while (count == items.length) { // Буфер полон
                System.out.println("[" + Thread.currentThread().getName() + "] Ожидает (буфер полон)");
                notFull.await(); // Ждем, пока не появится место
            }

            items[putIndex] = item;
            putIndex = (putIndex + 1) % items.length;
            count++;

            System.out.println("[" + Thread.currentThread().getName() + "] Добавлен элемент: " + item);
            notEmpty.signal(); // Уведомляем, что появился элемент
        } finally {
            lock.unlock();
        }
    }

    @SuppressWarnings("unchecked")
    public T take() throws InterruptedException {
        lock.lock();
        try {
            while (count == 0) { // Буфер пуст
                System.out.println("[" + Thread.currentThread().getName() + "] Ожидает (буфер пуст)");
                notEmpty.await(); // Ждем, пока не появится элемент
            }

            T item = (T) items[takeIndex];
            items[takeIndex] = null;
            takeIndex = (takeIndex + 1) % items.length;
            count--;

            System.out.println("[" + Thread.currentThread().getName() + "] Извлечен элемент: " + item);
            notFull.signal(); // Уведомляем, что появилось место
            return item;
        } finally {
            lock.unlock();
        }
    }

    public int size() {
        lock.lock();
        try {
            return count;
        } finally {
            lock.unlock();
        }
    }

    public boolean isEmpty() {
        lock.lock();
        try {
            return count == 0;
        } finally {
            lock.unlock();
        }
    }

    public boolean isFull() {
        lock.lock();
        try {
            return count == items.length;
        } finally {
            lock.unlock();
        }
    }
}