package com.example.multithreading;

import java.util.List;
import java.util.concurrent.*;

public class TaskServer {
    private final BlockingQueue<Task> taskQueue;
    private final ExecutorService executor;
    private final int producerCount;
    private final int consumerCount;

    public TaskServer(int queueCapacity, int producerCount, int consumerCount) {
        this.taskQueue = new ArrayBlockingQueue<>(queueCapacity);
        this.executor = Executors.newFixedThreadPool(producerCount + consumerCount);
        this.producerCount = producerCount;
        this.consumerCount = consumerCount;
    }

    public void start(List<List<String>> urlLists) {
        System.out.println("Starting Task Server with " + producerCount + " producers and " +
                consumerCount + " consumers, queue capacity: " + taskQueue.remainingCapacity());

        // Запускаем производителей
        for (int i = 0; i < producerCount; i++) {
            List<String> urls = i < urlLists.size() ? urlLists.get(i) : List.of();
            UrlProducer producer = new UrlProducer(taskQueue, urls, "Producer-" + i);
            executor.submit(producer);
        }

        // Запускаем потребителей
        for (int i = 0; i < consumerCount; i++) {
            TaskConsumer consumer = new TaskConsumer(taskQueue, "Consumer-" + i);
            executor.submit(consumer);
        }
    }

    public void shutdown() {
        System.out.println("Shutting down Task Server...");

        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public BlockingQueue<Task> getTaskQueue() {
        return taskQueue;
    }
}