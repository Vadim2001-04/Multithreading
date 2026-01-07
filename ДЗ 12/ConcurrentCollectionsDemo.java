package com.example.multithreading;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class ConcurrentCollectionsDemo {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Демонстрация многопоточных коллекций ===\n");

        NotificationSystem notificationSystem = new NotificationSystem();

        // Устанавливаем предпочтения для пользователей
        notificationSystem.setUserPreference("user-001", "email");
        notificationSystem.setUserPreference("user-002", "sms");
        notificationSystem.setUserPreference("user-003", "push");

        // Создаем несколько потоков для имитации пользовательских событий
        Thread[] userThreads = new Thread[10];

        for (int i = 0; i < 10; i++) {
            final int threadId = i;
            userThreads[i] = new Thread(() -> {
                for (int j = 0; j < 20; j++) {
                    String userId = "user-" + String.format("%03d", ThreadLocalRandom.current().nextInt(1, 4));
                    String eventType = getRandomEventType();
                    String message = "Action performed by user " + userId + " - iteration " + j;

                    notificationSystem.processUserEvent(userId, eventType, message);

                    try {
                        Thread.sleep(ThreadLocalRandom.current().nextInt(50, 200));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }, "UserThread-" + i);
        }

        // Запускаем все потоки
        for (Thread thread : userThreads) {
            thread.start();
        }

        // Ждем завершения всех потоков
        for (Thread thread : userThreads) {
            thread.join();
        }

        // Ждем немного для обработки всех событий
        Thread.sleep(2000);

        // Выводим статистику
        EventCache cache = notificationSystem.getEventCache();
        System.out.println("\n=== Статистика ===");
        System.out.println("Всего событий: " + cache.getTotalEvents());

        Map<String, Integer> stats = cache.getEventStatistics();
        System.out.println("Статистика по типам событий:");
        stats.forEach((type, count) -> System.out.println("  " + type + ": " + count));

        // Выводим последние события для одного пользователя
        List<Event> userEvents = notificationSystem.getEventsByUser("user-001");
        System.out.println("\nПоследние события для user-001: " + userEvents.size());
        userEvents.stream()
                .limit(5)
                .forEach(event -> System.out.println("  " + event));

        notificationSystem.shutdown();
        System.out.println("\nСистема уведомлений завершена");
    }

    private static String getRandomEventType() {
        String[] types = {"login", "logout", "purchase", "view", "click", "error", "warning", "info"};
        return types[ThreadLocalRandom.current().nextInt(types.length)];
    }
}