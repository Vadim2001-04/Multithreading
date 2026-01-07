package com.example.multithreading;

import java.util.List;

public class ForkJoinDemo {

    public static void main(String[] args) {
        System.out.println("=== Демонстрация Fork/Join Framework ===\n");

        // Генерируем тестовые данные (агрегированные элементы из прошлых заданий)
        List<Integer> aggregatedData = AggregatedDataProcessor.generateTestData(50000);
        System.out.println("Сгенерировано " + aggregatedData.size() + " элементов для обработки");

        AggregatedDataProcessor processor = new AggregatedDataProcessor();

        // Измеряем время выполнения
        long startTime = System.currentTimeMillis();
        long totalCount = processor.countAggregatedElements(aggregatedData);
        long endTime = System.currentTimeMillis();

        System.out.println("\n=== Результаты ===");
        System.out.println("Общее количество агрегированных элементов: " + totalCount);
        System.out.println("Время выполнения: " + (endTime - startTime) + " мс");

        // Сравнение с последовательным выполнением
        long seqTime = measureSequential(aggregatedData);
        System.out.println("Время последовательного выполнения: " + seqTime + " мс");
        System.out.println("Ускорение: " + String.format("%.2f", (double) seqTime / (endTime - startTime)) + "x");

        processor.shutdown();
    }

    private static long measureSequential(List<Integer> data) {
        long startTime = System.currentTimeMillis();
        long count = 0;

        for (Integer value : data) {
            if (value != null) {
                count++;
            }
        }

        long endTime = System.currentTimeMillis();
        return endTime - startTime;
    }
}