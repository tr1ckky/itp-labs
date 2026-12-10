package edu.course.lab08;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class BatchProcessorTest {

    private final BatchProcessor<double[], DatasetChunkStats> processor = new BatchProcessor<>();

    @Test
    void shouldHandleEmptyInputsInBothModes() throws InterruptedException {
        List<double[]> empty = List.of();

        List<TaskResult<DatasetChunkStats>> seqResults =
                processor.processSequentially(empty, DatasetChunkStats::analyze);
        assertTrue(seqResults.isEmpty());

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<DatasetChunkStats>> concResults =
                    processor.processConcurrently(empty, DatasetChunkStats::analyze, executor);
            assertTrue(concResults.isEmpty());
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void shouldComputeSumAndAverageForValidChunksSequentiallyAndConcurrently() throws InterruptedException {
        List<double[]> chunks = List.of(
                new double[]{1.0, 2.0, 3.0},
                new double[]{10.0, 20.0},
                new double[]{-5.0, 5.0, 4.0, 8.0}
        );

        List<TaskResult<DatasetChunkStats>> seq =
                processor.processSequentially(chunks, DatasetChunkStats::analyze);
        assertSuccessfulStats(seq);

        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<TaskResult<DatasetChunkStats>> conc =
                    processor.processConcurrently(chunks, DatasetChunkStats::analyze, executor);
            assertSuccessfulStats(conc);
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void shouldPreserveInputOrderWhenTasksFinishOutOfOrder() throws InterruptedException {
        CountDownLatch firstTaskCanFinish = new CountDownLatch(1);
        CountDownLatch secondTaskStarted = new CountDownLatch(1);

        BatchProcessor<Integer, String> orderedProcessor = new BatchProcessor<>();
        List<Integer> inputs = List.of(0, 1);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<String>> results = orderedProcessor.processConcurrently(
                    inputs,
                    index -> {
                        if (index == 0) {
                            // Задача 0 ждёт сигнала, чтобы заведомо завершиться позже задачи 1
                            assertTrue(firstTaskCanFinish.await(5, TimeUnit.SECONDS));
                            return "первый-элемент";
                        }
                        secondTaskStarted.countDown();
                        // Разрешаем задаче 0 завершиться только после старта задачи 1
                        firstTaskCanFinish.countDown();
                        return "второй-элемент";
                    },
                    executor
            );

            assertTrue(secondTaskStarted.await(5, TimeUnit.SECONDS));
            assertEquals(2, results.size());
            assertEquals(0, results.get(0).index());
            assertEquals("первый-элемент", results.get(0).value());
            assertEquals(1, results.get(1).index());
            assertEquals("второй-элемент", results.get(1).value());
        } finally {
            firstTaskCanFinish.countDown();
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void shouldKeepSuccessfulResultsWhenOneChunkFails() throws InterruptedException {
        List<double[]> chunks = List.of(
                new double[]{2.0, 4.0},
                new double[]{}, // некорректная пустая часть -> ошибка
                new double[]{5.0, 15.0}
        );

        List<TaskResult<DatasetChunkStats>> seq =
                processor.processSequentially(chunks, DatasetChunkStats::analyze);
        assertPartialFailureContract(seq);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<DatasetChunkStats>> conc =
                    processor.processConcurrently(chunks, DatasetChunkStats::analyze, executor);
            assertPartialFailureContract(conc);
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void shouldNotMutateInputListOrArrays() throws InterruptedException {
        double[] chunk0 = new double[]{3.0, 9.0};
        double[] chunk1 = new double[]{6.0, 12.0};
        double[] snapshot0 = Arrays.copyOf(chunk0, chunk0.length);
        double[] snapshot1 = Arrays.copyOf(chunk1, chunk1.length);

        List<double[]> mutableInputs = new ArrayList<>(List.of(chunk0, chunk1));
        List<double[]> expectedListOrder = List.of(chunk0, chunk1);

        processor.processSequentially(mutableInputs, DatasetChunkStats::analyze);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(mutableInputs, DatasetChunkStats::analyze, executor);
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }

        assertEquals(expectedListOrder, mutableInputs);
        assertArrayEquals(snapshot0, chunk0);
        assertArrayEquals(snapshot1, chunk1);
    }

    @Test
    void shouldLeaveExecutorLifecycleToCaller() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<DatasetChunkStats>> results = processor.processConcurrently(
                    List.of(new double[]{1.0, 3.0}),
                    DatasetChunkStats::analyze,
                    executor
            );
            assertEquals(1, results.size());
            assertTrue(results.get(0).isSuccess());
            // BatchProcessor не должен сам завершать executor
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
            assertTrue(executor.isShutdown());
        }
    }

    @Test
    void shouldCancelRemainingFuturesWhenInterrupted() throws Exception {
        CountDownLatch firstStarted = new CountDownLatch(1);
        CountDownLatch secondStarted = new CountDownLatch(1);
        AtomicBoolean secondInterrupted = new AtomicBoolean(false);

        BatchProcessor<Integer, String> cancellableProcessor = new BatchProcessor<>();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Thread callerThread = Thread.currentThread();

        Thread interrupter = new Thread(() -> {
            try {
                assertTrue(firstStarted.await(5, TimeUnit.SECONDS));
                assertTrue(secondStarted.await(5, TimeUnit.SECONDS));
                callerThread.interrupt();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        interrupter.start();

        try {
            assertThrows(
                    InterruptedException.class,
                    () -> cancellableProcessor.processConcurrently(
                            List.of(0, 1),
                            index -> {
                                if (index == 0) {
                                    firstStarted.countDown();
                                    Thread.sleep(10_000);
                                    return "first";
                                }
                                secondStarted.countDown();
                                try {
                                    Thread.sleep(10_000);
                                    return "second";
                                } catch (InterruptedException ie) {
                                    secondInterrupted.set(true);
                                    Thread.currentThread().interrupt();
                                    throw ie;
                                }
                            },
                            executor
                    )
            );
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            // Сбрасываем флаг прерывания вызывающего потока перед корректным завершением executor
            Thread.interrupted();
            interrupter.join(5_000L);
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }

        assertTrue(secondInterrupted.get());
    }

    private void assertSuccessfulStats(List<TaskResult<DatasetChunkStats>> results) {
        assertEquals(3, results.size());

        assertTrue(results.get(0).isSuccess());
        assertEquals(0, results.get(0).index());
        assertEquals(6.0, results.get(0).value().sum(), 1e-9);
        assertEquals(2.0, results.get(0).value().average(), 1e-9);
        assertEquals(3, results.get(0).value().count());
        assertNull(results.get(0).error());

        assertTrue(results.get(1).isSuccess());
        assertEquals(1, results.get(1).index());
        assertEquals(30.0, results.get(1).value().sum(), 1e-9);
        assertEquals(15.0, results.get(1).value().average(), 1e-9);
        assertEquals(2, results.get(1).value().count());

        assertTrue(results.get(2).isSuccess());
        assertEquals(2, results.get(2).index());
        assertEquals(12.0, results.get(2).value().sum(), 1e-9);
        assertEquals(3.0, results.get(2).value().average(), 1e-9);
        assertEquals(4, results.get(2).value().count());
    }

    private void assertPartialFailureContract(List<TaskResult<DatasetChunkStats>> results) {
        assertEquals(3, results.size());

        assertTrue(results.get(0).isSuccess());
        assertEquals(0, results.get(0).index());
        assertEquals(6.0, results.get(0).value().sum(), 1e-9);
        assertEquals(3.0, results.get(0).value().average(), 1e-9);

        assertFalse(results.get(1).isSuccess());
        assertEquals(1, results.get(1).index());
        assertNull(results.get(1).value());
        assertNotNull(results.get(1).error());
        assertInstanceOf(IllegalArgumentException.class, results.get(1).error());

        assertTrue(results.get(2).isSuccess());
        assertEquals(2, results.get(2).index());
        assertEquals(20.0, results.get(2).value().sum(), 1e-9);
        assertEquals(10.0, results.get(2).value().average(), 1e-9);
    }
}