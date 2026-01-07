package com.example.multithreading;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ThreadLocalRandom;

public class AggregatedDataProcessor {
    private final ForkJoinPool forkJoinPool;

    public AggregatedDataProcessor() {
        this.forkJoinPool = new ForkJoinPool();
    }

    public long countAggregatedElements(List<Integer> data) {
        if (data == null || data.isEmpty()) {
            return 0;
        }

        CountElementsTask task = new CountElementsTask(data, 0, data.size());
        return forkJoinPool.invoke(task);
    }

    public void shutdown() {
        forkJoinPool.shutdown();
    }

    public static List<Integer> generateTestData(int size) {
        List<Integer> data = new ArrayList<>(size);
        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (int i = 0; i < size; i++) {
            // Случайным образом добавляем или не добавляем элемент (имитация агрегированных данных)
            if (random.nextDouble() < 0.8) { // 80% вероятность наличия элемента
                data.add(random.nextInt(1000));
            } else {
                data.add(null); // Имитация отсутствия элемента
            }
        }

        return data;
    }
}