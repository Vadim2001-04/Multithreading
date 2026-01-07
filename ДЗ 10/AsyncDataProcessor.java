package com.example.multithreading;

import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class AsyncDataProcessor {
    private final DataService dataService;
    private final ExecutorService executor;

    public AsyncDataProcessor() {
        // Создаем собственный пул потоков
        this.executor = new ThreadPoolExecutor(
                4,                  // corePoolSize
                8,                  // maximumPoolSize
                60L,               // keepAliveTime
                TimeUnit.SECONDS,   // unit
                new LinkedBlockingQueue<>(100), // workQueue
                new CustomThreadFactory("AsyncProcessor"), // threadFactory
                new ThreadPoolExecutor.CallerRunsPolicy() // handler
        );
        this.dataService = new DataService(executor);
    }

    public List<DataResult> fetchAllDataAsync(List<String> ids) {
        long startTime = System.currentTimeMillis();
        System.out.println("Starting async data fetching for " + ids.size() + " items");

        List<CompletableFuture<DataResult>> futures = ids.stream()
                .map(id -> {
                    // Асинхронно получаем имя и цену для каждого ID
                    CompletableFuture<String> nameFuture = dataService.fetchNameAsync(id);
                    CompletableFuture<Double> priceFuture = dataService.fetchPriceAsync(id);

                    // Получаем курс валюты (предполагаем, что все в USD)
                    CompletableFuture<Double> rateFuture = dataService.fetchCurrencyRateAsync("USD");

                    // Объединяем результаты
                    return nameFuture
                            .thenCombine(priceFuture, (name, price) -> {
                                System.out.println("Thread: " + Thread.currentThread().getName() +
                                        ", ID: " + id + ", Combined name and price");
                                return new Object[]{name, price};
                            })
                            .thenCombine(rateFuture, (combined, rate) -> {
                                System.out.println("Thread: " + Thread.currentThread().getName() +
                                        ", ID: " + id + ", Combined with rate");
                                Object[] parts = (Object[]) combined;
                                return new DataResult(id, (String) parts[0], (Double) parts[1], rate, "USD");
                            })
                            .handle((result, exception) -> {
                                if (exception != null) {
                                    System.out.println("Error processing ID " + id + ": " + exception.getMessage());
                                    // Возвращаем частичный результат при ошибке
                                    return new DataResult(id, "Error: " + id, 0.0, 1.0, "USD");
                                }
                                return result;
                            });
                })
                .collect(Collectors.toList());

        // Ждем завершения всех задач
        List<DataResult> results = futures.stream()
                .map(CompletableFuture::join) // join() блокирует до завершения
                .collect(Collectors.toList());

        long endTime = System.currentTimeMillis();
        System.out.println("Async data fetching completed in " + (endTime - startTime) + " ms");

        return results;
    }

    public List<DataResult> fetchAllDataSync(List<String> ids) {
        long startTime = System.currentTimeMillis();
        System.out.println("Starting sync data fetching for " + ids.size() + " items");

        List<DataResult> results = ids.stream()
                .map(id -> {
                    try {
                        String name = dataService.fetchNameAsync(id).join();
                        Double price = dataService.fetchPriceAsync(id).join();
                        Double rate = dataService.fetchCurrencyRateAsync("USD").join();
                        return new DataResult(id, name, price, rate, "USD");
                    } catch (Exception e) {
                        System.out.println("Sync error for ID " + id + ": " + e.getMessage());
                        return new DataResult(id, "Error: " + id, 0.0, 1.0, "USD");
                    }
                })
                .collect(Collectors.toList());

        long endTime = System.currentTimeMillis();
        System.out.println("Sync data fetching completed in " + (endTime - startTime) + " ms");

        return results;
    }

    public void shutdown() {
        System.out.println("Shutting down executor...");
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}