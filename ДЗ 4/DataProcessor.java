package com.example.multithreading;

public class DataProcessor implements Runnable {
    private final DataCollector collector;
    private final String[] items;
    private final String threadName;

    public DataProcessor(DataCollector collector, String[] items, String threadName) {
        this.collector = collector;
        this.items = items;
        this.threadName = threadName;
    }

    @Override
    public void run() {
        for (String item : items) {
            try {
                collector.collectItem(item, "Data for " + item);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("[" + threadName + "] Прервано");
                return;
            }
        }
    }
}