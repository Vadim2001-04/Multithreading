package com.example.multithreading;

import java.util.List;
import java.util.concurrent.BlockingQueue;

public class UrlProducer implements Runnable {
    private final BlockingQueue<Task> taskQueue;
    private final List<String> urls;
    private final String producerName;

    public UrlProducer(BlockingQueue<Task> taskQueue, List<String> urls, String producerName) {
        this.taskQueue = taskQueue;
        this.urls = urls;
        this.producerName = producerName;
    }

    @Override
    public void run() {
        System.out.println(producerName + " started producing tasks");

        for (String url : urls) {
            try {
                Task task = new Task(url);
                System.out.println(producerName + " created task: " + task.getUrl());

                // Блокирующий put - ждем, если очередь полна
                taskQueue.put(task);
                System.out.println(producerName + " added task to queue: " + task.getId());

                // Имитация времени между задачами
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println(producerName + " was interrupted");
                break;
            }
        }

        System.out.println(producerName + " finished producing tasks");
    }
}