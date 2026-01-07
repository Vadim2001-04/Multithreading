package com.example.multithreading;

public class VolatileStopFlag {
    private volatile boolean stopRequested = false;

    public void requestStop() {
        stopRequested = true;
    }

    public boolean isStopRequested() {
        return stopRequested;
    }

    public void runTask(Runnable task) throws InterruptedException {
        while (!stopRequested) {
            task.run();
            Thread.sleep(10); // Имитация работы
        }
        System.out.println("Задача остановлена через volatile флаг");
    }
}