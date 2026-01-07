package com.example.multithreading;

import java.util.List;

public class ProducerConsumerDemo {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Демонстрация Producer-Consumer с BlockingQueue ===\n");

        // Создаем сервер задач
        TaskServer server = new TaskServer(10, 3, 4); // 10 элементов в очереди, 3 производителя, 4 потребителя

        // Подготовка URL для обработки
        List<List<String>> urlLists = List.of(
                List.of(
                        "https://example.com/page1",
                        "https://example.com/page2",
                        "https://example.com/page3",
                        "https://example.com/page4"
                ),
                List.of(
                        "https://google.com/search?q=test",
                        "https://github.com/java/multithreading",
                        "https://stackoverflow.com/questions"
                ),
                List.of(
                        "https://jsonplaceholder.typicode.com/posts/1",
                        "https://jsonplaceholder.typicode.com/users",
                        "https://api.github.com/users/octocat"
                )
        );

        // Запускаем сервер задач
        server.start(urlLists);

        // Работаем 15 секунд
        Thread.sleep(15000);

        // Завершаем работу сервера
        server.shutdown();

        System.out.println("\nTask Server completed");
    }
}