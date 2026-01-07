package com.example.multithreading;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

public class VirtualThreadDemo {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Демонстрация Virtual Threads ===\n");

        final int taskCount = 10_000;

        // 1. Тестирование виртуальных потоков
        System.out.println("1. Тестирование виртуальных потоков...");
        long virtualTime = testVirtualThreads(taskCount);
        System.out.println("Время выполнения виртуальных потоков: " + virtualTime + " ms\n");

        // 2. Тестирование платформенных потоков
        System.out.println("2. Тестирование платформенных потоков...");
        long platformTime = testPlatformThreads(taskCount);
        System.out.println("Время выполнения платформенных потоков: " + platformTime + " ms\n");

        // 3. Сравнение производительности
        System.out.println("3. Сравнение производительности:");
        System.out.println("Виртуальные потоки: " + virtualTime + " ms");
        System.out.println("Платформенные потоки: " + platformTime + " ms");
        System.out.printf("Ускорение: %.2fx%n", (double) platformTime / virtualTime);

        // 4. Демонстрация StructuredTaskScope
        System.out.println("\n4. Демонстрация StructuredTaskScope:");
        testStructuredTaskScope();
    }

    private static long testVirtualThreads(int taskCount) throws InterruptedException {
        long startTime = System.currentTimeMillis();

        List<Thread> threads = new CopyOnWriteArrayList<>();

        for (int i = 0; i < taskCount; i++) {
            final int taskId = i;
            Thread virtualThread = Thread.ofVirtual()
                    .name("virtual-thread-" + taskId)
                    .start(() -> {
                        try {
                            // Имитация I/O операции
                            Thread.sleep(10 + (int)(Math.random() * 10)); // 10-20 ms
                            System.out.println("Virtual thread: " + Thread.currentThread().getName() +
                                    ", Task ID: " + taskId);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    });
            threads.add(virtualThread);
        }

        // Ждем завершения всех потоков
        for (Thread thread : threads) {
            thread.join();
        }

        long endTime = System.currentTimeMillis();
        return endTime - startTime;
    }

    private static long testPlatformThreads(int taskCount) throws InterruptedException {
        long startTime = System.currentTimeMillis();

        List<Thread> threads = new CopyOnWriteArrayList<>();

        for (int i = 0; i < taskCount; i++) {
            final int taskId = i;
            Thread platformThread = new Thread(() -> {
                try {
                    // Имитация I/O операции
                    Thread.sleep(10 + (int)(Math.random() * 10)); // 10-20 ms
                    System.out.println("Platform thread: " + Thread.currentThread().getName() +
                            ", Task ID: " + taskId);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "platform-thread-" + taskId);

            threads.add(platformThread);
            platformThread.start();
        }

        // Ждем завершения всех потоков
        for (Thread thread : threads) {
            thread.join();
        }

        long endTime = System.currentTimeMillis();
        return endTime - startTime;
    }

    private static void testStructuredTaskScope() throws InterruptedException {
        long startTime = System.currentTimeMillis();

        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            for (int i = 0; i < 100; i++) {
                final int taskId = i;
                scope.fork(() -> {
                    // Имитация I/O операции
                    Thread.sleep(50 + (int)(Math.random() * 50)); // 50-100 ms
                    System.out.println("Structured scope thread: " + Thread.currentThread().getName() +
                            ", Task ID: " + taskId);
                    return "Task " + taskId + " completed";
                });
            }

            scope.join();
            scope.throwIfFailed();
        }

        long endTime = System.currentTimeMillis();
        System.out.println("StructuredTaskScope completed in: " + (endTime - startTime) + " ms");
    }
}