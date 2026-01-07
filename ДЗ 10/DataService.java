package com.example.multithreading;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadLocalRandom;

public class DataService {
    private final Executor executor;

    public DataService(Executor executor) {
        this.executor = executor;
    }

    public CompletableFuture<String> fetchNameAsync(String id) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Имитация задержки API
                Thread.sleep(500 + ThreadLocalRandom.current().nextInt(500));

                // Имитация ошибки для одного из ID
                if ("item-error".equals(id)) {
                    throw new RuntimeException("External API error for ID: " + id);
                }

                return "Product_" + id;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while fetching name for: " + id, e);
            }
        }, executor).handle((result, exception) -> {
            if (exception != null) {
                System.out.println("Error fetching name for " + id + ": " + exception.getMessage());
                return "Error: " + id; // Возвращаем значение по умолчанию
            }
            return result;
        });
    }

    public CompletableFuture<Double> fetchPriceAsync(String id) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(300 + ThreadLocalRandom.current().nextInt(400));

                // Имитация ошибки для одного из ID
                if ("item-error".equals(id)) {
                    throw new RuntimeException("Price service error for ID: " + id);
                }

                return 10.0 + ThreadLocalRandom.current().nextDouble() * 100.0;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while fetching price for: " + id, e);
            }
        }, executor).handle((result, exception) -> {
            if (exception != null) {
                System.out.println("Error fetching price for " + id + ": " + exception.getMessage());
                return 0.0; // Возвращаем значение по умолчанию
            }
            return result;
        });
    }

    public CompletableFuture<Double> fetchCurrencyRateAsync(String currencyCode) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(200 + ThreadLocalRandom.current().nextInt(300));

                // Имитация ошибки для одного из курсов
                if ("BROKEN".equals(currencyCode)) {
                    throw new RuntimeException("Currency rate service error for: " + currencyCode);
                }

                return 1.0 + ThreadLocalRandom.current().nextDouble() * 0.5;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while fetching currency rate for: " + currencyCode, e);
            }
        }, executor).handle((result, exception) -> {
            if (exception != null) {
                System.out.println("Error fetching currency rate for " + currencyCode + ": " + exception.getMessage());
                return 1.0; // Возвращаем значение по умолчанию
            }
            return result;
        });
    }
}