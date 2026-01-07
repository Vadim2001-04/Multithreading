package com.example.multithreading;

import java.util.List;
import java.util.concurrent.*;

public class NotificationSystem {
    private final EventCache eventCache;
    private final ExecutorService notificationExecutor;
    private final BlockingQueue<String> notificationQueue = new LinkedBlockingQueue<>();
    private final ConcurrentHashMap<String, String> userPreferences = new ConcurrentHashMap<>();

    public NotificationSystem() {
        this.eventCache = new EventCache();
        this.notificationExecutor = Executors.newFixedThreadPool(5);

        // Запускаем обработчик уведомлений
        notificationExecutor.submit(this::processNotifications);
    }

    public void processUserEvent(String userId, String eventType, String message) {
        String eventId = "event-" + System.currentTimeMillis();
        Event event = new Event(eventId, eventType, message, userId);

        // Добавляем событие в кэш
        eventCache.addEvent(event);

        // Проверяем предпочтения пользователя и отправляем уведомление
        String preference = userPreferences.getOrDefault(userId, "email");
        String notification = "Notification for " + userId + ": " + message + " (via " + preference + ")";

        try {
            notificationQueue.put(notification);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void processNotifications() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                String notification = notificationQueue.take();
                System.out.println("Sending notification: " + notification +
                        " in thread: " + Thread.currentThread().getName());

                // Имитация отправки уведомления
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void setUserPreference(String userId, String preference) {
        userPreferences.put(userId, preference);
    }

    public List<Event> getEventsByUser(String userId) {
        return eventCache.getRecentEvents(100).stream()
                .filter(event -> event.getUserId().equals(userId))
                .collect(java.util.stream.Collectors.toList());
    }

    public void shutdown() {
        notificationExecutor.shutdown();
        eventCache.shutdown();

        try {
            if (!notificationExecutor.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS)) {
                notificationExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            notificationExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public EventCache getEventCache() {
        return eventCache;
    }
}