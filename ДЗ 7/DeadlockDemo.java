package com.example.multithreading;

public class DeadlockDemo {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Демонстрация Deadlock, Livelock, Starvation ===\n");

        // 1. Демонстрация Deadlock
        demonstrateDeadlock();

        // 2. Демонстрация Livelock
        demonstrateLivelock();

        // 3. Демонстрация Starvation
        demonstrateStarvation();

        // 4. Пример предотвращения Deadlock
        demonstrateDeadlockPrevention();
    }

    private static void demonstrateDeadlock() {
        System.out.println("--- Демонстрация Deadlock ---");

        Resource resourceA = new Resource("Resource A");
        Resource resourceB = new Resource("Resource B");

        Thread thread1 = new Thread(() -> {
            synchronized (resourceA) {
                System.out.println(Thread.currentThread().getName() + " захватил " + resourceA);
                try {
                    Thread.sleep(1000); // Имитация работы
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                System.out.println(Thread.currentThread().getName() + " пытается захватить " + resourceB);
                synchronized (resourceB) {
                    System.out.println(Thread.currentThread().getName() + " захватил " + resourceB);
                }
            }
        }, "Thread-1");

        Thread thread2 = new Thread(() -> {
            synchronized (resourceB) {
                System.out.println(Thread.currentThread().getName() + " захватил " + resourceB);
                try {
                    Thread.sleep(1000); // Имитация работы
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                System.out.println(Thread.currentThread().getName() + " пытается захватить " + resourceA);
                synchronized (resourceA) {
                    System.out.println(Thread.currentThread().getName() + " захватил " + resourceA);
                }
            }
        }, "Thread-2");

        thread1.start();
        thread2.start();

        try {
            Thread.sleep(3000); // Ждем 3 секунды для возникновения deadlock
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Проверяем состояние потоков
        System.out.println("Thread-1 состояние: " + thread1.getState());
        System.out.println("Thread-2 состояние: " + thread2.getState());

        // Прерываем потоки для продолжения выполнения программы
        thread1.interrupt();
        thread2.interrupt();

        System.out.println("Deadlock демонстрация завершена\n");
    }

    private static void demonstrateLivelock() {
        System.out.println("--- Демонстрация Livelock ---");

        Account account1 = new Account(1, 1000);
        Account account2 = new Account(2, 1000);

        // Создаем потоки, которые могут попасть в livelock при переводе денег
        Thread transfer1 = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                try {
                    if (!transferMoneyLivelock(account1, account2, 100)) {
                        System.out.println("Transfer from " + account1.getId() + " to " + account2.getId() + " failed, retrying...");
                        Thread.sleep(100);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "Livelock-Transfer-1");

        Thread transfer2 = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                try {
                    if (!transferMoneyLivelock(account2, account1, 100)) {
                        System.out.println("Transfer from " + account2.getId() + " to " + account1.getId() + " failed, retrying...");
                        Thread.sleep(100);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "Livelock-Transfer-2");

        transfer1.start();
        transfer2.start();

        try {
            transfer1.join(2000); // Ждем 2 секунды
            transfer2.join(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Livelock демонстрация завершена\n");
    }

    private static void demonstrateStarvation() {
        System.out.println("--- Демонстрация Starvation ---");

        Object lock = new Object();

        // Создаем поток с высоким приоритетом, который постоянно захватывает ресурс
        Thread highPriorityThread = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                synchronized (lock) {
                    System.out.println(Thread.currentThread().getName() + " выполняет работу: " + i);
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }, "High-Priority-Thread");

        highPriorityThread.setPriority(Thread.MAX_PRIORITY);

        // Создаем поток с низким приоритетом, который может страдать от starvation
        Thread lowPriorityThread = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                synchronized (lock) {
                    System.out.println(Thread.currentThread().getName() + " выполняет работу: " + i);
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }, "Low-Priority-Thread");

        lowPriorityThread.setPriority(Thread.MIN_PRIORITY);

        highPriorityThread.start();
        lowPriorityThread.start();

        try {
            highPriorityThread.join();
            lowPriorityThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Starvation демонстрация завершена\n");
    }

    private static void demonstrateDeadlockPrevention() {
        System.out.println("--- Демонстрация предотвращения Deadlock ---");

        Resource resourceA = new Resource("Resource A");
        Resource resourceB = new Resource("Resource B");

        // Правильный порядок захвата ресурсов - предотвращение deadlock
        Thread thread1 = new Thread(() -> {
            // Всегда захватываем ресурсы в одном порядке: сначала по меньшему hashCode
            Resource first = resourceA.hashCode() < resourceB.hashCode() ? resourceA : resourceB;
            Resource second = resourceA.hashCode() < resourceB.hashCode() ? resourceB : resourceA;

            synchronized (first) {
                System.out.println(Thread.currentThread().getName() + " захватил " + first);
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                synchronized (second) {
                    System.out.println(Thread.currentThread().getName() + " захватил " + second);
                    System.out.println(Thread.currentThread().getName() + " завершает работу");
                }
            }
        }, "Safe-Thread-1");

        Thread thread2 = new Thread(() -> {
            // Тот же порядок захвата ресурсов
            Resource first = resourceA.hashCode() < resourceB.hashCode() ? resourceA : resourceB;
            Resource second = resourceA.hashCode() < resourceB.hashCode() ? resourceB : resourceA;

            synchronized (first) {
                System.out.println(Thread.currentThread().getName() + " захватил " + first);
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                synchronized (second) {
                    System.out.println(Thread.currentThread().getName() + " захватил " + second);
                    System.out.println(Thread.currentThread().getName() + " завершает работу");
                }
            }
        }, "Safe-Thread-2");

        thread1.start();
        thread2.start();

        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Предотвращение Deadlock завершено\n");
    }

    // Метод для демонстрации livelock
    private static boolean transferMoneyLivelock(Account from, Account to, double amount) throws InterruptedException {
        synchronized (from) {
            System.out.println(Thread.currentThread().getName() + " захватил счёт " + from.getId());
            Thread.sleep(10); // Имитация обработки

            if (Thread.currentThread().isInterrupted()) {
                return false;
            }

            synchronized (to) {
                if (from.getBalance() >= amount) {
                    from.debit(amount);
                    to.credit(amount);
                    System.out.println("Перевод " + amount + " со счёта " + from.getId() + " на счёт " + to.getId() + " выполнен");
                    return true;
                }
            }
        }
        return false; // Не удалось выполнить перевод
    }
}