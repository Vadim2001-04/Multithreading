package com.example.multithreading;

public class Consumer implements Runnable {
    private final BoundedBuffer<String> buffer;
    private final String name;
    private final int itemsToConsume;

    public Consumer(BoundedBuffer<String> buffer, String name, int itemsToConsume) {
        this.buffer = buffer;
        this.name = name;
        this.itemsToConsume = itemsToConsume;
    }

    @Override
    public void run() {
        for (int i = 0; i < itemsToConsume; i++) {
            try {
                String item = buffer.take();
                Thread.sleep((long) (Math.random() * 150)); // Имитация времени обработки
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Consumer " + name + " прерван");
                return;
            }
        }
        System.out.println("Consumer " + name + " завершен");
    }
}