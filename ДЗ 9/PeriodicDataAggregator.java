package com.example.multithreading;

import java.util.List;
import java.util.concurrent.*;

public class PeriodicDataAggregator {
    private final ScheduledExecutorService scheduler;
    private final ExecutorService dataFetcher;
    private final int intervalSeconds;

    public PeriodicDataAggregator(int intervalSeconds, int threadPoolSize) {
        this.intervalSeconds = intervalSeconds;
        this.scheduler = Executors.newScheduledThreadPool(1);
        this.dataFetcher = Executors.newFixedThreadPool(threadPoolSize);
    }

    public void start() {
        System.out.println("Starting PeriodicDataAggregator with interval: " + intervalSeconds + " seconds");

        scheduler.scheduleAtFixedRate(this::aggregateData, 0, intervalSeconds, TimeUnit.SECONDS);
    }

    private void aggregateData() {
        System.out.println("\n=== Periodic Data Aggregation Started === " +
                java.time.LocalDateTime.now());

        // Получаем список идентификаторов сущностей
        List<String> entityIds = List.of("USD", "EUR", "GBP", "JPY", "CAD");

        // Создаем задачи для асинхронного получения данных
        for (String entityId : entityIds) {
            dataFetcher.submit(() -> fetchDataForEntity(entityId));
        }
    }

    private void fetchDataForEntity(String entityId) {
        try {
            // Имитация запроса к внешнему источнику
            Thread.sleep(500 + (int)(Math.random() * 1000)); // Имитация задержки

            // Имитация возможных ошибок
            if (Math.random() < 0.1) { // 10% шанс ошибки
                throw new RuntimeException("External API error for entity: " + entityId);
            }

            // Имитация успешного получения данных
            double value = 100.0 + (Math.random() * 50.0);
            System.out.println("✓ Data fetched for " + entityId + ": " + value);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("✗ Task interrupted for entity: " + entityId);
        } catch (Exception e) {
            System.out.println("✗ Error fetching data for " + entityId + ": " + e.getMessage());
        }
    }

    public void shutdown() {
        System.out.println("Shutting down PeriodicDataAggregator...");
        scheduler.shutdown();
        dataFetcher.shutdown();

        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
            if (!dataFetcher.awaitTermination(5, TimeUnit.SECONDS)) {
                dataFetcher.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            dataFetcher.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}