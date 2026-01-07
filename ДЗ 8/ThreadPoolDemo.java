package com.example.multithreading;

import java.util.List;
import java.util.concurrent.*;

public class ThreadPoolDemo {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Демонстрация пула потоков ===\n");

        // Список URL для запросов
        List<String> urls = List.of(
                "https://httpbin.org/delay/1",
                "https://httpbin.org/delay/2",
                "https://httpbin.org/status/200",
                "https://httpbin.org/status/404",
                "https://httpbin.org/status/500",
                "https://jsonplaceholder.typicode.com/posts/1",
                "https://jsonplaceholder.typicode.com/users",
                "https://api.github.com/users/octocat",
                "https://api.github.com/repos/octocat/Hello-World",
                "https://httpbin.org/json",
                "https://httpbin.org/xml",
                "https://httpbin.org/html",
                "https://httpbin.org/uuid",
                "https://httpbin.org/ip",
                "https://httpbin.org/user-agent",
                "https://httpbin.org/headers",
                "https://httpbin.org/cookies",
                "https://httpbin.org/redirect/1",
                "https://httpbin.org/relative-redirect/1",
                "https://httpbin.org/absolute-redirect/1"
        );

        System.out.println("Количество URL для обработки: " + urls.size());

        // Создаем собственный ThreadPoolExecutor вручную
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                5,                  // corePoolSize
                10,                 // maximumPoolSize
                60L,               // keepAliveTime
                TimeUnit.SECONDS,   // unit
                new LinkedBlockingQueue<>(100), // workQueue
                new CustomThreadFactory("UrlProcessor"), // threadFactory
                new ThreadPoolExecutor.CallerRunsPolicy() // handler
        );

        UrlResultCollector collector = new UrlResultCollector();

        long startTime = System.currentTimeMillis();

        // Отправляем задачи в пул
        for (String url : urls) {
            executor.submit(new UrlRequestTask(url, collector));
        }

        // Завершаем выполнение пула
        executor.shutdown();

        // Ждем завершения всех задач или таймаута
        if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
            System.out.println("Таймаут ожидания выполнения задач");
            executor.shutdownNow();
        }

        long totalTime = System.currentTimeMillis() - startTime;

        // Выводим сводку
        collector.printSummary();
        System.out.println("\nОбщее время выполнения: " + totalTime + " ms");

        // Демонстрация других типов пулов
        demonstrateOtherThreadPools();
    }

    private static void demonstrateOtherThreadPools() throws InterruptedException {
        System.out.println("\n=== Демонстрация других типов пулов ===");

        // FixedThreadPool
        System.out.println("\n1. FixedThreadPool (5 потоков):");
        ExecutorService fixedPool = Executors.newFixedThreadPool(5);
        executeTasks(fixedPool, 10);
        fixedPool.shutdown();
        fixedPool.awaitTermination(10, TimeUnit.SECONDS);

        // CachedThreadPool
        System.out.println("\n2. CachedThreadPool:");
        ExecutorService cachedPool = Executors.newCachedThreadPool();
        executeTasks(cachedPool, 10);
        cachedPool.shutdown();
        cachedPool.awaitTermination(10, TimeUnit.SECONDS);

        // SingleThreadExecutor
        System.out.println("\n3. SingleThreadExecutor:");
        ExecutorService singlePool = Executors.newSingleThreadExecutor();
        executeTasks(singlePool, 5);
        singlePool.shutdown();
        singlePool.awaitTermination(10, TimeUnit.SECONDS);
    }

    private static void executeTasks(ExecutorService executor, int taskCount) {
        CountDownLatch latch = new CountDownLatch(taskCount);

        for (int i = 0; i < taskCount; i++) {
            final int taskId = i;
            executor.submit(() -> {
                try {
                    System.out.println("Задача " + taskId + " выполняется потоком: " +
                            Thread.currentThread().getName());
                    Thread.sleep(1000); // Имитация работы
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}