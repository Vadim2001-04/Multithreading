package com.example.multithreading;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class DataCollector {
    private final Map<String, Object> processedItems = new ConcurrentHashMap<>();
    private final AtomicInteger processedCount = new AtomicInteger(0);
    private final Set<String> processingQueue = Collections.synchronizedSet(new HashSet<>());
    private final Object lock = new Object();
    private volatile boolean isShuttingDown = false;

    public boolean isAlreadyProcessed(String key) {
        return processedItems.containsKey(key);
    }

    public void collectItem(String key, Object data) throws InterruptedException {
        synchronized (lock) {
            // Ждем, если ключ уже в процессе обработки
            while (processingQueue.contains(key) && !isShuttingDown) {
                lock.wait();
            }

            if (isShuttingDown) {
                return;
            }

            // Помечаем ключ как в процессе обработки
            processingQueue.add(key);
        }

        try {
            // Обработка данных (имитация)
            if (!isAlreadyProcessed(key)) {
                Thread.sleep(10); // Имитация обработки
                processedItems.put(key, data);
                incrementProcessed();
                System.out.println("[" + Thread.currentThread().getName() +
                        "] Обработан элемент: " + key);
            }
        } finally {
            synchronized (lock) {
                processingQueue.remove(key);
                lock.notifyAll(); // Уведомляем все ожидающие потоки
            }
        }
    }

    public void incrementProcessed() {
        processedCount.incrementAndGet();
    }

    public int getProcessedCount() {
        return processedCount.get();
    }

    public void shutdown() {
        synchronized (lock) {
            isShuttingDown = true;
            lock.notifyAll();
        }
    }

    public void waitForProcessing() throws InterruptedException {
        synchronized (lock) {
            while (!processingQueue.isEmpty() && !isShuttingDown) {
                lock.wait(100);
            }
        }
    }
}