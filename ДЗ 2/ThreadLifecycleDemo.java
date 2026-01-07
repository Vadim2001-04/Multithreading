package com.example.multithreading;

import java.util.ArrayList;
import java.util.List;

public class ThreadLifecycleDemo {
    private static final Object lock = new Object();

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Демонстрация жизненного цикла потоков ===\n");

        // Создаем 3 потока с разными сценариями
        Thread thread1 = createNewThread("NEW_Thread");
        Thread thread2 = createRunnableThread("RUNNABLE_Thread");
        Thread thread3 = createWaitingThread("WAITING_Thread");

        List<Thread> threads = List.of(thread1, thread2, thread3);

        // Запускаем потоки
        System.out.println("Запускаем потоки...");
        thread1.start();
        thread2.start();
        thread3.start();

        // Мониторим состояния потоков
        monitorThreadStates(threads);

        // Ждем завершения всех потоков
        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("\n=== Все потоки завершены ===");
        printFinalStates(threads);
    }

    private static Thread createNewThread(String name) {
        Thread thread = new Thread(() -> {
            System.out.println("[" + Thread.currentThread().getName() + "] - Выполняю задачу");
            try {
                Thread.sleep(2000); // TIMED_WAITING
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("[" + Thread.currentThread().getName() + "] - Завершено");
        }, name);
        return thread;
    }

    private static Thread createRunnableThread(String name) {
        return new Thread(() -> {
            System.out.println("[" + Thread.currentThread().getName() + "] - В состоянии RUNNABLE");
            for (int i = 0; i < 5; i++) {
                System.out.println("[" + Thread.currentThread().getName() + "] - Шаг " + (i + 1));
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, name);
    }

    private static Thread createWaitingThread(String name) {
        return new Thread(() -> {
            synchronized (lock) {
                System.out.println("[" + Thread.currentThread().getName() + "] - Пытаюсь захватить монитор");
                try {
                    System.out.println("[" + Thread.currentThread().getName() + "] - В состоянии WAITING");
                    lock.wait(); // WAITING состояние
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            System.out.println("[" + Thread.currentThread().getName() + "] - Продолжаю выполнение");
        }, name);
    }

    private static void monitorThreadStates(List<Thread> threads) throws InterruptedException {
        for (int i = 0; i < 10; i++) {
            System.out.println("\n--- Мониторинг состояний (итерация " + (i + 1) + ") ---");
            for (Thread thread : threads) {
                Thread.State state = thread.getState();
                System.out.println("Поток: " + thread.getName() +
                        ", Состояние: " + state +
                        ", Активен: " + thread.isAlive());

                // Если один из потоков в состоянии WAITING, пробуждаем его
                if (state == Thread.State.WAITING && thread.getName().contains("WAITING")) {
                    synchronized (lock) {
                        lock.notifyAll(); // Пробуждаем WAITING поток
                    }
                }
            }
            Thread.sleep(1000);
        }
    }

    private static void printFinalStates(List<Thread> threads) {
        System.out.println("\n=== Финальные состояния потоков ===");
        for (Thread thread : threads) {
            System.out.println("Поток: " + thread.getName() +
                    ", Состояние: " + thread.getState() +
                    ", Активен: " + thread.isAlive());
        }
    }
}