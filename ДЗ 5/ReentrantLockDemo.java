package com.example.multithreading;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ReentrantLockDemo {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Демонстрация ReentrantLock и Condition ===\n");

        // Создаем буфер фиксированного размера
        BoundedBuffer<String> buffer = new BoundedBuffer<>(5);

        // Создаем потоки-производители и потребители
        Producer producer1 = new Producer(buffer, "Producer-1", 8);
        Producer producer2 = new Producer(buffer, "Producer-2", 8);
        Consumer consumer1 = new Consumer(buffer, "Consumer-1", 8);
        Consumer consumer2 = new Consumer(buffer, "Consumer-2", 8);

        // Замер времени выполнения
        long startTime = System.currentTimeMillis();

        // Запускаем потоки
        Thread p1 = new Thread(producer1);
        Thread p2 = new Thread(producer2);
        Thread c1 = new Thread(consumer1);
        Thread c2 = new Thread(consumer2);

        p1.start();
        p2.start();
        c1.start();
        c2.start();

        // Ждем завершения всех потоков
        p1.join();
        p2.join();
        c1.join();
        c2.join();

        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;

        System.out.println("\n=== Результаты ===");
        System.out.println("Время выполнения: " + executionTime + " мс");
        System.out.println("Размер буфера: " + buffer.size());
        System.out.println("Буфер пуст: " + buffer.isEmpty());
        System.out.println("Буфер полон: " + buffer.isFull());

        // Тестирование с ExecutorService для сравнения производительности
        testWithExecutorService();
    }

    private static void testWithExecutorService() throws InterruptedException {
        System.out.println("\n=== Тестирование с ExecutorService ===");

        BoundedBuffer<String> buffer = new BoundedBuffer<>(3);
        ExecutorService executor = Executors.newFixedThreadPool(6);

        // Запускаем задачи через пул потоков
        for (int i = 0; i < 2; i++) {
            executor.submit(new Producer(buffer, "Pool-Producer-" + i, 5));
        }

        for (int i = 0; i < 2; i++) {
            executor.submit(new Consumer(buffer, "Pool-Consumer-" + i, 5));
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        System.out.println("Тест с ExecutorService завершен");
    }
}