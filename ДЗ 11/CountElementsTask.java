package com.example.multithreading;

import java.util.List;
import java.util.concurrent.RecursiveTask;

public class CountElementsTask extends RecursiveTask<Long> {
    private final List<Integer> data;
    private final int start;
    private final int end;
    private static final int THRESHOLD = 1000; // Порог для разбиения задачи

    public CountElementsTask(List<Integer> data, int start, int end) {
        this.data = data;
        this.start = start;
        this.end = end;
    }

    @Override
    protected Long compute() {
        int length = end - start;

        if (length <= THRESHOLD) {
            // Базовый случай - прямой подсчет для маленького диапазона
            return countElementsDirectly(start, end);
        } else {
            // Рекурсивное разбиение задачи
            int mid = start + length / 2;

            CountElementsTask leftTask = new CountElementsTask(data, start, mid);
            CountElementsTask rightTask = new CountElementsTask(data, mid, end);

            // Запускаем левую задачу асинхронно
            leftTask.fork();

            // Выполняем правую задачу синхронно
            long rightResult = rightTask.compute();

            // Получаем результат левой задачи
            long leftResult = leftTask.join();

            return leftResult + rightResult;
        }
    }

    private long countElementsDirectly(int start, int end) {
        long count = 0;
        for (int i = start; i < end; i++) {
            if (i < data.size()) {
                Integer value = data.get(i);
                if (value != null) {
                    count++;
                }
            }
        }
        System.out.println("Thread: " + Thread.currentThread().getName() +
                ", processed range [" + start + ", " + end + "), count: " + count);
        return count;
    }
}