package com.example.multithreading;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class VolatileAtomicDemo {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Демонстрация volatile и atomic переменных ===\n");

        // 1. Тест volatile флага остановки
        testVolatileStopFlag();

        // 2. Тест AtomicInteger
        testAtomicCounter();

        // 3. Тест AtomicReference (singleton-кэш)
        testSingletonCache();

        // 4. Комплексное тестирование
        comprehensiveTest();
    }

    private static void testVolatileStopFlag() throws InterruptedException {
        System.out.println("--- Тест volatile флага остановки ---");

        VolatileStopFlag flag = new VolatileStopFlag();
        Thread worker = new Thread(() -> {
            try {
                flag.runTask(() -> {
                    System.out.println("Работаю... (Thread: " + Thread.currentThread().getName() + ")");
                });
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        worker.start();

        // Через 1 секунду останавливаем
        Thread.sleep(1000);
        flag.requestStop();

        worker.join();
        System.out.println();
    }

    private static void testAtomicCounter() throws InterruptedException {
        System.out.println("--- Тест AtomicInteger ---");

        SafeCounter counter = new SafeCounter();
        int numThreads = 5;
        int incrementsPerThread = 1000;

        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < numThreads; i++) {
            Thread t = new Thread(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    counter.increment();
                }
            });
            threads.add(t);
            t.start();
        }

        for (Thread t : threads) {
            t.join();
        }

        int expected = numThreads * incrementsPerThread;
        int actual = counter.getValue();

        System.out.println("Ожидаемое значение: " + expected);
        System.out.println("Фактическое значение: " + actual);
        System.out.println("Корректность: " + (expected == actual ? "ДА" : "НЕТ"));
        System.out.println();
    }

    private static void testSingletonCache() {
        System.out.println("--- Тест singleton-кэша с AtomicReference ---");

        SingletonCache<String> cache = new SingletonCache<>();

        // Создаем несколько потоков, которые обращаются к кэшу
        ExecutorService executor = Executors.newFixedThreadPool(3);

        for (int i = 0; i < 5; i++) {
            final int threadNum = i;
            executor.submit(() -> {
                String value = cache.getValue();
                System.out.println("Поток " + threadNum + " получил значение: " + value);
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Кэш уже создан: " + cache.isCached());
        System.out.println();
    }

    private static void comprehensiveTest() throws InterruptedException {
        System.out.println("--- Комплексное тестирование ---");

        VolatileStopFlag flag = new VolatileStopFlag();
        SafeCounter counter = new SafeCounter();
        SingletonCache<String> cache = new SingletonCache<>();

        // Запускаем несколько потоков с разными задачами
        Thread counterThread = new Thread(() -> {
            for (int i = 0; i < 5000 && !flag.isStopRequested(); i++) {
                counter.increment();
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });

        Thread cacheThread = new Thread(() -> {
            for (int i = 0; i < 10 && !flag.isStopRequested(); i++) {
                String value = cache.getValue();
                System.out.println("Cache thread получил: " + value);
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });

        counterThread.start();
        cacheThread.start();

        // Через 2 секунды останавливаем
        Thread.sleep(2000);
        flag.requestStop();

        counterThread.join();
        cacheThread.join();

        System.out.println("Итоговый счетчик: " + counter.getValue());
        System.out.println("Кэш создан: " + cache.isCached());
        System.out.println("Комплексное тестирование завершено");
    }
}