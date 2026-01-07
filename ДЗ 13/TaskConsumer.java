package com.example.multithreading;

import java.util.Random;
import java.util.concurrent.BlockingQueue;

public class TaskConsumer implements Runnable {
    private final BlockingQueue<Task> taskQueue;
    private final String consumerName;

    public TaskConsumer(BlockingQueue<Task> taskQueue, String consumerName) {
        this.taskQueue = taskQueue;
        this.consumerName = consumerName;
    }

    @Override
    public void run() {
        System.out.println(consumerName + " started consuming tasks");

        try {
            while (!Thread.currentThread().isInterrupted()) {
                // Блокирующий take - ждем, если очередь пуста
                Task task = taskQueue.take();
                System.out.println(consumerName + " took task: " + task.getId() +
                        " from URL: " + task.getUrl());

                // Имитация обработки задачи (парсинг URL)
                TaskResult result = processTask(task);

                System.out.println(consumerName + " processed task: " + result);

                // Имитация времени обработки
                Thread.sleep(1000 + new Random().nextInt(1000));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(consumerName + " was interrupted");
        }

        System.out.println(consumerName + " finished consuming tasks");
    }

    private TaskResult processTask(Task task) {
        try {
            // Имитация обработки URL
            Thread.sleep(500 + new Random().nextInt(1000));

            // Имитация извлечения заголовка страницы
            String title = extractTitleFromUrl(task.getUrl());
            int statusCode = simulateHttpStatusCode(task.getUrl());

            long processingTime = System.currentTimeMillis() - task.getTimestamp();

            return new TaskResult(task.getId(), task.getUrl(), title, statusCode, processingTime);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new TaskResult(task.getId(), task.getUrl(), "Error: Interrupted", 500,
                    System.currentTimeMillis() - task.getTimestamp());
        }
    }

    private String extractTitleFromUrl(String url) {
        // Имитация извлечения заголовка из URL
        return "Title for " + url.substring(url.lastIndexOf('/') + 1);
    }

    private int simulateHttpStatusCode(String url) {
        // Имитация HTTP статус-кода
        return new Random().nextBoolean() ? 200 : 404;
    }
}