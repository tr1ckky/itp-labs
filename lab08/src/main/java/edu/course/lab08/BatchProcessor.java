package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/** Учебный каркас: оба метода реализует студент в ЛР 8. */
public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int i = 0; i < inputs.size(); i++) {
            T item = inputs.get(i);
            try {
                R value = function.apply(item);
                results.add(TaskResult.success(i, value));
            } catch (Exception ex) {
                results.add(TaskResult.failure(i, ex));
            }
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");
        Objects.requireNonNull(executor, "executor");

        List<Future<R>> futures = new ArrayList<>(inputs.size());
        for (int i = 0; i < inputs.size(); i++) {
            final T item = inputs.get(i);
            futures.add(executor.submit(() -> function.apply(item)));
        }

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int i = 0; i < futures.size(); i++) {
            Future<R> future = futures.get(i);
            try {
                R value = future.get();
                results.add(TaskResult.success(i, value));
            } catch (InterruptedException ex) {
                cancelRemainingFutures(futures);
                Thread.currentThread().interrupt();
                throw ex;
            } catch (ExecutionException ex) {
                Throwable cause = ex.getCause();
                Exception error = (cause instanceof Exception exception)
                        ? exception
                        : new RuntimeException(cause != null ? cause : ex);
                results.add(TaskResult.failure(i, error));
            }
        }
        return results;
    }

    private void cancelRemainingFutures(List<Future<R>> futures) {
        for (Future<R> future : futures) {
            if (!future.isDone()) {
                future.cancel(true);
            }
        }
    }
}