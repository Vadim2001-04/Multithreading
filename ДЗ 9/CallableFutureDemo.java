package com.example.multithreading;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class CallableFutureDemo {

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        System.out.println("=== Демонстрация Callable и Future ===\n");

        // 1. Использование Future и отмена задач
        demonstrateFutureAndCancellation();

        // 2. Использование invokeAll
        demonstrateInvokeAll();

        // 3. Использование ScheduledExecutorService
        demonstrateScheduledExecutor();

        // 4. Использование PeriodicDataAggregator
        demonstratePeriodicDataAggregator();
    }

    private static void demonstrateFutureAndCancellation() throws InterruptedException, ExecutionException {
        System.out.println("--- Демонстрация Future и отмена задач ---");

        ExecutorService executor = Executors.newSingleThreadExecutor();

        // Создаем долгую задачу (5-10 секунд)
        Callable<String> longTask = new LongRunningTask("LongTask", 10);
        Future<String> future = executor.submit(longTask);

        System.out.println("Task submitted, waiting 3 seconds before cancellation...");
        Thread.sleep(3000);

        // Пытаемся отменить задачу
        boolean cancelled = future.cancel(true); // true - прервать, если выполняется
        System.out.println("Task cancelled: " + cancelled);

        if (!future.isCancelled()) {
            try {
                String result = future.get(); // Это вызовет CancellationException
                System.out.println("Result: " + result);
            } catch (CancellationException e) {
                System.out.println("Task was cancelled as expected");
            }
        }

        executor.shutdown();
        System.out.println();
    }

    private static void demonstrateInvokeAll() throws InterruptedException {
        System.out.println("--- Демонстрация invokeAll ---");

        ExecutorService executor = Executors.newFixedThreadPool(5);

        // Создаем список задач
        List<Callable<Integer>> tasks = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            tasks.add(new RandomTask("Task-" + i));
        }

        // Запускаем все задачи одновременно
        long startTime = System.currentTimeMillis();
        List<Future<Integer>> futures = executor.invokeAll(tasks);
        long invokeTime = System.currentTimeMillis() - startTime;

        System.out.println("All tasks submitted in: " + invokeTime + " ms");

        // Получаем результаты
        for (int i = 0; i < futures.size(); i++) {
            try {
                Future<Integer> future = futures.get(i);
                if (!future.isCancelled()) {
                    Integer result = future.get();
                    System.out.println("Result from Task-" + i + ": " + result);
                }
            } catch (ExecutionException e) {
                System.out.println("Task-" + i + " failed: " + e.getCause().getMessage());
            }
        }

        executor.shutdown();
        System.out.println();
    }

    private static void demonstrateScheduledExecutor() throws InterruptedException {
        System.out.println("--- Демонстрация ScheduledExecutorService ---");

        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

        // Периодическая задача - проверка статуса системы
        ScheduledFuture<?> statusChecker = scheduler.scheduleAtFixedRate(() -> {
            System.out.println("System status check at: " +
                    java.time.LocalDateTime.now() +
                    " by thread: " + Thread.currentThread().getName());
        }, 0, 2, TimeUnit.SECONDS);

        // Единовременная задача - через 7 секунд
        scheduler.schedule(() -> {
            System.out.println("One-time task executed at: " +
                    java.time.LocalDateTime.now());
        }, 7, TimeUnit.SECONDS);

        // Останавливаем через 10 секунд
        Thread.sleep(10000);
        statusChecker.cancel(false);
        scheduler.shutdown();
        System.out.println();
    }

    private static void demonstratePeriodicDataAggregator() throws InterruptedException {
        System.out.println("--- Демонстрация PeriodicDataAggregator ---");

        PeriodicDataAggregator aggregator = new PeriodicDataAggregator(5, 3); // каждые 5 сек, 3 потока
        aggregator.start();

        // Работаем 20 секунд
        Thread.sleep(20000);

        aggregator.shutdown();
        System.out.println("PeriodicDataAggregator completed\n");
    }
}