package com.example.multithreading;

import java.util.Random;
import java.util.concurrent.Callable;

public class RandomTask implements Callable<Integer> {
    private final String taskName;
    private final Random random = new Random();

    public RandomTask(String taskName) {
        this.taskName = taskName;
    }

    @Override
    public Integer call() throws InterruptedException {
        int sleepTime = 1 + random.nextInt(3); // 1-3 seconds
        System.out.println(taskName + " will run for " + sleepTime + " seconds");

        Thread.sleep(sleepTime * 1000);

        int result = random.nextInt(100);
        System.out.println(taskName + " completed with result: " + result);
        return result;
    }
}