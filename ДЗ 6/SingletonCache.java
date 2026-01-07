package com.example.multithreading;

import java.util.concurrent.atomic.AtomicReference;

public class SingletonCache<T> {
    private final AtomicReference<T> cache = new AtomicReference<>(null);
    private final Object creationLock = new Object();

    public T getValue() {
        T current = cache.get();
        if (current == null) {
            synchronized (creationLock) {
                current = cache.get();
                if (current == null) {
                    // Создаем новый объект (в реальном приложении это может быть дорогостоящая операция)
                    @SuppressWarnings("unchecked")
                    T newValue = (T) "CachedValue-" + System.currentTimeMillis();
                    cache.compareAndSet(null, newValue);
                    current = cache.get();
                    System.out.println("Кэш создан: " + current);
                }
            }
        }
        return current;
    }

    public void invalidate() {
        cache.set(null);
    }

    public boolean isCached() {
        return cache.get() != null;
    }
}