package com.example.multithreading;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class SynchronizationDemo {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Демонстрация синхронизации потоков ===\n");

        DataCollector collector = new DataCollector();

        // Подготовка данных для обработки
        String[] items1 = {"item1", "item2", "item3", "item4", "item5"};
        String[] items2 = {"item6", "item7", "item8", "item9", "item10"};
        String[] items3 = {"item1", "item11", "item12", "item13", "item14"}; // item1 дублируется

        // Создание потоков
        DataProcessor processor1 = new DataProcessor(collector, items1, "Processor-1");
        DataProcessor processor2 = new DataProcessor(collector, items2, "Processor-2");
        DataProcessor processor3 = new DataProcessor(collector, items3, "Processor-3");

        // Замер времени для синхронизированного варианта
        long startTime = System.currentTimeMillis();

        // Запуск потоков
        Thread t1 = new Thread(processor1);
        Thread t2 = new Thread(processor2);
        Thread t3 = new Thread(processor3);

        t1.start();
        t2.start();
        t3.start();

        // Ожидание завершения всех потоков
        t1.join();
        t2.join();
        t3.join();

        collector.waitForProcessing();
        collector.shutdown();

        long endTime = System.currentTimeMillis();
        long syncTime = endTime - startTime;

        System.out.println("\n=== Результаты ===");
        System.out.println("Обработано элементов: " + collector.getProcessedCount());
        System.out.println("Время выполнения (синхронизированный): " + syncTime + " мс");

        // Тест без синхронизации для сравнения (в целях демонстрации проблемы)
        testWithoutSynchronization();
    }

    private static void testWithoutSynchronization() throws InterruptedException {
        System.out.println("\n=== Тест без синхронизации (для сравнения) ===");

        // Создаем простой счетчик без синхронизации
        AtomicInteger unsafeCounter = new AtomicInteger(0);
        List<Thread> threads = new ArrayList<>();

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < 3; i++) {
            Thread t = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    unsafeCounter.incrementAndGet(); // Гонка данных!
                }
            });
            threads.add(t);
            t.start();
        }

        for (Thread t : threads) {
            t.join();
        }

        long endTime = System.currentTimeMillis();
        long unsafeTime = endTime - startTime;

        System.out.println("Результат без синхронизации: " + unsafeCounter.get());
        System.out.println("Время выполнения (без синхронизации): " + unsafeTime + " мс");
        System.out.println("Примечание: результат может быть некорректным из-за гонки данных");
    }
}