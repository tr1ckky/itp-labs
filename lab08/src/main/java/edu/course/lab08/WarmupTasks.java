package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Подготовительная часть: запуск трёх Callable<Integer> через пул из 2 потоков. */
public final class WarmupTasks {

    private WarmupTasks() {
    }

    public static List<Integer> runFixedPoolWarmup() throws InterruptedException {
        List<Callable<Integer>> tasks = List.of(
                () -> 10,
                () -> 20,
                () -> 30
        );

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Future<Integer>> futures = new ArrayList<>(tasks.size());
            for (Callable<Integer> task : tasks) {
                futures.add(executor.submit(task));
            }

            List<Integer> results = new ArrayList<>(futures.size());
            for (Future<Integer> future : futures) {
                try {
                    results.add(future.get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw e;
                } catch (ExecutionException e) {
                    throw new IllegalStateException("Ошибка при выполнении задачи подготовительной части", e.getCause());
                }
            }
            return results;
        } finally {
            executor.shutdown();
        }
    }
}