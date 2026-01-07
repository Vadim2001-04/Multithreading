package com.example.multithreading;

import org.springframework.stereotype.Component;

@Component
public class CounterTask implements Runnable {
    private final String threadName;
    private final SimpleService service;

    public CounterTask(String threadName, SimpleService service) {
        this.threadName = threadName;
        this.service = service;
    }

    @Override
    public void run() {
        for (int i = 1; i <= 5; i++) {
            service.doWork(threadName, i);
            try {
                Thread.sleep(500); // Задержка для наглядности
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}