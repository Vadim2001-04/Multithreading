package com.example.multithreading;

public class Producer implements Runnable {
    private final BoundedBuffer<String> buffer;
    private final String name;
    private final int itemsToProduce;

    public Producer(BoundedBuffer<String> buffer, String name, int itemsToProduce) {
        this.buffer = buffer;
        this.name = name;
        this.itemsToProduce = itemsToProduce;
    }

    @Override
    public void run() {
        for (int i = 0; i < itemsToProduce; i++) {
            try {
                String item = name + "-item-" + i;
                buffer.put(item);
                Thread.sleep((long) (Math.random() * 100)); // Имитация времени обработки
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Producer " + name + " прерван");
                return;
            }
        }
        System.out.println("Producer " + name + " завершен");
    }
}