package com.example.multithreading;

import org.springframework.stereotype.Service;

@Service
public class SimpleService {
    public void doWork(String threadName, int number) {
        System.out.println("[" + threadName + "] - Выполняю задачу #" + number);
    }
}