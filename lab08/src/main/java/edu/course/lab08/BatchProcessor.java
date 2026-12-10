package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;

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
        throw new UnsupportedOperationException("Implement in lab08");
    }
}