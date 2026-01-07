package com.example.multithreading;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class UrlResultCollector {
    private final List<UrlResult> results = new ArrayList<>();
    private final ReentrantLock lock = new ReentrantLock();

    public void addResult(String url, int statusCode, long responseTime, String error) {
        lock.lock();
        try {
            results.add(new UrlResult(url, statusCode, responseTime, error));
        } finally {
            lock.unlock();
        }
    }

    public List<UrlResult> getResults() {
        lock.lock();
        try {
            return new ArrayList<>(results);
        } finally {
            lock.unlock();
        }
    }

    public void printSummary() {
        List<UrlResult> results = getResults();

        System.out.println("\n=== Сводка HTTP-запросов ===");
        System.out.println("Всего запросов: " + results.size());

        int successCount = 0;
        int errorCount = 0;
        long totalTime = 0;
        long minTime = Long.MAX_VALUE;
        long maxTime = 0;

        for (UrlResult result : results) {
            if (result.hasError()) {
                errorCount++;
                System.out.println(result);
            } else {
                successCount++;
                totalTime += result.getResponseTime();
                minTime = Math.min(minTime, result.getResponseTime());
                maxTime = Math.max(maxTime, result.getResponseTime());
                System.out.println(result);
            }
        }

        if (successCount > 0) {
            long avgTime = totalTime / successCount;
            System.out.println("\nСтатистика:");
            System.out.println("Успешных: " + successCount);
            System.out.println("Ошибок: " + errorCount);
            System.out.println("Среднее время ответа: " + avgTime + " ms");
            System.out.println("Минимальное время: " + minTime + " ms");
            System.out.println("Максимальное время: " + maxTime + " ms");
        }
    }
}