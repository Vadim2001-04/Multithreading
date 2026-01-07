package com.example.multithreading;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ParallelismVsConcurrencyDemo {

    public static void main(String[] args) {
        System.out.println("=== Параллелизм vs Параллельность ===\n");

        // Создаем список из 1_000_000 случайных чисел
        List<Integer> numbers = generateRandomNumbers(1_000_000);
        System.out.println("Создан список из " + numbers.size() + " случайных чисел\n");

        // Измеряем время выполнения для обычного stream()
        long sequentialTime = measureSequentialStream(numbers);
        System.out.println("Время выполнения для обычного stream(): " + sequentialTime + " мс\n");

        // Измеряем время выполнения для parallelStream()
        long parallelTime = measureParallelStream(numbers);
        System.out.println("Время выполнения для parallelStream(): " + parallelTime + " мс\n");

        // Выводим сравнение
        printPerformanceComparison(sequentialTime, parallelTime);

        // Проверяем корректность результатов
        validateResults(numbers);
    }

    private static List<Integer> generateRandomNumbers(int count) {
        Random random = new Random();
        return IntStream.range(0, count)
                .map(i -> random.nextInt(1000))
                .boxed()
                .collect(Collectors.toList());
    }

    private static long measureSequentialStream(List<Integer> numbers) {
        long startTime = System.currentTimeMillis();

        long result = numbers.stream()
                .filter(n -> n % 2 == 0)           // фильтрация: только четные числа
                .map(n -> n * 2)                   // преобразование: умножение на 2
                .mapToLong(Long::longValue)        // преобразование к long для агрегации
                .sum();                            // агрегация: сумма всех чисел

        long endTime = System.currentTimeMillis();

        System.out.println("Результат обычного stream(): " + result);
        return endTime - startTime;
    }

    private static long measureParallelStream(List<Integer> numbers) {
        long startTime = System.currentTimeMillis();

        long result = numbers.parallelStream()
                .filter(n -> n % 2 == 0)           // фильтрация: только четные числа
                .map(n -> n * 2)                   // преобразование: умножение на 2
                .mapToLong(Long::longValue)        // преобразование к long для агрегации
                .sum();                            // агрегация: сумма всех чисел

        long endTime = System.currentTimeMillis();

        System.out.println("Результат parallelStream(): " + result);
        return endTime - startTime;
    }

    private static void printPerformanceComparison(long sequentialTime, long parallelTime) {
        System.out.println("=== Сравнение производительности ===");
        System.out.println("Обычный stream():    " + sequentialTime + " мс");
        System.out.println("Parallel stream():   " + parallelTime + " мс");

        if (parallelTime < sequentialTime) {
            double speedup = (double) sequentialTime / parallelTime;
            System.out.printf("ParallelStream быстрее в %.2f раз\n", speedup);
        } else {
            double slowdown = (double) parallelTime / sequentialTime;
            System.out.printf("Обычный stream() быстрее в %.2f раз\n", slowdown);
        }
    }

    private static void validateResults(List<Integer> numbers) {
        System.out.println("\n=== Проверка корректности результатов ===");

        long seqResult = numbers.stream()
                .filter(n -> n % 2 == 0)
                .map(n -> n * 2)
                .mapToLong(Long::longValue)
                .sum();

        long parResult = numbers.parallelStream()
                .filter(n -> n % 2 == 0)
                .map(n -> n * 2)
                .mapToLong(Long::longValue)
                .sum();

        System.out.println("Результаты совпадают: " + (seqResult == parResult));
        System.out.println("Sequential result: " + seqResult);
        System.out.println("Parallel result:   " + parResult);
    }
}