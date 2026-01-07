package com.example.multithreading;

import java.util.concurrent.Callable;

public class LongRunningTask implements Callable<String> {
    private final String taskName;
    private final int duration;

    public LongRunningTask(String taskName, int duration) {
        this.taskName = taskName;
        this.duration = duration;
    }

    @Override
    public String call() throws InterruptedException {
        System.out.println(taskName + " started by thread: " + Thread.currentThread().getName());

        for (int i = 0; i < duration; i++) {
            Thread.sleep(1000);
            System.out.println(taskName + " progress: " + (i + 1) + "/" + duration + " seconds");

            if (Thread.currentThread().isInterrupted()) {
                System.out.println(taskName + " was interrupted");
                throw new InterruptedException(taskName + " was cancelled");
            }
        }

        System.out.println(taskName + " completed successfully");
        return taskName + " result after " + duration + " seconds";
    }
}