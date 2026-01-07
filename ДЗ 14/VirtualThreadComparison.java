package com.example.multithreading;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.TimeUnit;

public class VirtualThreadComparison {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Сравнение Virtual Threads и Platform Threads ===\n");

        // Сравнение с разным количеством задач
        int[] taskCounts = {100, 1000, 5000, 10000};

        for (int taskCount : taskCounts) {
            System.out.println("Тестирование с " + taskCount + " задачами:");

            long virtualTime = measureVirtualThreads(taskCount);
            long platformTime = measurePlatformThreads(taskCount);

            System.out.printf("  Виртуальные: %d ms%n", virtualTime);
            System.out.printf("  Платформенные: %d ms%n", platformTime);
            System.out.printf("  Ускорение: %.2fx%n", (double) platformTime / virtualTime);
            System.out.println();
        }
    }

    private static long measureVirtualThreads(int taskCount) throws InterruptedException {
        long startTime = System.currentTimeMillis();

        List<Thread> threads = new CopyOnWriteArrayList<>();

        for (int i = 0; i < taskCount; i++) {
            final int taskId = i;
            Thread virtualThread = Thread.ofVirtual()
                    .name("virtual-" + taskId)
                    .start(() -> {
                        try {
                            // Имитация I/O операции
                            Thread.sleep(5 + (int)(Math.random() * 10)); // 5-15 ms
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    });
            threads.add(virtualThread);
        }

        for (Thread thread : threads) {
            thread.join();
        }

        return System.currentTimeMillis() - startTime;
    }

    private static long measurePlatformThreads(int taskCount) throws InterruptedException {
        long startTime = System.currentTimeMillis();

        List<Thread> threads = new CopyOnWriteArrayList<>();

        for (int i = 0; i < taskCount; i++) {
            final int taskId = i;
            Thread platformThread = new Thread(() -> {
                try {
                    Thread.sleep(5 + (int)(Math.random() * 10)); // 5-15 ms
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "platform-" + taskId);

            threads.add(platformThread);
            platformThread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        return System.currentTimeMillis() - startTime;
    }
}