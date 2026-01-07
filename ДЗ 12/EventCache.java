package com.example.multithreading;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class EventCache {
    // Потокобезопасные коллекции
    private final ConcurrentHashMap<String, Event> eventMap = new ConcurrentHashMap<>();
    private final ConcurrentLinkedQueue<Event> eventQueue = new ConcurrentLinkedQueue<>();
    private final CopyOnWriteArrayList<Event> eventList = new CopyOnWriteArrayList<>();
    private final BlockingQueue<Event> blockingQueue = new LinkedBlockingQueue<>();
    private final ConcurrentSkipListMap<String, Event> sortedEvents = new ConcurrentSkipListMap<>();

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final ExecutorService eventProcessor = Executors.newFixedThreadPool(3);

    public EventCache() {
        // Запускаем фоновый процесс для обработки событий из очереди
        scheduler.scheduleAtFixedRate(this::processEvents, 0, 1, java.util.concurrent.TimeUnit.SECONDS);
    }

    public void addEvent(Event event) {
        // Добавляем в все коллекции для демонстрации
        eventMap.put(event.getId(), event);
        eventQueue.offer(event);
        eventList.add(event);
        sortedEvents.put(event.getId(), event);

        try {
            blockingQueue.put(event); // Блокирующая очередь
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Interrupted while adding to blocking queue");
        }
    }

    public Event getEvent(String id) {
        return eventMap.get(id);
    }

    public List<Event> getEventsByType(String type) {
        return eventList.stream()
                .filter(event -> event.getType().equals(type))
                .collect(Collectors.toList());
    }

    public List<Event> getRecentEvents(int limit) {
        return eventList.stream()
                .skip(Math.max(0, eventList.size() - limit))
                .collect(Collectors.toList());
    }

    public int getTotalEvents() {
        return eventList.size();
    }

    private void processEvents() {
        // Обработка событий из блокирующей очереди
        Event event;
        int processed = 0;

        while ((event = blockingQueue.poll()) != null && processed < 10) {
            System.out.println("Processing event: " + event.getId() +
                    " in thread: " + Thread.currentThread().getName());
            processed++;
        }
    }

    public void shutdown() {
        scheduler.shutdown();
        eventProcessor.shutdown();

        try {
            if (!scheduler.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
            if (!eventProcessor.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS)) {
                eventProcessor.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            eventProcessor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public Map<String, Integer> getEventStatistics() {
        Map<String, Integer> stats = new ConcurrentHashMap<>();
        for (Event event : eventList) {
            stats.merge(event.getType(), 1, Integer::sum);
        }
        return stats;
    }
}