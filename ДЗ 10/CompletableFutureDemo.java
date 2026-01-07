package com.example.multithreading;

import java.util.List;

public class CompletableFutureDemo {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Демонстрация CompletableFuture ===\n");

        AsyncDataProcessor processor = new AsyncDataProcessor();

        // Список ID для обработки (включая один с ошибкой для демонстрации)
        List<String> ids = List.of(
                "item-001", "item-002", "item-003", "item-004", "item-005",
                "item-error", // Этот вызов будет ошибочным
                "item-006", "item-007", "item-008", "item-009"
        );

        System.out.println("=== Асинхронная обработка ===");
        List<DataResult> asyncResults = processor.fetchAllDataAsync(ids);

        System.out.println("\n=== Результаты асинхронной обработки ===");
        asyncResults.forEach(System.out::println);

        System.out.println("\n=== Синхронная обработка для сравнения ===");
        List<DataResult> syncResults = processor.fetchAllDataSync(ids);

        System.out.println("\n=== Результаты синхронной обработки ===");
        syncResults.forEach(System.out::println);

        // Сравнение времени
        System.out.println("\n=== Сравнение производительности ===");
        System.out.println("Асинхронная обработка: " + measureAsyncTime(processor, ids) + " ms");
        System.out.println("Синхронная обработка: " + measureSyncTime(processor, ids) + " ms");

        processor.shutdown();
    }

    private static long measureAsyncTime(AsyncDataProcessor processor, List<String> ids) {
        long startTime = System.currentTimeMillis();
        processor.fetchAllDataAsync(ids);
        return System.currentTimeMillis() - startTime;
    }

    private static long measureSyncTime(AsyncDataProcessor processor, List<String> ids) {
        long startTime = System.currentTimeMillis();
        processor.fetchAllDataSync(ids);
        return System.currentTimeMillis() - startTime;
    }
}