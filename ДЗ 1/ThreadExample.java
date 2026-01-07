package com.example.multithreading;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ThreadExample {

    @Autowired
    private SimpleService service;

    public static void runExamples() {
        System.out.println("=== Пример создания потоков ===");

        // 1. Через наследование Thread
        Thread thread1 = new CustomThread("CounterWorker");
        thread1.start();

        // 2. Через реализацию Runnable
        CounterTask task = new CounterTask("LoggerThread", new SimpleService());
        Thread thread2 = new Thread(task);
        thread2.start();

        // Вывод списка активных потоков
        printActiveThreads();

        try {
            // Ожидание завершения потоков
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("=== Все потоки завершены ===");
    }

    private static void printActiveThreads() {
        System.out.println("\n=== Активные потоки ===");
        Thread.getAllStackTraces().keySet().forEach(thread -> {
            System.out.println("Поток: " + thread.getName() +
                    ", ID: " + thread.getId() +
                    ", Статус: " + (thread.isAlive() ? "Активен" : "Завершен"));
        });
        System.out.println("========================\n");
    }
}